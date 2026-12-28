package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.item.ChuikaItem;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

/** Watching a drone's camera with the detector. Client only: nothing is controlled, the picture is noisy. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Watch {
    private static DroneEntity target;
    private static Pilot.CameraAnchor anchor;
    private static CameraType oldCamera;
    private static float yaw, pitch;
    private static boolean thermal;
    private static final Random RNG = new Random();

    static boolean active() { return target != null; }
    static boolean thermal() { return target != null && thermal; }
    static boolean isWatching(DroneEntity d) { return d == target; }

    static boolean inReach(DroneEntity d) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && d.isAlive() && d.isPiloted()
                && d.distanceToSqr(mc.player) <= ChuikaItem.RANGE * ChuikaItem.RANGE;
    }

    static void start(DroneEntity d) {
        Minecraft mc = Minecraft.getInstance();
        if (Pilot.isPiloting() || mc.player == null) return;
        if (target == null) {
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            oldCamera = mc.options.getCameraType();
        }
        target = d;
        anchor = new Pilot.CameraAnchor(mc.level);
        place(1f);
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(anchor);
    }

    private static void stop() {
        if (target == null) return;
        Minecraft mc = Minecraft.getInstance();
        target = null;
        anchor = null;
        thermal = false;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        if (oldCamera != null) mc.options.setCameraType(oldCamera);
    }

    private static void place(float pt) {
        double x = Mth.lerp(pt, target.xo, target.getX());
        double y = Mth.lerp(pt, target.yo, target.getY()) + 0.2;
        double z = Mth.lerp(pt, target.zo, target.getZ());
        anchor.setPos(x, y, z);
        anchor.xo = anchor.xOld = x;
        anchor.yo = anchor.yOld = y;
        anchor.zo = anchor.zOld = z;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (target == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            target = null;
            return;
        }
        if (e.phase == TickEvent.Phase.START) {
            for (KeyMapping k : mc.options.keyHotbarSlots) while (k.consumeClick()) {}
            while (mc.options.keyDrop.consumeClick()) {}
            while (mc.options.keyInventory.consumeClick()) {}
            while (mc.options.keySwapOffhand.consumeClick()) {}
            while (mc.options.keyTogglePerspective.consumeClick()) {}
            while (mc.options.keyChat.consumeClick()) {}
            return;
        }
        boolean holds = mc.player.getMainHandItem().is(AirWar.CHUIKA.get()) || mc.player.getOffhandItem().is(AirWar.CHUIKA.get());
        if (!holds || mc.player.hurtTime > 0 || !mc.player.isAlive() || Pilot.isPiloting() || target.isRemoved() || !inReach(target)) {
            stop();
        }
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key e) {
        Minecraft mc = Minecraft.getInstance();
        if (target == null || mc.screen != null || e.getAction() != GLFW.GLFW_PRESS) return;
        if (Pilot.THERMAL.matches(e.getKey(), e.getScanCode())) thermal = !thermal;
        if (e.getKey() == GLFW.GLFW_KEY_TAB) mc.setScreen(new ChuikaScreen());
    }

    @SubscribeEvent
    public static void onEsc(ScreenEvent.Opening e) {
        if (target != null && e.getNewScreen() instanceof PauseScreen && Minecraft.getInstance().isWindowActive()) {
            e.setCanceled(true);
            stop();
        }
    }

    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.START || target == null || mc.player == null) return;
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
        mc.player.yRotO = yaw;
        mc.player.xRotO = pitch;
        place(e.renderTickTime);
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (target == null) return;
        float pt = (float) e.getPartialTick();
        e.setYaw(Mth.rotLerp(pt, target.yRotO, target.getYRot()));
        e.setPitch(Mth.rotLerp(pt, target.xRotO, target.getXRot()));
        e.setRoll(Mth.rotLerp(pt, target.rollO, target.roll));
    }

    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent e) {
        if (target == null) return;
        var in = e.getInput();
        in.leftImpulse = in.forwardImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered e) {
        if (target != null) {
            e.setCanceled(true);
            e.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent e) {
        if (target != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        if (target != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre e) {
        if (target != null && e.getOverlay().id().getNamespace().equals("minecraft")
                && !e.getOverlay().id().getPath().equals("chat_panel")) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post e) {
        if (target == null) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        float far = (float) Math.min(1, target.distanceTo(mc.player) / ChuikaItem.RANGE);
        float noise = 0.3f + 0.7f * far;
        RNG.setSeed(System.currentTimeMillis() / 50L);
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x18000000);
        for (int i = 0; i < (int) (noise * 500); i++) {
            int x = RNG.nextInt(w), y = RNG.nextInt(h), v = RNG.nextInt(256);
            g.fill(x, y, x + 1 + RNG.nextInt(4), y + 1, ((int) (60 + noise * 90) << 24) | v * 0x010101);
        }
        for (int i = 0; i < (int) (noise * 5); i++) {
            int y = RNG.nextInt(h);
            g.fill(0, y, w, y + 1 + RNG.nextInt(5), 0x40C8D0D8);
        }
        g.drawString(mc.font, Component.translatable("hud.airwar.watch", Component.translatable("item.airwar." + target.droneType().id),
                (int) target.distanceTo(mc.player), Math.round((1 - far * 0.8f) * 100)), 10, 10, 0xFFF2F4F6);
        Hints.draw(g, h - 34,
                Component.translatable("hud.airwar.hint.thermal", Component.translatable(thermal ? "options.on" : "options.off")),
                Component.translatable("hud.airwar.hint.watch"));
    }
}
