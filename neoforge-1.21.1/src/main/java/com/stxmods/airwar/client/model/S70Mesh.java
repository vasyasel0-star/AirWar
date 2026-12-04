/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * S-70 "Okhotnik" body: smooth swept wings (thin 0.5 px slices following the real planform),
 * recessed trapezoid air intake, tapering fuselage tail, long tapering exhaust nozzle and the two
 * flat wing-plane tips beside it (as on the real S-70), solid grey-blue underside. Shared by the Forge 1.20.1 and NeoForge 1.21.1 builds.
 */
public final class S70Mesh {
    /** black patch painted into s_70.png (model UV space, 512 atlas) */
    private static final int BLK_U = 300, BLK_V = 260;
    /** fuselage-grey patch painted into s_70.png */
    private static final int GRY_U = 300, GRY_V = 300;
    /** dark nozzle steel / light rim patches that already exist in the texture */
    private static final int NOZ_U = 360, NOZ_V = 160;
    private static final int LIP_U = 420, LIP_V = 160;

    /** solid grey-blue patch painted into s_70.png (UV 0..230 x 108..215 was empty) - used for the whole underside */
    private static final int BOT_U = 2, BOT_V = 110;
    private static final float TIP_X0 = 4.1f, TIP_X1 = 10.5f, TIP_Z = 59.0f;

    private static final float WING_MID_Y = -2.5f;
    private static final float WING_STEP = 0.5f;
    private static final float WING_HALF_SPAN = 72.0f;

    private static final float NOZ_CY = -1.5f;
    private static final float NOZ_Z0 = 41.0f;
    private static final float NOZ_Z1 = 55.0f;

    /** nose loft + centre hump, kept exactly as before: {u, v, x, y, z, w, h, d} */
    private static final float[][] NOSE = {
        {173, 102, -1.0038f, -1.94129f, -47.5f, 2.0076f, 0.941289f, 1.5f},
        {174, 102, -0.782966f, -2.30735f, -47.5f, 1.56593f, 1.30735f, 1.5f},
        {173, 101, -1.66287f, -2.07174f, -46f, 3.32574f, 1.07174f, 1.5f},
        {173, 101, -1.29704f, -2.48853f, -46f, 2.59408f, 1.48853f, 1.5f},
        {172, 100, -2.3463f, -2.19299f, -44.5f, 4.69261f, 1.19299f, 1.5f},
        {173, 100, -1.83012f, -2.65694f, -44.5f, 3.66023f, 1.65694f, 1.5f},
        {171, 98, -3.04393f, -2.30935f, -43f, 6.08785f, 1.30935f, 1.5f},
        {172, 98, -2.37426f, -2.81854f, -43f, 4.74853f, 1.81855f, 1.5f},
        {171, 96, -3.75173f, -2.42239f, -41.5f, 7.50346f, 1.42239f, 1.5f},
        {172, 96, -2.92635f, -2.97554f, -41.5f, 5.8527f, 1.97554f, 1.5f},
        {170, 95, -4.4675f, -2.53291f, -40f, 8.935f, 1.53291f, 1.5f},
        {171, 95, -3.48465f, -3.12904f, -40f, 6.9693f, 2.12904f, 1.5f},
        {169, 94, -5.18985f, -2.64144f, -38.5f, 10.3797f, 1.64144f, 1.5f},
        {170, 94, -4.04808f, -3.27977f, -38.5f, 8.09616f, 2.27977f, 1.5f},
        {169, 92, -5.91779f, -2.7483f, -37f, 11.8356f, 1.7483f, 1.5f},
        {170, 92, -4.61588f, -3.42819f, -37f, 9.23176f, 2.42819f, 1.5f},
        {168, 90, -6.65062f, -2.85374f, -35.5f, 13.3012f, 1.85374f, 1.5f},
        {169, 90, -5.18749f, -3.57463f, -35.5f, 10.375f, 2.57463f, 1.5f},
        {167, 89, -7.38779f, -2.95794f, -34f, 14.7756f, 1.95794f, 1.5f},
        {169, 89, -5.76247f, -3.71936f, -34f, 11.5249f, 2.71936f, 1.5f},
        {166, 88, -8.12885f, -3.06105f, -32.5f, 16.2577f, 2.06105f, 1.5f},
        {168, 88, -6.3405f, -3.86257f, -32.5f, 12.681f, 2.86257f, 1.5f},
        {166, 86, -8.87345f, -3.16318f, -31f, 17.7469f, 2.16318f, 1.5f},
        {168, 86, -6.92129f, -4.00442f, -31f, 13.8426f, 3.00442f, 1.5f},
        {165, 84, -9.6213f, -3.26443f, -29.5f, 19.2426f, 2.26443f, 1.5f},
        {167, 84, -7.50461f, -4.14504f, -29.5f, 15.0092f, 3.14504f, 1.5f},
        {164, 83, -10.3722f, -3.36487f, -28f, 20.7443f, 2.36487f, 1.5f},
        {166, 83, -8.09028f, -4.28454f, -28f, 16.1806f, 3.28454f, 1.5f},
        {165, 82, -10.8743f, -3.43141f, -26.5f, 21.7486f, 2.43141f, 0.5f},
        {167, 82, -8.48194f, -4.37696f, -26.5f, 16.9639f, 3.37696f, 0.5f},
    };
    private static final float[][] HUMP = {
        {126, 32, -12f, -5.176f, -14f, 24f, 4.176f, 38f},
        {129, 32, -9.36f, -6.8f, -14f, 18.72f, 5.8f, 38f},
    };

    private S70Mesh() {
    }

    // ---------------------------------------------------------------- helpers

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float clamp01(float t) {
        return t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t);
    }

    /** piecewise-linear lookup over {x, value} anchors */
    private static float pw(float x, float[][] a) {
        if (x <= a[0][0]) {
            return a[0][1];
        }
        for (int i = 1; i < a.length; ++i) {
            if (x <= a[i][0]) {
                return lerp(a[i - 1][1], a[i][1], (x - a[i - 1][0]) / (a[i][0] - a[i - 1][0]));
            }
        }
        return a[a.length - 1][1];
    }

    /** leading edge z for |x| */
    private static float leadingEdge(float ax) {
        return pw(ax, new float[][]{{0.0f, -47.5f}, {29.0f, -7.5f}, {WING_HALF_SPAN, 53.4f}});
    }

    /** trailing edge z for |x| (W-shaped, with a notch for the nozzle) */
    private static float baseTrailingEdge(float ax) {
        float te = pw(ax, new float[][]{{0.0f, 48.5f}, {3.0f, 47.6f}, {14.0f, 46.5f}, {30.0f, 31.0f}, {WING_HALF_SPAN, 55.8f}});
        float notch = 44.0f + 0.62f * ax;
        return Math.min(te, notch);
    }

    /** trailing edge z for |x|: flat pointed wing tips on both sides of the nozzle (vertical inner edge, slanted outer edge) */
    private static float trailingEdge(float ax) {
        if (ax >= TIP_X0 && ax < TIP_X1) {
            return lerp(TIP_Z, baseTrailingEdge(TIP_X1), (ax - TIP_X0) / (TIP_X1 - TIP_X0));
        }
        return baseTrailingEdge(ax);
    }

    private static float wingThickness(float ax) {
        if (ax < TIP_X1) {
            return 3.0f; // thicker wing-plane tips beside the nozzle (bottom flush with the fuselage)
        }
        if (ax < TIP_X1 + 3.0f) {
            return lerp(3.0f, 2.0f, (ax - TIP_X1) / 3.0f);
        }
        return ax <= 14.0f ? 2.0f : lerp(2.0f, 0.85f, clamp01((ax - 14.0f) / (WING_HALF_SPAN - 14.0f)));
    }

    /** box whose top face is projected onto the planar top-view area of s_70.png */
    private static void planar(CubeListBuilder b, float x0, float w, float yTop, float yBot, float zA, float zB) {
        float d = zB - zA;
        if (d < 0.02f || yBot - yTop < 0.02f || w < 0.02f) {
            return;
        }
        int u = Math.round(176.0f + x0 - d);
        int v = Math.max(0, Math.round(56.5f - zB));
        b.texOffs(Math.max(0, u), v).addBox(x0, yTop, zA, w, yBot - yTop, d);
        sole(b, x0, w, yBot, zA, zB);
    }

    /** thin solid grey-blue plate under the box bottom: hides the (garbled) bottom-face UVs of the planar slices */
    private static void sole(CubeListBuilder b, float x0, float w, float yBot, float zA, float zB) {
        float d = zB - zA;
        if (d < 0.02f || w < 0.02f) {
            return;
        }
        b.texOffs(BOT_U, BOT_V).addBox(x0, yBot, zA, w, 0.05f, d);
    }

    private static void patch(CubeListBuilder b, int u, int v, float x0, float y0, float z0, float w, float h, float d) {
        b.texOffs(u, v).addBox(x0, y0, z0, w, h, d);
    }

    // ---------------------------------------------------------------- wings

    private static void wings(CubeListBuilder b) {
        int n = Math.round(WING_HALF_SPAN / WING_STEP);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < n; ++i) {
                float xa = i * WING_STEP;
                float xm = xa + WING_STEP * 0.5f;
                float zA = leadingEdge(xm);
                float zB = trailingEdge(xm);
                float t = wingThickness(xm);
                float x0 = side > 0 ? xa : -xa - WING_STEP;
                float eps = 0.0f;
                if (i == 0 && side < 0) {
                    continue; // |x| < 0.5 strip is emitted once (side > 0 covers 0..0.5, mirrored below)
                }
                planar(b, x0 - eps, WING_STEP + 0.005f, WING_MID_Y - t * 0.5f, WING_MID_Y + t * 0.5f, zA, zB);
            }
        }
        // centre strip [-0.5, 0] (mirror of the first +x strip)
        float zA = leadingEdge(0.25f);
        float zB = trailingEdge(0.25f);
        planar(b, -WING_STEP, WING_STEP + 0.005f, WING_MID_Y - 1.0f, WING_MID_Y + 1.0f, zA, zB);
    }

    // ---------------------------------------------------------------- nose, intake pocket, hump, tail

    private static void fuselage(CubeListBuilder b) {
        for (float[] r : NOSE) {
            // the two front loft rows used to sample the old black intake paint: use the solid grey-blue patch instead
            boolean front = r[4] >= -29.6f && r[4] <= -27.9f;
            b.texOffs(front ? BOT_U : (int) r[0], front ? BOT_V : (int) r[1]).addBox(r[2], r[3], r[4], r[5], r[6], r[7]);
            sole(b, r[2], r[5], r[3] + r[6], r[4], r[4] + r[7]);
        }
        // front ramp + recessed trapezoid intake (z -26 .. -14)
        final float step = 0.5f;
        for (float zA = -26.0f; zA < -14.0f - 0.01f; zA += step) {
            float zB = zA + step;
            float zc = zA + step * 0.5f;
            float ht = 8.71f + (zc + 26.0f) * 0.0433f;
            float topT = zc < -22.0f ? lerp(-4.4f, -6.8f, (zc + 26.0f) / 4.0f) : -6.8f;
            float hw = zc < -22.0f ? lerp(10.87f, 11.5f, (zc + 26.0f) / 4.0f) : 11.5f + (zc + 22.0f) * 0.0833f;
            float topW = zc < -22.0f ? lerp(-3.43f, -5.176f, (zc + 26.0f) / 4.0f) : -5.176f;
            float pocket = zc < -25.0f ? 0.0f : lerp(8.0f, 3.8f, (zc + 25.0f) / 11.0f);
            if (pocket <= 0.0f) {
                planar(b, -ht, 2.0f * ht, topT, -1.0f, zA, zB);
            } else {
                planar(b, -ht, ht - pocket, topT, -1.0f, zA, zB);
                planar(b, pocket, ht - pocket, topT, -1.0f, zA, zB);
                // grey ramp floor rising to the surface at the front; only the throat stays black
                float fy = lerp(-5.0f, -4.0f, clamp01((zc + 25.0f) / 11.0f)); // starts flush with the nose surface (-5.0 at z=-25)
                patch(b, GRY_U, GRY_V, -pocket, fy, zA, 2.0f * pocket, -1.0f - fy, step + 0.005f);
            }
            planar(b, -hw, hw - ht, topW, -1.0f, zA, zB);
            planar(b, ht, hw - ht, topW, -1.0f, zA, zB);
        }
        // black throat at the back of the intake
        patch(b, BLK_U, BLK_V, -3.7f, -6.75f, -14.04f, 7.4f, 2.75f, 0.05f);

        for (float[] r : HUMP) {
            b.texOffs((int) r[0], (int) r[1]).addBox(r[2], r[3], r[4], r[5], r[6], r[7]);
        }
        sole(b, HUMP[0][2], HUMP[0][5], HUMP[0][3] + HUMP[0][6], HUMP[0][4], HUMP[0][4] + HUMP[0][7]);

        // tail taper (z 24 .. 47), smooth instead of 3 px steps
        final float ts = 0.75f;
        for (float zA = 24.0f; zA < 47.0f - 0.01f; zA += ts) {
            float zB = Math.min(47.0f, zA + ts);
            float zc = (zA + zB) * 0.5f;
            float hT;
            float hW;
            float tT;
            float tW;
            if (zc <= 42.0f) {
                hT = 9.36f - 0.14f * (zc - 24.0f);
                hW = 11.94f - 0.18f * (zc - 24.0f);
                tT = -6.8f + 0.075f * (zc - 24.0f);
                tW = -5.16f + 0.047f * (zc - 24.0f);
            } else {
                float k = (zc - 42.0f) / 5.0f;
                hT = lerp(6.84f, 3.9f, k);
                hW = lerp(8.7f, 4.6f, k);
                tT = lerp(-5.45f, -4.6f, k);
                tW = lerp(-4.31f, -4.2f, k);
            }
            planar(b, -hT, 2.0f * hT, tT, -1.0f, zA, zB);
            planar(b, -hW, hW - hT, tW, -1.0f, zA, zB);
            planar(b, hT, hW - hT, tW, -1.0f, zA, zB);
        }
    }

    // ---------------------------------------------------------------- nozzle + fins

    private static float nozzleRadius(float z) {
        return z <= 47.0f ? 3.5f : lerp(3.5f, 2.55f, clamp01((z - 47.0f) / 8.0f));
    }

    private static void nozzle(PartDefinition body) {
        final int facets = 4; // 4 crossed slabs = octagon
        for (int k = 0; k < facets; ++k) {
            CubeListBuilder b = CubeListBuilder.create();
            float e = 0.006f * k;
            for (float z = NOZ_Z0; z < NOZ_Z1 - 0.01f; z += 1.0f) {
                float r = nozzleRadius(z + 0.5f);
                float w = (float) (2.0 * r * Math.tan(Math.PI / (2.0 * facets))) + 0.03f;
                boolean rim = z >= NOZ_Z1 - 1.01f;
                b.texOffs(rim ? LIP_U : NOZ_U, rim ? LIP_V : NOZ_V).addBox(-w / 2.0f, -r, z - e, w, 2.0f * r, 1.02f + 2.0f * e);
            }
            // black exhaust disc, sticks 0.04 px out of the rim so it never z-fights
            float rr = 1.9f;
            float ww = (float) (2.0 * rr * Math.tan(Math.PI / (2.0 * facets))) + 0.03f;
            b.texOffs(BLK_U, BLK_V).addBox(-ww / 2.0f, -rr, NOZ_Z1 - 0.6f - e, ww, 2.0f * rr, 0.64f + 2.0f * e);
            body.addOrReplaceChild("noz" + k, b, PartPose.offsetAndRotation(0.0f, NOZ_CY, 0.0f, 0.0f, 0.0f, (float) (Math.PI * k / facets)));
        }
    }

    // ---------------------------------------------------------------- entry point

    /** Adds the "body" part (offset y = -10.6 like the original model) to the root and returns it. */
    public static PartDefinition addBody(PartDefinition root) {
        CubeListBuilder b = CubeListBuilder.create();
        wings(b);
        fuselage(b);
        PartDefinition body = root.addOrReplaceChild("body", b, PartPose.offset(0.0f, -10.6f, 0.0f));
        nozzle(body);
        return body;
    }
}
