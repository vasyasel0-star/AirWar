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
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.stxmods.airwar.util.AcroNet;
import com.stxmods.airwar.util.ArcadeFlight;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

public final class FlightAssist {
    private static final Map<DroneFlight, Float> YAW = new WeakHashMap<DroneFlight, Float>();
    private static final Map<DroneFlight, int[]> DESCENT = new WeakHashMap<DroneFlight, int[]>();
    private static final double GRAVITY = 0.024525;
    private static final double DAMP_K = 0.102;
    private static final double SMOOTH = 0.5;
    private static final double SINK_SPEED = -0.09;

    private FlightAssist() {
    }

    public static void apply$orig(DroneFlight droneFlight, ServerLevel serverLevel) {
        double d;
        Object object;
        boolean bl;
        int n = droneFlight.input;
        boolean bl2 = bl = (n & 0x200) != 0;
        if (bl && (object = YAW.get(droneFlight)) != null) {
            droneFlight.yaw = ((Float)object).floatValue();
        }
        ArcadeFlight.apply(droneFlight, serverLevel);
        if (bl) {
            YAW.put(droneFlight, Float.valueOf(droneFlight.yaw));
            DESCENT.remove(droneFlight);
            return;
        }
        if (!YAW.isEmpty()) {
            YAW.remove(droneFlight);
        }
        object = DESCENT.get(droneFlight);
        if ((n & 0x10) != 0) {
            if (object != null) {
                DESCENT.remove(droneFlight);
            }
            return;
        }
        if ((n & 0x20) != 0) {
            if (object == null) {
                DESCENT.put(droneFlight, new int[]{0});
            } else {
                ((int[])object)[0] = 0;
            }
            return;
        }
        QuadSpec quadSpec = QuadSpec.of(droneFlight.kind());
        if (quadSpec == null) {
            return;
        }
        float f = quadSpec.thrustToWeight();
        if (f <= 0.01f) {
            return;
        }
        double d2 = droneFlight.velocity.y;
        double d3 = 0.0;
        if (object != null) {
            int[] iArray = (int[])object;
            iArray[0] = iArray[0] + 1;
            if (iArray[0] > 10 && Math.abs(d2) < 0.004) {
                DESCENT.remove(droneFlight);
            } else {
                d3 = -0.09;
            }
        }
        if ((d = Math.cos(Math.toRadians(droneFlight.pitch)) * Math.cos(Math.toRadians(droneFlight.roll))) < 0.3) {
            return;
        }
        double d4 = 1.0 / (double)f / d;
        double d5 = (d2 - d3) * 0.102 / ((double)f * 0.024525);
        double d6 = d4 - d5;
        if (d6 < 0.0) {
            d6 = 0.0;
        }
        if (d6 > 1.0) {
            d6 = 1.0;
        }
        droneFlight.throttle += (float)((d6 - (double)droneFlight.throttle) * 0.5);
    }

    public static void apply(DroneFlight droneFlight, ServerLevel serverLevel) {
        if (!AcroNet.post(droneFlight, serverLevel)) {
            FlightAssist.apply$orig(droneFlight, serverLevel);
        }
    }
}

