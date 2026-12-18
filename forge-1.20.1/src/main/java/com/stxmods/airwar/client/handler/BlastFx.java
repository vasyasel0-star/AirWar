/*
 * AirWar - volumetric explosion and rocket-launch effects.
 * Replaces the old vanilla-particle fireball with a custom billboard particle system:
 *  - alpha-blended, lit smoke (mushroom cloud, launch plume, dust ring)
 *  - additive fire / glow / ground-glow / shockwave ring
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class BlastFx {
    private static final ResourceLocation SMOKE = tex("smoke_atlas");
    private static final ResourceLocation GLOW = tex("glow_soft");
    private static final ResourceLocation ORANGE = tex("orange_glow");
    private static final ResourceLocation RING = tex("ring");
    private static final ResourceLocation FLASH = tex("flash");
    private static final ResourceLocation[] FIRE = {tex("fire_0"), tex("fire_1"), tex("fire_2"), tex("fire_3")};

    // particle types
    private static final int T_SMOKE = 0, T_FIRE = 1, T_GLOW = 2, T_ORANGE = 3, T_GROUND = 4, T_RING = 5, T_FLASH = 6;

    // ---- tuning knobs (brightness 0..1 of the smoke; sizes are multiplied in render) ----
    /** Launch smoke: light, almost white. */
    private static final float LAUNCH_SMOKE_MIN = 0.90f, LAUNCH_SMOKE_MAX = 1.00f;
    /** Smoke of the fireball right after the hit (starts lighter, warm grey). */
    private static final float BLAST_SMOKE_MIN = 0.52f, BLAST_SMOKE_MAX = 0.66f;
    /** Mushroom / long column after the hit: ordinary grey (was almost black 0.10-0.26). */
    private static final float COLUMN_SMOKE_MIN = 0.40f, COLUMN_SMOKE_MAX = 0.52f;
    /** The orange_glow.png texture is a vertical strip of 4 frames (512x2048): use only the first one. */
    private static final float ORANGE_V1 = 0.25f;

    private static final int MAX_PARTICLES = 4500;
    /** Effects are visible from this far (blocks). Vanilla fog / far plane may still cut them earlier. */
    private static final double MAX_DRAW_DIST = 2500.0;
    private static final List<Pt> PARTS = new ArrayList<>();
    private static final List<Column> COLUMNS = new ArrayList<>();
    private static final Map<Integer, Track> TRACKS = new HashMap<>();

    private BlastFx() {
    }

    // ------------------------------------------------------------------ particle

    private static final class Pt {
        int type, variant;
        double x, y, z, px, py, pz, vx, vy, vz;
        double sx, sy, sz, tx, ty, tz;
        int move;
        float drag = 1f, buoy;
        float size0 = 1f, size1 = 1f;
        int life = 20, age, delay;
        float rot, prot, spin;
        float r = 1f, g = 1f, b = 1f, alpha = 1f;
        float heat, heatEnd = 0.3f;
        float fade = 1.5f, fin = 0.08f;
        int light = 0xF000F0;
        double camDist;

        Pt at(double x, double y, double z) {
            this.x = this.px = this.sx = x;
            this.y = this.py = this.sy = y;
            this.z = this.pz = this.sz = z;
            return this;
        }

        Pt vel(double x, double y, double z) {
            this.vx = x;
            this.vy = y;
            this.vz = z;
            return this;
        }

        Pt to(double x, double y, double z, int moveTicks) {
            this.tx = x;
            this.ty = y;
            this.tz = z;
            this.move = moveTicks;
            return this;
        }

        Pt size(float a, float b) {
            this.size0 = a;
            this.size1 = b;
            return this;
        }

        Pt life(int l, int d) {
            this.life = Math.max(1, l);
            this.delay = d;
            return this;
        }

        Pt tint(float r, float g, float b, float a) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.alpha = a;
            return this;
        }

        Pt heat(float h, float end) {
            this.heat = h;
            this.heatEnd = end;
            return this;
        }

        Pt phys(float drag, float buoy) {
            this.drag = drag;
            this.buoy = buoy;
            return this;
        }

        Pt spin(float rot, float spin) {
            this.rot = this.prot = rot;
            this.spin = spin;
            return this;
        }

        Pt env(float fin, float fade) {
            this.fin = fin;
            this.fade = fade;
            return this;
        }
    }

    private static Pt add(int type, int variant) {
        Pt p = new Pt();
        p.type = type;
        p.variant = variant;
        if (PARTS.size() >= MAX_PARTICLES) {
            PARTS.remove(0);
        }
        PARTS.add(p);
        return p;
    }

    private static int sampleLight(ClientLevel lv, double x, double y, double z) {
        try {
            return LevelRenderer.getLightColor(lv, BlockPos.containing(x, y, z));
        } catch (Throwable t) {
            return 0xF000F0;
        }
    }

    // ------------------------------------------------------------------ explosion

    private static final class Column {
        final Vec3 at;
        final float power;
        final boolean incendiary;
        final int end;
        int age;

        Column(Vec3 at, float power, boolean incendiary, int end) {
            this.at = at;
            this.power = power;
            this.incendiary = incendiary;
            this.end = end;
        }
    }

    public static void explosion(Vec3 at, float power, boolean incendiary, boolean wreck, RandomSource r) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null || mc.player == null) {
            return;
        }
        double dist = mc.player.position().distanceTo(at);
        if (dist > MAX_DRAW_DIST) {
            return;
        }
        float P = Mth.clamp(power * (wreck ? 0.6f : 1.0f), 0.8f, 12.0f);
        // level of detail: far away -> fewer particles, but the glow and the column always stay
        float lod = (float) Mth.clamp(1.25 - dist / 420.0, 0.35, 1.0);
        double gy = at.y + 0.06;

        // 1) short orange flash + warm glow (not a big white ball). Sizes are half-extents in blocks
        float dc = (float) (dist * 0.005);
        add(T_FLASH, 0).at(at.x, at.y + 0.6, at.z).size(1.6f + P * 0.7f + dc, 3.2f + P * 1.2f + dc).life(6, 0)
                .tint(1f, 0.6f, 0.26f, 0.8f).env(0.02f, 1.8f);
        add(T_GLOW, 0).at(at.x, at.y + 1.0, at.z).size(3f + P * 1.0f, 5f + P * 1.7f).life(16, 0)
                .tint(1f, 0.48f, 0.16f, 0.5f).env(0.04f, 1.4f);
        add(T_ORANGE, 0).at(at.x, at.y + 1.5 + P * 0.4, at.z).size(5f + P * 1.6f, 8f + P * 2.4f).life(44, 0)
                .tint(1f, 0.36f, 0.07f, 0.42f).env(0.06f, 1.5f);
        add(T_ORANGE, 0).at(at.x, at.y + 2.0 + P * 0.8, at.z).size(8f + P * 2.4f, 12f + P * 3.6f).life(80, 2)
                .tint(1f, 0.28f, 0.05f, 0.14f).env(0.1f, 1.2f);
        // glow painted on the ground around the crater (light spill): deep orange, not yellow
        add(T_GROUND, 0).at(at.x, gy, at.z).size(3f + P * 1.6f, 6f + P * 3.2f).life(90, 0)
                .tint(1f, 0.34f, 0.06f, 0.55f).env(0.04f, 1.1f).spin(r.nextFloat() * 360f, 0f);
        add(T_GROUND, 0).at(at.x, gy + 0.02, at.z).size(1.5f + P * 0.8f, 3f + P * 1.6f).life(45, 0)
                .tint(1f, 0.58f, 0.2f, 0.65f).env(0.03f, 1.6f).spin(r.nextFloat() * 360f, 0f);
        // 2) shock ring along the ground
        add(T_RING, 0).at(at.x, gy + 0.04, at.z).size(1.5f, 6f + P * 3f).life(15, 0)
                .tint(1f, 0.62f, 0.32f, 0.8f).env(0.0f, 1.3f).spin(r.nextFloat() * 360f, 0f);
        add(T_RING, 0).at(at.x, gy + 0.05, at.z).size(1f, 4f + P * 2f).life(10, 1)
                .tint(1f, 0.80f, 0.55f, 0.6f).env(0.0f, 1.0f).spin(r.nextFloat() * 360f, 0f);

        // 3) fireball core (additive fire billows)
        int fireN = (int) Mth.clamp((22 + P * 5) * lod, 10, 70);
        float core = 0.4f + P * 0.2f;
        for (int i = 0; i < fireN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.6 + 0.35, r.nextGaussian()).normalize();
            double rad = core * Math.sqrt(r.nextDouble()) * 1.2;
            float s0 = (0.9f + P * 0.32f) * (0.55f + r.nextFloat() * 0.6f);
            add(T_FIRE, r.nextInt(4)).at(at.x + d.x * rad, at.y + 0.5 + d.y * rad, at.z + d.z * rad)
                    .vel(d.x * (0.04 + P * 0.018), d.y * (0.04 + P * 0.018) + 0.03, d.z * (0.04 + P * 0.018))
                    .phys(0.9f, 0.003f).size(s0, s0 * 2.0f).life(20 + r.nextInt(16), r.nextInt(5))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 10f).tint(1f, 1f, 1f, 0.8f);
        }

        // 4) dark smoke billows boiling out of the fireball, lit orange from inside
        int billN = (int) Mth.clamp((26 + P * 6) * lod, 12, 80);
        for (int i = 0; i < billN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.55 + 0.3, r.nextGaussian()).normalize();
            float sp = 0.05f + r.nextFloat() * (0.06f + P * 0.02f);
            float s0 = (1.0f + P * 0.3f) * (0.7f + r.nextFloat() * 0.6f);
            float g = BLAST_SMOKE_MIN + r.nextFloat() * (BLAST_SMOKE_MAX - BLAST_SMOKE_MIN);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + d.x * core * 0.5, at.y + 0.6 + d.y * core * 0.5, at.z + d.z * core * 0.5)
                    .vel(d.x * sp, d.y * sp + 0.03, d.z * sp).phys(0.93f, 0.0018f)
                    .size(s0, s0 * (2.2f + r.nextFloat() * 0.8f)).life(70 + r.nextInt(60), r.nextInt(6))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g * 1.02f, g, g * 0.93f, 0.78f)
                    .heat(0.7f, 0.35f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }

        // 5) dust skirt racing across the ground (tan / brown like in the reference video)
        int ringN = (int) Mth.clamp((20 + P * 4) * lod, 8, 52);
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = (0.5 + r.nextDouble() * 0.7) * (0.55 + P * 0.09);
            float s0 = 1.0f + P * 0.2f;
            float g = 0.62f + r.nextFloat() * 0.14f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + Math.cos(a) * 0.8, at.y + 0.5, at.z + Math.sin(a) * 0.8)
                    .vel(Math.cos(a) * sp, 0.02 + r.nextDouble() * 0.03, Math.sin(a) * sp).phys(0.9f, 0.0008f)
                    .size(s0, s0 * 2.8f).life(55 + r.nextInt(35), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g, g * 0.84f, g * 0.64f, 0.65f)
                    .heat(0.3f, 0.25f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }

        // 6) mushroom: glowing orange-red stem + cap that cools down into grey smoke (only for real warheads)
        if (!wreck && P >= 2.2f) {
            float H = Mth.clamp(5f + P * 2.0f, 7f, 22f);
            int stemN = (int) Mth.clamp((26 + P * 4) * lod, 14, 56);
            for (int i = 0; i < stemN; i++) {
                double f = 0.1 + 0.85 * r.nextDouble();
                double rx = r.nextGaussian() * (0.25 + P * 0.08), rz = r.nextGaussian() * (0.25 + P * 0.08);
                float s0 = (0.9f + P * 0.2f) * (0.7f + r.nextFloat() * 0.5f);
                float g = COLUMN_SMOKE_MIN + r.nextFloat() * (COLUMN_SMOKE_MAX - COLUMN_SMOKE_MIN);
                int mv = 26 + r.nextInt(16);
                Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + rx * 0.4, at.y + 0.8, at.z + rz * 0.4)
                        .to(at.x + rx, at.y + 1.0 + H * f, at.z + rz, mv)
                        .vel(r.nextGaussian() * 0.008, 0.01, r.nextGaussian() * 0.008).phys(0.96f, 0.001f)
                        .size(s0, s0 * 1.7f).life(150 + r.nextInt(60), r.nextInt(8))
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g, g, g * 0.96f, 0.85f)
                        .heat(0.95f - (float) f * 0.35f, 0.22f);
                p.light = sampleLight(lv, p.x, at.y + H * f, p.z);
            }
            int capN = (int) Mth.clamp((50 + P * 7) * lod, 24, 100);
            float R = 2.2f + P * 0.55f;
            for (int i = 0; i < capN; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double b = (r.nextDouble() - 0.35) * Math.PI * 0.55;
                double rr = R * (0.55 + 0.45 * Math.sqrt(r.nextDouble()));
                float s0 = (1.1f + P * 0.25f) * (0.7f + r.nextFloat() * 0.5f);
                float g = COLUMN_SMOKE_MIN + r.nextFloat() * (COLUMN_SMOKE_MAX - COLUMN_SMOKE_MIN);
                double ty = at.y + 1.0 + H + Math.sin(b) * rr * 0.45;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x, at.y + 1.0 + H * 0.55, at.z)
                        .to(at.x + Math.cos(a) * Math.cos(b) * rr, ty, at.z + Math.sin(a) * Math.cos(b) * rr, 36 + r.nextInt(14))
                        .vel(0, 0.012, 0).phys(0.97f, 0.0006f)
                        .size(s0, s0 * 1.6f).life(170 + r.nextInt(70), 6 + r.nextInt(10))
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 1.6f).tint(g, g, g * 0.98f, 0.85f)
                        .heat(0.85f + r.nextFloat() * 0.15f, 0.24f);
                p.light = sampleLight(lv, p.x, ty, p.z);
            }
        }

        // 7) long smoke column that keeps burning for a while (reference video)
        int dur = wreck ? 70 : (incendiary ? 320 : (P >= 2.2f ? 220 : 110));
        COLUMNS.add(new Column(at, P, incendiary, dur));
    }

    // ------------------------------------------------------------------ launch

    private static final class Track {
        final Vec3 pad;
        final float scale;
        Vec3 last;
        int miss;
        int ticks;

        Track(Vec3 pad, float scale) {
            this.pad = pad;
            this.scale = scale;
        }
    }

    /** Called when a non-FPV drone is fired from a launcher: big start cloud + ground glow, then the plume follows the drone. */
    public static void launch(int netId, Vec3 pad, float yawDeg, float scale) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null || mc.player == null) {
            return;
        }
        double dist = mc.player.position().distanceTo(pad);
        if (dist > 1500.0) {
            return;
        }
        RandomSource r = lv.random;
        float lod = (float) Mth.clamp(1.3 - dist / 300.0, 0.4, 1.0);
        float s = Mth.clamp(scale, 1.2f, 6f);
        double yaw = Math.toRadians(yawDeg);
        double rx = Math.sin(yaw), rz = -Math.cos(yaw); // direction behind the drone
        TRACKS.put(netId, new Track(pad, s));

        // ignition flash and light spill on the ground
        add(T_GLOW, 0).at(pad.x, pad.y + 0.9, pad.z).size(2.5f + s * 0.5f, 4f + s).life(10, 0)
                .tint(1f, 0.7f, 0.35f, 0.9f).env(0.02f, 1.6f);
        add(T_ORANGE, 0).at(pad.x, pad.y + 1.2, pad.z).size(4f + s * 0.8f, 7f + s * 1.2f).life(40, 0)
                .tint(1f, 0.42f, 0.1f, 0.65f).env(0.05f, 1.4f);
        add(T_GROUND, 0).at(pad.x, pad.y + 0.05, pad.z).size(3f + s * 0.7f, 5f + s).life(70, 0)
                .tint(1f, 0.36f, 0.07f, 0.55f).env(0.06f, 1.0f).spin(r.nextFloat() * 360f, 0f);
        add(T_RING, 0).at(pad.x, pad.y + 0.07, pad.z).size(1.2f, 5f + s).life(14, 0)
                .tint(1f, 0.7f, 0.4f, 0.55f).env(0.0f, 1.3f).spin(r.nextFloat() * 360f, 0f);

        // fire under the nozzle
        int fireN = (int) (16 * lod);
        for (int i = 0; i < fireN; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double rad = r.nextDouble() * 0.6;
            float s0 = (0.8f + s * 0.25f) * (0.6f + r.nextFloat() * 0.6f);
            add(T_FIRE, r.nextInt(4)).at(pad.x + Math.cos(a) * rad, pad.y + 0.4, pad.z + Math.sin(a) * rad)
                    .vel(rx * 0.25 + Math.cos(a) * 0.08, 0.02 + r.nextDouble() * 0.06, rz * 0.25 + Math.sin(a) * 0.08)
                    .phys(0.88f, 0f).size(s0, s0 * 2.0f).life(9 + r.nextInt(8), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 14f);
        }

        // backblast cloud thrown behind and around the launcher
        int backN = (int) ((34 + s * 4) * lod);
        for (int i = 0; i < backN; i++) {
            double spread = (r.nextDouble() - 0.5) * 2.2; // +-63 degrees around "behind"
            double ang = Math.atan2(rz, rx) + spread;
            if (r.nextInt(4) == 0) {
                ang = r.nextDouble() * Math.PI * 2; // some billows go everywhere
            }
            double sp = 0.12 + r.nextDouble() * 0.55;
            float s0 = (1.2f + s * 0.3f) * (0.7f + r.nextFloat() * 0.6f);
            float g = LAUNCH_SMOKE_MIN + r.nextFloat() * (LAUNCH_SMOKE_MAX - LAUNCH_SMOKE_MIN);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(ang) * 0.5, pad.y + 0.5, pad.z + Math.sin(ang) * 0.5)
                    .vel(Math.cos(ang) * sp, 0.01 + r.nextDouble() * 0.05, Math.sin(ang) * sp).phys(0.925f, 0.0014f)
                    .size(s0, s0 * (2.6f + r.nextFloat() * 1.0f)).life(110 + r.nextInt(80), r.nextInt(4))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, 0.85f)
                    .heat(0.35f, 0.22f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }
        // low dust ring
        int ringN = (int) (18 * lod);
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = 0.35 + r.nextDouble() * 0.45;
            float g = LAUNCH_SMOKE_MIN - 0.08f + r.nextFloat() * 0.1f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(a), pad.y + 0.4, pad.z + Math.sin(a))
                    .vel(Math.cos(a) * sp, 0.01, Math.sin(a) * sp).phys(0.9f, 0.0006f)
                    .size(1.0f, 3.0f + s * 0.5f).life(60 + r.nextInt(40), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g, g, g * 0.97f, 0.55f)
                    .heat(0.15f, 0.2f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }
    }

    private static void tickTracks(ClientLevel lv) {
        if (TRACKS.isEmpty()) {
            return;
        }
        RandomSource r = lv.random;
        Iterator<Map.Entry<Integer, Track>> it = TRACKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Track> e = it.next();
            Track tr = e.getValue();
            ClientDroneStore.ClientDrone d = ClientDroneStore.byNetId(e.getKey());
            tr.ticks++;
            if (d == null) {
                if (++tr.miss > 25 || tr.ticks > 200) {
                    it.remove();
                }
                continue;
            }
            tr.miss = 0;
            int age = d.age();
            if (age >= 100 || tr.ticks > 260) {
                it.remove();
                continue;
            }
            emitPlume(lv, r, tr, d, age);
        }
    }

    private static void emitPlume(ClientLevel lv, RandomSource r, Track tr, ClientDroneStore.ClientDrone d, int age) {
        float yaw = (float) Math.toRadians(d.lerpYaw(1.0f));
        float pitch = (float) Math.toRadians(d.lerpPitch(1.0f));
        double cp = Math.cos(pitch);
        Vec3 fwd = new Vec3(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
        float len = Math.max(1.0f, d.kind().getLength());
        Vec3 nozzle = d.position().subtract(fwd.scale(len * 0.5));
        Vec3 last = tr.last == null || last2(tr.last, nozzle) > 80.0 ? nozzle : tr.last;
        tr.last = nozzle;

        boolean boost = age < 42;
        float k = boost ? 1f : Mth.clamp(1f - (age - 42) / 16f, 0f, 1f);
        boolean thin = k <= 0f;
        double segLen = last.distanceTo(nozzle);
        float sc = tr.scale;

        // --- thick smoke trail along the flight path
        int smokeN = boost ? Mth.clamp((int) Math.ceil(segLen * 2.5), 5, 14) : (thin ? 1 : 3 + (int) (4 * k));
        for (int i = 0; i < smokeN; i++) {
            double u = r.nextDouble();
            Vec3 pos = last.add(nozzle.subtract(last).scale(u));
            float s0 = (0.55f + sc * 0.16f) * (0.8f + r.nextFloat() * 0.35f) * (thin ? 0.6f : 1f);
            float g = LAUNCH_SMOKE_MIN + r.nextFloat() * (LAUNCH_SMOKE_MAX - LAUNCH_SMOKE_MIN);
            int life = thin ? 80 + r.nextInt(40) : 150 + r.nextInt(50);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.15, pos.y + r.nextGaussian() * 0.15, pos.z + r.nextGaussian() * 0.15)
                    .vel(r.nextGaussian() * 0.012 - fwd.x * 0.03, r.nextGaussian() * 0.01 - fwd.y * 0.03 + 0.004, r.nextGaussian() * 0.012 - fwd.z * 0.03)
                    .phys(0.965f, 0.0005f).size(s0, s0 * (3.2f + r.nextFloat() * 0.8f)).life(life, 0)
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, thin ? 0.4f : 0.8f)
                    .heat(boost ? 0.45f : 0.25f * k, 0.15f);
            p.light = sampleLight(lv, pos.x, pos.y, pos.z);
        }

        // --- exhaust flame pushing the drone
        if (k > 0f) {
            double flame = Math.max(segLen, 1.2 + sc * 0.5) * (0.6 + 0.4 * k);
            int fireN = (int) (5 + 3 * k);
            for (int i = 0; i < fireN; i++) {
                double f = r.nextDouble();
                Vec3 pos = nozzle.subtract(fwd.scale(flame * f));
                float s0 = (0.6f + sc * 0.25f) * (1.05f - 0.55f * (float) f) * (0.8f + r.nextFloat() * 0.35f) * (0.5f + 0.5f * k);
                add(T_FIRE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.06, pos.y + r.nextGaussian() * 0.06, pos.z + r.nextGaussian() * 0.06)
                        .vel(-fwd.x * 0.1, -fwd.y * 0.1, -fwd.z * 0.1).phys(0.8f, 0f)
                        .size(s0, s0 * 0.35f).life(2 + r.nextInt(2), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 20f);
            }
            // bright core glow, flickers
            float gs = (1.8f + sc * 0.6f) * (0.85f + r.nextFloat() * 0.3f) * (0.5f + 0.5f * k);
            add(T_GLOW, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs, gs * 1.3f).life(2, 0)
                    .tint(1f, 0.82f, 0.45f, 0.95f).env(0f, 1.0f);
            add(T_ORANGE, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs * 1.8f, gs * 2.1f).life(3, 0)
                    .tint(1f, 0.42f, 0.1f, 0.5f * k).env(0f, 1.0f);
        }

        // --- near the pad: extra ground-hugging billows (the big white cloud in the reference)
        double h = nozzle.y - tr.pad.y;
        if (age < 34 && h < 9.0) {
            int n = 2 + (int) (2 * (1.0 - h / 9.0));
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double sp = 0.2 + r.nextDouble() * 0.35;
                float g = LAUNCH_SMOKE_MIN - 0.05f + r.nextFloat() * 0.1f;
                float s0 = 1.0f + sc * 0.2f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(tr.pad.x + r.nextGaussian() * 0.6, tr.pad.y + 0.5, tr.pad.z + r.nextGaussian() * 0.6)
                        .vel(Math.cos(a) * sp, 0.01 + r.nextDouble() * 0.04, Math.sin(a) * sp).phys(0.92f, 0.001f)
                        .size(s0, s0 * 3.0f).life(90 + r.nextInt(60), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, 0.68f)
                        .heat(0.3f * (1f - (float) (h / 9.0)), 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
        }
    }

    private static double last2(Vec3 a, Vec3 b) {
        return a.distanceTo(b);
    }

    // ------------------------------------------------------------------ tick

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null) {
            clear();
            return;
        }
        RandomSource r = lv.random;
        tickTracks(lv);
        Iterator<Column> ci = COLUMNS.iterator();
        while (ci.hasNext()) {
            Column c = ci.next();
            if (++c.age > c.end) {
                ci.remove();
                continue;
            }
            float fall = 1f - (float) c.age / c.end;
            int n = Math.random() < (0.35 + 0.65 * fall) * (c.power > 3.5f ? 1.0 : 0.7) ? 1 : 0;
            if (c.power > 5f && c.age % 2 == 0) {
                n++;
            }
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double rad = r.nextDouble() * (0.5 + c.power * 0.25);
                float s0 = (0.9f + c.power * 0.16f) * (0.7f + r.nextFloat() * 0.6f);
                float g = COLUMN_SMOKE_MIN + r.nextFloat() * (COLUMN_SMOKE_MAX - COLUMN_SMOKE_MIN);
                float hot = c.incendiary ? 0.45f : 0.22f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(c.at.x + Math.cos(a) * rad, c.at.y + 0.7, c.at.z + Math.sin(a) * rad)
                        .vel(r.nextGaussian() * 0.012, 0.06 + r.nextDouble() * 0.05, r.nextGaussian() * 0.012)
                        .phys(0.985f, 0.0004f).size(s0, s0 * (2.6f + r.nextFloat() * 0.8f)).life(110 + r.nextInt(70), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g, g, g * 0.97f, 0.62f)
                        .heat(hot * fall + 0.05f, 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
            if (c.age < 90 && r.nextInt(3) == 0) { // licking flames at the base
                float s0 = 0.9f + c.power * 0.14f;
                add(T_FIRE, r.nextInt(4)).at(c.at.x + r.nextGaussian() * c.power * 0.2, c.at.y + 0.4, c.at.z + r.nextGaussian() * c.power * 0.2)
                        .vel(0, 0.04 + r.nextDouble() * 0.04, 0).phys(0.95f, 0.002f).size(s0, s0 * 0.4f).life(12 + r.nextInt(10), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 8f).tint(1f, 1f, 1f, 0.75f);
            }
        }
        Iterator<Pt> it = PARTS.iterator();
        while (it.hasNext()) {
            Pt p = it.next();
            if (p.delay > 0) {
                p.delay--;
                continue;
            }
            p.px = p.x;
            p.py = p.y;
            p.pz = p.z;
            p.prot = p.rot;
            if (++p.age >= p.life) {
                it.remove();
                continue;
            }
            p.rot += p.spin;
            if (p.move > 0 && p.age <= p.move) {
                float kk = (float) p.age / p.move;
                float e = 1f - (1f - kk) * (1f - kk) * (1f - kk);
                p.x = p.sx + (p.tx - p.sx) * e;
                p.y = p.sy + (p.ty - p.sy) * e;
                p.z = p.sz + (p.tz - p.sz) * e;
            } else {
                p.vx *= p.drag;
                p.vy = p.vy * p.drag + p.buoy;
                p.vz *= p.drag;
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
            }
            if (p.type == T_SMOKE && (p.age & 7) == 0) {
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
        }
    }

    public static void clear() {
        PARTS.clear();
        COLUMNS.clear();
        TRACKS.clear();
    }

    // ------------------------------------------------------------------ render

    public static void render(RenderLevelStageEvent ev) {
        if (ev.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PARTS.isEmpty()) {
            return;
        }
        // Vanilla fog ends at the render distance and would melt far explosions into the sky: switch it off for our sprites
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
        RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        try {
            renderParticles(ev);
        } finally {
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
        }
    }

    /** Far away the sprites are enlarged (up to x2 at 1000 blocks) so a distant column stays readable. */
    private static float farK(Pt p) {
        float d = (float) Math.sqrt(p.camDist);
        return 1f + Mth.clamp((d - 250f) / 750f, 0f, 1f);
    }

    private static void renderParticles(RenderLevelStageEvent ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float pt = ev.getPartialTick();
        Camera cam = ev.getCamera();
        Vec3 cp = cam.getPosition();
        PoseStack ps = ev.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        double maxSq = MAX_DRAW_DIST * MAX_DRAW_DIST;

        List<Pt> smoke = new ArrayList<>();
        List<Pt> addv = new ArrayList<>();
        for (Pt p : PARTS) {
            if (p.delay > 0) {
                continue;
            }
            double dx = p.x - cp.x, dy = p.y - cp.y, dz = p.z - cp.z;
            p.camDist = dx * dx + dy * dy + dz * dz;
            if (p.camDist > maxSq) {
                continue;
            }
            (p.type == T_SMOKE ? smoke : addv).add(p);
        }

        // pass 1: alpha blended smoke, far to near
        if (!smoke.isEmpty()) {
            smoke.sort((a, b) -> Double.compare(b.camDist, a.camDist));
            RenderType rt = RenderType.entityTranslucent(SMOKE);
            VertexConsumer vc = buf.getBuffer(rt);
            for (Pt p : smoke) {
                float t = (p.age + pt) / p.life;
                float a = p.alpha * smooth(t / Math.max(p.fin, 0.12f)) * (float) Math.pow(Math.max(0f, 1f - t), 1.35);
                if (a < 0.01f) {
                    continue;
                }
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                quad(ps, vc, cam, cp, x, y, z, size, roll, false, u0, v0, u0 + 0.5f, v0 + 0.5f, p.r, p.g, p.b, a, p.light);
            }
            buf.endBatch(rt);

            // pass 2: the same puffs again, additive, to light them orange from inside
            RenderType hrt = RenderType.eyes(SMOKE);
            VertexConsumer hv = buf.getBuffer(hrt);
            boolean any = false;
            for (Pt p : smoke) {
                float t = (p.age + pt) / p.life;
                float h = p.heat * Mth.clamp(1f - t / Math.max(p.heatEnd, 0.01f), 0f, 1f);
                if (h < 0.04f) {
                    continue;
                }
                float a = h * 0.75f * smooth(t / 0.08f) * p.alpha;
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * 0.92f * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                quad(ps, hv, cam, cp, x, y, z, size, roll, false, u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.36f + 0.16f * h, 0.08f, a, 0xF000F0);
                any = true;
            }
            if (any) {
                buf.endBatch(hrt);
            }
        }

        // pass 3: additive fire, glows, ground glow, ring (grouped by texture)
        if (!addv.isEmpty()) {
            addv.sort((a, b) -> Integer.compare(a.type * 8 + a.variant, b.type * 8 + b.variant));
            for (Pt p : addv) {
                float t = (p.age + pt) / p.life;
                float size = Mth.lerp(p.type == T_RING ? 1f - (1f - t) * (1f - t) : (float) Math.sqrt(Math.max(0f, t)), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float r, g, b, a;
                ResourceLocation tex;
                boolean flat = false;
                switch (p.type) {
                    case T_FIRE -> {
                        float[] c = fireRamp(t);
                        r = c[0];
                        g = c[1];
                        b = c[2];
                        a = p.alpha * smooth(t / 0.05f) * (float) Math.pow(Math.max(0f, 1f - t), 0.8);
                        tex = FIRE[p.variant & 3];
                    }
                    case T_GLOW -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = GLOW;
                    }
                    case T_ORANGE -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = ORANGE;
                    }
                    case T_GROUND -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = ORANGE;
                        flat = true;
                    }
                    case T_RING -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = RING;
                        flat = true;
                    }
                    default -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = FLASH;
                    }
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH || p.type == T_GROUND) {
                    // push the additive colour from yellow towards orange (several layers add up and clip to yellow)
                    g *= 0.88f;
                    b *= 0.68f;
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH) {
                    // when the camera is inside / right next to a glow sprite, do not wash the whole screen out
                    float dd = (float) Math.sqrt(p.camDist);
                    a *= 0.15f + 0.85f * smooth((dd - size * 0.2f) / Math.max(size * 0.7f, 0.5f));
                }
                if (a < 0.01f) {
                    continue;
                }
                float vEnd = (p.type == T_ORANGE || p.type == T_GROUND) ? ORANGE_V1 : 1f;
                VertexConsumer vc = buf.getBuffer(RenderType.eyes(tex));
                quad(ps, vc, cam, cp, x, y, z, size, roll, flat, 0f, 0f, 1f, vEnd, r, g, b, Math.min(a, 1f), 0xF000F0);
            }
        }
        buf.endBatch();
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private static final float[] RAMP = new float[3];

    private static float[] fireRamp(float t) {
        if (t < 0.2f) {
            float k = t / 0.2f;
            RAMP[0] = 1f; RAMP[1] = Mth.lerp(k, 0.74f, 0.46f); RAMP[2] = Mth.lerp(k, 0.36f, 0.1f);
        } else if (t < 0.6f) {
            float k = (t - 0.2f) / 0.4f;
            RAMP[0] = Mth.lerp(k, 1f, 0.9f); RAMP[1] = Mth.lerp(k, 0.46f, 0.2f); RAMP[2] = Mth.lerp(k, 0.1f, 0.03f);
        } else {
            float k = (t - 0.6f) / 0.4f;
            RAMP[0] = Mth.lerp(k, 0.9f, 0.4f); RAMP[1] = Mth.lerp(k, 0.25f, 0.05f); RAMP[2] = Mth.lerp(k, 0.04f, 0.01f);
        }
        return RAMP;
    }

    private static void quad(PoseStack ps, VertexConsumer vc, Camera cam, Vec3 cp, double x, double y, double z, float size, float roll,
                             boolean flat, float u0, float v0, float u1, float v1, float r, float g, float b, float a, int light) {
        ps.pushPose();
        ps.translate(x - cp.x, y - cp.y, z - cp.z);
        if (flat) {
            ps.mulPose(Axis.XP.rotationDegrees(-90f));
        } else {
            ps.mulPose(cam.rotation());
        }
        ps.mulPose(Axis.ZP.rotationDegrees(roll));
        ps.scale(size, size, size);
        PoseStack.Pose pose = ps.last();
        vtx(vc, pose, 1f, -1f, u1, v1, r, g, b, a, light);
        vtx(vc, pose, 1f, 1f, u1, v0, r, g, b, a, light);
        vtx(vc, pose, -1f, 1f, u0, v0, r, g, b, a, light);
        vtx(vc, pose, -1f, -1f, u0, v1, r, g, b, a, light);
        ps.popPose();
    }

    private static void vtx(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float u, float v, float r, float g, float b, float a, int light) {
        vc.vertex(pose.pose(), x, y, 0.0f).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), 0.0f, 0.0f, 1.0f).endVertex();
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation("airwar", "textures/effect/" + name + ".png");
    }
}
