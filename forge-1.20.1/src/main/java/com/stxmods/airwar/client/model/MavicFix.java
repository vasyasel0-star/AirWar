/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.PartPose
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;

public final class MavicFix {
    public static final float S = 0.74f;
    private static int idx;
    private static final float[][] ROPE;

    private MavicFix() {
    }

    public static void reset() {
        idx = 0;
    }

    public static int next() {
        return idx++;
    }

    private static float[] fac(int n) {
        switch (n) {
            case 19: 
            case 23: {
                return new float[]{1.0f, 0.55f, 0.5f};
            }
            case 20: 
            case 21: 
            case 24: 
            case 25: {
                return new float[]{0.55f, 1.0f, 0.5f};
            }
            case 22: 
            case 26: {
                return new float[]{1.0f, 0.55f, 0.5f};
            }
            case 38: {
                return new float[]{1.0f, 0.5f, 0.6f};
            }
            case 63: 
            case 68: 
            case 80: 
            case 85: {
                return new float[]{0.001f, 0.001f, 0.001f};
            }
        }
        return null;
    }

    public static float[] xf(int n, float f, float f2, float f3, float f4, float f5, float f6) {
        int n2 = n >= 64 && n <= 67 ? n - 64 : (n >= 81 && n <= 84 ? n - 81 : -1);
        if (n2 >= 0) {
            f = ROPE[n2][0];
            f3 = ROPE[n2][1];
            f2 = 2.6f;
            f4 = 0.14f;
            f5 = 3.6f;
            f6 = 0.14f;
        } else {
            float[] fArray = MavicFix.fac(n);
            if (fArray != null) {
                f += (1.0f - fArray[0]) * f4 / 2.0f;
                f2 += (1.0f - fArray[1]) * f5 / 2.0f;
                f3 += (1.0f - fArray[2]) * f6 / 2.0f;
                f4 *= fArray[0];
                f5 *= fArray[1];
                f6 *= fArray[2];
            }
            if (n >= 69 && n <= 79 || n >= 86 && n <= 96) {
                f2 += 2.2f;
            }
        }
        return new float[]{f * 0.74f, f2 * 0.74f, f3 * 0.74f, f4 * 0.74f, f5 * 0.74f, f6 * 0.74f};
    }

    public static PartPose off(float f, float f2, float f3) {
        return PartPose.offset((float)(f * 0.74f), (float)(f2 * 0.74f), (float)(f3 * 0.74f));
    }

    public static PartPose offRot(float f, float f2, float f3, float f4, float f5, float f6) {
        return PartPose.offsetAndRotation((float)(f * 0.74f), (float)(f2 * 0.74f), (float)(f3 * 0.74f), (float)f4, (float)f5, (float)f6);
    }

    static {
        ROPE = new float[][]{{-1.3f, -1.1f}, {1.2f, -1.1f}, {-1.3f, 1.0f}, {1.2f, 1.0f}};
    }
}

