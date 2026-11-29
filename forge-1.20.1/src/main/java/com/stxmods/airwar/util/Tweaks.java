/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.ArrayList;
import java.util.Locale;

public final class Tweaks {
    private static DroneKind[] cache;

    private Tweaks() {
    }

    public static DroneKind[] kinds() {
        DroneKind[] droneKindArray = cache;
        if (droneKindArray == null) {
            ArrayList<DroneKind> arrayList = new ArrayList<DroneKind>();
            for (DroneKind droneKind : DroneKind.values()) {
                if ("pd_2".equals(droneKind.getId())) continue;
                arrayList.add(droneKind);
            }
            cache = droneKindArray = arrayList.toArray(new DroneKind[0]);
        }
        return (DroneKind[])droneKindArray.clone();
    }

    public static int indexOf(DroneKind droneKind) {
        DroneKind[] droneKindArray = Tweaks.kinds();
        for (int i = 0; i < droneKindArray.length; ++i) {
            if (droneKindArray[i] != droneKind) continue;
            return i;
        }
        return 0;
    }

    public static boolean notBullet(Object object) {
        return !Tweaks.isBullet(object);
    }

    public static boolean isBullet(Object object) {
        if (object == null) {
            return false;
        }
        String string = object.getClass().getName();
        String string2 = string.substring(string.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
        if (string2.contains("bullet")) {
            return true;
        }
        return string.startsWith("com.atsuishio.superbwarfare") && string2.equals("projectileentity");
    }

    private static double crashDistance(double d) {
        return Math.max(Math.min(d * 80.0, 92.0), 10.0);
    }

    public static double glideDecay(double d, double d2) {
        return 1.0;
    }

    public static double aheadX(double d, double d2) {
        double d3 = Math.sqrt(d * d + d2 * d2);
        return d3 < 1.0E-6 ? 0.0 : d / d3 * Tweaks.crashDistance(d3);
    }

    public static double aheadZ(double d, double d2) {
        double d3 = Math.sqrt(d * d + d2 * d2);
        return d3 < 1.0E-6 ? 0.0 : d2 / d3 * Tweaks.crashDistance(d3);
    }

    public static double sinkK(double d, double d2, double d3) {
        double d4 = Math.sqrt(d2 * d2 + d3 * d3);
        double d5 = Math.max(20.0, Math.min(400.0, Tweaks.crashDistance(d4) / Math.max(d4, 0.3)));
        return Math.max(d, 3.0) / (d5 * d5);
    }

    public static double sinkAt(double d, int n) {
        return -d * (2.0 * (double)n - 1.0);
    }

    public static double decay(double d) {
        return d > 0.0 ? d : 0.96;
    }
}

