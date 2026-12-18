/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.handler.BlastBall;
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
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class BlastFx {
    private static final ResourceLocation SMOKE = BlastFx.tex("smoke_atlas");
    private static final ResourceLocation GLOW = BlastFx.tex("glow_soft");
    private static final ResourceLocation ORANGE = BlastFx.tex("glow_orange");
    private static final ResourceLocation RING = BlastFx.tex("ring");
    private static final ResourceLocation FLASH = BlastFx.tex("flash_a");
    private static final ResourceLocation[] FIRE = new ResourceLocation[]{BlastFx.tex("fire_a0"), BlastFx.tex("fire_a1"), BlastFx.tex("fire_a2"), BlastFx.tex("fire_a3")};
    private static final ResourceLocation GLOW_ADD = BlastFx.tex("blast_glow");
    private static final ResourceLocation FLASH_ADD = BlastFx.tex("blast_core");
    private static final ResourceLocation SPHERE = BlastFx.tex("blast_sphere");
    private static final ResourceLocation[] FIRE_ADD = new ResourceLocation[]{BlastFx.tex("fire_a0"), BlastFx.tex("fire_a1"), BlastFx.tex("fire_a2"), BlastFx.tex("fire_a3")};
    private static final int T_SMOKE = 0;
    private static final int T_FIRE = 1;
    private static final int T_GLOW = 2;
    private static final int T_ORANGE = 3;
    private static final int T_GROUND = 4;
    private static final int T_RING = 5;
    private static final int T_FLASH = 6;
    private static final int T_BLOOM = 7;
    private static final int T_CORE = 8;
    private static final int T_EMBER = 9;
    private static final int T_SPHERE = 10;
    private static final float LAUNCH_SMOKE_MIN = 0.9f;
    private static final float LAUNCH_SMOKE_MAX = 1.0f;
    private static final float BLAST_SMOKE_MIN = 0.64f;
    private static final float BLAST_SMOKE_MAX = 0.78f;
    private static final float COLUMN_SMOKE_MIN = 0.5f;
    private static final float COLUMN_SMOKE_MAX = 0.62f;
    private static final float ORANGE_V1 = 1.0f;
    private static final int MAX_PARTICLES = 4500;
    private static final double MAX_DRAW_DIST = 2500.0;
    private static final List<Pt> PARTS = new ArrayList<Pt>();
    private static final List<Column> COLUMNS = new ArrayList<Column>();
    private static final Map<Integer, Track> TRACKS = new HashMap<Integer, Track>();
    private static final float[] RAMP = new float[3];

    private BlastFx() {
    }

    private static Pt add(int type, int variant) {
        Pt p = new Pt();
        p.type = type;
        p.variant = variant;
        if (PARTS.size() >= 4500) {
            PARTS.remove(0);
        }
        PARTS.add(p);
        return p;
    }

    private static int sampleLight(ClientLevel lv, double x, double y, double z) {
        try {
            return LevelRenderer.m_109541_((BlockAndTintGetter)lv, (BlockPos)BlockPos.m_274561_((double)x, (double)y, (double)z));
        }
        catch (Throwable t) {
            return 0xF000F0;
        }
    }

    public static void explosion(Vec3 at, float power, boolean incendiary, boolean wreck, RandomSource r) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel lv = mc.f_91073_;
        if (lv == null || mc.f_91074_ == null) {
            return;
        }
        double dist = mc.f_91074_.m_20182_().m_82554_(at);
        if (dist > 2500.0) {
            return;
        }
        float P = Mth.m_14036_((float)(wreck ? Math.max(power, 4.5f) : power), (float)0.8f, (float)12.0f);
        float lod = (float)Mth.m_14008_((double)(1.25 - dist / 420.0), (double)0.35, (double)1.0);
        float dc = (float)(dist * 0.005);
        float R = 1.8f + P * 0.5f;
        double cy = at.f_82480_ + (double)R * 0.6;
        float Rb = R * 1.2f;
        boolean sh = BlastShader.available();
        double bcy = at.f_82480_ + (double)Rb * 0.4;
        BlastFx.add(8, 0).at(at.f_82479_, bcy, at.f_82481_).size(R * 0.7f + dc, R * 1.1f + dc).life(22, 0).tint(1.0f, 0.98f, 0.88f, 1.0f).env(0.015f, 1.15f);
        BlastFx.add(7, 0).at(at.f_82479_, bcy, at.f_82481_).size(R * 1.6f + dc * 2.0f, R * 2.0f + dc * 2.0f).life(40, 0).tint(1.0f, 0.86f, 0.55f, 0.5f).env(0.03f, 1.2f);
        BlastFx.add(10, 1).at(at.f_82479_, bcy, at.f_82481_).vel(0.0, 0.015, 0.0).size(Rb * 4.0f + dc * 3.0f, 0.0f).life(64, 0).tint(1.0f, 0.70f, 0.55f, 0.12f);
        BlastFx.add(10, 1).at(at.f_82479_, bcy, at.f_82481_).vel(0.0, 0.015, 0.0).size(Rb * 2.5f + dc * 2.0f, 0.0f).life(70, 0).tint(1.0f, 0.78f, 0.45f, sh ? 0.16f : 0.60f);
        BlastFx.add(10, 1).at(at.f_82479_, bcy, at.f_82481_).vel(0.0, 0.015, 0.0).size(Rb * 1.7f + dc, 0.0f).life(66, 0).tint(1.0f, 0.95f, 0.62f, sh ? 0.0f : 0.95f);
        BlastFx.add(10, 0).at(at.f_82479_, bcy, at.f_82481_).vel(0.0, 0.015, 0.0).size(Rb * 1.0f + dc * 0.6f, 0.0f).life(60, 0).tint(1.0f, 1.0f, 0.96f, sh ? 0.0f : 1.0f);
        BlastFx.add(7, 0).at(at.f_82479_, at.f_82480_ + 0.4, at.f_82481_).size(Rb * 2.6f, Rb * 3.2f).life(72, 0).tint(1.0f, 0.62f, 0.18f, 0.45f).env(0.05f, 1.0f);
        int sparkN = (int)Mth.m_14036_((float)((34.0f + P * 6.0f) * lod), (float)18.0f, (float)90.0f);
        for (int i = 0; i < sparkN; ++i) {
            double az = r.m_188500_() * Math.PI * 2.0;
            double elev = Math.toRadians(25.0 + r.m_188500_() * 60.0);
            double sp = (0.3 + r.m_188500_() * 0.6) * (0.7 + (double)R * 0.08);
            double hz = Math.cos(elev) * sp;
            BlastFx.add(7, 0).at(at.f_82479_, bcy, at.f_82481_).vel(Math.cos(az) * hz, Math.sin(elev) * sp, Math.sin(az) * hz).phys(0.965f, -0.02f).size(0.3f + R * 0.03f, 0.15f).life(24 + r.m_188503_(36), r.m_188503_(4)).tint(1.0f, 0.9f, 0.62f, 1.0f).env(0.01f, 0.7f);
        }
        int smokeDelay = 28 + r.m_188503_(6);
        float Rc = R * 1.4f;
        float Hc = R * 2.7f;
        int capN = (int)Mth.m_14036_((float)((70.0f + P * 8.0f) * lod), (float)36.0f, (float)150.0f);
        for (int i = 0; i < capN; ++i) {
            Vec3 d = new Vec3(r.m_188583_(), r.m_188583_() * 0.6, r.m_188583_()).m_82541_();
            double rr = (double)Rc * (0.25 + 0.75 * Math.cbrt(r.m_188500_()));
            double tx = at.f_82479_ + d.f_82479_ * rr;
            double tz = at.f_82481_ + d.f_82481_ * rr;
            double ty = at.f_82480_ + (double)Hc + d.f_82480_ * rr * 0.75;
            float s0 = Rc * (0.3f + r.m_188501_() * 0.18f);
            float[] c = BlastFx.blastSmokeColour(r);
            float hot = Mth.m_14036_((float)(0.55f + 0.45f * (float)(-d.f_82480_)), (float)0.3f, (float)1.0f);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + d.f_82479_ * (double)R * 0.35, cy + d.f_82480_ * (double)R * 0.3, at.f_82481_ + d.f_82481_ * (double)R * 0.35).to(tx, ty, tz, 40 + r.m_188503_(20)).vel(d.f_82479_ * 0.004, 0.01, d.f_82481_ * 0.004).phys(0.995f, 1.0E-4f).size(s0 * 0.55f, s0 * 1.6f).life(170 + r.m_188503_(70), smokeDelay + r.m_188503_(40)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 1.2f).tint(c[0], c[1], c[2], 0.9f).heat(hot * 0.3f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, tx, ty, tz);
        }
        int stemN = (int)Mth.m_14036_((float)((10.0f + P * 1.5f) * lod), (float)6.0f, (float)26.0f);
        double stemTop = (double)Hc - (double)Rc * 0.5;
        for (int i = 0; i < stemN; ++i) {
            double ang = r.m_188500_() * Math.PI * 2.0;
            double rad = (double)R * 0.12 * r.m_188500_();
            double rx = Math.cos(ang) * rad;
            double rz = Math.sin(ang) * rad;
            float s0 = R * (0.22f + r.m_188501_() * 0.1f);
            float[] c = BlastFx.blastSmokeColour(r);
            double ty = at.f_82480_ + (double)R * 0.5 + (stemTop - (double)R * 0.5) * ((double)i + r.m_188500_()) / (double)stemN;
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + rx, at.f_82480_ + 0.5 + r.m_188500_() * (double)R * 0.4, at.f_82481_ + rz).to(at.f_82479_ + rx, ty, at.f_82481_ + rz, 30 + r.m_188503_(16)).vel(rx * 0.004, 0.006, rz * 0.004).phys(0.99f, 1.0E-4f).size(s0 * 0.7f, s0 * 1.4f).life(120 + r.m_188503_(50), smokeDelay - 2 + i * 24 / Math.max(1, stemN)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(c[0], c[1], c[2], 0.5f).heat(0.15f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, p.tx, p.ty, p.tz);
        }
        int skirtN = (int)Mth.m_14036_((float)((44.0f + P * 6.0f) * lod), (float)24.0f, (float)110.0f);
        double reach = (double)R * 3.0;
        for (int i = 0; i < skirtN; ++i) {
            double a = Math.PI * 2 * (double)i / (double)skirtN + r.m_188500_() * 0.2;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double dEnd = reach * (0.55 + 0.45 * r.m_188500_());
            double py = at.f_82480_ + 0.3 + r.m_188500_() * (double)R * 0.22;
            float s0 = R * (0.32f + r.m_188501_() * 0.16f);
            float[] c = BlastFx.blastSmokeColour(r);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + ca * (double)R * 0.4, py, at.f_82481_ + sa * (double)R * 0.4).to(at.f_82479_ + ca * dEnd, py + r.m_188500_() * (double)R * 0.18, at.f_82481_ + sa * dEnd, 22 + r.m_188503_(16)).vel(ca * 0.01, 0.003, sa * 0.01).phys(0.99f, 5.0E-5f).size(s0 * 0.6f, s0 * 1.7f).life(150 + r.m_188503_(60), smokeDelay + 6 + r.m_188503_(30)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(c[0] * 1.05f, c[1] * 1.03f, c[2], 0.85f).heat(0.2f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, p.tx, p.ty, p.tz);
        }
        int fillN = skirtN / 3;
        for (int i = 0; i < fillN; ++i) {
            double a = r.m_188500_() * Math.PI * 2.0;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double dEnd = reach * 0.6 * Math.sqrt(r.m_188500_());
            double py = at.f_82480_ + 0.4 + r.m_188500_() * (double)R * 0.25;
            float s0 = R * (0.38f + r.m_188501_() * 0.16f);
            float[] c = BlastFx.blastSmokeColour(r);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + ca * (double)R * 0.2, py, at.f_82481_ + sa * (double)R * 0.2).to(at.f_82479_ + ca * dEnd, py + (double)R * 0.15, at.f_82481_ + sa * dEnd, 26 + r.m_188503_(14)).vel(0.0, 0.004, 0.0).phys(0.99f, 5.0E-5f).size(s0 * 0.6f, s0 * 1.6f).life(150 + r.m_188503_(50), smokeDelay + 10 + r.m_188503_(30)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(c[0], c[1], c[2], 0.8f).heat(0.2f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, p.tx, p.ty, p.tz);
        }
        BlastShader.spawn(at.f_82479_, bcy, at.f_82481_, Rb * 1.75f, 64, 0, 0.012, 1.0f, r.m_188501_());
        BlastFx.realistic(lv, at, P, R, Rb, bcy, lod, smokeDelay, r);
        if (incendiary && !wreck) {
            COLUMNS.add(new Column(at, Math.min(P, 4.0f), true, 160));
        }
    }

    private static void realistic(ClientLevel lv, Vec3 at, float P, float R, float Rb, double bcy, float lod, int smokeDelay, RandomSource r) {
        double ty;
        int fireN = 0;
        for (int i = 0; i < fireN; ++i) {
            Vec3 d = new Vec3(r.m_188583_(), Math.abs(r.m_188583_()) * 0.8 + 0.1, r.m_188583_()).m_82541_();
            double rr = (double)Rb * (0.2 + 0.6 * Math.cbrt(r.m_188500_()));
            float s0 = Rb * (0.55f + r.m_188501_() * 0.45f);
            double sp = 0.05 * (double)Rb;
            BlastFx.add(1, r.m_188503_(4)).at(at.f_82479_ + d.f_82479_ * rr, bcy + d.f_82480_ * rr * 0.8, at.f_82481_ + d.f_82481_ * rr).vel(d.f_82479_ * sp, d.f_82480_ * sp + 0.02, d.f_82481_ * sp).phys(0.93f, 0.004f).size(s0 * 0.7f, s0 * 1.25f).life(28 + r.m_188503_(22), r.m_188503_(4)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 3.0f).tint(1.0f, 1.0f, 1.0f, 0.45f);
        }
        int ringN = (int)Mth.m_14036_((float)(36.0f * lod), (float)18.0f, (float)48.0f);
        double ringReach = (double)R * 5.5;
        for (int i = 0; i < ringN; ++i) {
            double a = Math.PI * 2 * (double)i / (double)ringN + r.m_188500_() * 0.15;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double dEnd = ringReach * (0.9 + 0.2 * r.m_188500_());
            double py = at.f_82480_ + 0.25 + r.m_188500_() * 0.5;
            float s0 = R * (0.22f + r.m_188501_() * 0.12f);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + ca * (double)R * 0.5, py, at.f_82481_ + sa * (double)R * 0.5).to(at.f_82479_ + ca * dEnd, py + 0.6, at.f_82481_ + sa * dEnd, 16 + r.m_188503_(6)).vel(0.0, 0.002, 0.0).phys(0.99f, 0.0f).size(s0, s0 * 1.8f).life(70 + r.m_188503_(30), smokeDelay - 6 + r.m_188503_(10)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(0.80f, 0.72f, 0.58f, 0.55f).heat(0.1f, 0.06f).blast();
            p.light = BlastFx.sampleLight(lv, p.tx, p.ty, p.tz);
        }
        float Rc = R * 1.4f;
        float Hc = R * 2.7f;
        int rimN = (int)Mth.m_14036_((float)(30.0f * lod), (float)16.0f, (float)40.0f);
        for (int i = 0; i < rimN; ++i) {
            double a = Math.PI * 2 * (double)i / (double)rimN + r.m_188500_() * 0.2;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double rr = (double)Rc * (1.0 + 0.15 * r.m_188500_());
            double tx = at.f_82479_ + ca * rr;
            double tz = at.f_82481_ + sa * rr;
            ty = at.f_82480_ + (double)Hc + (r.m_188500_() - 0.3) * (double)Rc * 0.35;
            float s0 = Rc * (0.32f + r.m_188501_() * 0.14f);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_, at.f_82480_ + (double)R * 0.9, at.f_82481_).to(tx, ty, tz, 44 + r.m_188503_(16)).vel(ca * 0.003, 0.008, sa * 0.003).phys(0.995f, 1.0E-4f).size(s0 * 0.5f, s0 * 1.5f).life(190 + r.m_188503_(60), smokeDelay + 12 + r.m_188503_(26)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 1.2f).tint(0.46f, 0.40f, 0.33f, 0.92f).heat(0.25f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, tx, ty, tz);
        }
        int stemN = (int)Mth.m_14036_((float)((14.0f + P * 2.0f) * lod), (float)8.0f, (float)30.0f);
        double stemTop = (double)Hc - (double)Rc * 0.4;
        for (int i = 0; i < stemN; ++i) {
            double ang = r.m_188500_() * Math.PI * 2.0;
            double rad = (double)R * 0.22 * r.m_188500_();
            double rx = Math.cos(ang) * rad;
            double rz = Math.sin(ang) * rad;
            float s0 = R * (0.26f + r.m_188501_() * 0.12f);
            ty = at.f_82480_ + (double)R * 0.5 + (stemTop - (double)R * 0.5) * ((double)i + r.m_188500_()) / (double)stemN;
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_ + rx, at.f_82480_ + 0.5 + r.m_188500_() * (double)R * 0.4, at.f_82481_ + rz).to(at.f_82479_ + rx, ty, at.f_82481_ + rz, 30 + r.m_188503_(16)).vel(rx * 0.004, 0.006, rz * 0.004).phys(0.99f, 1.0E-4f).size(s0 * 0.7f, s0 * 1.4f).life(130 + r.m_188503_(50), smokeDelay + i * 24 / Math.max(1, stemN)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(0.52f, 0.45f, 0.37f, 0.65f).heat(0.2f, 0.10f).blast();
            p.light = BlastFx.sampleLight(lv, p.tx, p.ty, p.tz);
        }
        int debN = (int)Mth.m_14036_((float)((14.0f + P * 2.0f) * lod), (float)8.0f, (float)30.0f);
        for (int i = 0; i < debN; ++i) {
            double az = r.m_188500_() * Math.PI * 2.0;
            double elev = Math.toRadians(35.0 + r.m_188500_() * 50.0);
            double sp = (0.5 + r.m_188500_() * 0.7) * (0.8 + (double)R * 0.06);
            double hz = Math.cos(elev) * sp;
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(at.f_82479_, at.f_82480_ + 0.8, at.f_82481_).vel(Math.cos(az) * hz, Math.sin(elev) * sp, Math.sin(az) * hz).phys(0.985f, -0.035f).size(0.35f + r.m_188501_() * 0.35f, 0.5f + r.m_188501_() * 0.4f).life(36 + r.m_188503_(30), r.m_188503_(3)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 6.0f).tint(0.34f, 0.28f, 0.21f, 1.0f).env(0.02f, 1.0f);
            p.light = BlastFx.sampleLight(lv, at.f_82479_, at.f_82480_ + 2.0, at.f_82481_);
        }
    }

    private static float[] blastSmokeColour(RandomSource r) {
        float k = r.m_188501_();
        if (k < 0.2f) {
            float g = 0.66f + r.m_188501_() * 0.10f;
            return new float[]{g, g * 0.95f, g * 0.88f};
        }
        float v = k < 0.32f ? 0.36f + r.m_188501_() * 0.08f : 0.48f + r.m_188501_() * 0.16f;
        return new float[]{v, v * 0.88f, v * 0.74f};
    }

    public static void launch(int netId, Vec3 pad, float yawDeg, float scale) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel lv = mc.f_91073_;
        if (lv == null || mc.f_91074_ == null) {
            return;
        }
        double dist = mc.f_91074_.m_20182_().m_82554_(pad);
        if (dist > 1500.0) {
            return;
        }
        RandomSource r = lv.f_46441_;
        float lod = (float)Mth.m_14008_((double)(1.3 - dist / 300.0), (double)0.4, (double)1.0);
        float s = Mth.m_14036_((float)scale, (float)1.2f, (float)6.0f);
        double yaw = Math.toRadians(yawDeg);
        double rx = Math.sin(yaw);
        double rz = -Math.cos(yaw);
        TRACKS.put(netId, new Track(pad, s));
        BlastFx.add(2, 0).at(pad.f_82479_, pad.f_82480_ + 0.9, pad.f_82481_).size(2.2f + s * 0.45f, 3.6f + s * 0.85f).life(10, 0).tint(1.0f, 0.7f, 0.35f, 0.9f).env(0.02f, 1.6f);
        int fireN = (int)(16.0f * lod);
        for (int i = 0; i < fireN; ++i) {
            double a = r.m_188500_() * Math.PI * 2.0;
            double rad = r.m_188500_() * 0.6;
            float s0 = (0.8f + s * 0.25f) * (0.6f + r.m_188501_() * 0.6f);
            BlastFx.add(1, r.m_188503_(4)).at(pad.f_82479_ + Math.cos(a) * rad, pad.f_82480_ + 0.4, pad.f_82481_ + Math.sin(a) * rad).vel(rx * 0.25 + Math.cos(a) * 0.08, 0.02 + r.m_188500_() * 0.06, rz * 0.25 + Math.sin(a) * 0.08).phys(0.88f, 0.0f).size(s0, s0 * 2.0f).life(9 + r.m_188503_(8), r.m_188503_(3)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 14.0f);
        }
        int backN = Math.max(6, (int)((34.0f + s * 4.0f) * lod * 0.5f));
        for (int i = 0; i < backN; ++i) {
            double spread = (r.m_188500_() - 0.5) * 2.2;
            double ang = Math.atan2(rz, rx) + spread;
            if (r.m_188503_(4) == 0) {
                ang = r.m_188500_() * Math.PI * 2.0;
            }
            double sp = 0.12 + r.m_188500_() * 0.55;
            float s0 = (1.2f + s * 0.3f) * (0.7f + r.m_188501_() * 0.6f) * 0.75f;
            float g = 0.9f + r.m_188501_() * 0.100000024f;
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(pad.f_82479_ + Math.cos(ang) * 0.5, pad.f_82480_ + 0.5, pad.f_82481_ + Math.sin(ang) * 0.5).vel(Math.cos(ang) * sp, 0.01 + r.m_188500_() * 0.05, Math.sin(ang) * sp).phys(0.925f, 0.0014f).size(s0, s0 * (2.6f + r.m_188501_() * 1.0f)).life((int)((float)(110 + r.m_188503_(80)) * 0.68f), r.m_188503_(4)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 3.0f).tint(g, g, g, 0.85f).heat(0.35f, 0.22f);
            p.light = BlastFx.sampleLight(lv, p.x, p.y, p.z);
        }
        int ringN = Math.max(5, (int)(18.0f * lod * 0.5f));
        for (int i = 0; i < ringN; ++i) {
            double a = Math.PI * 2 * (double)i / (double)ringN + r.m_188500_() * 0.3;
            double sp = 0.35 + r.m_188500_() * 0.45;
            float g = 0.82f + r.m_188501_() * 0.1f;
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(pad.f_82479_ + Math.cos(a), pad.f_82480_ + 0.4, pad.f_82481_ + Math.sin(a)).vel(Math.cos(a) * sp, 0.01, Math.sin(a) * sp).phys(0.9f, 6.0E-4f).size(0.75f, (3.0f + s * 0.5f) * 0.75f).life((int)((float)(60 + r.m_188503_(40)) * 0.68f), r.m_188503_(3)).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 4.0f).tint(g, g, g * 0.97f, 0.55f).heat(0.15f, 0.2f);
            p.light = BlastFx.sampleLight(lv, p.x, p.y, p.z);
        }
    }

    private static void tickTracks(ClientLevel lv) {
        if (TRACKS.isEmpty()) {
            return;
        }
        RandomSource r = lv.f_46441_;
        Iterator<Map.Entry<Integer, Track>> it = TRACKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Track> e = it.next();
            Track tr = e.getValue();
            ClientDroneStore.ClientDrone d = ClientDroneStore.byNetId(e.getKey());
            ++tr.ticks;
            if (d == null) {
                if (++tr.miss <= 25 && tr.ticks <= 200) continue;
                it.remove();
                continue;
            }
            tr.miss = 0;
            int age = d.age();
            if (age >= 100 || tr.ticks > 260) {
                it.remove();
                continue;
            }
            BlastFx.emitPlume(lv, r, tr, d, age);
        }
    }

    private static void emitPlume(ClientLevel lv, RandomSource r, Track tr, ClientDroneStore.ClientDrone d, int age) {
        float yaw = (float)Math.toRadians(d.lerpYaw(1.0f));
        float pitch = (float)Math.toRadians(d.lerpPitch(1.0f));
        double cp = Math.cos(pitch);
        Vec3 fwd = new Vec3(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
        float len = Math.max(1.0f, d.kind().getLength());
        Vec3 nozzle = d.position().m_82546_(fwd.m_82490_((double)len * 0.5));
        Vec3 last = tr.last == null || BlastFx.last2(tr.last, nozzle) > 80.0 ? nozzle : tr.last;
        tr.last = nozzle;
        boolean boost = age < 42;
        float k = boost ? 1.0f : Mth.m_14036_((float)(1.0f - (float)(age - 42) / 16.0f), (float)0.0f, (float)1.0f);
        boolean thin = k <= 0.0f;
        double segLen = last.m_82554_(nozzle);
        float sc = tr.scale;
        int rawSmokeN = boost ? Mth.m_14045_((int)((int)Math.ceil(segLen * 2.5)), (int)5, (int)14) : (thin ? 1 : 3 + (int)(4.0f * k));
        int smokeN = Math.max(1, Math.round((float)rawSmokeN * 0.5f));
        for (int i = 0; i < smokeN; ++i) {
            double u = r.m_188500_();
            Vec3 pos = last.m_82549_(nozzle.m_82546_(last).m_82490_(u));
            float s0 = (0.55f + sc * 0.16f) * (0.8f + r.m_188501_() * 0.35f) * (thin ? 0.6f : 1.0f) * 0.75f;
            float g = 0.9f + r.m_188501_() * 0.100000024f;
            int life = (int)((float)(thin ? 80 + r.m_188503_(40) : 150 + r.m_188503_(50)) * 0.68f);
            Pt p = BlastFx.add(0, r.m_188503_(4)).at(pos.f_82479_ + r.m_188583_() * 0.15, pos.f_82480_ + r.m_188583_() * 0.15, pos.f_82481_ + r.m_188583_() * 0.15).vel(r.m_188583_() * 0.012 - fwd.f_82479_ * 0.03, r.m_188583_() * 0.01 - fwd.f_82480_ * 0.03 + 0.004, r.m_188583_() * 0.012 - fwd.f_82481_ * 0.03).phys(0.965f, 5.0E-4f).size(s0, s0 * (3.2f + r.m_188501_() * 0.8f)).life(life, 0).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 3.0f).tint(g, g, g, thin ? 0.4f : 0.8f).heat(boost ? 0.45f : 0.25f * k, 0.15f);
            p.light = BlastFx.sampleLight(lv, pos.f_82479_, pos.f_82480_, pos.f_82481_);
        }
        if (k > 0.0f) {
            double flame = Math.max(segLen, 1.2 + (double)sc * 0.5) * (0.6 + 0.4 * (double)k);
            int fireN = (int)(3.0f + 2.0f * k);
            for (int i = 0; i < fireN; ++i) {
                double f = r.m_188500_();
                Vec3 pos = nozzle.m_82546_(fwd.m_82490_(flame * f));
                float s0 = (0.35f + sc * 0.12f) * (1.05f - 0.55f * (float)f) * (0.8f + r.m_188501_() * 0.35f) * (0.5f + 0.5f * k);
                BlastFx.add(1, r.m_188503_(4)).at(pos.f_82479_ + r.m_188583_() * 0.06, pos.f_82480_ + r.m_188583_() * 0.06, pos.f_82481_ + r.m_188583_() * 0.06).vel(-fwd.f_82479_ * 0.1, -fwd.f_82480_ * 0.1, -fwd.f_82481_ * 0.1).phys(0.8f, 0.0f).size(s0, s0 * 0.35f).life(2 + r.m_188503_(2), 0).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 20.0f);
            }
            float gs = (0.9f + sc * 0.25f) * (0.85f + r.m_188501_() * 0.3f) * (0.5f + 0.5f * k);
            BlastFx.add(2, 0).at(nozzle.f_82479_, nozzle.f_82480_, nozzle.f_82481_).size(gs, gs * 1.3f).life(2, 0).tint(1.0f, 0.82f, 0.45f, 0.95f).env(0.0f, 1.0f);
            BlastFx.add(3, 0).at(nozzle.f_82479_, nozzle.f_82480_, nozzle.f_82481_).size(gs * 1.2f, gs * 1.4f).life(3, 0).tint(1.0f, 0.42f, 0.1f, 0.3f * k).env(0.0f, 1.0f);
        }
        double h = nozzle.f_82480_ - tr.pad.f_82480_;
        if (age < 26 && h < 8.0) {
            int n = Math.max(1, Math.round((float)(2 + (int)(2.0 * (1.0 - h / 8.0))) * 0.5f));
            for (int i = 0; i < n; ++i) {
                double a = r.m_188500_() * Math.PI * 2.0;
                double sp = 0.2 + r.m_188500_() * 0.35;
                float g = 0.84999996f + r.m_188501_() * 0.1f;
                float s0 = (1.0f + sc * 0.2f) * 0.75f;
                Pt p = BlastFx.add(0, r.m_188503_(4)).at(tr.pad.f_82479_ + r.m_188583_() * 0.6, tr.pad.f_82480_ + 0.5, tr.pad.f_82481_ + r.m_188583_() * 0.6).vel(Math.cos(a) * sp, 0.01 + r.m_188500_() * 0.04, Math.sin(a) * sp).phys(0.92f, 0.001f).size(s0, s0 * 3.0f).life((int)((float)(90 + r.m_188503_(60)) * 0.68f), 0).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 3.0f).tint(g, g, g, 0.68f).heat(0.3f * (1.0f - (float)(h / 8.0)), 0.2f);
                p.light = BlastFx.sampleLight(lv, p.x, p.y, p.z);
            }
        }
    }

    private static double last2(Vec3 a, Vec3 b) {
        return a.m_82554_(b);
    }

    public static void tick() {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel lv = mc.f_91073_;
        if (lv == null) {
            BlastFx.clear();
            return;
        }
        RandomSource r = lv.f_46441_;
        BlastFx.tickTracks(lv);
        BlastShader.tick();
        Iterator<Column> ci = COLUMNS.iterator();
        while (ci.hasNext()) {
            int n;
            Column c = ci.next();
            if (++c.age > c.end) {
                ci.remove();
                continue;
            }
            float fall = 1.0f - (float)c.age / (float)c.end;
            if (c.age < 36) continue;
            int n2 = n = Math.random() < (0.35 + 0.65 * (double)fall) * (c.power > 3.5f ? 1.0 : 0.7) ? 1 : 0;
            if (c.power > 5.0f && c.age % 2 == 0) {
                ++n;
            }
            for (int i = 0; i < n; ++i) {
                double a = r.m_188500_() * Math.PI * 2.0;
                double rad = r.m_188500_() * (0.5 + (double)c.power * 0.25);
                float s0 = (0.9f + c.power * 0.16f) * (0.7f + r.m_188501_() * 0.6f);
                float g = 0.5f + r.m_188501_() * 0.120000005f;
                float hot = c.incendiary ? 0.45f : 0.22f;
                Pt p = BlastFx.add(0, r.m_188503_(4)).at(c.at.f_82479_ + Math.cos(a) * rad, c.at.f_82480_ + 0.7, c.at.f_82481_ + Math.sin(a) * rad).vel(r.m_188583_() * 0.012, 0.06 + r.m_188500_() * 0.05, r.m_188583_() * 0.012).phys(0.985f, 4.0E-4f).size(s0, s0 * (2.6f + r.m_188501_() * 0.8f)).life(110 + r.m_188503_(70), 0).spin(r.m_188501_() * 360.0f, (r.m_188501_() - 0.5f) * 2.0f).tint(g, g, g * 0.97f, 0.62f).heat(hot * fall + 0.05f, 0.2f);
                p.light = BlastFx.sampleLight(lv, p.x, p.y, p.z);
            }
        }
        Iterator<Pt> it = PARTS.iterator();
        while (it.hasNext()) {
            Pt p = it.next();
            if (p.delay > 0) {
                --p.delay;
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
                float kk = (float)p.age / (float)p.move;
                float e = 1.0f - (1.0f - kk) * (1.0f - kk) * (1.0f - kk);
                p.x = p.sx + (p.tx - p.sx) * (double)e;
                p.y = p.sy + (p.ty - p.sy) * (double)e;
                p.z = p.sz + (p.tz - p.sz) * (double)e;
            } else {
                p.vx *= (double)p.drag;
                p.vy = p.vy * (double)p.drag + (double)p.buoy;
                p.vz *= (double)p.drag;
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
            }
            if (p.type != 0 || (p.age & 7) != 0) continue;
            p.light = BlastFx.sampleLight(lv, p.x, p.y, p.z);
        }
    }

    public static void clear() {
        BlastShader.clear();
        BlastBall.clear();
        PARTS.clear();
        COLUMNS.clear();
        TRACKS.clear();
    }

    public static void render(RenderLevelStageEvent ev) {
        if (ev.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PARTS.isEmpty()) {
            return;
        }
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart((float)Float.MAX_VALUE);
        RenderSystem.setShaderFogEnd((float)Float.MAX_VALUE);
        try {
            BlastFx.renderParticles(ev);
        }
        finally {
            RenderSystem.setShaderFogStart((float)fogStart);
            RenderSystem.setShaderFogEnd((float)fogEnd);
        }
    }

    private static float farK(Pt p) {
        float d = (float)Math.sqrt(p.camDist);
        return 1.0f + Mth.m_14036_((float)((d - 250.0f) / 750.0f), (float)0.0f, (float)1.0f);
    }

    private static void renderParticles(RenderLevelStageEvent ev) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        float pt = ev.getPartialTick();
        Camera cam = ev.getCamera();
        Vec3 cp = cam.m_90583_();
        PoseStack ps = ev.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.m_91269_().m_110104_();
        double maxSq = 6250000.0;
        ArrayList<Pt> smoke = new ArrayList<Pt>();
        ArrayList<Pt> addv = new ArrayList<Pt>();
        for (Pt p : PARTS) {
            if (p.delay > 0) continue;
            double dx = p.x - cp.f_82479_;
            double dy = p.y - cp.f_82480_;
            double dz = p.z - cp.f_82481_;
            p.camDist = dx * dx + dy * dy + dz * dz;
            if (p.camDist > maxSq) continue;
            (p.type == 0 ? smoke : addv).add(p);
        }
        if (!smoke.isEmpty()) {
            smoke.sort((a, b) -> Double.compare(b.camDist, a.camDist));
            RenderType rt = RenderType.m_110473_((ResourceLocation)SMOKE);
            VertexConsumer vc = buf.m_6299_(rt);
            for (Pt p : smoke) {
                float h;
                float a2;
                float t = ((float)p.age + pt) / (float)p.life;
                float f = a2 = p.blast ? p.alpha * BlastFx.smooth(t / 0.24f) * (1.0f - BlastFx.smooth((t - 0.4f) / 0.6f)) : p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.12f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), 1.35);
                if (a2 < 0.01f) continue;
                float size = Mth.m_14179_((float)(1.0f - (1.0f - t) * (1.0f - t)), (float)p.size0, (float)p.size1) * BlastFx.farK(p);
                float roll = Mth.m_14179_((float)pt, (float)p.prot, (float)p.rot);
                double x = Mth.m_14139_((double)pt, (double)p.px, (double)p.x);
                double y = Mth.m_14139_((double)pt, (double)p.py, (double)p.y);
                double z = Mth.m_14139_((double)pt, (double)p.pz, (double)p.z);
                float u0 = (float)(p.variant & 1) * 0.5f;
                float v0 = (float)(p.variant >> 1) * 0.5f;
                float cr = p.r;
                float cg = p.g;
                float cb = p.b;
                int lt = p.light;
                if (p.blast && (h = p.heat * Mth.m_14036_((float)(1.0f - t / Math.max(p.heatEnd, 0.01f)), (float)0.0f, (float)1.0f)) > 0.02f) {
                    cr = Mth.m_14179_((float)(h * 0.55f), (float)cr, (float)1.0f);
                    cg = Mth.m_14179_((float)(h * 0.75f), (float)cg, (float)0.66f);
                    cb = Mth.m_14179_((float)(h * 0.9f), (float)cb, (float)0.3f);
                    lt = 0xF000F0;
                }
                BlastFx.quad(ps, vc, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, cr, cg, cb, a2, lt);
            }
            buf.m_109912_(rt);
            for (int pass = 0; pass < 1; ++pass) {
                boolean additive = pass == 1;
                RenderType hrt = RenderType.m_110473_((ResourceLocation)SMOKE);
                VertexConsumer hv = null;
                for (Pt p : smoke) {
                    float t;
                    float h;
                    if (p.blast != additive || (h = p.heat * Mth.m_14036_((float)(1.0f - (t = ((float)p.age + pt) / (float)p.life) / Math.max(p.heatEnd, 0.01f)), (float)0.0f, (float)1.0f)) < 0.04f) continue;
                    float a3 = h * 0.75f * BlastFx.smooth(t / 0.08f) * p.alpha;
                    float size = Mth.m_14179_((float)(1.0f - (1.0f - t) * (1.0f - t)), (float)p.size0, (float)p.size1) * 0.92f * BlastFx.farK(p);
                    float roll = Mth.m_14179_((float)pt, (float)p.prot, (float)p.rot);
                    double x = Mth.m_14139_((double)pt, (double)p.px, (double)p.x);
                    double y = Mth.m_14139_((double)pt, (double)p.py, (double)p.y);
                    double z = Mth.m_14139_((double)pt, (double)p.pz, (double)p.z);
                    float u0 = (float)(p.variant & 1) * 0.5f;
                    float v0 = (float)(p.variant >> 1) * 0.5f;
                    if (hv == null) {
                        hv = buf.m_6299_(hrt);
                    }
                    if (additive) {
                        BlastFx.quad(ps, hv, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, a3, (0.5f + 0.2f * h) * a3, 0.14f * a3, 1.0f, 0xF000F0);
                        continue;
                    }
                    BlastFx.quad(ps, hv, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.36f + 0.16f * h, 0.08f, a3, 0xF000F0);
                }
                if (hv == null) continue;
                buf.m_109912_(hrt);
            }
        }
        if (!addv.isEmpty()) {
            addv.sort((a, b) -> Double.compare(BlastFx.layerKey(a), BlastFx.layerKey(b)));
            for (Pt p : addv) {
                float vEnd;
                ResourceLocation tex;
                float a4;
                float b2;
                float g;
                float r;
                float t = ((float)p.age + pt) / (float)p.life;
                float size = Mth.m_14179_((float)(p.type == 5 ? 1.0f - (1.0f - t) * (1.0f - t) : (float)Math.sqrt(Math.max(0.0f, t))), (float)p.size0, (float)p.size1) * BlastFx.farK(p);
                float roll = Mth.m_14179_((float)pt, (float)p.prot, (float)p.rot);
                double x = Mth.m_14139_((double)pt, (double)p.px, (double)p.x);
                double y = Mth.m_14139_((double)pt, (double)p.py, (double)p.y);
                double z = Mth.m_14139_((double)pt, (double)p.pz, (double)p.z);
                boolean flat = false;
                switch (p.type) {
                    case 1: {
                        float[] c = BlastFx.fireRamp(t);
                        r = c[0];
                        g = c[1];
                        b2 = c[2];
                        a4 = p.alpha * BlastFx.smooth(t / 0.05f) * (float)Math.pow(Math.max(0.0f, 1.0f - t), 0.8);
                        tex = FIRE[p.variant & 3];
                        break;
                    }
                    case 2: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.001f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = GLOW;
                        break;
                    }
                    case 7: 
                    case 8: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.001f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = p.type == 8 ? FLASH_ADD : GLOW_ADD;
                        break;
                    }
                    case 9: {
                        float[] c = BlastFx.fireRamp(t);
                        r = c[0];
                        g = c[1];
                        b2 = c[2];
                        a4 = p.alpha * BlastFx.smooth(t / 0.05f) * (float)Math.pow(Math.max(0.0f, 1.0f - t), 0.8);
                        tex = FIRE_ADD[p.variant & 3];
                        break;
                    }
                    case 10: {
                        float grow = 1.0f - (float)Math.pow(1.0f - Math.min(1.0f, t / 0.06f), 3.0);
                        size = p.size0 * (0.3f + 0.7f * grow) * (1.0f + 0.1f * t) * (1.0f - 0.3f * BlastFx.smooth((t - 0.55f) / 0.45f)) * BlastFx.farK(p);
                        float k = BlastFx.smooth((t - 0.3f) / 0.6f);
                        r = p.r;
                        g = Mth.m_14179_((float)k, (float)p.g, (float)(p.g * 0.68f));
                        b2 = Mth.m_14179_((float)k, (float)p.b, (float)(p.b * 0.4f));
                        float flicker = 0.94f + 0.06f * Mth.m_14031_((float)(((float)p.age + pt) * 1.9f + (float)p.variant * 2.0f));
                        a4 = p.alpha * flicker * BlastFx.smooth(t / 0.03f) * (1.0f - BlastFx.smooth((t - 0.6f) / 0.4f));
                        tex = p.variant == 0 ? SPHERE : GLOW_ADD;
                        break;
                    }
                    case 3: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.001f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = ORANGE;
                        break;
                    }
                    case 4: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.001f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = ORANGE;
                        flat = true;
                        break;
                    }
                    case 5: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = RING;
                        flat = true;
                        break;
                    }
                    default: {
                        r = p.r;
                        g = p.g;
                        b2 = p.b;
                        a4 = p.alpha * BlastFx.smooth(t / Math.max(p.fin, 0.001f)) * (float)Math.pow(Math.max(0.0f, 1.0f - t), p.fade);
                        tex = FLASH;
                    }
                }
                if (p.type == 2 || p.type == 3 || p.type == 6 || p.type == 4) {
                    g *= 0.88f;
                    b2 *= 0.68f;
                }
                if (p.type == 2 || p.type == 3 || p.type == 6 || p.type == 7 || p.type == 8 || p.type == 10) {
                    float dd = (float)Math.sqrt(p.camDist);
                    a4 *= 0.15f + 0.85f * BlastFx.smooth((dd - size * 0.2f) / Math.max(size * 0.7f, 0.5f));
                }
                if (a4 < 0.01f) continue;
                float f = vEnd = p.type == 3 || p.type == 4 ? 1.0f : 1.0f;
                if (p.type >= 7) {
                    a4 = Math.min(a4, 1.0f);
                    VertexConsumer vc = buf.m_6299_(RenderType.m_234338_((ResourceLocation)tex));
                    BlastFx.quad(ps, vc, cam, cp, x, y, z, size, roll, false, true, 0.0f, 0.0f, 1.0f, 1.0f, r, g, b2, a4, 0xF000F0);
                    continue;
                }
                VertexConsumer vc = buf.m_6299_(RenderType.m_110473_((ResourceLocation)tex));
                BlastFx.quad(ps, vc, cam, cp, x, y, z, size, roll, flat, false, 0.0f, 0.0f, 1.0f, vEnd, r, g, b2, Math.min(a4, 1.0f), 0xF000F0);
            }
        }
        BlastShader.render(ps, buf, cam, cp, pt);
        buf.m_109911_();
    }

    private static double layerKey(Pt p) {
        float sz = Math.max(p.size0, p.size1);
        int layer = p.type == 8 ? 2 : (p.type == 9 || p.type == 1 ? 1 : (sz > 1.5f ? 0 : 3));
        if (layer == 1) {
            return 10000.0 - Math.sqrt(p.camDist);
        }
        return (double)layer * 100000.0 - (double)sz;
    }

    private static float smooth(float x) {
        x = Mth.m_14036_((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static float[] fireRamp(float t) {
        if (t < 0.2f) {
            float k = t / 0.2f;
            BlastFx.RAMP[0] = 1.0f;
            BlastFx.RAMP[1] = Mth.m_14179_((float)k, (float)0.9f, (float)0.6f);
            BlastFx.RAMP[2] = Mth.m_14179_((float)k, (float)0.4f, (float)0.1f);
        } else if (t < 0.6f) {
            float k = (t - 0.2f) / 0.4f;
            BlastFx.RAMP[0] = 1.0f;
            BlastFx.RAMP[1] = Mth.m_14179_((float)k, (float)0.6f, (float)0.35f);
            BlastFx.RAMP[2] = Mth.m_14179_((float)k, (float)0.1f, (float)0.02f);
        } else {
            float k = (t - 0.6f) / 0.4f;
            BlastFx.RAMP[0] = 1.0f;
            BlastFx.RAMP[1] = Mth.m_14179_((float)k, (float)0.35f, (float)0.2f);
            BlastFx.RAMP[2] = Mth.m_14179_((float)k, (float)0.02f, (float)0.0f);
        }
        return RAMP;
    }

    private static void quad(PoseStack ps, VertexConsumer vc, Camera cam, Vec3 cp, double x, double y, double z, float size, float roll, boolean flat, boolean up, float u0, float v0, float u1, float v1, float r, float g, float b, float a, int light) {
        ps.m_85836_();
        ps.m_85837_(x - cp.f_82479_, y - cp.f_82480_, z - cp.f_82481_);
        if (flat) {
            ps.m_252781_(Axis.f_252529_.m_252977_(-90.0f));
        } else {
            ps.m_252781_(cam.m_253121_());
        }
        ps.m_252781_(Axis.f_252403_.m_252977_(roll));
        ps.m_85841_(size, size, size);
        PoseStack.Pose pose = ps.m_85850_();
        Vector3f n = new Vector3f(0.0f, 0.0f, 1.0f);
        if (up && !flat) {
            n.set(0.0f, 1.0f, 0.0f);
            new Quaternionf((Quaternionfc)cam.m_253121_()).mul((Quaternionfc)Axis.f_252403_.m_252977_(roll)).conjugate().transform(n);
        }
        float nx = n.x;
        float ny = n.y;
        float nz = n.z;
        BlastFx.vtx(vc, pose, 1.0f, -1.0f, u1, v1, r, g, b, a, light, nx, ny, nz);
        BlastFx.vtx(vc, pose, 1.0f, 1.0f, u1, v0, r, g, b, a, light, nx, ny, nz);
        BlastFx.vtx(vc, pose, -1.0f, 1.0f, u0, v0, r, g, b, a, light, nx, ny, nz);
        BlastFx.vtx(vc, pose, -1.0f, -1.0f, u0, v1, r, g, b, a, light, nx, ny, nz);
        ps.m_85849_();
    }

    private static void vtx(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float u, float v, float r, float g, float b, float a, int light, float nx, float ny, float nz) {
        vc.m_252986_(pose.m_252922_(), x, y, 0.0f).m_85950_(r, g, b, a).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(pose.m_252943_(), nx, ny, nz).m_5752_();
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation("airwar", "textures/effect/" + name + ".png");
    }

    private static final class Pt {
        int type;
        int variant;
        double x;
        double y;
        double z;
        double px;
        double py;
        double pz;
        double vx;
        double vy;
        double vz;
        double sx;
        double sy;
        double sz;
        double tx;
        double ty;
        double tz;
        int move;
        float drag = 1.0f;
        float buoy;
        float size0 = 1.0f;
        float size1 = 1.0f;
        int life = 20;
        int age;
        int delay;
        float rot;
        float prot;
        float spin;
        float r = 1.0f;
        float g = 1.0f;
        float b = 1.0f;
        float alpha = 1.0f;
        float heat;
        float heatEnd = 0.3f;
        float fade = 1.5f;
        float fin = 0.08f;
        boolean blast;
        int light = 0xF000F0;
        double camDist;

        private Pt() {
        }

        Pt at(double x, double y, double z) {
            this.px = this.sx = x;
            this.x = this.sx;
            this.py = this.sy = y;
            this.y = this.sy;
            this.pz = this.sz = z;
            this.z = this.sz;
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

        Pt blast() {
            this.blast = true;
            return this;
        }
    }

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
}

