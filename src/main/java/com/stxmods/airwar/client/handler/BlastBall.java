/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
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
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BlastBall {
    private static final int SIZE = 128;
    private static final int STAGES = 8;
    private static final int VARIANTS = 3;
    private static final double STAGE_STEP = 0.1;
    private static final DynamicTexture[] TEX = new DynamicTexture[24];
    private static final ResourceLocation[] LOC = new ResourceLocation[24];
    private static int baked;
    private static final List<Ball> BALLS;
    private static final double[][] RAMP;

    private BlastBall() {
    }

    public static boolean ready() {
        return baked >= TEX.length;
    }

    private static double fract(double x) {
        return x - Math.floor(x);
    }

    private static double smooth(double a, double b, double x) {
        double t = Mth.m_14008_((double)((x - a) / (b - a)), (double)0.0, (double)1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    private static double hash(double x, double y, double z) {
        x = BlastBall.fract(x * 0.3183099 + 0.1) * 17.0;
        y = BlastBall.fract(y * 0.3183099 + 0.2) * 17.0;
        z = BlastBall.fract(z * 0.3183099 + 0.3) * 17.0;
        return BlastBall.fract(x * y * z * (x + y + z));
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double noise(double x, double y, double z) {
        double ix = Math.floor(x);
        double iy = Math.floor(y);
        double iz = Math.floor(z);
        double fx = x - ix;
        double fy = y - iy;
        double fz = z - iz;
        fx = fx * fx * (3.0 - 2.0 * fx);
        fy = fy * fy * (3.0 - 2.0 * fy);
        fz = fz * fz * (3.0 - 2.0 * fz);
        return BlastBall.lerp(BlastBall.lerp(BlastBall.lerp(BlastBall.hash(ix, iy, iz), BlastBall.hash(ix + 1.0, iy, iz), fx), BlastBall.lerp(BlastBall.hash(ix, iy + 1.0, iz), BlastBall.hash(ix + 1.0, iy + 1.0, iz), fx), fy), BlastBall.lerp(BlastBall.lerp(BlastBall.hash(ix, iy, iz + 1.0), BlastBall.hash(ix + 1.0, iy, iz + 1.0), fx), BlastBall.lerp(BlastBall.hash(ix, iy + 1.0, iz + 1.0), BlastBall.hash(ix + 1.0, iy + 1.0, iz + 1.0), fx), fy), fz);
    }

    private static double fbm(double x, double y, double z) {
        double a = 0.5;
        double s = 0.0;
        for (int i = 0; i < 5; ++i) {
            s += a * BlastBall.noise(x, y, z);
            x = x * 2.03 + 1.7;
            y = y * 2.03 + 9.2;
            z = z * 2.03 + 3.1;
            a *= 0.5;
        }
        return s;
    }

    private static int pixel(double px, double py, double t, double seed) {
        double r2 = px * px + py * py;
        if (r2 > 1.0) {
            return 0;
        }
        double r = Math.sqrt(r2);
        double z = Math.sqrt(1.0 - r2);
        double s = seed * 40.0;
        double qx = px * 1.7 + s;
        double qy = py * 1.7 + s * 0.7 - t * 1.6;
        double qz = z * 1.7 + s * 1.3;
        double wx = BlastBall.fbm(qx + 3.1, qy + 3.1, qz + 3.1);
        double wy = BlastBall.fbm(qx + 7.7, qy + 7.7, qz + 7.7);
        double wz = BlastBall.fbm(qx + 11.3, qy + 11.3, qz + 11.3);
        double n = BlastBall.fbm(qx * 1.6 + wx * 1.5, qy * 1.6 + wy * 1.5 - t * 1.2, qz * 1.6 + wz * 1.5);
        double edge = 1.0 - BlastBall.smooth(0.6, 1.0, r + (n - 0.5) * 0.7);
        double core = Math.pow(Mth.m_14008_((double)z, (double)0.0, (double)1.0), 1.3);
        double heat = Mth.m_14008_((double)(core * (1.3 - 0.85 * t) + (n - 0.42) * 1.2 * (1.0 - 0.4 * t)), (double)0.0, (double)1.5);
        double[] c = new double[]{RAMP[0][0], RAMP[0][1], RAMP[0][2]};
        double[] ks = new double[]{BlastBall.smooth(0.12, 0.4, heat), BlastBall.smooth(0.35, 0.65, heat), BlastBall.smooth(0.6, 0.95, heat), BlastBall.smooth(0.9, 1.3, heat)};
        for (int i = 0; i < 4; ++i) {
            c[0] = BlastBall.lerp(c[0], RAMP[i + 1][0], ks[i]);
            c[1] = BlastBall.lerp(c[1], RAMP[i + 1][1], ks[i]);
            c[2] = BlastBall.lerp(c[2], RAMP[i + 1][2], ks[i]);
        }
        double a = edge * (0.55 + 0.45 * BlastBall.smooth(0.05, 0.3, heat));
        int ri = (int)Mth.m_14008_((double)(c[0] * 255.0), (double)0.0, (double)255.0);
        int gi = (int)Mth.m_14008_((double)(c[1] * 255.0), (double)0.0, (double)255.0);
        int bi = (int)Mth.m_14008_((double)(c[2] * 255.0), (double)0.0, (double)255.0);
        int ai = (int)Mth.m_14008_((double)(a * 255.0), (double)0.0, (double)255.0);
        return ai << 24 | bi << 16 | gi << 8 | ri;
    }

    private static void bakeNext() {
        if (baked >= TEX.length) {
            return;
        }
        int idx = baked;
        int variant = idx / 8;
        int stage = idx % 8;
        double t = (double)stage * 0.1;
        double seed = 0.13 + 0.31 * (double)variant;
        try {
            NativeImage img = new NativeImage(128, 128, false);
            for (int y = 0; y < 128; ++y) {
                double py = 1.0 - 2.0 * ((double)y + 0.5) / 128.0;
                for (int x = 0; x < 128; ++x) {
                    double px = 2.0 * ((double)x + 0.5) / 128.0 - 1.0;
                    img.m_84988_(x, y, BlastBall.pixel(px, py, t, seed));
                }
            }
            DynamicTexture tex = new DynamicTexture(img);
            tex.m_117960_(true, false);
            ResourceLocation loc = new ResourceLocation("airwar", "dyn/fireball_" + variant + "_" + stage);
            Minecraft.m_91087_().m_91097_().m_118495_(loc, (AbstractTexture)tex);
            BlastBall.TEX[idx] = tex;
            BlastBall.LOC[idx] = loc;
        }
        catch (Throwable e) {
            System.err.println("[AirWar] fire ball bake failed: " + String.valueOf(e));
        }
        ++baked;
    }

    public static void spawn(double x, double y, double z, float radius, int life, int delay, double vy, float bright, float seed) {
        if (!BlastBall.ready() || BALLS.size() > 24) {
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
        b.variant = Mth.m_14045_((int)((int)(seed * 3.0f)), (int)0, (int)2);
        b.roll = seed * 360.0f;
        b.spinRate = (seed - 0.5f) * 30.0f;
        BALLS.add(b);
    }

    public static void tick() {
        if (Minecraft.m_91087_().f_91073_ != null) {
            BlastBall.bakeNext();
        }
        Iterator<Ball> it = BALLS.iterator();
        while (it.hasNext()) {
            Ball b = it.next();
            if (b.delay > 0) {
                --b.delay;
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
        x = Mth.m_14036_((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    public static void render(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, float pt) {
        if (BALLS.isEmpty() || !BlastBall.ready()) {
            return;
        }
        for (Ball b : BALLS) {
            if (b.delay > 0) continue;
            float t = ((float)b.age + pt) / (float)b.life;
            float grow = 1.0f - (float)Math.pow(1.0f - Math.min(1.0f, t / 0.2f), 3.0);
            float size = b.radius * (0.3f + 0.7f * grow) * (1.0f + 0.2f * t);
            float alpha = BlastBall.sm(t / 0.03f) * (1.0f - BlastBall.sm((t - 0.6f) / 0.4f)) * b.bright;
            double dx = b.x - cp.f_82479_;
            double dy = b.y - cp.f_82480_;
            double dz = b.z - cp.f_82481_;
            float dd = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            if ((alpha *= 0.2f + 0.8f * BlastBall.sm((dd - size * 0.3f) / Math.max(size * 0.7f, 0.5f))) < 0.01f) continue;
            float f = Math.min(7.0f, t / 0.1f);
            int s0 = (int)f;
            float k = f - (float)s0;
            int s1 = Math.min(7, s0 + 1);
            float roll = b.roll + b.spinRate * t;
            BlastBall.draw(ps, buf, cam, cp, b, b.variant * 8 + s0, size, roll, Math.min(1.0f, alpha));
            if (s1 == s0 || !(k > 0.02f)) continue;
            BlastBall.draw(ps, buf, cam, cp, b, b.variant * 8 + s1, size, roll, Math.min(1.0f, alpha * k));
        }
        buf.m_109911_();
    }

    private static void draw(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, Ball b, int idx, float size, float roll, float a) {
        if (LOC[idx] == null) {
            return;
        }
        VertexConsumer vc = buf.m_6299_(RenderType.m_234338_((ResourceLocation)LOC[idx]));
        ps.m_85836_();
        ps.m_85837_(b.x - cp.f_82479_, b.y - cp.f_82480_, b.z - cp.f_82481_);
        ps.m_252781_(cam.m_253121_());
        ps.m_252781_(Axis.f_252403_.m_252977_(roll));
        ps.m_85841_(size, size, size);
        PoseStack.Pose pose = ps.m_85850_();
        int L = 0xF000F0;
        vc.m_252986_(pose.m_252922_(), 1.0f, -1.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_7421_(1.0f, 1.0f).m_86008_(OverlayTexture.f_118083_).m_85969_(L).m_252939_(pose.m_252943_(), 0.0f, 0.0f, 1.0f).m_5752_();
        vc.m_252986_(pose.m_252922_(), 1.0f, 1.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_7421_(1.0f, 0.0f).m_86008_(OverlayTexture.f_118083_).m_85969_(L).m_252939_(pose.m_252943_(), 0.0f, 0.0f, 1.0f).m_5752_();
        vc.m_252986_(pose.m_252922_(), -1.0f, 1.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_7421_(0.0f, 0.0f).m_86008_(OverlayTexture.f_118083_).m_85969_(L).m_252939_(pose.m_252943_(), 0.0f, 0.0f, 1.0f).m_5752_();
        vc.m_252986_(pose.m_252922_(), -1.0f, -1.0f, 0.0f).m_85950_(1.0f, 1.0f, 1.0f, a).m_7421_(0.0f, 1.0f).m_86008_(OverlayTexture.f_118083_).m_85969_(L).m_252939_(pose.m_252943_(), 0.0f, 0.0f, 1.0f).m_5752_();
        ps.m_85849_();
        buf.m_109912_(RenderType.m_234338_((ResourceLocation)LOC[idx]));
    }

    static {
        BALLS = new ArrayList<Ball>();
        RAMP = new double[][]{{0.07, 0.04, 0.03}, {0.75, 0.12, 0.02}, {1.0, 0.48, 0.08}, {1.0, 0.86, 0.45}, {1.0, 0.98, 0.92}};
    }

    private static final class Ball {
        double x;
        double y;
        double z;
        double vy;
        float radius;
        float bright;
        float roll;
        float spinRate;
        int variant;
        int life;
        int age;
        int delay;

        private Ball() {
        }
    }
}

