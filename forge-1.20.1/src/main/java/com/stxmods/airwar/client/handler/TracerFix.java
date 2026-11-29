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
package com.stxmods.airwar.client.handler;

import net.minecraft.world.phys.Vec3;

public final class TracerFix {
    private static double head(double d, int n) {
        return Math.min(d, (double)(n + 1) * Math.max(d / 3.0, 24.0));
    }

    public static Vec3 start(Vec3 vec3, Vec3 vec32, int n) {
        Vec3 vec33 = vec32.subtract(vec3);
        double d = vec33.length();
        if (d < 1.0E-4) {
            return vec3;
        }
        double d2 = Math.max(0.0, TracerFix.head(d, n) - 2.2);
        return vec3.add(vec33.scale(d2 / d));
    }

    public static Vec3 end(Vec3 vec3, Vec3 vec32, int n) {
        Vec3 vec33 = vec32.subtract(vec3);
        double d = vec33.length();
        if (d < 1.0E-4) {
            return vec32;
        }
        return vec3.add(vec33.scale(TracerFix.head(d, n) / d));
    }
}

