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
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

public final class AcroNet {
    public static final int TAG = 0x40000000;
    private static final long FRESH_NS = 500000000L;
    private static final float INV = 0.70710677f;
    public static final double BOOST = 2.9;
    private static final Map<DroneFlight, Q> M = Collections.synchronizedMap(new WeakHashMap());

    private AcroNet() {
    }

    public static void deliver(DroneFlight droneFlight, DroneInputPayload droneInputPayload) {
        int n = droneInputPayload.entityId();
        if ((n & 0x40000000) == 0) {
            droneFlight.setInput(droneInputPayload.inputMask());
            Q q = M.get(droneFlight);
            if (q == null) {
                q = new Q();
                M.put(droneFlight, q);
            }
            ++q.seq;
            return;
        }
        int n2 = droneInputPayload.inputMask();
        int n3 = n2 >>> 30;
        double[] dArray = new double[4];
        double d = 0.0;
        int n4 = 20;
        for (int i = 0; i < 4; ++i) {
            double d2;
            if (i == n3) continue;
            int n5 = n2 >>> n4 & 0x3FF;
            n4 -= 10;
            dArray[i] = d2 = ((double)n5 / 1023.0 - 0.5) * 2.0 * 0.7071067690849304;
            d += d2 * d2;
        }
        dArray[n3] = Math.sqrt(Math.max(0.0, 1.0 - d));
        Q q = M.get(droneFlight);
        if (q == null) {
            q = new Q();
            M.put(droneFlight, q);
        }
        q.x = dArray[0];
        q.y = dArray[1];
        q.z = dArray[2];
        q.w = dArray[3];
        q.ns = System.nanoTime();
    }

    public static void pre(DroneFlight droneFlight) {
        double d;
        double d2;
        int n = droneFlight.input;
        if ((n & ~(n >>> 1) & 0x40000000) == 0) {
            return;
        }
        Q q = M.get(droneFlight);
        if (q != null) {
            q.active = false;
        }
        if (q == null || System.nanoTime() - q.ns > 500000000L) {
            return;
        }
        if (q.seq != q.lastSeq) {
            q.lastSeq = q.seq;
            int n2 = droneFlight.input;
            q.up = (n2 & 0x10) != 0;
            q.down = !q.up && (n2 & 0x20) != 0;
            q.brake = (n2 & 4) != 0;
            int n3 = n2 >> 26 & 0xF;
            q.mag = n3 == 0 ? 15 : n3;
        }
        droneFlight.input &= 0xFFFFFFCB;
        q.active = true;
        double d3 = Math.sqrt(q.w * q.w + q.x * q.x + q.y * q.y + q.z * q.z);
        if (!(d3 > 1.0E-6)) {
            return;
        }
        double d4 = q.w / d3;
        double d5 = q.x / d3;
        double d6 = q.y / d3;
        double d7 = q.z / d3;
        double d8 = 2.0 * (d6 * d7 - d4 * d5);
        double d9 = Math.asin(Math.max(-1.0, Math.min(1.0, -d8)));
        if (Math.abs(d8) > 0.999999999) {
            double d10 = 1.0 - 2.0 * (d6 * d6 + d7 * d7);
            double d11 = 2.0 * (d5 * d7 - d4 * d6);
            d2 = -Math.atan2(-d11, d10);
            d = 0.0;
        } else {
            d2 = -Math.atan2(2.0 * (d5 * d7 + d4 * d6), 1.0 - 2.0 * (d5 * d5 + d6 * d6));
            d = Math.atan2(2.0 * (d5 * d6 + d4 * d7), 1.0 - 2.0 * (d5 * d5 + d7 * d7));
        }
        droneFlight.yaw = (float)Math.toDegrees(d2);
        droneFlight.pitch = (float)Math.toDegrees(d9);
        droneFlight.roll = (float)Math.toDegrees(d);
        droneFlight.yawRate = 0.0f;
        droneFlight.pitchRate = 0.0f;
        droneFlight.rollRate = 0.0f;
    }

    public static boolean up(DroneFlight droneFlight) {
        Q q = M.get(droneFlight);
        return q != null && q.active && q.up;
    }

    public static boolean post(DroneFlight droneFlight, net.minecraft.server.level.ServerLevel level) {
        Q q = M.get(droneFlight);
        if (q == null || !q.active) {
            return false;
        }
        q.active = false;
        QuadSpec quadSpec = QuadSpec.of(droneFlight.kind());
        if (quadSpec == null) {
            return false;
        }
        float f = quadSpec.thrustToWeight();
        if (f <= 0.01f) {
            return false;
        }
        Vec3 vec3 = droneFlight.velocity;
        if (q.brake) {
            droneFlight.velocity = vec3 = new Vec3(vec3.x * 0.8, vec3.y, vec3.z * 0.8);
        }
        double d = q.up ? 1.0 : (q.down ? -1.0 : 0.0);
        double d2 = d * ((double)q.mag / 15.0) * (d > 0.0 ? 0.8 - 0.2 * Lift.spaceScale(level, droneFlight.position) : 0.22);
        q.vt += (d2 - q.vt) * (q.up ? 0.6 : 0.25);
        double d3 = Math.cos(Math.toRadians(droneFlight.pitch)) * Math.cos(Math.toRadians(droneFlight.roll));
        if (d3 < 0.3) {
            if (q.up && d3 > 0.0) {
                droneFlight.throttle = 1.0f;
                droneFlight.thrust = Math.max(droneFlight.thrust, 0.6f);
            }
            return true;
        }
        double d5 = q.up ? 1.5 + (BOOST - 1.5) * Lift.spaceScale(level, droneFlight.position) : 1.0;
        double d4 = (q.up ? 0.45 : 0.2) / 0.024525;
        double d6 = (1.0 / d3 + (q.vt - vec3.y) * d4) / ((double)f * d5);
        d6 = Math.max(0.0, Math.min(1.0, d6));
        droneFlight.throttle = (float)d6;
        droneFlight.thrust = (float)d6;
        return true;
    }

    private static final class Q {
        double w = 1.0;
        double x;
        double y;
        double z;
        long ns;
        int seq;
        int lastSeq;
        boolean up;
        boolean down;
        boolean brake;
        boolean active;
        int mag = 15;
        double vt;

        private Q() {
        }
    }
}

