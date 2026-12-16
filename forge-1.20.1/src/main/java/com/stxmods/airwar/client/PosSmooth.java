/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.stxmods.airwar.client.PosSmooth$S
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.PosSmooth;
import com.stxmods.airwar.util.RC;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

public final class PosSmooth {
    private static final int CAP = 16;
    private static final double DELAY = 3.0; // jitter buffer in ticks (was 1.0): smooths uneven packets over e4mc / internet
    private static final double TPS = 20.0;
    private static final Map<Object, S> STATES = new WeakHashMap<Object, S>();

    private PosSmooth() {
    }

    private static final class S {
        final double[] x = new double[16];
        final double[] y = new double[16];
        final double[] z = new double[16];
        long newest;
        int count;
        double clock;
        boolean clockInit;
        long lastNs;
        boolean haveR;
        double rx;
        double ry;
        double rz;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void push(Object object2, double d, double d2, double d3) {
        try {
            double d4;
            double d5;
            int n;
            double d6;
            S s;
            Map<Object, S> map = STATES;
            synchronized (map) {
                s = STATES.computeIfAbsent(object2, object -> new S());
            }
            if (s.count > 0 && (d6 = d - s.x[n = (int)(s.newest % 16L)]) * d6 + (d5 = d2 - s.y[n]) * d5 + (d4 = d3 - s.z[n]) * d4 > 4096.0) {
                s.count = 0;
                s.clockInit = false;
                s.haveR = false;
            }
            ++s.newest;
            int n2 = (int)(s.newest % 16L);
            s.x[n2] = d;
            s.y[n2] = d2;
            s.z[n2] = d3;
            if (s.count < 16) {
                ++s.count;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Vec3 render(Object object, Vec3 vec3, Vec3 vec32, float f) {
        Vec3 vec33 = new Vec3(vec3.x + (vec32.x - vec3.x) * (double)f, vec3.y + (vec32.y - vec3.y) * (double)f, vec3.z + (vec32.z - vec3.z) * (double)f);
        try {
            double d;
            S s;
            Map<Object, S> map = STATES;
            synchronized (map) {
                s = STATES.get(object);
            }
            if (s == null || s.count < 3) {
                return vec33;
            }
            long l = FeedCamFix.now();
            if (!s.clockInit) {
                s.clock = (double)s.newest - DELAY;
                s.clockInit = true;
                s.lastNs = l;
            }
            if ((d = (double)(l - s.lastNs) / 1.0E9) > 0.002 || !s.haveR) {
                if (d > 0.25) {
                    d = 0.25;
                }
                s.lastNs = l;
                s.clock += d * 20.0;
                double d2 = (double)s.newest - DELAY - s.clock;
                s.clock = Math.abs(d2) > DELAY + 3.0 ? (double)s.newest - DELAY : (s.clock += d2 * Math.min(1.0, d * 1.2));
                double d3 = s.clock;
                long l2 = s.newest - (long)s.count + 1L;
                if (d3 < (double)l2) {
                    d3 = l2;
                }
                long l3 = (long)Math.floor(d3);
                double d4 = d3 - (double)l3;
                if (l3 >= s.newest) {
                    int n = (int)(s.newest % 16L);
                    int n2 = (int)((s.newest - 1L) % 16L);
                    double d5 = Math.min(1.0, d3 - (double)s.newest);
                    s.rx = s.x[n] + (s.x[n] - s.x[n2]) * d5;
                    s.ry = s.y[n] + (s.y[n] - s.y[n2]) * d5;
                    s.rz = s.z[n] + (s.z[n] - s.z[n2]) * d5;
                } else {
                    int n = (int)(l3 % 16L);
                    int n3 = (int)((l3 + 1L) % 16L);
                    s.rx = s.x[n] + (s.x[n3] - s.x[n]) * d4;
                    s.ry = s.y[n] + (s.y[n3] - s.y[n]) * d4;
                    s.rz = s.z[n] + (s.z[n3] - s.z[n]) * d4;
                }
                s.haveR = true;
            }
            return new Vec3(s.rx, s.ry, s.rz);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return vec33;
        }
    }
}

