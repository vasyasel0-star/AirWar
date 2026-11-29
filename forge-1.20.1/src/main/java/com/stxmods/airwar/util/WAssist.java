/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.util.AcroQuat;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WAssist {
    private static final int TAG = 0x40000000;

    private WAssist() {
    }

    public static void assist(DroneFlight droneFlight, Quaternionf quaternionf, float f) {
        AcroQuat.assist(droneFlight, quaternionf, f);
        int n = droneFlight.input;
        if ((n & ~(n >>> 1) & 0x40000000) == 0 || (n & 1) == 0) {
            return;
        }
        double d = WAssist.k(AirSystemClientConfig.wAssist());
        if (d <= 0.0) {
            return;
        }
        Vec3 vec3 = droneFlight.velocity;
        Vector3f vector3f = quaternionf.transform(new Vector3f(0.0f, 0.0f, 1.0f));
        double[] dArray = WAssist.target(vector3f.x, vector3f.y, vector3f.z, (n & 0x10) != 0);
        double[] dArray2 = WAssist.steer(vec3.x, vec3.y, vec3.z, dArray[0], dArray[1], dArray[2], d);
        droneFlight.velocity = new Vec3(dArray2[0], dArray2[1], dArray2[2]);
    }

    static double k(double d) {
        return Math.max(0.0, Math.min(0.5, 0.0667 * (d - 1.0)));
    }

    static double[] target(double d, double d2, double d3, boolean bl) {
        double d4 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
        if (d4 < 1.0E-6) {
            return new double[]{d, d2, d3};
        }
        d /= d4;
        d2 /= d4;
        d3 /= d4;
        double d5 = Math.asin(Math.max(-1.0, Math.min(1.0, d2)));
        if (d5 >= 0.0) {
            return new double[]{d, d2, d3};
        }
        double d6 = Math.toRadians(bl ? 35.0 : 10.0);
        double d7 = Math.min(0.0, d5 + d6);
        double d8 = Math.sqrt(d * d + d3 * d3);
        if (d8 < 0.001) {
            return new double[]{d, d2, d3};
        }
        double d9 = Math.cos(d7);
        return new double[]{d / d8 * d9, Math.sin(d7), d3 / d8 * d9};
    }

    static double[] steer(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
        double d8 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
        double d9 = Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
        if (d8 < 0.02 || d9 < 1.0E-6) {
            return new double[]{d, d2, d3};
        }
        double d10 = d / d8 * (1.0 - d7) + d4 / d9 * d7;
        double d11 = d2 / d8 * (1.0 - d7) + d5 / d9 * d7;
        double d12 = d3 / d8 * (1.0 - d7) + d6 / d9 * d7;
        double d13 = Math.sqrt(d10 * d10 + d11 * d11 + d12 * d12);
        if (d13 < 1.0E-6) {
            return new double[]{d, d2, d3};
        }
        return new double[]{d10 / d13 * d8, d11 / d13 * d8, d12 / d13 * d8};
    }
}

