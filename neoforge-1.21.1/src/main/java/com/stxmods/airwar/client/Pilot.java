package com.stxmods.airwar.client;

import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import com.mojang.blaze3d.platform.InputConstants;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.block.JammerBlock;
import com.stxmods.airwar.client.ui.SignalLost;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

/**
 * Local piloting: 1st/3rd person camera with smooth scroll-wheel zoom (never kicks out!),
 * upgraded acro controls, night vision tint, EW jammer interference, and tactical OSD HUD.
 */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Pilot {
    public static final KeyMapping EXIT = key("exit", GLFW.GLFW_KEY_B);
    public static final KeyMapping MODE = key("mode", GLFW.GLFW_KEY_R);
    public static final KeyMapping BOOM = key("detonate", GLFW.GLFW_KEY_G);
    public static final KeyMapping DROP = key("drop", GLFW.GLFW_KEY_C);
    public static final KeyMapping NVG = key("nvg", GLFW.GLFW_KEY_N);
    public static final KeyMapping THERMAL = key("thermal", GLFW.GLFW_KEY_T);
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
    private static boolean freeLook;
    private static float lookYaw, lookPitch;
    private static float fpvZoom = 1.0f;
    private static float jamLevel = 0f;
    /** Looking through a drone that the autopilot is flying. */
    private static boolean watching, pendingWatch, takeOverSent;
    private static long lastLookNs;
    private static int pendingId, pendingTicks;
    private static Vec3 home;
    private static long flightStart;
    private static final Random RNG = new Random();

    public static boolean isThermalOn() {
        return drone != null && opticsMode == 2 || Watch.thermal();
    }

    /** Camera in use: quads are always first person. */
    static int view() {
        return drone != null && drone.droneType().quad ? 0 : Settings.cameraMode;
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.airwar." + name, InputConstants.Type.KEYSYM, code, "itemGroup.airwar");
    }

    static float throttle() { return flight == null ? 0 : flight.throttle; }

    public static boolean isPiloting() {
        return drone != null;
    }

    static void onPacket(Net.Pilot msg) {
        Minecraft mc = Minecraft.getInstance();
        if (!msg.on()) {
            if (pendingId == msg.id() && pendingTicks > 0) {
                pendingTicks = 0;
                SignalLost.show(); // destroyed while the picture was away
            }
            if (drone != null && drone.getId() == msg.id()) {
                if (!watching) {
                    RemoteLinkState.onSignalLost();
                    SignalLost.show();
                }
                stop();
            }
            return;
        }
        if (drone != null && drone.getId() == msg.id()) {
            setWatching(msg.watch());
            return;
        }
        stop();
        SignalLost.cancel();
        pendingWatch = msg.watch();
        pendingId = msg.id();
        pendingTicks = 100;
        home = mc.player != null ? mc.player.position() : Vec3.ZERO;
    }

    private static void setWatching(boolean watch) {
        if (watching == watch) return;
        watching = watch;
        takeOverSent = false;
        drone.localPilot = !watch;
        flight.acro = !watch && acroPreferred && drone.droneType().quad;
        if (!watch) flight.resume(drone);
    }

    private static void take(DroneEntity d) {
        Minecraft mc = Minecraft.getInstance();
        pendingTicks = 0;
        drone = d;
        flightStart = System.currentTimeMillis();
        flight = new Flight(d);
        watching = pendingWatch;
        takeOverSent = false;
        flight.acro = !watching && acroPreferred && d.droneType().quad;
        d.localPilot = !watching;
        d.localView = true;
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
        if (view() == 0) {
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
        drone.localView = false;
        watching = false;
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

    /** Called from the drone's client tick. */
    static void physics(DroneEntity d) {
        if (d != drone) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        float mx = p.getYRot() - bodyYaw;
        float my = p.getXRot();
        if (flight.acro && d.droneType().quad || freeLook) {
            mx = my = 0; // consumed every frame in onRenderTick; resetting it here made free look stutter
        } else {
            p.setYRot(bodyYaw);
            p.yRotO = bodyYaw;
            p.setXRot(0);
            p.xRotO = 0;
        }
        mx /= 0.15f;
        my /= 0.15f;
        if (!d.droneType().quad) mx = my = 0; // planes and missiles fly by keyboard only

        // Calculate EW jammer interference
        float rawJam = JammerBlock.scanClientInterference(d);
        jamLevel = Mth.lerp(0.15f, jamLevel, rawJam);
        flight.jamDrag = 1f - jamLevel * 0.25f;
        flight.slow = d.droneType().quad && mc.options.keySprint.isDown();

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

        float fwd = Controls.keyAxis(Controls.FORWARD, Controls.BACK);
        float right = Controls.keyAxis(Controls.RIGHT, Controls.LEFT);
        float lift = Controls.keyAxis(Controls.UP, Controls.DOWN);
        boolean acro = flight.acro && d.droneType().quad;
        // gamepad on top of the keyboard
        float roll = Controls.stick(Controls.ROLL), pitch = Controls.stick(Controls.PITCH);
        float yawStick = Controls.stick(Controls.YAW), power = Controls.stick(Controls.THROTTLE);
        if (!d.droneType().quad) {
            fwd += power;
            right += roll + yawStick;
            flightMy += pitch * 25f * Controls.padSens;
        } else if (acro) {
            right += yawStick;
            lift += power;
        } else {
            fwd += pitch;
            right += roll;
            lift += power;
            flightMx += yawStick * 40f * Controls.padSens;
        }
        right = Mth.clamp(right, -1, 1);
        flight.tick(d, new Flight.Input(Mth.clamp(fwd, -1, 1), acro ? 0 : right, Mth.clamp(lift, -1, 1),
                acro ? right : 0, flightMx, flightMy));

        Vector3f v = flight.velocity();
        Net.toServer(new Net.State(d.getId(), d.getX(), d.getY(), d.getZ(), d.getYRot(), d.getXRot(), d.roll,
                v.x / 20, v.y / 20, v.z / 20, flight.crashed, flight.throttle));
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
        double delta = e.getScrollDeltaY();
        if (view() == 0) {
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
        if (view() == 0 && fpvZoom > 1.01f) {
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

    /** Back in the body, the player must not see the stand-in that is still being removed. */
    @SubscribeEvent
    public static void onOwnDouble(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getEntity() instanceof com.stxmods.airwar.OperatorEntity body && mc.player != null && drone == null
                && !Watch.active() && mc.player.getUUID().equals(body.owner())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBody(RenderPlayerEvent.Pre e) {
        if (e.getEntity().isInvisible() && (e.getEntity().getMainHandItem().is(AirWar.REMOTE.get())
                || e.getEntity().getOffhandItem().is(AirWar.REMOTE.get()))) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void beforeTick(ClientTickEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (drone != null && mc.player != null) takeVanillaKeys(mc);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (drone == null) {
            if (pendingTicks > 0 && mc.level != null && mc.player != null) {
                if (mc.level.getEntity(pendingId) instanceof DroneEntity d) take(d);
                else if (--pendingTicks == 0) Net.toServer(new Net.Leave(pendingId, false));
            }
            return;
        }
        if (mc.player == null || mc.level == null) {
            stop();
            return;
        }
        if (drone.isRemoved()) { // out of the client's sight for a moment: the server still has the link, wait for it
            int id = drone.getId();
            boolean watch = watching;
            stop();
            pendingId = id;
            pendingWatch = watch;
            pendingTicks = 200;
            home = mc.player.position();
            return;
        }
        mc.player.setPos(drone.getX(), drone.getY(), drone.getZ());
        mc.player.setDeltaMovement(0, 0, 0);

        Controls.poll();
        if (EXIT.consumeClick() || Controls.pressed(Controls.EXIT)) {
            leave(false);
            return;
        }
        if (BOOM.consumeClick() || Controls.pressed(Controls.BOOM)) {
            leave(true);
            return;
        }
        if (watching) {
            flight.observe(drone);
            boolean sticks = Controls.keyAxis(Controls.FORWARD, Controls.BACK) != 0
                    || Controls.keyAxis(Controls.RIGHT, Controls.LEFT) != 0
                    || Controls.keyAxis(Controls.UP, Controls.DOWN) != 0
                    || Math.abs(Controls.stick(Controls.ROLL)) + Math.abs(Controls.stick(Controls.PITCH))
                    + Math.abs(Controls.stick(Controls.THROTTLE)) > 0.5f;
            if (sticks && !takeOverSent) {
                takeOverSent = true;
                Net.toServer(new Net.TakeOver(drone.getId()));
            }
        }
        while (LAND.consumeClick()) Net.toServer(new Net.Trigger(drone.getId(), true, 0, 0, 0));
        while (DROP.consumeClick()) if (drone.droneType().dropper()) fire(mc);
        if (mc.screen == null && (drone.droneType().shooter() && (mc.options.keyAttack.isDown() || Controls.held(Controls.FIRE))
                || drone.droneType().dropper() && Controls.pressed(Controls.FIRE))) fire(mc);
        if (Controls.pressed(Controls.CAMERA)) cycleCamera(mc);
        boolean padMode = Controls.pressed(Controls.MODE);
        while (MODE.consumeClick() || padMode) {
            padMode = false;
            if (drone.droneType().quad && !watching) {
                acroPreferred = !flight.acro;
                flight.acro = acroPreferred;
                float thrust = Math.max(1.2f, drone.droneType().thrust);
                flight.throttle = acroPreferred ? Mth.clamp(1f / thrust, 0.2f, 0.65f) : 0f;
            }
        }
        while (NVG.consumeClick()) {
            opticsMode = opticsMode == 1 ? 0 : 1;
        }
        while (FREELOOK.consumeClick()) {
            if (drone.droneType().quad) continue;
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
            cycleCamera(mc);
        }
        for (KeyMapping slotKey : mc.options.keyHotbarSlots) {
            while (slotKey.consumeClick()) {}
        }
        while (mc.options.keyDrop.consumeClick()) {}
        while (mc.options.keyInventory.consumeClick()) {}
        while (mc.options.keySwapOffhand.consumeClick()) {}
        // T is also the chat key: while flying it belongs to the thermal camera
        if (mc.options.keyChat.getKey().equals(THERMAL.getKey())) {
            while (mc.options.keyChat.consumeClick()) {}
        }
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key e) {
        if (drone == null || Minecraft.getInstance().screen != null || e.getAction() != GLFW.GLFW_PRESS) return;
        if (THERMAL.matches(e.getKey(), e.getScanCode())) opticsMode = opticsMode == 2 ? 0 : 2;
    }

    private static void cycleCamera(Minecraft mc) {
        if (drone.droneType().quad) return;
        Settings.cameraMode = (Settings.cameraMode + 1) % 3;
        Settings.save();
        updateCameraEntity(mc);
    }

    @SubscribeEvent
    public static void onRenderTick(RenderFrameEvent.Pre e) {
        if (drone == null) return;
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
        if (watching && !freeLook && mc.screen == null) { // the mouse does nothing until the player takes over
            mc.player.setYRot(bodyYaw);
            mc.player.yRotO = bodyYaw;
            mc.player.setXRot(0f);
            mc.player.xRotO = 0f;
        }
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
            dx += Controls.stick(Controls.ROLL) * 500f * Controls.padSens * dt;
            dy -= Controls.stick(Controls.PITCH) * 500f * Controls.padSens * dt;
            flight.look(drone.droneType(), dx, dy, dt);
        }

        if (view() == 0) {
            if (mc.getCameraEntity() != drone) mc.setCameraEntity(drone);
            return;
        }
        if (cameraAnchor == null || cameraAnchor.level() != mc.level) {
            cameraAnchor = new CameraAnchor(mc.level);
        }
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(true);
        double dx = Mth.lerp(pt, drone.xo, drone.getX());
        double dy = Mth.lerp(pt, drone.yo, drone.getY()) + 0.35;
        double dz = Mth.lerp(pt, drone.zo, drone.getZ());
        Vec3 pivot = new Vec3(dx, dy, dz);

        float yaw = freeLook ? lookYaw : Mth.rotLerp(pt, drone.yRotO, drone.getYRot());
        float pitch = freeLook ? lookPitch : Mth.rotLerp(pt, drone.xRotO, drone.getXRot());
        if (view() == 2 && !freeLook) {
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
        if (view() == 1 && !freeLook && !watching && !drone.droneType().quad) { // behind and above in the plane's frame
            Vector3f behind = flight.view(pt).transform(new Vector3f(0, 0.16f, -1)).normalize();
            back = new Vec3(behind.x, behind.y, behind.z);
        }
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
        Vector3f aim = view() == 0 ? new Vector3f(mc.gameRenderer.getMainCamera().getLookVector())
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
        if (view() == 0) {
            Quaternionf now = rotation(drone.getYRot(), drone.getXRot(), drone.roll);
            Quaternionf old = rotation(drone.yRotO, drone.xRotO, drone.rollO);
            Quaternionf q = old.slerp(now, pt);
            if (!watching && !drone.droneType().quad) q = flight.view(pt);
            if (flight.acro && drone.droneType().quad) {
                q = new Quaternionf(flight.q); // already updated this frame
                q.rotateX((float) Math.toRadians(-Settings.cameraTilt));
            }
            Vector3f a = q.getEulerAnglesYXZ(new Vector3f());
            e.setYaw((float) -Math.toDegrees(a.y));
            e.setPitch((float) Math.toDegrees(a.x) + flight.nod(pt));
            e.setRoll((float) Math.toDegrees(a.z));
        } else if (view() == 1 && !watching && !drone.droneType().quad) {
            // chase camera fixed to the plane, so that it goes through loops with it
            // tilted down a little in the plane's own frame, which stays right in a loop
            Vector3f a = flight.view(pt).rotateX((float) Math.toRadians(8)).getEulerAnglesYXZ(new Vector3f());
            e.setYaw((float) -Math.toDegrees(a.y));
            e.setPitch((float) Math.toDegrees(a.x));
            e.setRoll((float) Math.toDegrees(a.z));
        } else if (view() == 1) {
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

    /**
     * The player's body rides inside the drone and his eyes are 1.6 m higher, in whatever block is
     * above: vanilla would then paint that block's inside over half of the picture.
     */
    @SubscribeEvent
    public static void onBlockOverlay(RenderBlockScreenEffectEvent e) {
        if (drone != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        if (drone != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlay(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre e) {
        if (drone != null && !e.getName().getNamespace().equals(AirWar.ID)
                && !e.getName().getPath().startsWith("chat")) {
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

        // Tactical optics overlay for NVG (Thermal uses the real post-processing shader + ThermalLayer!)
        if (opticsMode == 1) {
            g.fill(0, 0, w, h, 0x3A16FF5A);
            for (int y = 0; y < h; y += 3) {
                g.fill(0, y, w, y + 1, 0x16000000);
            }
        } else if (opticsMode == 2 && Thermal.broken()) {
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


        // airframe specific display
        DroneHud.draw(g, new DroneHud.State(drone, flight, home, flightStart, fpvZoom, jamLevel, opticsMode, freeLook));

        if (jamLevel > 0.25f && System.currentTimeMillis() / 220L % 2 == 0) {
            g.drawCenteredString(mc.font, Component.translatable("hud.airwar.jammed"), w / 2, 44, 0xFFFF4444);
        }
    }

    /** Lightweight client-only camera entity so 3rd person zoom works cleanly without Mixins or SRG reflection. */
    static final class CameraAnchor extends Entity {
        CameraAnchor(Level level) {
            super(AirWar.OPERATOR.get(), level);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.setInvisible(true);
            this.refreshDimensions();
        }

        @Override public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
            return net.minecraft.world.entity.EntityDimensions.fixed(0.01f, 0.01f).withEyeHeight(0f);
        }
        @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
        @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
        @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
    }
}
