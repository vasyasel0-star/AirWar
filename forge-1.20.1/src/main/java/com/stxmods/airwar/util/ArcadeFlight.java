/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class ArcadeFlight {
    public static final int INPUT_ARCADE = 512;
    private static final float TURN_DEG = 4.0f;
    /** FPV arcade: share of the gap to the wanted velocity closed each tick. Smaller = more drift. */
    private static final double FPV_GRIP = 0.09;
    /** Same, with the sticks released. Smaller = longer glide (0.1 = the original braking). */
    private static final double FPV_COAST = 0.1;
    /** Fast glide: below FROM braking is unchanged, at TO and above it is the softest. Blocks per tick, x72 = km/h. */
    private static final double FAST_FROM = 1.1;
    private static final double FAST_TO = 2.1;
    /** Braking at full speed. Smaller = more inertia. */
    private static final double FPV_COAST_FAST = 0.045;
    private static final Map<DroneFlight, float[]> STATE = new WeakHashMap<DroneFlight, float[]>();
    /** FPV: smoothed target speed, so acceleration starts gently. */
    private static final java.util.Map<DroneFlight, double[]> TARGET = new java.util.WeakHashMap<DroneFlight, double[]>();


    private ArcadeFlight() {
    }

    private static float wrap180(float f) {
        if ((f %= 360.0f) >= 180.0f) {
            f -= 360.0f;
        }
        if (f < -180.0f) {
            f += 360.0f;
        }
        return f;
    }

    public static void apply(DroneFlight droneFlight, ServerLevel serverLevel) {
        double d;
        double d2;
        double d3;
        double d4;
        double d5;
        double d6;
        double d7;
        int n = droneFlight.input;
        if ((n & 0x200) == 0) {
            if (!STATE.isEmpty()) {
                STATE.remove(droneFlight);
            }
            return;
        }
        Vec3 vec3 = droneFlight.velocity;
        float[] fArray = STATE.get(droneFlight);
        if (fArray == null) {
            fArray = new float[]{droneFlight.pitch, droneFlight.roll, (float)vec3.x, (float)vec3.y, (float)vec3.z};
            STATE.put(droneFlight, fArray);
        } else {
            double d8 = vec3.x - (double)fArray[2];
            double d9 = vec3.y - (double)fArray[3];
            d7 = vec3.z - (double)fArray[4];
            com.stxmods.airwar.content.drone.QuadSpec q = com.stxmods.airwar.content.drone.QuadSpec.of(droneFlight.kind());
            double kept = (double) fArray[2] * fArray[2] + (double) fArray[3] * fArray[3] + (double) fArray[4] * fArray[4];
            boolean hit = q != null && !q.selfLevel()
                    ? kept > 0.09 && vec3.lengthSqr() < kept * 0.09
                    : d8 * d8 + d9 * d9 + d7 * d7 > 0.0625;
            if (hit) {
                TARGET.remove(droneFlight);
                fArray[2] = (float)vec3.x;
                fArray[3] = (float)vec3.y;
                fArray[4] = (float)vec3.z;
            }
        }
        float f = ((n & 1) != 0 ? 1.0f : 0.0f) - ((n & 4) != 0 ? 1.0f : 0.0f);
        float f2 = ((n & 8) != 0 ? 1.0f : 0.0f) - ((n & 2) != 0 ? 1.0f : 0.0f);
        float f3 = ((n & 0x10) != 0 ? 1.0f : 0.0f) - ((n & 0x20) != 0 ? 1.0f : 0.0f);
        boolean bl = n < 0;
        com.stxmods.airwar.content.drone.QuadSpec spec = com.stxmods.airwar.content.drone.QuadSpec.of(droneFlight.kind());
        boolean fpv = spec != null && !spec.selfLevel();
        d7 = (double)droneFlight.kind().getCruiseSpeed() * (fpv ? 1.35 : 0.6);
        double d10 = f > 0.0f ? d7 : d7 * 0.5;
        float f4 = 0.0f;
        if (bl) {
            float f5 = (float)(n >>> 10 & 0x7FF) * 0.17578125f;
            float f6 = (float)(n >>> 21 & 0x3FF) * 0.17595308f - 90.0f;
            f6 = Math.max(-85.0f, Math.min(85.0f, f6));
            f4 = ArcadeFlight.wrap180(f5 - droneFlight.yaw) * 0.5f;
            f4 = Math.max(-45.0f, Math.min(45.0f, f4));
            droneFlight.yaw += f4;
            fArray[0] = fArray[0] + (f6 - fArray[0]) * 0.5f;
            d6 = Math.toRadians(droneFlight.yaw);
            d5 = Math.toRadians(fArray[0]);
            d4 = 1.0;
            double d11 = -Math.sin(d6) * d4;
            double d12 = 0.0;
            double d13 = Math.cos(d6) * d4;
            double d14 = -Math.cos(d6);
            double d15 = -Math.sin(d6);
            double d16 = d7 * 0.7;
            d3 = d11 * (double)f * d10 + d14 * (double)f2 * d16;
            d2 = d12 * (double)f * d10 + (double)f3 * (fpv ? 0.5 : 0.42);
            d = d13 * (double)f * d10 + d15 * (double)f2 * d16;
            float f7 = Math.max(-40.0f, Math.min(40.0f, f4 * 3.0f + f2 * 10.0f));
            fArray[1] = fArray[1] + (f7 - fArray[1]) * 0.3f;
        } else {
            droneFlight.yaw += f2 * (spec != null && !spec.selfLevel() ? 2.0f : 4.0f);
            double d17 = Math.toRadians(droneFlight.yaw);
            d3 = -Math.sin(d17) * (double)f * d10;
            d2 = (double)f3 * (fpv ? 0.5 : 0.42);
            d = Math.cos(d17) * (double)f * d10;
            fArray[0] = fArray[0] + (f * 14.0f - fArray[0]) * 0.25f;
            fArray[1] = fArray[1] + (f2 * 12.0f - fArray[1]) * 0.2f;
        }
        if (d2 > 0.0 && droneFlight.position.y > (double)(serverLevel.getMaxBuildHeight() - 4)) {
            d2 = 0.0;
        }
        double d18 = fpv ? 0.06 : (bl ? 0.07 : 0.12);
        d6 = fpv ? 0.025 : (bl ? 0.16 : 0.12);
        d5 = fpv ? 0.3 : 0.2;
        d4 = fpv ? 0.22 : (bl ? 0.25 : 0.2);
        if (fpv) {
            // inertia: the velocity lives in world space, so a quick turn drifts instead of snapping to the new heading
            double rad = Math.toRadians(droneFlight.yaw);
            double sin = Math.sin(rad);
            double cos = Math.cos(rad);
            double[] t = TARGET.get(droneFlight);
            if (t == null) {
                // smoothed stick input: [0] forward, [1] side
                t = new double[]{-sin * fArray[2] + cos * fArray[4], -cos * fArray[2] - sin * fArray[4]};
                TARGET.put(droneFlight, t);
            }
            boolean pushing = f != 0.0f || (bl && f2 != 0.0f);
            // released sticks brake exactly like before the inertia change
            double ease = pushing ? 0.3 : 0.36;
            t[0] += ((double)f * d10 - t[0]) * ease;
            t[1] += ((bl ? (double)f2 * d7 * 0.467 : 0.0) - t[1]) * ease;
            double wantX = -sin * t[0] - cos * t[1];
            double wantZ = cos * t[0] - sin * t[1];
            double grip = pushing ? FPV_GRIP : FPV_COAST;
            // no W/S at high speed: the drone keeps some momentum; it fades out as the drone slows down
            if (f == 0.0f) {
                double fast = (Math.hypot(fArray[2], fArray[4]) - FAST_FROM) / (FAST_TO - FAST_FROM);
                fast = Math.max(0.0, Math.min(1.0, fast));
                grip += (FPV_COAST_FAST - grip) * fast;
            }
            fArray[2] = (float)(fArray[2] + (wantX - fArray[2]) * grip);
            fArray[4] = (float)(fArray[4] + (wantZ - fArray[4]) * grip);
        } else {
            fArray[2] = (float)((double)fArray[2] + (d3 - (double)fArray[2]) * (Math.abs(d3) > (double)Math.abs(fArray[2]) ? d18 : d6));
            fArray[4] = (float)((double)fArray[4] + (d - (double)fArray[4]) * (Math.abs(d) > (double)Math.abs(fArray[4]) ? d18 : d6));
        }
        fArray[3] = (float)((double)fArray[3] + (d2 - (double)fArray[3]) * (Math.abs(d2) > (double)Math.abs(fArray[3]) ? d5 : d4));
        droneFlight.pitch = fArray[0];
        droneFlight.roll = fArray[1];
        droneFlight.pitchRate = 0.0f;
        droneFlight.rollRate = 0.0f;
        droneFlight.yawRate = 0.0f;
        droneFlight.velocity = new Vec3((double)fArray[2], (double)fArray[3], (double)fArray[4]);
        droneFlight.thrust = droneFlight.throttle = 0.5f + 0.3f * f3;
    }
}

