package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.Net;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/** Local piloting: camera, controls, HUD. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Pilot {
    public static final KeyMapping EXIT = key("exit", GLFW.GLFW_KEY_B);
    public static final KeyMapping MODE = key("mode", GLFW.GLFW_KEY_R);
    public static final KeyMapping BOOM = key("detonate", GLFW.GLFW_KEY_G);

    private static DroneEntity drone;
    private static Flight flight;
    private static float bodyYaw, bodyPitch;
    private static CameraType oldCamera;
    private static boolean acroPreferred;
    private static int pendingId, pendingTicks;
    private static net.minecraft.world.phys.Vec3 home;

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.airwar." + name, InputConstants.Type.KEYSYM, code, "itemGroup.airwar");
    }

    static void onPacket(Net.Pilot msg) {
        Minecraft mc = Minecraft.getInstance();
        if (!msg.on()) {
            if (pendingId == msg.id()) pendingTicks = 0;
            if (drone != null && drone.getId() == msg.id()) stop();
            return;
        }
        stop();
        // a far drone shows up on the client a moment after the order
        pendingId = msg.id();
        pendingTicks = 100;
        home = mc.player.position();
    }

    private static void take(DroneEntity d) {
        Minecraft mc = Minecraft.getInstance();
        pendingTicks = 0;
        drone = d;
        flight = new Flight(d);
        flight.acro = acroPreferred && d.droneType().quad;
        d.localPilot = true;
        LocalPlayer p = mc.player;
        bodyYaw = p.getYRot();
        bodyPitch = p.getXRot();
        p.setXRot(0);
        p.xxa = p.zza = 0;
        p.setJumping(false);
        oldCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(d);
    }

    private static void stop() {
        if (drone == null) return;
        Minecraft mc = Minecraft.getInstance();
        drone.localPilot = false;
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
            mc.player.setYRot(bodyYaw);
            mc.player.setXRot(bodyPitch);
        }
        mc.options.setCameraType(oldCamera);
        if (mc.player != null && home != null) mc.player.setPos(home.x, home.y, home.z);
        drone = null;
        flight = null;
    }

    private static void leave(boolean detonate) {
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
        p.setYRot(bodyYaw);
        p.yRotO = bodyYaw;
        p.setXRot(0);
        p.xRotO = 0;
        // turn() reports degrees; scale back to roughly "mouse pixels"
        mx /= 0.15f;
        my /= 0.15f;

        float fwd = axis(o.keyUp, o.keyDown);
        float right = axis(o.keyRight, o.keyLeft);
        float lift = axis(o.keyJump, o.keyShift);
        boolean acro = flight.acro && d.droneType().quad;
        // acro: A/D is yaw, roll is on the mouse. plane and arcade: A/D turn / strafe
        flight.tick(d, new Flight.Input(fwd, acro ? 0 : right, lift, acro ? right : 0, mx, my));

        Vector3f v = flight.velocity();
        Net.toServer(new Net.State(d.getId(), d.getX(), d.getY(), d.getZ(), d.getYRot(), d.getXRot(), d.roll,
                v.x / 20, v.y / 20, v.z / 20, flight.crashed));
        if (flight.crashed) stop();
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
        // the invisible pilot travelling with the drone must not be drawn
        if (e.getEntity().isInvisible() && e.getEntity().getMainHandItem().is(AirWar.REMOTE.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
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
        if (drone.isRemoved()) {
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
        while (MODE.consumeClick()) {
            if (drone.droneType().quad) {
                acroPreferred = !flight.acro;
                flight.acro = acroPreferred;
                flight.throttle = acroPreferred ? 1f / drone.droneType().thrust : 0;
            }
        }
        while (mc.options.keyDrop.consumeClick()) {}
        while (mc.options.keyInventory.consumeClick()) {}
    }

    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent e) {
        if (drone == null) return;
        var in = e.getInput();
        in.leftImpulse = in.forwardImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered e) {
        if (drone != null) {
            e.setCanceled(true);
            e.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (drone == null) return;
        float pt = (float) e.getPartialTick();
        Quaternionf now = rotation(drone.getYRot(), drone.getXRot(), drone.roll);
        Quaternionf old = rotation(drone.yRotO, drone.xRotO, drone.rollO);
        Quaternionf q = old.slerp(now, pt);
        // FPV camera is tilted up so you can see while flying forward
        if (flight.acro && drone.droneType().quad) q.rotateX((float) Math.toRadians(-Settings.cameraTilt));
        Vector3f a = q.getEulerAnglesYXZ(new Vector3f());
        e.setYaw((float) -Math.toDegrees(a.y));
        e.setPitch((float) Math.toDegrees(a.x));
        e.setRoll((float) Math.toDegrees(a.z));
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
        if (drone == null) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        double dist = Math.hypot(drone.getX() - home.x, drone.getZ() - home.z);
        String mode = !drone.droneType().quad ? "PLANE" : flight.acro ? "ACRO" : "ARCADE";
        g.drawCenteredString(mc.font, "+", w / 2, h / 2 - 4, 0xFFFFFF);
        g.drawString(mc.font, mode, 8, 8, 0xFFFFFF);
        g.drawString(mc.font, "SPD " + (int) (flight.velocity().length() * 3.6f) + " km/h", 8, h - 40, 0xFFFFFF);
        g.drawString(mc.font, "THR " + (int) (flight.throttle * 100) + "%", 8, h - 28, 0xFFFFFF);
        g.drawString(mc.font, "ALT " + (int) drone.getY(), 8, h - 16, 0xFFFFFF);
        String sig = (int) dist + " m";
        g.drawString(mc.font, "ESC / B", w - mc.font.width("ESC / B") - 8, 8, 0xAAAAAA);
        g.drawString(mc.font, sig, w - mc.font.width(sig) - 8, h - 16, 0xFFFFFF);
        if (!drone.droneType().quad && !flight.launched) {
            g.drawCenteredString(mc.font, Component.translatable("hud.airwar.launch"), w / 2, h / 2 + 20, 0xFFFF55);
        }
    }
}
