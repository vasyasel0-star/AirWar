/*
 * AirWar
 * Copyright (C) 2026 stx-mods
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
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.FeedUi;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.FreeLook;
import com.stxmods.airwar.client.FreeLookAssist;
import com.stxmods.airwar.client.FreeLookFix;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.stxmods.airwar.util.RC;
import org.lwjgl.glfw.GLFW;

public final class MouseAcro {
    public static boolean enabled;
    private static boolean grabbed;
    private static long lastApplyNs;

    private MouseAcro() {
    }

    public static void add(double d, double d2) {
    }

    public static void reset() {
        grabbed = false;
        FreeLook.reset();
    }

    public static int apply(int n, boolean bl) {
        Object object;
        if (JamClient.locked()) {
            return n;
        }
        FreeLookFix.ensureGrab();
        double d = 24.0;
        double d2 = 22.0;
        try {
            QuadSpec quadSpec;
            object = ClientDroneStore.byNetId(FlightMode.feedNetId);
            if (object != null && (quadSpec = QuadSpec.of(((ClientDroneStore.ClientDrone)object).kind())) != null) {
                d = quadSpec.rate();
                d2 = quadSpec.yawRate();
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            object = throwable;
        }
        long l = System.nanoTime();
        if (l - lastApplyNs > 1000000000L) {
            grabbed = false;
        }
        lastApplyNs = l;
        if (!grabbed) {
            grabbed = true;
            try {
                long l2 = GLFW.glfwGetCurrentContext();
                if (l2 != 0L && GLFW.glfwGetInputMode((long)l2, (int)208897) != 212995) {
                    GLFW.glfwSetInputMode((long)l2, (int)208897, (int)212995);
                }
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
            }
        }
        int n2 = n & 0x30;
        int n3 = FreeLook.padBits();
        int n4 = 0;
        if (n2 != 0) {
            n4 = FreeLook.precise() ? 6 : 15;
        } else if ((n3 & 0x30) != 0) {
            n4 = FreeLook.padMag();
        }
        int n5 = 0;
        if (((n |= n3) & 0x88) != 0) {
            n5 |= 0x80;
        }
        if ((n & 0x42) != 0) {
            n5 |= 0x40;
        }
        FreeLookAssist.tick((n &= 0xFFFFFF35) | n5, FlightMode.feedNetId, d, d2);
        FreeLook.send(FlightMode.feedNetId);
        return n | 0x40000000 | 0x20000 | 0x2000000 | (n4 & 0xF) << 26;
    }

    public static String acroKey() {
        return FeedUi.modeKey(enabled ? "screen.airwar.feed.mode_acro_mouse" : "screen.airwar.feed.mode_acro");
    }
}

