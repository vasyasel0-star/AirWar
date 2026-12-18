/*
 * AirWar - volumetric explosion and rocket-launch effects.
 * Replaces the old vanilla-particle fireball with a custom billboard particle system:
 *  - alpha-blended, lit smoke (mushroom cloud, launch plume, dust ring)
 *  - additive fire / glow / ground-glow / shockwave ring
 */
package com.stxmods.airwar.client.handler;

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

    private static final int MAX_PARTICLES = 3400;
    private static final double MAX_DRAW_DIST = 900.0;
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
        if (dist > 900.0) {
            return;
        }
        float P = Mth.clamp(power * (wreck ? 0.6f : 1.0f), 0.8f, 12.0f);
        // level of detail: far away -> fewer particles, but the glow and the column always stay
        float lod = (float) Mth.clamp(1.25 - dist / 420.0, 0.35, 1.0);
        double gy = at.y + 0.06;

        // 1) white-hot flash + lingering orange glow ("сияние")
        float dc = (float) (dist * 0.010);
        add(T_FLASH, 0).at(at.x, at.y + 0.6, at.z).size(5f + P * 3.2f + dc, 9f + P * 4.5f + dc).life(7, 0)
                .tint(1f, 0.97f, 0.85f, 1f).env(0.02f, 1.8f);
        add(T_GLOW, 0).at(at.x, at.y + 1.0, at.z).size(9f + P * 5f, 15f + P * 7.5f).life(18, 0)
                .tint(1f, 0.85f, 0.55f, 0.95f).env(0.04f, 1.4f);
        add(T_ORANGE, 0).at(at.x, at.y + 1.5 + P * 0.5, at.z).size(14f + P * 7f, 24f + P * 11f).life(46, 0)
                .tint(1f, 0.52f, 0.14f, 0.85f).env(0.06f, 1.5f);
        add(T_ORANGE, 0).at(at.x, at.y + 2.0 + P, at.z).size(26f + P * 12f, 40f + P * 16f).life(95, 2)
                .tint(1f, 0.38f, 0.08f, 0.38f).env(0.1f, 1.2f);
        // glow painted on the ground around the crater (light spill)
        add(T_GROUND, 0).at(at.x, gy, at.z).size(8f + P * 6f, 14f + P * 10f).life(110, 0)
                .tint(1f, 0.45f, 0.1f, 0.9f).env(0.04f, 1.1f).spin(r.nextFloat() * 360f, 0f);
        add(T_GROUND, 0).at(at.x, gy + 0.02, at.z).size(4f + P * 3f, 8f + P * 5f).life(50, 0)
                .tint(1f, 0.85f, 0.5f, 0.95f).env(0.03f, 1.6f).spin(r.nextFloat() * 360f, 0f);
        // 2) shock ring along the ground
        add(T_RING, 0).at(at.x, gy + 0.04, at.z).size(1.5f, 12f + P * 7.5f).life(15, 0)
                .tint(1f, 0.78f, 0.5f, 0.9f).env(0.0f, 1.3f).spin(r.nextFloat() * 360f, 0f);
        add(T_RING, 0).at(at.x, gy + 0.05, at.z).size(1f, 7f + P * 4.5f).life(10, 1)
                .tint(1f, 0.95f, 0.8f, 0.7f).env(0.0f, 1.0f).spin(r.nextFloat() * 360f, 0f);

        // 3) fireball core (additive fire billows)
        int fireN = (int) Mth.clamp((22 + P * 5) * lod, 10, 70);
        float core = 0.45f + P * 0.28f;
        for (int i = 0; i < fireN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.6 + 0.35, r.nextGaussian()).normalize();
            double rad = core * Math.sqrt(r.nextDouble()) * 1.2;
            float s0 = (1.3f + P * 0.55f) * (0.55f + r.nextFloat() * 0.6f);
            add(T_FIRE, r.nextInt(4)).at(at.x + d.x * rad, at.y + 0.5 + d.y * rad, at.z + d.z * rad)
                    .vel(d.x * (0.04 + P * 0.018), d.y * (0.04 + P * 0.018) + 0.03, d.z * (0.04 + P * 0.018))
                    .phys(0.9f, 0.003f).size(s0, s0 * 2.3f).life(20 + r.nextInt(16), r.nextInt(5))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 10f).tint(1f, 1f, 1f, 1f);
        }

        // 4) dark smoke billows boiling out of the fireball, lit orange from inside
        int billN = (int) Mth.clamp((26 + P * 6) * lod, 12, 80);
        for (int i = 0; i < billN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.55 + 0.3, r.nextGaussian()).normalize();
            float sp = 0.05f + r.nextFloat() * (0.06f + P * 0.02f);
            float s0 = (1.6f + P * 0.5f) * (0.7f + r.nextFloat() * 0.6f);
            float g = 0.12f + r.nextFloat() * 0.14f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + d.x * core * 0.5, at.y + 0.6 + d.y * core * 0.5, at.z + d.z * core * 0.5)
                    .vel(d.x * sp, d.y * sp + 0.03, d.z * sp).phys(0.93f, 0.0018f)
                    .size(s0, s0 * (3.2f + r.nextFloat() * 1.4f)).life(70 + r.nextInt(60), r.nextInt(6))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g * 0.97f, 0.82f)
                    .heat(0.95f, 0.38f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }

        // 5) dust / smoke ring racing across the ground
        int ringN = (int) Mth.clamp((20 + P * 4) * lod, 8, 52);
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = (0.5 + r.nextDouble() * 0.7) * (0.55 + P * 0.09);
            float s0 = 1.4f + P * 0.35f;
            float g = 0.32f + r.nextFloat() * 0.18f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + Math.cos(a) * 0.8, at.y + 0.5, at.z + Math.sin(a) * 0.8)
                    .vel(Math.cos(a) * sp, 0.02 + r.nextDouble() * 0.03, Math.sin(a) * sp).phys(0.9f, 0.0008f)
                    .size(s0, s0 * 3.6f).life(55 + r.nextInt(35), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g * 1.05f, g, g * 0.92f, 0.7f)
                    .heat(0.45f, 0.25f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }

        // 6) mushroom: rising stem + rolling cap (only for real warheads)
        if (!wreck && P >= 2.2f) {
            float H = Mth.clamp(6f + P * 3.0f, 8f, 34f);
            int stemN = (int) Mth.clamp((20 + P * 3) * lod, 10, 44);
            for (int i = 0; i < stemN; i++) {
                double f = 0.15 + 0.8 * r.nextDouble();
                double rx = r.nextGaussian() * (0.3 + P * 0.12), rz = r.nextGaussian() * (0.3 + P * 0.12);
                float s0 = (2.0f + P * 0.55f) * (0.7f + r.nextFloat() * 0.5f);
                float g = 0.13f + r.nextFloat() * 0.12f;
                int mv = 30 + r.nextInt(18);
                Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + rx * 0.4, at.y + 0.8, at.z + rz * 0.4)
                        .to(at.x + rx, at.y + 1.0 + H * f, at.z + rz, mv)
                        .vel(r.nextGaussian() * 0.008, 0.01, r.nextGaussian() * 0.008).phys(0.96f, 0.001f)
                        .size(s0, s0 * 2.4f).life(150 + r.nextInt(60), r.nextInt(10))
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g, g, g * 0.96f, 0.85f)
                        .heat(0.8f - (float) f * 0.5f, 0.35f);
                p.light = sampleLight(lv, p.x, at.y + H * f, p.z);
            }
            int capN = (int) Mth.clamp((34 + P * 5) * lod, 16, 70);
            float R = 2.4f + P * 1.0f;
            for (int i = 0; i < capN; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double b = (r.nextDouble() - 0.35) * Math.PI * 0.55;
                double rr = R * (0.55 + 0.45 * Math.sqrt(r.nextDouble()));
                float s0 = (3.2f + P * 0.7f) * (0.7f + r.nextFloat() * 0.5f);
                float g = 0.1f + r.nextFloat() * 0.14f;
                double ty = at.y + 1.0 + H + Math.sin(b) * rr * 0.45;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x, at.y + 1.0 + H * 0.55, at.z)
                        .to(at.x + Math.cos(a) * Math.cos(b) * rr, ty, at.z + Math.sin(a) * Math.cos(b) * rr, 36 + r.nextInt(14))
                        .vel(0, 0.012, 0).phys(0.97f, 0.0006f)
                        .size(s0, s0 * 2.0f).life(170 + r.nextInt(70), 14 + r.nextInt(16))
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 1.6f).tint(g, g, g * 0.98f, 0.88f)
                        .heat(Math.max(0.0f, 0.55f - (float) (Math.sin(b) + 0.3)), 0.3f);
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
        if (dist > 700.0) {
            return;
        }
        RandomSource r = lv.random;
        float lod = (float) Mth.clamp(1.3 - dist / 300.0, 0.4, 1.0);
        float s = Mth.clamp(scale, 1.2f, 6f);
        double yaw = Math.toRadians(yawDeg);
        double rx = Math.sin(yaw), rz = -Math.cos(yaw); // direction behind the drone
        TRACKS.put(netId, new Track(pad, s));

        // ignition flash and light spill on the ground
        add(T_GLOW, 0).at(pad.x, pad.y + 0.9, pad.z).size(5f + s, 9f + s * 2f).life(10, 0)
                .tint(1f, 0.9f, 0.6f, 1f).env(0.02f, 1.6f);
        add(T_ORANGE, 0).at(pad.x, pad.y + 1.2, pad.z).size(9f + s * 2f, 16f + s * 3f).life(40, 0)
                .tint(1f, 0.55f, 0.16f, 0.8f).env(0.05f, 1.4f);
        add(T_GROUND, 0).at(pad.x, pad.y + 0.05, pad.z).size(10f + s * 2f, 18f + s * 3f).life(75, 0)
                .tint(1f, 0.5f, 0.12f, 0.85f).env(0.06f, 1.0f).spin(r.nextFloat() * 360f, 0f);
        add(T_RING, 0).at(pad.x, pad.y + 0.07, pad.z).size(1.2f, 9f + s * 1.5f).life(14, 0)
                .tint(1f, 0.8f, 0.55f, 0.65f).env(0.0f, 1.3f).spin(r.nextFloat() * 360f, 0f);

        // fire under the nozzle
        int fireN = (int) (16 * lod);
        for (int i = 0; i < fireN; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double rad = r.nextDouble() * 0.6;
            float s0 = (1.2f + s * 0.35f) * (0.6f + r.nextFloat() * 0.6f);
            add(T_FIRE, r.nextInt(4)).at(pad.x + Math.cos(a) * rad, pad.y + 0.4, pad.z + Math.sin(a) * rad)
                    .vel(rx * 0.25 + Math.cos(a) * 0.08, 0.02 + r.nextDouble() * 0.06, rz * 0.25 + Math.sin(a) * 0.08)
                    .phys(0.88f, 0f).size(s0, s0 * 2.0f).life(9 + r.nextInt(8), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 14f);
        }

        // backblast cloud thrown behind and around the launcher
        int backN = (int) ((46 + s * 6) * lod);
        for (int i = 0; i < backN; i++) {
            double spread = (r.nextDouble() - 0.5) * 2.2; // +-63 degrees around "behind"
            double ang = Math.atan2(rz, rx) + spread;
            if (r.nextInt(4) == 0) {
                ang = r.nextDouble() * Math.PI * 2; // some billows go everywhere
            }
            double sp = 0.12 + r.nextDouble() * 0.55;
            float s0 = (1.5f + s * 0.4f) * (0.7f + r.nextFloat() * 0.6f);
            float g = 0.62f + r.nextFloat() * 0.2f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(ang) * 0.5, pad.y + 0.5, pad.z + Math.sin(ang) * 0.5)
                    .vel(Math.cos(ang) * sp, 0.01 + r.nextDouble() * 0.05, Math.sin(ang) * sp).phys(0.925f, 0.0014f)
                    .size(s0, s0 * (4.4f + r.nextFloat() * 2f)).life(95 + r.nextInt(80), r.nextInt(4))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g * 1.02f, 0.82f)
                    .heat(0.85f, 0.3f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }
        // low dust ring
        int ringN = (int) (22 * lod);
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = 0.35 + r.nextDouble() * 0.45;
            float g = 0.45f + r.nextFloat() * 0.15f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(a), pad.y + 0.4, pad.z + Math.sin(a))
                    .vel(Math.cos(a) * sp, 0.01, Math.sin(a) * sp).phys(0.9f, 0.0006f)
                    .size(1.2f, 5.5f + s).life(60 + r.nextInt(40), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g * 1.05f, g, g * 0.9f, 0.6f)
                    .heat(0.4f, 0.25f);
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
        int smokeN = boost ? 5 : (thin ? 1 : 2 + (int) (3 * k));
        for (int i = 0; i < smokeN; i++) {
            double u = r.nextDouble();
            Vec3 pos = last.add(nozzle.subtract(last).scale(u));
            float s0 = (0.9f + sc * 0.28f) * (0.75f + r.nextFloat() * 0.4f) * (thin ? 0.6f : 1f);
            float g = 0.74f + r.nextFloat() * 0.18f;
            int life = thin ? 70 + r.nextInt(40) : 115 + r.nextInt(60);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.15, pos.y + r.nextGaussian() * 0.15, pos.z + r.nextGaussian() * 0.15)
                    .vel(r.nextGaussian() * 0.025 - fwd.x * 0.03, r.nextGaussian() * 0.02 - fwd.y * 0.03 + 0.004, r.nextGaussian() * 0.025 - fwd.z * 0.03)
                    .phys(0.965f, 0.0005f).size(s0, s0 * (4.6f + r.nextFloat() * 1.6f)).life(life, 0)
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g * 1.03f, thin ? 0.38f : 0.72f)
                    .heat(boost ? 1.0f : 0.5f * k, 0.2f);
            p.light = sampleLight(lv, pos.x, pos.y, pos.z);
        }

        // --- exhaust flame pushing the drone
        if (k > 0f) {
            double flame = Math.max(segLen, 1.2 + sc * 0.5) * (0.6 + 0.4 * k);
            int fireN = (int) (5 + 3 * k);
            for (int i = 0; i < fireN; i++) {
                double f = r.nextDouble();
                Vec3 pos = nozzle.subtract(fwd.scale(flame * f));
                float s0 = (0.8f + sc * 0.32f) * (1.05f - 0.55f * (float) f) * (0.8f + r.nextFloat() * 0.35f) * (0.5f + 0.5f * k);
                add(T_FIRE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.06, pos.y + r.nextGaussian() * 0.06, pos.z + r.nextGaussian() * 0.06)
                        .vel(-fwd.x * 0.1, -fwd.y * 0.1, -fwd.z * 0.1).phys(0.8f, 0f)
                        .size(s0, s0 * 0.35f).life(2 + r.nextInt(2), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 20f);
            }
            // bright core glow, flickers
            float gs = (3.2f + sc * 1.1f) * (0.85f + r.nextFloat() * 0.3f) * (0.5f + 0.5f * k);
            add(T_GLOW, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs, gs * 1.3f).life(2, 0)
                    .tint(1f, 0.82f, 0.45f, 0.95f).env(0f, 1.0f);
            add(T_ORANGE, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs * 2.2f, gs * 2.6f).life(3, 0)
                    .tint(1f, 0.5f, 0.12f, 0.55f * k).env(0f, 1.0f);
        }

        // --- near the pad: extra ground-hugging billows (the big white cloud in the reference)
        double h = nozzle.y - tr.pad.y;
        if (age < 34 && h < 9.0) {
            int n = 2 + (int) (2 * (1.0 - h / 9.0));
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double sp = 0.2 + r.nextDouble() * 0.35;
                float g = 0.6f + r.nextFloat() * 0.22f;
                float s0 = 1.4f + sc * 0.3f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(tr.pad.x + r.nextGaussian() * 0.6, tr.pad.y + 0.5, tr.pad.z + r.nextGaussian() * 0.6)
                        .vel(Math.cos(a) * sp, 0.01 + r.nextDouble() * 0.04, Math.sin(a) * sp).phys(0.92f, 0.001f)
                        .size(s0, s0 * 4.2f).life(90 + r.nextInt(60), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g * 1.03f, 0.75f)
                        .heat(0.7f * (1f - (float) (h / 9.0)), 0.25f);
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
                float s0 = (1.3f + c.power * 0.28f) * (0.7f + r.nextFloat() * 0.6f);
                float g = 0.14f + r.nextFloat() * 0.12f;
                float hot = c.incendiary ? 0.55f : 0.3f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(c.at.x + Math.cos(a) * rad, c.at.y + 0.7, c.at.z + Math.sin(a) * rad)
                        .vel(r.nextGaussian() * 0.012, 0.06 + r.nextDouble() * 0.05, r.nextGaussian() * 0.012)
                        .phys(0.985f, 0.0004f).size(s0, s0 * (3.4f + r.nextFloat())).life(110 + r.nextInt(70), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g, g, g * 0.97f, 0.62f)
                        .heat(hot * fall + 0.05f, 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
            if (c.age < 90 && r.nextInt(3) == 0) { // licking flames at the base
                float s0 = 1.2f + c.power * 0.22f;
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
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1);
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
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * 0.92f;
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                quad(ps, hv, cam, cp, x, y, z, size, roll, false, u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.45f + 0.2f * h, 0.12f, a, 0xF000F0);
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
                float size = Mth.lerp(p.type == T_RING ? 1f - (1f - t) * (1f - t) : (float) Math.sqrt(Math.max(0f, t)), p.size0, p.size1);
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
                if (a < 0.01f) {
                    continue;
                }
                VertexConsumer vc = buf.getBuffer(RenderType.eyes(tex));
                quad(ps, vc, cam, cp, x, y, z, size, roll, flat, 0f, 0f, 1f, 1f, r, g, b, Math.min(a, 1f), 0xF000F0);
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
            RAMP[0] = 1f; RAMP[1] = Mth.lerp(k, 0.95f, 0.62f); RAMP[2] = Mth.lerp(k, 0.72f, 0.2f);
        } else if (t < 0.6f) {
            float k = (t - 0.2f) / 0.4f;
            RAMP[0] = Mth.lerp(k, 1f, 0.9f); RAMP[1] = Mth.lerp(k, 0.62f, 0.25f); RAMP[2] = Mth.lerp(k, 0.2f, 0.04f);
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
