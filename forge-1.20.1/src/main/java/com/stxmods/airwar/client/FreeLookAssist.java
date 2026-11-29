/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.FreeLook;

final class FreeLookAssist {
    private static boolean forward;

    private FreeLookAssist() {
    }

    static void tick(int n, int n2, double d, double d2) {
        forward = (n & 1) != 0;
        FreeLook.tick(n, n2, d, d2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void advance(double d, double d2, double d3, double d4) {
        double d5 = AirSystemClientConfig.wAssist();
        double d6 = 1.0 + (d5 - 1.0) * 0.27;
        if (!forward || d5 <= 1.0001) {
            FreeLook.advance(d, d2, d3, d4);
            return;
        }
        double d7 = d4 * d6;
        double d8 = d3 > 1.0E-4 && d7 > 1.0E-4 ? d / (d3 * d7) : 0.0;
        d8 = Math.max(-1.0, Math.min(1.0, d8));
        double d9 = FreeLook.padYaw;
        double d10 = FreeLook.yawSpeed;
        try {
            FreeLook.padYaw = d9 + d8;
            FreeLook.yawSpeed = Math.min(1.0, d10 * d6);
            FreeLook.advance(d, d2, d3, d7);
        }
        finally {
            FreeLook.padYaw = d9;
            FreeLook.yawSpeed = d10;
        }
    }
}

