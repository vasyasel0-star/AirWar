/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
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
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Explosion effect (NeoForge 1.21.1) - same look as the Forge 1.20.1 version:
 *  1) a bright, round (spherical) flash / fireball that sits on the ground and does not spread sideways;
 *  2) the ball cools down and rises as a brown-grey smoke cap (detached, with a gap above the ground);
 *  3) a low dust skirt with a limited radius around the base.
 * Only camera-facing sprites are used, there are no ground-flat discs or rings.
 */
public final class BlastFx {
    private static final ResourceLocation SMOKE = tex("smoke_atlas");
    private static final ResourceLocation GLOW = tex("glow_soft");
    private static final ResourceLocation ORANGE = tex("glow_orange");
    private static final ResourceLocation FLASH = tex("flash");
    private static final ResourceLocation[] FIRE = {tex("fire_0"), tex("fire_1"), tex("fire_2"), tex("fire_3")};

    private static final int T_SMOKE = 0, T_FIRE = 1, T_GLOW = 2, T_ORANGE = 3, T_FLASH = 4;

    private static final int MAX_PARTICLES = 4500;
    /** Effects are visible from this far (blocks). */
    private static final double MAX_DRAW_DIST = 1500.0;
    private static final List<Pt> PARTS = new ArrayList<>();
    private static final List<Column> COLUMNS = new ArrayList<>();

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
        final int end;
        int age;

        Column(Vec3 at, float power, int end) {
            this.at = at;
            this.power = power;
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
        // level of detail: far away -> fewer particles, but the flash and the cloud always stay
        float lod = (float) Mth.clamp(1.25 - dist / 420.0, 0.35, 1.0);
        float dc = (float) (dist * 0.005);

        // radius of the fireball (blocks) and its centre: a SPHERE resting on the ground
        float R = 1.8f + P * 0.5f;
        double cy = at.y + R * 0.75;

        // 1) round flash: white-yellow core + soft orange halo (all camera-facing, so they always read as a ball)
        add(T_FLASH, 0).at(at.x, cy, at.z).size(R * 1.15f + dc, R * 1.7f + dc).life(8, 0)
                .tint(1f, 0.92f, 0.66f, 0.95f).env(0.02f, 1.6f);
        add(T_GLOW, 0).at(at.x, cy, at.z).size(R * 1.5f, R * 2.3f).life(16, 0)
                .tint(1f, 0.64f, 0.22f, 0.55f).env(0.04f, 1.4f);
        add(T_ORANGE, 0).at(at.x, cy + R * 0.1, at.z).size(R * 1.7f, R * 2.5f).life(32, 0)
                .tint(1f, 0.42f, 0.09f, 0.28f).env(0.06f, 1.5f);

        // 2) the fireball itself: boiling fire filling a sphere, short-lived
        int fireN = (int) Mth.clamp((30 + P * 5) * lod, 16, 80);
        for (int i = 0; i < fireN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize();
            double rad = R * 0.7 * Math.cbrt(r.nextDouble());
            float s0 = R * (0.32f + r.nextFloat() * 0.2f);
            double px = at.x + d.x * rad, py = Math.max(at.y + 0.3, cy + d.y * rad), pz = at.z + d.z * rad;
            float sp = 0.02f + R * 0.012f;
            add(T_FIRE, r.nextInt(4)).at(px, py, pz)
                    .vel(d.x * sp, d.y * sp + 0.02, d.z * sp).phys(0.9f, 0.003f)
                    .size(s0, s0 * 1.35f).life(12 + r.nextInt(10), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 8f).tint(1f, 1f, 1f, 1f);
        }

        // 3) smoke cap: puffs start inside the ball, glow orange, and rise to a round cloud above it
        float Rc = R * 0.9f;                       // radius of the cap
        float Hc = R * 0.8f + Rc * 1.4f;           // height of the cap centre above the ground (gap under it, like in the video)
        int capN = (int) Mth.clamp((46 + P * 6) * lod, 24, 90);
        for (int i = 0; i < capN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.8, r.nextGaussian()).normalize();
            double rr = Rc * (0.35 + 0.65 * Math.cbrt(r.nextDouble()));
            double tx = at.x + d.x * rr, tz = at.z + d.z * rr;
            double ty = at.y + Hc + d.y * rr * 0.75;
            float s0 = (1.0f + R * 0.2f) * (0.7f + r.nextFloat() * 0.5f);
            float g = 0.42f + r.nextFloat() * 0.18f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + d.x * R * 0.3, cy + d.y * R * 0.3, at.z + d.z * R * 0.3)
                    .to(tx, ty, tz, 30 + r.nextInt(14))
                    .vel(0, 0.01, 0).phys(0.97f, 0.0006f)
                    .size(s0, s0 * 1.6f).life(150 + r.nextInt(80), 2 + r.nextInt(7))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 1.6f).tint(g * 1.04f, g * 0.96f, g * 0.84f, 0.82f)
                    .heat(0.9f, 0.18f);
            p.light = sampleLight(lv, tx, ty, tz);
        }
        // thin, faint stem under the cap (big warheads only)
        if (!wreck && P >= 2.2f) {
            int stemN = (int) Mth.clamp((12 + P * 2) * lod, 8, 28);
            for (int i = 0; i < stemN; i++) {
                double f = 0.08 + 0.8 * r.nextDouble();
                double rx = r.nextGaussian() * R * 0.1, rz = r.nextGaussian() * R * 0.1;
                float s0 = (0.6f + R * 0.1f) * (0.7f + r.nextFloat() * 0.5f);
                float g = 0.5f + r.nextFloat() * 0.12f;
                double ty = at.y + 0.8 + Hc * f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + rx * 0.4, at.y + 0.8, at.z + rz * 0.4)
                        .to(at.x + rx, ty, at.z + rz, 24 + r.nextInt(12))
                        .vel(0, 0.008, 0).phys(0.97f, 0.0006f)
                        .size(s0, s0 * 1.5f).life(110 + r.nextInt(50), r.nextInt(6))
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g * 1.04f, g * 0.96f, g * 0.86f, 0.4f)
                        .heat(0.5f, 0.15f);
                p.light = sampleLight(lv, at.x + rx, ty, at.z + rz);
            }
        }

        // 4) low dust skirt: a brown ring that stops at about 2.3 fireball radii
        int ringN = (int) Mth.clamp((22 + P * 4) * lod, 10, 56);
        float drag = 0.9f;
        double reach = R * 2.3;
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = reach * (1.0 - drag) * (0.5 + 0.5 * r.nextDouble());
            float s0 = 0.9f + R * 0.14f;
            float g = 0.55f + r.nextFloat() * 0.14f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + Math.cos(a) * 0.8, at.y + 0.5 + r.nextDouble() * R * 0.15, at.z + Math.sin(a) * 0.8)
                    .vel(Math.cos(a) * sp, 0.01 + r.nextDouble() * 0.015, Math.sin(a) * sp).phys(drag, 0.0008f)
                    .size(s0, s0 * 2.4f).life(90 + r.nextInt(60), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g, g * 0.86f, g * 0.68f, 0.62f)
                    .heat(0.3f, 0.2f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }

        // 5) only burning targets keep a small smoke plume afterwards
        if (incendiary && !wreck) {
            COLUMNS.add(new Column(at, Math.min(P, 4f), 160));
        }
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
        Iterator<Column> ci = COLUMNS.iterator();
        while (ci.hasNext()) {
            Column c = ci.next();
            if (++c.age > c.end) {
                ci.remove();
                continue;
            }
            float fall = 1f - (float) c.age / c.end;
            int n = Math.random() < (0.35 + 0.65 * fall) * (c.power > 3.5f ? 1.0 : 0.7) ? 1 : 0;
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double rad = r.nextDouble() * (0.5 + c.power * 0.25);
                float s0 = (0.9f + c.power * 0.16f) * (0.7f + r.nextFloat() * 0.6f);
                float g = 0.45f + r.nextFloat() * 0.14f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(c.at.x + Math.cos(a) * rad, c.at.y + 0.7, c.at.z + Math.sin(a) * rad)
                        .vel(r.nextGaussian() * 0.012, 0.06 + r.nextDouble() * 0.05, r.nextGaussian() * 0.012)
                        .phys(0.985f, 0.0004f).size(s0, s0 * (2.6f + r.nextFloat() * 0.8f)).life(110 + r.nextInt(70), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g * 1.04f, g * 0.96f, g * 0.84f, 0.6f)
                        .heat(0.45f * fall + 0.05f, 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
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
    }

    // ------------------------------------------------------------------ render

    /** Far away the sprites are enlarged (up to x2 at 1000 blocks) so a distant cloud stays readable. */
    private static float farK(Pt p) {
        float d = (float) Math.sqrt(p.camDist);
        return 1f + Mth.clamp((d - 250f) / 750f, 0f, 1f);
    }

    public static void render(RenderLevelStageEvent ev) {
        if (ev.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PARTS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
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
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                quad(ps, vc, cam, cp, x, y, z, size, roll, u0, v0, u0 + 0.5f, v0 + 0.5f, p.r, p.g, p.b, a, p.light);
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
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                quad(ps, hv, cam, cp, x, y, z, size, roll, u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.36f + 0.16f * h, 0.08f, a, 0xF000F0);
                any = true;
            }
            if (any) {
                buf.endBatch(hrt);
            }
        }

        // pass 3: additive fire, glows and the flash
        if (!addv.isEmpty()) {
            addv.sort((a, b) -> Integer.compare(a.type * 8 + a.variant, b.type * 8 + b.variant));
            for (Pt p : addv) {
                float t = (p.age + pt) / p.life;
                float size = Mth.lerp((float) Math.sqrt(Math.max(0f, t)), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                float r, g, b, a;
                ResourceLocation tex;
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
                    default -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = FLASH;
                    }
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH) {
                    // push the additive colour from yellow towards orange (several layers add up and clip to yellow)
                    g *= 0.88f;
                    b *= 0.68f;
                    // when the camera is inside / right next to a glow sprite, do not wash the whole screen out
                    float dd = (float) Math.sqrt(p.camDist);
                    a *= 0.15f + 0.85f * smooth((dd - size * 0.2f) / Math.max(size * 0.7f, 0.5f));
                }
                if (a < 0.01f) {
                    continue;
                }
                VertexConsumer vc = buf.getBuffer(RenderType.eyes(tex));
                quad(ps, vc, cam, cp, x, y, z, size, roll, 0f, 0f, 1f, 1f, r, g, b, Math.min(a, 1f), 0xF000F0);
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
                             float u0, float v0, float u1, float v1, float r, float g, float b, float a, int light) {
        ps.pushPose();
        ps.translate(x - cp.x, y - cp.y, z - cp.z);
        ps.mulPose(cam.rotation());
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
        vc.addVertex(pose, x, y, 0.0f).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0.0f, 0.0f, 1.0f);
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/" + name + ".png");
    }
}
