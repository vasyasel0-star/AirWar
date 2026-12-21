/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.glfw.GLFW
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.util.RC;
import org.lwjgl.glfw.GLFW;

public final class FreeLookFix {
    private static final int GLFW_CURSOR = 208897;
    private static final int CURSOR_DISABLED = 212995;
    private static boolean userFree;
    private static long lastCallNs;

    private FreeLookFix() {
    }

    public static void ensureGrab() {
      if (FlightMode.userFree) {
         return;
      }
        if (JamClient.locked()) {
            return;
        }
        try {
            long l = System.nanoTime();
            if (l - lastCallNs > 1000000000L) {
                userFree = false;
            }
            lastCallNs = l;
            long l2 = GLFW.glfwGetCurrentContext();
            if (l2 == 0L) {
                return;
            }
            boolean bl = GLFW.glfwGetKey((long)l2, (int)342) == 1 || GLFW.glfwGetKey((long)l2, (int)346) == 1;
            int n = GLFW.glfwGetInputMode((long)l2, (int)208897);
            if (bl) {
                userFree = true;
            } else if (n == 212995) {
                userFree = false;
            }
            if (n != 212995 && !userFree) {
                GLFW.glfwSetInputMode((long)l2, (int)208897, (int)212995);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static double[] toEuler(double d, double d2, double d3, double d4) {
        double d5;
        double d6;
        double d7 = 2.0 * (d2 * d4 + d * d3);
        double d8 = 1.0 - 2.0 * (d2 * d2 + d3 * d3);
        double d9 = 2.0 * (d3 * d4 - d * d2);
        double d10 = 2.0 * (d2 * d3 + d * d4);
        double d11 = 1.0 - 2.0 * (d2 * d2 + d4 * d4);
        double d12 = Math.asin(Math.max(-1.0, Math.min(1.0, -d9)));
        if (Math.abs(d9) > 0.999999999) {
            double d13 = 1.0 - 2.0 * (d3 * d3 + d4 * d4);
            double d14 = 2.0 * (d2 * d4 - d * d3);
            d6 = -Math.atan2(-d14, d13);
            d5 = 0.0;
        } else {
            d6 = -Math.atan2(d7, d8);
            d5 = Math.atan2(d10, d11);
        }
        return new double[]{Math.toDegrees(d6), Math.toDegrees(d12), Math.toDegrees(d5)};
    }
}

