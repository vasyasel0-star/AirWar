package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.block.JammerBlock;
import com.stxmods.airwar.client.ui.SignalLost;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

/**
 * Local piloting: 1st/3rd person camera with smooth scroll-wheel zoom (never kicks out!),
 * upgraded acro controls, night vision tint, EW jammer interference, and tactical OSD HUD.
 */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Pilot {
    public static final KeyMapping EXIT = key("exit", GLFW.GLFW_KEY_B);
    public static final KeyMapping MODE = key("mode", GLFW.GLFW_KEY_R);
    public static final KeyMapping BOOM = key("detonate", GLFW.GLFW_KEY_G);
    public static final KeyMapping CAMERA = key("camera", GLFW.GLFW_KEY_V);
    public static final KeyMapping ASSIST = key("assist", GLFW.GLFW_KEY_H);
    public static final KeyMapping NVG = key("nvg", GLFW.GLFW_KEY_N);
    public static final KeyMapping FREELOOK = key("freelook", GLFW.GLFW_KEY_LEFT_ALT);

    public static final KeyMapping LAND = key("land", GLFW.GLFW_KEY_K);

    private static DroneEntity drone;
    private static Flight flight;
    private static Entity cameraAnchor;
    private static float bodyYaw, bodyPitch;
    private static CameraType oldCamera;
    private static boolean acroPreferred;
    /** 0 = OFF, 1 = NVG (green), 2 = THERMAL (real post-shader + glowing entities) */
    private static int opticsMode;
    private static final ResourceLocation THERMAL_SHADER = new ResourceLocation(AirWar.ID, "shaders/post/thermal.json");
    private static boolean thermalLoaded;
    private static boolean freeLook;
    private static float lookYaw, lookPitch;
    private static float fpvZoom = 1.0f;
    private static float jamLevel = 0f;
    private static long lastLookNs;
    private static int pendingId, pendingTicks;
    private static Vec3 home;
    private static final Random RNG = new Random();

    public static boolean isThermalOn() {
        return drone != null && opticsMode == 2;
    }

    private static void syncThermalShader(Minecraft mc) {
        boolean want = drone != null && opticsMode == 2;
        if (want == thermalLoaded) return;
        thermalLoaded = want;
        try {
            if (want) {
                mc.gameRenderer.loadEffect(THERMAL_SHADER);
            } else {
                mc.gameRenderer.shutdownEffect();
            }
        } catch (Throwable ignored) {
            thermalLoaded = false;
        }
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.airwar." + name, InputConstants.Type.KEYSYM, code, "itemGroup.airwar");
    }

    public static boolean isPiloting() {
        return drone != null;
    }

    static void onPacket(Net.Pilot msg) {
        Minecraft mc = Minecraft.getInstance();
        if (!msg.on()) {
            if (pendingId == msg.id()) pendingTicks = 0;
            if (drone != null && drone.getId() == msg.id()) {
                RemoteLinkState.onSignalLost();
                SignalLost.show();
                stop();
            }
            return;
        }
        stop();
        SignalLost.cancel();
        pendingId = msg.id();
        pendingTicks = 100;
        home = mc.player != null ? mc.player.position() : Vec3.ZERO;
    }

    private static void take(DroneEntity d) {
        Minecraft mc = Minecraft.getInstance();
        pendingTicks = 0;
        drone = d;
        flight = new Flight(d);
        flight.acro = acroPreferred && d.droneType().quad;
        flight.assist = Settings.acroAssist;
        d.localPilot = true;
        fpvZoom = 1.0f;
        jamLevel = 0f;
        lastLookNs = 0L;
        freeLook = false;
        lookYaw = d.getYRot();
        lookPitch = d.getXRot();

        LocalPlayer p = mc.player;
        bodyYaw = p.getYRot();
        bodyPitch = p.getXRot();
        p.setXRot(0);
        p.xxa = p.zza = 0;
        p.setJumping(false);

        oldCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        cameraAnchor = new CameraAnchor(mc.level);
        updateCameraEntity(mc);
    }

    private static void updateCameraEntity(Minecraft mc) {
        if (drone == null) return;
        if (Settings.cameraMode == 0) {
            mc.setCameraEntity(drone);
        } else {
            if (cameraAnchor == null || cameraAnchor.level() != mc.level) {
                cameraAnchor = new CameraAnchor(mc.level);
            }
            mc.setCameraEntity(cameraAnchor);
        }
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    private static void stop() {
        if (drone == null) return;
        Minecraft mc = Minecraft.getInstance();
        drone.localPilot = false;
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
            mc.player.setYRot(bodyYaw);
            mc.player.setXRot(bodyPitch);
            if (home != null) mc.player.setPos(home.x, home.y, home.z);
        }
        if (oldCamera != null) mc.options.setCameraType(oldCamera);
        drone = null;
        flight = null;
        cameraAnchor = null;
        jamLevel = 0f;
        freeLook = false;
        opticsMode = 0;
        syncThermalShader(mc);
    }

    private static void leave(boolean detonate) {
        if (drone == null) return;
        if (detonate) {
            RemoteLinkState.onSignalLost();
            SignalLost.show();
        }
        Net.toServer(new Net.Leave(drone.getId(), detonate));
        stop();
    }

    private static float axis(KeyMapping plus, KeyMapping minus) {
        return (plus.isDown() ? 1 : 0) - (minus.isDown() ? 1 : 0);
    }

    /** Called from the drone's client tick. */
    static void physics(DroneEntity d) {
        if (d != drone) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Options o = mc.options;
        float mx = p.getYRot() - bodyYaw;
        float my = p.getXRot();
        if (flight.acro && d.droneType().quad && !freeLook) {
            mx = my = 0; // in acro the mouse is consumed every frame in onRenderTick
        } else {
            p.setYRot(bodyYaw);
            p.yRotO = bodyYaw;
            p.setXRot(0);
            p.xRotO = 0;
        }
        mx /= 0.15f;
        my /= 0.15f;

        // Calculate EW jammer interference
        float rawJam = JammerBlock.scanClientInterference(d);
        jamLevel = Mth.lerp(0.15f, jamLevel, rawJam);
        flight.jamDrag = 1f - jamLevel * 0.25f;

        // Slight control jitter under heavy jamming
        if (jamLevel > 0.35f) {
            mx += (RNG.nextFloat() - 0.5f) * jamLevel * 8f;
            my += (RNG.nextFloat() - 0.5f) * jamLevel * 6f;
        }

        // In free-look (gimbal) mode, mouse is sampled per-frame in onRenderTick for buttery smooth rotation!
        // Here we pass zero mouse delta so the drone flies cleanly by keyboard (W/S, A/D, Space/Shift).
        float flightMx = freeLook ? 0f : mx;
        float flightMy = freeLook ? 0f : my;
        if (!freeLook) {
            lookYaw = d.getYRot();
            lookPitch = d.getXRot();
        }

        float fwd = axis(o.keyUp, o.keyDown);
        float right = axis(o.keyRight, o.keyLeft);
        float lift = axis(o.keyJump, o.keyShift);
        boolean acro = flight.acro && d.droneType().quad;
        flight.tick(d, new Flight.Input(fwd, acro ? 0 : right, lift, acro ? right : 0, flightMx, flightMy));

        Vector3f v = flight.velocity();
        Net.toServer(new Net.State(d.getId(), d.getX(), d.getY(), d.getZ(), d.getYRot(), d.getXRot(), d.roll,
                v.x / 20, v.y / 20, v.z / 20, flight.crashed));
        if (flight.crashed) {
            RemoteLinkState.onSignalLost();
            SignalLost.show();
            stop();
        }
    }

    /** Prevent mouse wheel from switching hotbar slots (which used to kick the player out!) and use it to zoom! */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent e) {
        if (drone == null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen != null || mc.player == null || !mc.player.isShiftKeyDown()) return;
            boolean main = mc.player.getMainHandItem().is(AirWar.REMOTE.get());
            if (!main && !mc.player.getOffhandItem().is(AirWar.REMOTE.get())) return;
            e.setCanceled(true);
            Net.toServer(new Net.Order(!main, com.stxmods.airwar.Orders.NEXT, null));
            return;
        }
        e.setCanceled(true);
        double delta = e.getScrollDelta();
        if (Settings.cameraMode == 0) {
            // first person: optical zoom only
            fpvZoom = Mth.clamp(fpvZoom + (float) delta * 0.45f, 1.0f, 6.0f);
        } else {
            float step = Math.max(1.1f, Settings.thirdPersonDist * 0.12f);
            Settings.thirdPersonDist = Mth.clamp(Settings.thirdPersonDist - (float) delta * step, 3.0f, 40.0f);
            Settings.save();
        }
    }

    /** Extra downward angle of the chase camera: the farther it is, the higher it rises. */
    private static float chaseRise() {
        return Mth.clamp((Settings.thirdPersonDist - 3f) / 37f, 0f, 1f) * 35f;
    }

    private static float chasePitch(float dronePitch) {
        return Mth.clamp(dronePitch * 0.55f + 10f + chaseRise(), -30f, 75f);
    }

    /** Adjusts FOV cleanly for 1st person optical zoom. */
    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov e) {
        if (drone == null) return;
        if (Settings.cameraMode == 0 && fpvZoom > 1.01f) {
            e.setFOV(e.getFOV() / fpvZoom);
        }
    }

    @SubscribeEvent
    public static void onEsc(ScreenEvent.Opening e) {
        if (drone != null && e.getNewScreen() instanceof net.minecraft.client.gui.screens.PauseScreen
                && Minecraft.getInstance().isWindowActive()) {
            e.setCanceled(true);
            leave(false);
        }
    }

    @SubscribeEvent
    public static void onBody(RenderPlayerEvent.Pre e) {
        if (e.getEntity().isInvisible() && e.getEntity().getMainHandItem().is(AirWar.REMOTE.get())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase == TickEvent.Phase.START) {
            if (drone != null && mc.player != null) takeVanillaKeys(mc);
            return;
        }
        if (drone == null) {
            if (pendingTicks > 0 && mc.level != null && mc.player != null) {
                if (mc.level.getEntity(pendingId) instanceof DroneEntity d) take(d);
                else if (--pendingTicks == 0) Net.toServer(new Net.Leave(pendingId, false));
            }
            return;
        }
        if (mc.player == null || mc.level == null || drone.isRemoved()) {
            if (drone != null && drone.isRemoved()) {
                RemoteLinkState.onSignalLost();
                SignalLost.show();
            }
            stop();
            return;
        }
        mc.player.setPos(drone.getX(), drone.getY(), drone.getZ());
        mc.player.setDeltaMovement(0, 0, 0);

        if (EXIT.consumeClick()) {
            leave(false);
            return;
        }
        if (BOOM.consumeClick()) {
            leave(true);
            return;
        }
        while (LAND.consumeClick()) {
            int id = drone.getId();
            stop();
            Net.toServer(new Net.Trigger(id, true, 0, 0, 0));
            return;
        }
        if (drone.droneType().shooter() && mc.screen == null && mc.options.keyAttack.isDown()) fire(mc);
        while (CAMERA.consumeClick()) {
            cycleCamera(mc);
        }
        while (MODE.consumeClick()) {
            if (drone.droneType().quad) {
                acroPreferred = !flight.acro;
                flight.acro = acroPreferred;
                float thrust = Math.max(1.2f, drone.droneType().thrust);
                flight.throttle = acroPreferred ? Mth.clamp(1f / thrust, 0.2f, 0.65f) : 0f;
            }
        }
        while (ASSIST.consumeClick()) {
            flight.assist = !flight.assist;
            Settings.acroAssist = flight.assist;
            Settings.save();
        }
        while (NVG.consumeClick()) {
            opticsMode = (opticsMode + 1) % 3;
            syncThermalShader(mc);
        }
        while (FREELOOK.consumeClick()) {
            freeLook = !freeLook;
            if (freeLook) {
                lookYaw = drone.getYRot();
                lookPitch = drone.getXRot();
            }
        }
    }

    /** Runs at the start of the tick, before vanilla reacts to F5, 1-9, Q, E and F. */
    private static void takeVanillaKeys(Minecraft mc) {
        while (mc.options.keyTogglePerspective.consumeClick()) {
            // F5: first person <-> behind the drone
            Settings.cameraMode = Settings.cameraMode == 0 ? 1 : 0;
            Settings.save();
            updateCameraEntity(mc);
        }
        for (KeyMapping slotKey : mc.options.keyHotbarSlots) {
            while (slotKey.consumeClick()) {}
        }
        while (mc.options.keyDrop.consumeClick()) {}
        while (mc.options.keyInventory.consumeClick()) {}
        while (mc.options.keySwapOffhand.consumeClick()) {}
    }

    private static void cycleCamera(Minecraft mc) {
        Settings.cameraMode = (Settings.cameraMode + 1) % 3;
        Settings.save();
        updateCameraEntity(mc);
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START || drone == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        // Per-frame smooth mouse sampling for free-look gimbal (NO 20 TPS stutter!)
        if (freeLook) {
            float dYaw = mc.player.getYRot() - bodyYaw;
            float dPitch = mc.player.getXRot();
            mc.player.setYRot(bodyYaw);
            mc.player.yRotO = bodyYaw;
            mc.player.setXRot(0f);
            mc.player.xRotO = 0f;
            float zoomScale = 1.0f / Math.max(1.0f, fpvZoom * 0.7f);
            lookYaw += dYaw * zoomScale;
            lookPitch = Mth.clamp(lookPitch + dPitch * zoomScale, -85f, 89f);
        }

        long now = System.nanoTime();
        float dt = lastLookNs == 0L ? 0f : Math.min(0.05f, (now - lastLookNs) / 1.0e9f);
        lastLookNs = now;
        if (!freeLook && flight.acro && drone.droneType().quad && mc.screen == null) {
            float dx = mc.player.getYRot() - bodyYaw;
            float dy = mc.player.getXRot();
            mc.player.setYRot(bodyYaw);
            mc.player.yRotO = bodyYaw;
            mc.player.setXRot(0f);
            mc.player.xRotO = 0f;
            if (jamLevel > 0.35f) {
                dx += (RNG.nextFloat() - 0.5f) * jamLevel * 0.6f;
                dy += (RNG.nextFloat() - 0.5f) * jamLevel * 0.45f;
            }
            flight.look(drone.droneType(), dx, dy, dt);
        }

        if (Settings.cameraMode == 0) return;
        if (cameraAnchor == null || cameraAnchor.level() != mc.level) {
            cameraAnchor = new CameraAnchor(mc.level);
        }
        float pt = e.renderTickTime;
        double dx = Mth.lerp(pt, drone.xo, drone.getX());
        double dy = Mth.lerp(pt, drone.yo, drone.getY()) + 0.35;
        double dz = Mth.lerp(pt, drone.zo, drone.getZ());
        Vec3 pivot = new Vec3(dx, dy, dz);

        float yaw = freeLook ? lookYaw : Mth.rotLerp(pt, drone.yRotO, drone.getYRot());
        float pitch = freeLook ? lookPitch : Mth.rotLerp(pt, drone.xRotO, drone.getXRot());
        if (Settings.cameraMode == 2 && !freeLook) {
            yaw += 180f;
            pitch = -pitch * 0.5f + 12f;
        } else if (!freeLook) {
            pitch = chasePitch(pitch);
        }
        float yr = yaw * Mth.DEG_TO_RAD;
        float pr = pitch * Mth.DEG_TO_RAD;
        // Direction behind the view ray
        Vec3 back = new Vec3(Math.sin(yr) * Math.cos(pr), Math.sin(pr), -Math.cos(yr) * Math.cos(pr));
        double dist = Settings.thirdPersonDist;
        Vec3 desired = pivot.add(back.scale(dist));

        // Raycast so 3rd person camera never clips through blocks
        HitResult hit = mc.level.clip(new ClipContext(pivot, desired, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, drone));
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 hitPos = hit.getLocation();
            double safeDist = Math.max(0.6, pivot.distanceTo(hitPos) - 0.35);
            desired = pivot.add(back.scale(safeDist));
        }

        cameraAnchor.setPos(desired.x, desired.y, desired.z);
        cameraAnchor.xo = desired.x;
        cameraAnchor.yo = desired.y;
        cameraAnchor.zo = desired.z;
        cameraAnchor.xOld = desired.x;
        cameraAnchor.yOld = desired.y;
        cameraAnchor.zOld = desired.z;
        if (mc.getCameraEntity() != cameraAnchor) {
            mc.setCameraEntity(cameraAnchor);
        }
    }

    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent e) {
        if (drone == null) return;
        var in = e.getInput();
        in.leftImpulse = in.forwardImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    private static void fire(Minecraft mc) {
        Vector3f aim = Settings.cameraMode == 0 ? new Vector3f(mc.gameRenderer.getMainCamera().getLookVector())
                : flight.q.transform(new Vector3f(0, 0, 1));
        Net.toServer(new Net.Trigger(drone.getId(), false, aim.x, aim.y, aim.z));
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered e) {
        if (drone != null) {
            e.setCanceled(true);
            e.setSwingHand(false);
            if (e.isAttack()) fire(Minecraft.getInstance());
        }
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (drone == null) return;
        float pt = (float) e.getPartialTick();
        if (freeLook) {
            // Free-look gimbal camera: looks wherever you aim while drone flies straight by keyboard
            e.setYaw(lookYaw);
            e.setPitch(lookPitch);
            e.setRoll(0f);
            return;
        }
        if (Settings.cameraMode == 0) {
            Quaternionf now = rotation(drone.getYRot(), drone.getXRot(), drone.roll);
            Quaternionf old = rotation(drone.yRotO, drone.xRotO, drone.rollO);
            Quaternionf q = old.slerp(now, pt);
            if (flight.acro && drone.droneType().quad) {
                q = new Quaternionf(flight.q); // already updated this frame
                q.rotateX((float) Math.toRadians(-Settings.cameraTilt));
            }
            Vector3f a = q.getEulerAnglesYXZ(new Vector3f());
            e.setYaw((float) -Math.toDegrees(a.y));
            e.setPitch((float) Math.toDegrees(a.x));
            e.setRoll((float) Math.toDegrees(a.z));
        } else if (Settings.cameraMode == 1) {
            // Smooth 3rd person chase angles
            float yaw = Mth.rotLerp(pt, drone.yRotO, drone.getYRot());
            float pitch = chasePitch(Mth.rotLerp(pt, drone.xRotO, drone.getXRot()));
            float roll = Mth.rotLerp(pt, drone.rollO, drone.roll) * 0.25f;
            e.setYaw(yaw);
            e.setPitch(pitch);
            e.setRoll(roll);
        } else {
            // 3rd person front/inspection view
            float yaw = Mth.rotLerp(pt, drone.yRotO, drone.getYRot()) + 180f;
            float pitch = Mth.clamp(-Mth.rotLerp(pt, drone.xRotO, drone.getXRot()) * 0.5f + 12f, -45f, 65f);
            e.setYaw(yaw);
            e.setPitch(pitch);
            e.setRoll(0f);
        }
    }

    private static Quaternionf rotation(float yaw, float pitch, float roll) {
        return new Quaternionf().rotationYXZ((float) Math.toRadians(-yaw), (float) Math.toRadians(pitch), (float) Math.toRadians(roll));
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        if (drone != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre e) {
        if (drone != null && e.getOverlay().id().getNamespace().equals("minecraft")
                && !e.getOverlay().id().getPath().equals("chat_panel")) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post e) {
        GuiGraphics g = e.getGuiGraphics();
        if (drone == null) {
            SignalLost.renderHud(g);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        int col = Settings.hudColor();
        int dimCol = (col & 0x00FFFFFF) | 0x66000000;

        // Tactical optics overlay for NVG (Thermal uses the real post-processing shader + ThermalLayer!)
        if (opticsMode == 1) {
            g.fill(0, 0, w, h, 0x3A16FF5A);
            for (int y = 0; y < h; y += 3) {
                g.fill(0, y, w, y + 1, 0x16000000);
            }
        } else if (opticsMode == 2 && !thermalLoaded) {
            // Fallback monochrome tint only if shader failed to load (e.g. incompatible shaderpack)
            g.fill(0, 0, w, h, 0x48DCE4EA);
        }

        // Subtle EW Jammer static interference on screen
        if (jamLevel > 0.08f) {
            RNG.setSeed(System.currentTimeMillis() / 40L);
            int lines = (int) (jamLevel * 45);
            for (int i = 0; i < lines; i++) {
                int y = RNG.nextInt(Math.max(1, h));
                int alpha = Math.min(180, (int) (jamLevel * 120));
                int shade = RNG.nextBoolean() ? 0xFFFFFF : 0x080A0C;
                g.fill(0, y, w, y + 1 + RNG.nextInt(2), (alpha << 24) | shade);
            }
        }

        double dist = home != null ? Math.hypot(drone.getX() - home.x, drone.getZ() - home.z) : 0.0;
        boolean isQuad = drone.droneType().quad;
        boolean isMissile = !isQuad && drone.droneType().engine == com.stxmods.airwar.DroneType.Engine.JET;
        String mode = !isQuad ? (isMissile ? "SEEKER" : "UAV")
                : !flight.acro ? "ARCADE"
                : flight.assist ? "ACRO+ANGLE" : "ACRO";

        String camStr = switch (Settings.cameraMode) {
            case 1 -> String.format("3P %.1fm", Settings.thirdPersonDist);
            case 2 -> String.format("FRONT %.1fm", Settings.thirdPersonDist);
            default -> String.format("FPV %.1fx", fpvZoom);
        };

        // Subtle realistic camera vignette & fine analog scanlines (stronger in FPV)
        g.fill(0, 0, w, 12, 0x38000000);
        g.fill(0, h - 12, w, h, 0x38000000);
        g.fill(0, 12, 12, h - 12, 0x26000000);
        g.fill(w - 12, 12, w, h - 12, 0x26000000);
        if (Settings.cameraMode == 0 && isQuad) {
            for (int sy = 0; sy < h; sy += 4) {
                g.fill(0, sy, w, sy + 1, 0x0C000000);
            }
        }

        // Top compass heading tape
        drawCompass(g, mc, w, isMissile ? 0xFFFFB02E : col, isMissile ? 0x66FFB02E : dimCol);

        // Distinct reticle & camera overlay per drone class
        if (isMissile) {
            drawMissileHud(g, mc, w, h);
        } else if (!isQuad) {
            drawPlaneHud(g, mc, w, h, col, dimCol);
        } else {
            drawFpvHud(g, mc, w, h, col, dimCol);
        }

        int hudCol = isMissile ? 0xFFFFB02E : col;
        // Top-left status badges
        g.drawString(mc.font, mode, 10, 10, hudCol);
        g.drawString(mc.font, camStr, 10, 22, 0xFFD9E2E5);
        int badgeY = 34;
        if (opticsMode == 1) {
            g.drawString(mc.font, "NVG", 10, badgeY, 0xFF42FF8A);
            badgeY += 12;
        } else if (opticsMode == 2) {
            g.drawString(mc.font, "THERM", 10, badgeY, 0xFFFFFFFF);
            badgeY += 12;
        }
        if (freeLook) {
            g.drawString(mc.font, "GIMBAL [ALT]", 10, badgeY, 0xFFFFD166);
            badgeY += 12;
        }
        if (isQuad && (System.currentTimeMillis() / 550L) % 2 == 0) {
            g.drawString(mc.font, "● REC", 10, badgeY, 0xFFFF4444);
        }
        if (jamLevel > 0.25f) {
            boolean blink = (System.currentTimeMillis() / 220L) % 2 == 0;
            if (blink) g.drawCenteredString(mc.font, Component.translatable("hud.airwar.jammed"), w / 2, 34, 0xFFFF4444);
        }

        // Top-right signal bars + optional toggleable hints
        drawSignalBars(g, w - 34, 10, dist, hudCol);
        if (Settings.showHints) {
            String hint = "B/ESC  V:CAM  ALT:LOOK  N:OPT";
            g.drawString(mc.font, hint, w - mc.font.width(hint) - 10, 24, 0xFF9AA7AE);
            if (isQuad && flight.acro) {
                String hHint = flight.assist ? "H:ANGLE ON" : "H:ANGLE OFF";
                g.drawString(mc.font, hHint, w - mc.font.width(hHint) - 10, 36, flight.assist ? col : 0xFF9AA7AE);
            }
        }

        // Bottom-left telemetry + vertical throttle bar
        int thrPct = (int) (flight.throttle * 100);
        int barH = 44;
        int bx = 10, by = h - 18 - barH;
        g.fill(bx, by, bx + 6, by + barH, 0x8010161A);
        int filled = Mth.clamp((int) (flight.throttle * barH), 0, barH);
        g.fill(bx + 1, by + barH - filled, bx + 5, by + barH, hudCol);

        int spdKmh = (int) (flight.velocity().length() * 3.6f);
        g.drawString(mc.font, "SPD " + spdKmh + " km/h", 22, h - 48, hudCol);
        g.drawString(mc.font, "THR " + thrPct + "%", 22, h - 36, hudCol);
        g.drawString(mc.font, "ALT " + (int) drone.getY() + " m", 22, h - 24, hudCol);
        if (isQuad) {
            float volts = Math.max(12.6f, 16.8f - (float) (dist * 0.002f) - flight.throttle * 0.6f);
            g.drawString(mc.font, String.format("%.1fV", volts), 22, h - 60, volts < 14.0f ? 0xFFFF5555 : hudCol);
        }

        if (drone.droneType().maxAmmo() > 0) {
            String ammo = (drone.droneType().dropper() ? "BOMB " : "AMMO ") + drone.ammo() + "  [LMB]";
            g.drawCenteredString(mc.font, ammo, w / 2, h - 36, drone.ammo() > 0 ? hudCol : 0xFFFF5555);
        }

        // Bottom-right distance, coords & drone name
        String sig = (int) dist + " m";
        g.drawString(mc.font, sig, w - mc.font.width(sig) - 10, h - 24, hudCol);
        String dName = Component.translatable("item.airwar." + drone.droneType().id).getString();
        g.drawString(mc.font, dName, w - mc.font.width(dName) - 10, h - 36, 0xFFD9E2E5);
        if (!isQuad) {
            String xz = (int) drone.getX() + " / " + (int) drone.getZ();
            g.drawString(mc.font, xz, w - mc.font.width(xz) - 10, h - 48, 0xFF9AA7AE);
        }

        if (!isQuad && !flight.launched && Settings.showHints) {
            g.drawCenteredString(mc.font, Component.translatable("hud.airwar.launch"), w / 2, h / 2 + 26, 0xFFFFD166);
        }
    }

    private static void drawFpvHud(GuiGraphics g, Minecraft mc, int w, int h, int col, int dimCol) {
        drawHorizon(g, w, h, col, dimCol);
    }

    private static void drawPlaneHud(GuiGraphics g, Minecraft mc, int w, int h, int col, int dimCol) {
        drawHorizon(g, w, h, col, dimCol);
        // Optical GCS outer corner frame
        int pad = 26, len = 18;
        g.fill(pad, pad, pad + len, pad + 1, dimCol);
        g.fill(pad, pad, pad + 1, pad + len, dimCol);
        g.fill(w - pad - len, pad, w - pad, pad + 1, dimCol);
        g.fill(w - pad, pad, w - pad + 1, pad + len, dimCol);
        g.fill(pad, h - pad, pad + len, h - pad + 1, dimCol);
        g.fill(pad, h - pad - len, pad + 1, h - pad, dimCol);
        g.fill(w - pad - len, h - pad, w - pad, h - pad + 1, dimCol);
        g.fill(w - pad, h - pad - len, w - pad + 1, h - pad, dimCol);
        String sensor = opticsMode == 2 ? "IR" : opticsMode == 1 ? "NVG" : "EO";
        g.drawCenteredString(mc.font, sensor + " " + String.format("%.1fx", fpvZoom), w / 2, h - 22, col);
    }

    private static void drawMissileHud(GuiGraphics g, Minecraft mc, int w, int h) {
        int cx = w / 2, cy = h / 2;
        int acc = 0xFFFF4433;
        int dim = 0xAAFFB02E;
        // Bold guidance reticle + lock box
        g.fill(cx - 22, cy - 22, cx - 10, cy - 21, acc);
        g.fill(cx - 22, cy - 22, cx - 21, cy - 10, acc);
        g.fill(cx + 10, cy - 22, cx + 22, cy - 21, acc);
        g.fill(cx + 21, cy - 22, cx + 22, cy - 10, acc);
        g.fill(cx - 22, cy + 21, cx - 10, cy + 22, acc);
        g.fill(cx - 22, cy + 10, cx - 21, cy + 22, acc);
        g.fill(cx + 10, cy + 21, cx + 22, cy + 22, acc);
        g.fill(cx + 21, cy + 10, cx + 22, cy + 22, acc);
        g.fill(cx - 6, cy, cx + 7, cy + 1, dim);
        g.fill(cx, cy - 6, cx + 1, cy + 7, dim);
        g.drawCenteredString(mc.font, "LOCK // " + (int) Math.abs(drone.getXRot()) + "°", cx, cy + 28, dim);
        if (flight.launched) {
            g.drawCenteredString(mc.font, "ARMED", cx, h - 22, acc);
        }
    }

    private static void drawCompass(GuiGraphics g, Minecraft mc, int w, int col, int dimCol) {
        int cx = w / 2;
        int y = 8;
        int heading = Math.round(((drone.getYRot() % 360f) + 360f) % 360f);
        String card = heading >= 338 || heading < 23 ? "S"
                : heading < 68 ? "SW"
                : heading < 113 ? "W"
                : heading < 158 ? "NW"
                : heading < 203 ? "N"
                : heading < 248 ? "NE"
                : heading < 293 ? "E" : "SE";
        g.fill(cx - 42, y - 2, cx + 42, y + 12, 0x660B1014);
        g.fill(cx - 42, y + 11, cx + 42, y + 12, dimCol);
        g.drawCenteredString(mc.font, card + " " + heading + "°", cx, y, col);
    }

    private static void drawHorizon(GuiGraphics g, int w, int h, int col, int dimCol) {
        int cx = w / 2, cy = h / 2;
        // Clean FPV crosshair brackets
        g.fill(cx - 10, cy, cx - 3, cy + 1, col);
        g.fill(cx + 4, cy, cx + 11, cy + 1, col);
        g.fill(cx, cy - 8, cx + 1, cy - 3, col);
        g.fill(cx, cy + 4, cx + 1, cy + 9, col);

        // Subtle pitch ladder (in 1st person)
        if (Settings.cameraMode == 0) {
            g.pose().pushPose();
            g.pose().translate(cx, cy, 0);
            float rollRad = (float) Math.toRadians(-drone.roll * 0.65f);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(rollRad));
            int pitchOff = (int) (drone.getXRot() * 1.1f);
            for (int deg = -20; deg <= 20; deg += 10) {
                if (deg == 0) continue;
                int py = pitchOff + (int) (deg * 1.6f);
                if (py < -52 || py > 52) continue;
                g.fill(-28, py, -16, py + 1, dimCol);
                g.fill(16, py, 28, py + 1, dimCol);
            }
            g.pose().popPose();
        }
    }

    private static void drawSignalBars(GuiGraphics g, int x, int y, double dist, int col) {
        float distStrength = Mth.clamp(1f - (float) (dist / 800.0), 0.1f, 1f);
        float eff = Math.max(0f, distStrength - jamLevel * 0.85f);
        int bars = eff > 0.78f ? 4 : eff > 0.52f ? 3 : eff > 0.28f ? 2 : eff > 0.10f ? 1 : 0;
        for (int i = 0; i < 4; i++) {
            int bh = 3 + i * 2;
            int bc = i < bars ? (bars <= 1 ? 0xFFFF4444 : col) : 0x55333C42;
            g.fill(x + i * 5, y + 10 - bh, x + i * 5 + 3, y + 10, bc);
        }
    }

    /** Lightweight client-only camera entity so 3rd person zoom works cleanly without Mixins or SRG reflection. */
    private static final class CameraAnchor extends Entity {
        CameraAnchor(Level level) {
            super(AirWar.OPERATOR.get(), level);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.setInvisible(true);
        }

        @Override protected float getEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dims) { return 0f; }
        @Override protected void defineSynchedData() {}
        @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
        @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
    }
}
