/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.util.RC;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

/**
 * Adaptive jitter buffer for drone positions. The buffer depth follows the measured packet jitter (e4mc / internet
 * hosts deliver packets in bursts), playback speed is only gently adjusted and the view never snaps back, so the
 * drone no longer "teleports" in the camera on laggy connections.
 */
public final class PosSmooth {
    private static final int CAP = 16;
    private static final double DELAY_MIN = 2.0;
    private static final double DELAY_MAX = 7.0;
    private static final Map<Object, S> STATES = new WeakHashMap<Object, S>();

    private PosSmooth() {
    }

    private static final class S {
        final double[] x = new double[CAP];
        final double[] y = new double[CAP];
        final double[] z = new double[CAP];
        long newest;
        int count;
        double clock;
        boolean clockInit;
        long lastNs;
        boolean haveR;
        double rx;
        double ry;
        double rz;
        double delay = 3.0;
        double jit;
        long lastArrive;
    }

    public static void push(Object key, double px, double py, double pz) {
        try {
            S s;
            synchronized (STATES) {
                s = STATES.computeIfAbsent(key, k -> new S());
            }
            long now = System.nanoTime();
            if (s.lastArrive != 0L) {
                double dt = (now - s.lastArrive) / 5.0E7; // in ticks
                double dev = Math.min(6.0, Math.abs(dt - 1.0));
                s.jit = s.jit * 0.93 + dev * 0.07;
                double target = Math.max(DELAY_MIN, Math.min(DELAY_MAX, DELAY_MIN + s.jit * 5.0));
                // grow quickly, shrink slowly
                s.delay += (target - s.delay) * (target > s.delay ? 0.25 : 0.01);
            }
            s.lastArrive = now;
            if (s.count > 0) {
                int n = (int)(s.newest % CAP);
                double dx = px - s.x[n];
                double dy = py - s.y[n];
                double dz = pz - s.z[n];
                if (dx * dx + dy * dy + dz * dz > 4096.0) {
                    s.count = 0;
                    s.clockInit = false;
                    s.haveR = false;
                }
            }
            ++s.newest;
            int i = (int)(s.newest % CAP);
            s.x[i] = px;
            s.y[i] = py;
            s.z[i] = pz;
            if (s.count < CAP) {
                ++s.count;
            }
        }
        catch (Throwable t) {
            RC.log(t);
        }
    }

    public static Vec3 render(Object key, Vec3 prev, Vec3 cur, float pt) {
        Vec3 fallback = new Vec3(prev.x + (cur.x - prev.x) * (double)pt, prev.y + (cur.y - prev.y) * (double)pt, prev.z + (cur.z - prev.z) * (double)pt);
        try {
            S s;
            synchronized (STATES) {
                s = STATES.get(key);
            }
            if (s == null || s.count < 3) {
                return fallback;
            }
            long now = FeedCamFix.now();
            double delay = s.delay;
            if (!s.clockInit) {
                s.clock = (double)s.newest - delay;
                s.clockInit = true;
                s.lastNs = now;
            }
            double d = (double)(now - s.lastNs) / 1.0E9;
            if (d > 0.002 || !s.haveR) {
                if (d > 0.25) {
                    d = 0.25;
                }
                s.lastNs = now;
                s.clock += d * 20.0;
                double err = (double)s.newest - delay - s.clock;
                if (Math.abs(err) > delay + 10.0) {
                    // really lost the stream: resync
                    s.clock = (double)s.newest - delay;
                } else {
                    // gentle catch-up: playback speed stays within roughly 0.6x .. 1.8x
                    double corr = err * Math.min(1.0, d * 1.2);
                    corr = Math.max(-d * 12.0, Math.min(d * 16.0, corr));
                    s.clock += corr;
                }
                double c = s.clock;
                long oldest = s.newest - (long)s.count + 1L;
                if (c < (double)oldest) {
                    c = oldest;
                }
                long base = (long)Math.floor(c);
                double fr = c - (double)base;
                if (base >= s.newest) {
                    int a = (int)(s.newest % CAP);
                    int b = (int)((s.newest - 1L) % CAP);
                    double e = Math.min(2.0, c - (double)s.newest);
                    s.rx = s.x[a] + (s.x[a] - s.x[b]) * e;
                    s.ry = s.y[a] + (s.y[a] - s.y[b]) * e;
                    s.rz = s.z[a] + (s.z[a] - s.z[b]) * e;
                } else {
                    int a = (int)(base % CAP);
                    int b = (int)((base + 1L) % CAP);
                    s.rx = s.x[a] + (s.x[b] - s.x[a]) * fr;
                    s.ry = s.y[a] + (s.y[b] - s.y[a]) * fr;
                    s.rz = s.z[a] + (s.z[b] - s.z[a]) * fr;
                }
                s.haveR = true;
            }
            return new Vec3(s.rx, s.ry, s.rz);
        }
        catch (Throwable t) {
            RC.log(t);
            return fallback;
        }
    }
}
