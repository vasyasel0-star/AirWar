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

public final class FreeLookLead {
    private FreeLookLead() {
    }

    private static double[] mul(double[] dArray, double[] dArray2) {
        return new double[]{dArray[0] * dArray2[0] - dArray[1] * dArray2[1] - dArray[2] * dArray2[2] - dArray[3] * dArray2[3], dArray[0] * dArray2[1] + dArray[1] * dArray2[0] + dArray[2] * dArray2[3] - dArray[3] * dArray2[2], dArray[0] * dArray2[2] - dArray[1] * dArray2[3] + dArray[2] * dArray2[0] + dArray[3] * dArray2[1], dArray[0] * dArray2[3] + dArray[1] * dArray2[2] - dArray[2] * dArray2[1] + dArray[3] * dArray2[0]};
    }

    public static double[] lead(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        double d9;
        double d10;
        double[] dArray = new double[]{d, d2, d3, d4};
        double d11 = d5 * 1.5;
        double d12 = Math.max(-d11, Math.min(d11, d6));
        double d13 = Math.toRadians(-d12) * 0.5;
        dArray = FreeLookLead.mul(dArray, new double[]{Math.cos(d13), 0.0, Math.sin(d13), 0.0});
        double d14 = Math.toRadians(d7);
        double d15 = Math.sqrt(d14 * d14 + (d10 = Math.toRadians(d8)) * d10);
        if (d15 > 1.0E-9) {
            d9 = Math.sin(d15 * 0.5) / d15;
            dArray = FreeLookLead.mul(dArray, new double[]{Math.cos(d15 * 0.5), d14 * d9, 0.0, d10 * d9});
        }
        if ((d9 = Math.sqrt(dArray[0] * dArray[0] + dArray[1] * dArray[1] + dArray[2] * dArray[2] + dArray[3] * dArray[3])) > 1.0E-9) {
            int n = 0;
            while (n < 4) {
                int n2 = n++;
                dArray[n2] = dArray[n2] / d9;
            }
        } else {
            dArray = new double[]{1.0, 0.0, 0.0, 0.0};
        }
        return dArray;
    }
}

