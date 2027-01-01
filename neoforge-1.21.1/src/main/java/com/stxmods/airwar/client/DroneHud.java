package com.stxmods.airwar.client;

import com.mojang.math.Axis;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Two displays. Multirotors and Molniya: analog FPV OSD with a diamond sight, spread to the edges.
 * Fixed wing drones and missiles: gimbal camera with data top left and a bracket sight.
 * Text is one GUI step smaller than normal and sights are drawn in screen pixels, so lines stay thin.
 */
final class DroneHud {
    /** What the pilot class knows about the current flight. */
    record State(DroneEntity drone, Flight flight, Vec3 home, long startMs, float zoom, float jam, int optics, boolean freeLook) {}

    private static int WHITE = 0xFFF4F6F4, RED = 0xFFFF4A3D, AMBER = 0xFFFFC040;

    private static GuiGraphics g;
    private static Minecraft mc;
    private static State s;
    private static int w, h, cx, cy;
    private static float scale;
    private static boolean ru;

    private static Vec3 aim;
    private static long aimAt;

    static void draw(GuiGraphics graphics, State state) {
        g = graphics;
        s = state;
        mc = Minecraft.getInstance();
        ru = mc.getLanguageManager().getSelected().startsWith("ru");
        int gui = (int) mc.getWindow().getGuiScale();
        scale = gui >= 2 ? (gui - 1f) / gui : 1f;
        w = (int) (g.guiWidth() / scale);
        h = (int) (g.guiHeight() / scale);
        cx = w / 2;
        cy = h / 2;
        WHITE = Theme.tint(0xFFF4F6F4);
        updateAim();
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1f);
        DroneType t = s.drone.droneType();
        if (t.quad || t == DroneType.MOLNIYA) fpv();
        else camera();
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- shared values

    private static void updateAim() {
        long now = System.currentTimeMillis();
        if (now - aimAt < 150) return;
        aimAt = now;
        Camera camera = mc.gameRenderer.getMainCamera();
        Vector3f look = camera.getLookVector();
        Vec3 from = camera.getPosition();
        BlockHitResult hit = mc.level.clip(new ClipContext(from, from.add(look.x * 384, look.y * 384, look.z * 384),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, s.drone));
        aim = hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
    }

    private static String fuel() { return t("ТОПЛИВО ", "FUEL ") + Math.round(s.drone.fuel() * 100) + "%"; }

    private static float shownSpeed;
    private static long shownAt;
    private static DroneEntity shownFor;

    /** Display only: the game speed scaled to the real aircraft, and the needle runs up to it smoothly. */
    private static int speedKmh() {
        DroneType type = s.drone.droneType();
        float target = s.flight.velocity().length() / type.maxSpeed * type.realSpeed();
        if (type.diveSpeed() > 0) { // nose down by 20 to 50 degrees: run up to the dive figure
            float dive = Mth.clamp((s.drone.getXRot() - 20f) / 30f, 0f, 1f);
            target = Math.min(type.diveSpeed(), target * Mth.lerp(dive, 1f, type.diveSpeed() / type.realSpeed()));
        }
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - shownAt) / 1.0e9f);
        shownAt = now;
        if (shownFor != s.drone) {
            shownFor = s.drone;
            shownSpeed = 0;
        }
        shownSpeed += (target - shownSpeed) * (float) (1 - Math.exp(-dt / 0.8));
        return Math.round(shownSpeed);
    }
    private static int altitude() { return (int) Math.floor(s.drone.getY()); }

    private static long aglAt;
    private static int aglShown;

    /** Height above the ground under the drone, up to 256. */
    private static int agl() {
        long now = System.currentTimeMillis();
        if (now - aglAt < 150) return aglShown;
        aglAt = now;
        Vec3 p = s.drone.position();
        BlockHitResult hit = mc.level.clip(new ClipContext(p, p.add(0, -256, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, s.drone));
        return aglShown = hit.getType() == HitResult.Type.MISS ? 256 : (int) Math.round(p.y - hit.getLocation().y);
    }

    private static int homeDistance() {
        return s.home == null ? 0 : (int) Math.hypot(s.drone.getX() - s.home.x, s.drone.getZ() - s.home.z);
    }

    /** Compass bearing: 0 = north (-Z), 90 = east. */
    private static int bearing(float yaw) { return Math.floorMod(Math.round(yaw) + 180, 360); }

    private static String time() {
        long sec = (System.currentTimeMillis() - s.startMs) / 1000;
        return String.format("%02d:%02d", sec / 60, sec % 60);
    }

    private static String t(String r, String e) { return ru ? r : e; }

    private static String optics() {
        return s.optics == 2 ? t("ТЕПЛО", "THERMAL") : s.optics == 1 ? t("ПНВ", "NV") : t("ДЕНЬ", "DAY");
    }

    private static String mode() {
        DroneType type = s.drone.droneType();
        String m = !type.quad ? (s.flight.launched ? t("РУЧНОЙ", "MANUAL") : t("СТАРТ", "READY"))
                : !s.flight.acro ? t("АРКАДА", "ARCADE") + (s.flight.slow ? " · " + t("ТОЧНО", "PRECISE") : "") : "ACRO";
        return s.freeLook ? m + " · " + t("ПОДВЕС", "GIMBAL") : m;
    }

    // ---------------------------------------------------------------- drawing helpers

    private static void left(String text, int x, int y, int color) { g.drawString(mc.font, text, x, y, color); }
    private static void right(String text, int x, int y, int color) { g.drawString(mc.font, text, x - mc.font.width(text), y, color); }
    private static void center(String text, int x, int y, int color) { g.drawCenteredString(mc.font, text, x, y, color); }

    /** Enters a space where one unit is one screen pixel and (0, 0) is the middle of the screen. */
    private static float pixels() {
        float gui = (float) mc.getWindow().getGuiScale();
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(1f / (gui * scale), 1f / (gui * scale), 1f);
        return mc.getWindow().getHeight() / 720f;
    }

    /** White rectangle with a dark rim, readable on snow and on a night sky. */
    private static void bar(int x0, int y0, int x1, int y1) {
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0x70000000);
        g.fill(x0, y0, x1, y1, WHITE);
    }

    private static final net.minecraft.resources.ResourceLocation SIGHT =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/fpv_sight.png");

    /** FPV sight: a small smooth picture, sized with the screen height. */
    private static void diamondSight() {
        float u = pixels();
        int size = Math.round(56 * u);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(SIGHT, -size / 2, -size / 2, 0f, 0f, size, size, size, size);
        g.pose().popPose();
    }

    /** Camera sight: four corner brackets and a small cross. */
    private static void bracketSight() {
        float u = pixels();
        int t = Math.max(1, Math.round(1.5f * u));
        int r = Math.round(95 * u), len = Math.round(36 * u), c = Math.round(10 * u);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int x = sx * r, y = sy * r;
                bar(Math.min(x, x - sx * len), y, Math.max(x, x - sx * len), y + t);
                bar(x, Math.min(y, y - sy * len), x + t, Math.max(y, y - sy * len));
            }
        }
        bar(-c, 0, c, t);
        bar(0, -c, t, c);
        g.pose().popPose();
    }

    /** Vertical scale next to a value, ticks move with it. */
    private static void ladder(int x, int dir, int value) {
        for (int d = -6; d <= 6; d++) {
            int tick = Math.floorDiv(value, 5) + d;
            int y = cy - (tick * 5 - value) * 2;
            if (Math.abs(y - cy) > 60) continue;
            int len = Math.floorMod(tick, 5) == 0 ? 7 : 4;
            g.fill(Math.min(x, x + dir * len), y, Math.max(x, x + dir * len), y + 1, Theme.tint(0xC0F4F6F4));
        }
    }

    /** Compass strip with a mark in the middle. */
    private static void compass(int y) {
        int head = bearing(Mth.rotLerp(mc.getTimer().getGameTimeDeltaPartialTick(false), s.drone.yRotO, s.drone.getYRot()));
        for (int d = head / 10 * 10 - 40; d <= head + 50; d += 10) {
            int x = cx + (d - head) * 2;
            if (Math.abs(x - cx) > 80) continue;
            int b = Math.floorMod(d, 360);
            g.fill(x, y + 10, x + 1, y + (b % 90 == 0 ? 16 : 13), Theme.tint(0xC0F4F6F4));
            if (b % 90 == 0) center(b == 0 ? "N" : b == 90 ? "E" : b == 180 ? "S" : "W", x, y, WHITE);
        }
        center(String.format("%03d", head), cx, y + 19, WHITE);
    }

    private static void horizon() {
        if (Pilot.view() != 0) return;
        int y = Mth.clamp((int) (-mc.gameRenderer.getMainCamera().getXRot() * h / 90f), -h / 3, h / 3);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(-Mth.rotLerp(mc.getTimer().getGameTimeDeltaPartialTick(false), s.drone.rollO, s.drone.roll)));
        g.fill(-90, y, -50, y + 1, Theme.tint(0x80F4F6F4));
        g.fill(50, y, 90, y + 1, Theme.tint(0x80F4F6F4));
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- displays

    private static void fpv() {
        DroneType type = s.drone.droneType();

        // coordinates on both sides of the compass, like longitude and latitude on a real OSD
        right("X " + (int) Math.floor(s.drone.getX()), cx - 92, 10, WHITE);
        left("Z " + (int) Math.floor(s.drone.getZ()), cx + 92, 10, WHITE);
        compass(10);

        left(t("ДОМ ", "HOME ") + homeDistance() + t(" м", " m"), 14, 30, WHITE);

        horizon();
        if (Pilot.view() == 0) diamondSight();

        int side = Math.min(150, cx - 46);
        ladder(cx - side, 1, speedKmh());
        ladder(cx + side, -1, altitude());
        right(speedKmh() + " >", cx - side - 3, cy - 4, WHITE);
        right(t("км/ч", "km/h"), cx - side - 3, cy + 8, WHITE);
        left("< " + altitude(), cx + side + 3, cy - 4, WHITE);
        left(t("м", "m"), cx + side + 3, cy + 8, WHITE);

        left(t("ГАЗ ", "THR ") + Math.round(s.flight.throttle * 100) + "%", 14, h - 22, WHITE);
        right(time(), w - 14, h - 22, WHITE);
        left(fuel(), 14, h - 34, s.drone.fuel() < 0.15f ? RED : WHITE);
        center(mode() + (s.optics != 0 ? " · " + optics() : ""), cx, h - 22, WHITE);
        if (type.maxAmmo() > 0) {
            String name = type.cargo() ? t("ГРУЗ ", "CARGO ") : type.dropper() ? t("СБРОС ", "BOMB ") : t("БК ", "AMMO ");
            center(name + s.drone.ammo() + "/" + type.maxAmmo(), cx, h - 34, s.drone.ammo() > 0 ? WHITE : RED);
        }
    }

    private static void camera() {
        DroneType type = s.drone.droneType();
        if (Pilot.view() == 0) bracketSight();

        String[] lines = {
                t("РЕЖИМ ", "MODE ") + mode(),
                "X " + (int) Math.floor(s.drone.getX()) + "  Z " + (int) Math.floor(s.drone.getZ()),
                t("СКОР ", "SPD  ") + speedKmh(),
                t("ВЫС  ", "ALT  ") + altitude(),
                t("КУРС ", "HDG  ") + String.format("%03d", bearing(s.drone.getYRot())),
                optics() + String.format("  %.1fx", s.zoom),
                time(),
                fuel(),
                t("ГАЗ  ", "THR  ") + Math.round(s.flight.throttle * 100) + "%",
                type.maxAmmo() > 0 ? t("СБРОС ", "BOMB ") + s.drone.ammo() + "/" + type.maxAmmo()
                        + "  [" + Pilot.DROP.getTranslatedKeyMessage().getString() + "]" : ""};
        int width = 0;
        for (String line : lines) width = Math.max(width, mc.font.width(line));
        g.fill(10, 10, 16 + width, 14 + lines.length * 11, 0x60000000);
        for (int i = 0; i < lines.length; i++) left(lines[i], 13, 13 + i * 11, WHITE);

        if (aim != null) {
            Camera camera = mc.gameRenderer.getMainCamera();
            right(t("КООРД. ЦЕЛИ", "TARGET"), w - 13, 13, WHITE);
            right("X " + (int) Math.floor(aim.x) + "  Z " + (int) Math.floor(aim.z), w - 13, 24, WHITE);
            right(t("ДАЛЬН ", "RNG ") + (int) aim.distanceTo(camera.getPosition()), w - 13, 35, WHITE);
        }
    }
}
