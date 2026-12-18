/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Procedural turbulent fire ball (own algorithm: domain-warped 3D fbm noise on a fake sphere).
 * The ball is baked once, a texture per heat stage (white-yellow -> orange -> red, soot at the rim), one per tick
 * after the world is loaded, and drawn as camera-facing sprites that cross-fade between the stages.
 */
public final class BlastBall {
    private static final int SIZE = 128;
    private static final int STAGES = 8;
    private static final int VARIANTS = 3;
    private static final double STAGE_STEP = 0.1;
    private static final DynamicTexture[] TEX = new DynamicTexture[STAGES * VARIANTS];
    private static final ResourceLocation[] LOC = new ResourceLocation[STAGES * VARIANTS];
    private static int baked;
    private static final List<Ball> BALLS = new ArrayList<>();

    private BlastBall() {
    }

    private static final class Ball {
        double x, y, z, vy;
        float radius, bright, roll, spinRate;
        int variant, life, age, delay;
    }

    public static boolean ready() {
        return baked >= TEX.length;
    }

    // ------------------------------------------------------------------ noise (port of the prototype)

    private static double fract(double x) {
        return x - Math.floor(x);
    }

    private static double smooth(double a, double b, double x) {
        double t = Mth.clamp((x - a) / (b - a), 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    private static double hash(double x, double y, double z) {
        x = fract(x * 0.3183099 + 0.1) * 17.0;
        y = fract(y * 0.3183099 + 0.2) * 17.0;
        z = fract(z * 0.3183099 + 0.3) * 17.0;
        return fract(x * y * z * (x + y + z));
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double noise(double x, double y, double z) {
        double ix = Math.floor(x), iy = Math.floor(y), iz = Math.floor(z);
        double fx = x - ix, fy = y - iy, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        return lerp(
                lerp(lerp(hash(ix, iy, iz), hash(ix + 1, iy, iz), fx), lerp(hash(ix, iy + 1, iz), hash(ix + 1, iy + 1, iz), fx), fy),
                lerp(lerp(hash(ix, iy, iz + 1), hash(ix + 1, iy, iz + 1), fx), lerp(hash(ix, iy + 1, iz + 1), hash(ix + 1, iy + 1, iz + 1), fx), fy),
                fz);
    }

    private static double fbm(double x, double y, double z) {
        double a = 0.5, s = 0.0;
        for (int i = 0; i < 5; i++) {
            s += a * noise(x, y, z);
            x = x * 2.03 + 1.7;
            y = y * 2.03 + 9.2;
            z = z * 2.03 + 3.1;
            a *= 0.5;
        }
        return s;
    }

    private static final double[][] RAMP = {
            {0.07, 0.04, 0.03},   // soot
            {0.75, 0.12, 0.02},   // deep red
            {1.00, 0.48, 0.08},   // orange
            {1.00, 0.86, 0.45},   // yellow
            {1.00, 0.98, 0.92}    // white hot
    };

    /** One pixel of the fire ball (px, py in -1..1) as ABGR. */
    private static int pixel(double px, double py, double t, double seed) {
        double r2 = px * px + py * py;
        if (r2 > 1.0) {
            return 0;
        }
        double r = Math.sqrt(r2);
        double z = Math.sqrt(1.0 - r2);
        double s = seed * 40.0;
        double qx = px * 1.7 + s, qy = py * 1.7 + s * 0.7 - t * 1.6, qz = z * 1.7 + s * 1.3;
        double wx = fbm(qx + 3.1, qy + 3.1, qz + 3.1);
        double wy = fbm(qx + 7.7, qy + 7.7, qz + 7.7);
        double wz = fbm(qx + 11.3, qy + 11.3, qz + 11.3);
        double n = fbm(qx * 1.6 + wx * 1.5, qy * 1.6 + wy * 1.5 - t * 1.2, qz * 1.6 + wz * 1.5);
        double edge = 1.0 - smooth(0.6, 1.0, r + (n - 0.5) * 0.7);
        double core = Math.pow(Mth.clamp(z, 0.0, 1.0), 1.3);
        double heat = Mth.clamp(core * (1.30 - 0.85 * t) + (n - 0.42) * 1.2 * (1.0 - 0.4 * t), 0.0, 1.5);
        double[] c = {RAMP[0][0], RAMP[0][1], RAMP[0][2]};
        double[] ks = {smooth(0.12, 0.4, heat), smooth(0.35, 0.65, heat), smooth(0.6, 0.95, heat), smooth(0.9, 1.3, heat)};
        for (int i = 0; i < 4; i++) {
            c[0] = lerp(c[0], RAMP[i + 1][0], ks[i]);
            c[1] = lerp(c[1], RAMP[i + 1][1], ks[i]);
            c[2] = lerp(c[2], RAMP[i + 1][2], ks[i]);
        }
        double a = edge * (0.55 + 0.45 * smooth(0.05, 0.3, heat));
        int ri = (int) Mth.clamp(c[0] * 255.0, 0.0, 255.0);
        int gi = (int) Mth.clamp(c[1] * 255.0, 0.0, 255.0);
        int bi = (int) Mth.clamp(c[2] * 255.0, 0.0, 255.0);
        int ai = (int) Mth.clamp(a * 255.0, 0.0, 255.0);
        return (ai << 24) | (bi << 16) | (gi << 8) | ri;
    }

    /** Bakes one texture per call (so there is no hitch). */
    private static void bakeNext() {
        if (baked >= TEX.length) {
            return;
        }
        int idx = baked;
        int variant = idx / STAGES;
        int stage = idx % STAGES;
        double t = stage * STAGE_STEP;
        double seed = 0.13 + 0.31 * variant;
        try {
            NativeImage img = new NativeImage(SIZE, SIZE, false);
            for (int y = 0; y < SIZE; y++) {
                double py = 1.0 - 2.0 * (y + 0.5) / SIZE;
                for (int x = 0; x < SIZE; x++) {
                    double px = 2.0 * (x + 0.5) / SIZE - 1.0;
                    img.setPixelRGBA(x, y, pixel(px, py, t, seed));
                }
            }
            DynamicTexture tex = new DynamicTexture(img);
            tex.setFilter(true, false);
            ResourceLocation loc = new ResourceLocation("airwar", "dyn/fireball_" + variant + "_" + stage);
            Minecraft.getInstance().getTextureManager().register(loc, tex);
            TEX[idx] = tex;
            LOC[idx] = loc;
        } catch (Throwable e) {
            System.err.println("[AirWar] fire ball bake failed: " + e);
        }
        baked++;
    }

    // ------------------------------------------------------------------ balls

    /** A fire ball at (x, y, z). delay in ticks, vy = rise speed per tick (it slows down). */
    public static void spawn(double x, double y, double z, float radius, int life, int delay, double vy, float bright, float seed) {
        if (!ready() || BALLS.size() > 24) {
            return;
        }
        Ball b = new Ball();
        b.x = x;
        b.y = y;
        b.z = z;
        b.vy = vy;
        b.radius = radius;
        b.life = Math.max(2, life);
        b.delay = delay;
        b.bright = bright;
        b.variant = Mth.clamp((int) (seed * VARIANTS), 0, VARIANTS - 1);
        b.roll = seed * 360f;
        b.spinRate = (seed - 0.5f) * 30f;
        BALLS.add(b);
    }

    public static void tick() {
        if (Minecraft.getInstance().level != null) {
            bakeNext();
        }
        Iterator<Ball> it = BALLS.iterator();
        while (it.hasNext()) {
            Ball b = it.next();
            if (b.delay > 0) {
                b.delay--;
                continue;
            }
            if (++b.age >= b.life) {
                it.remove();
                continue;
            }
            b.y += b.vy;
            b.vy *= 0.94;
        }
    }

    public static void clear() {
        BALLS.clear();
    }

    private static float sm(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    public static void render(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, float pt) {
        if (BALLS.isEmpty() || !ready()) {
            return;
        }
        for (Ball b : BALLS) {
            if (b.delay > 0) {
                continue;
            }
            float t = (b.age + pt) / b.life;
            float grow = 1f - (float) Math.pow(1f - Math.min(1f, t / 0.2f), 3);
            float size = b.radius * (0.3f + 0.7f * grow) * (1f + 0.2f * t);
            float alpha = sm(t / 0.03f) * (1f - sm((t - 0.6f) / 0.4f)) * b.bright;
            double dx = b.x - cp.x, dy = b.y - cp.y, dz = b.z - cp.z;
            float dd = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            alpha *= 0.2f + 0.8f * sm((dd - size * 0.3f) / Math.max(size * 0.7f, 0.5f));
            if (alpha < 0.01f) {
                continue;
            }
            float f = Math.min(STAGES - 1f, t / (float) STAGE_STEP);
            int s0 = (int) f;
            float k = f - s0;
            int s1 = Math.min(STAGES - 1, s0 + 1);
            float roll = b.roll + b.spinRate * t;
            draw(ps, buf, cam, cp, b, b.variant * STAGES + s0, size, roll, Math.min(1f, alpha));
            if (s1 != s0 && k > 0.02f) {
                draw(ps, buf, cam, cp, b, b.variant * STAGES + s1, size, roll, Math.min(1f, alpha * k));
            }
        }
        buf.endBatch();
    }

    private static void draw(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, Ball b, int idx, float size, float roll, float a) {
        if (LOC[idx] == null) {
            return;
        }
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(LOC[idx]));
        ps.pushPose();
        ps.translate(b.x - cp.x, b.y - cp.y, b.z - cp.z);
        ps.mulPose(cam.rotation());
        ps.mulPose(Axis.ZP.rotationDegrees(roll));
        ps.scale(size, size, size);
        PoseStack.Pose pose = ps.last();
        int L = 0xF000F0;
        vc.vertex(pose.pose(), 1f, -1f, 0f).color(1f, 1f, 1f, a).uv(1f, 1f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(L).normal(pose.normal(), 0f, 0f, 1f).endVertex();
        vc.vertex(pose.pose(), 1f, 1f, 0f).color(1f, 1f, 1f, a).uv(1f, 0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(L).normal(pose.normal(), 0f, 0f, 1f).endVertex();
        vc.vertex(pose.pose(), -1f, 1f, 0f).color(1f, 1f, 1f, a).uv(0f, 0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(L).normal(pose.normal(), 0f, 0f, 1f).endVertex();
        vc.vertex(pose.pose(), -1f, -1f, 0f).color(1f, 1f, 1f, a).uv(0f, 1f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(L).normal(pose.normal(), 0f, 0f, 1f).endVertex();
        ps.popPose();
        buf.endBatch(RenderType.entityTranslucentEmissive(LOC[idx]));
    }
}
