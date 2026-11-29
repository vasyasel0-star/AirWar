/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.FeedCam;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.PadInput;
import net.minecraftforge.client.event.ViewportEvent;

final class ArcadeBank {
    private static boolean have;
    private static long lastNs;
    private static float lastYaw;
    private static float bank;
    private static float keyRoll;
    private static float keyPitch;
    private static int keys;
    private static long keysNs;

    private ArcadeBank() {
    }

    static void keys(int n) {
        keys = n;
        keysNs = System.nanoTime();
    }

    private static float wrap180(float f) {
        if ((f %= 360.0f) >= 180.0f) {
            f -= 360.0f;
        }
        if (f < -180.0f) {
            f += 360.0f;
        }
        return f;
    }

    private static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    static void cam(ViewportEvent.ComputeCameraAngles computeCameraAngles) {
        float f;
        boolean bl;
        long l = System.nanoTime();
        float f2 = have ? Math.min(0.1f, (float)(l - lastNs) / 1.0E9f) : 0.0f;
        boolean bl2 = bl = have && l - lastNs < 250000000L;
        if (f2 > 0.0f && PadInput.refresh()) {
            double d = AirSystemClientConfig.padSensitivity();
            double d2 = PadInput.axis(AirSystemClientConfig.bindRoll()) * d;
            double d3 = PadInput.pitch() * d;
            if (d2 != 0.0 || d3 != 0.0) {
                f = FlightMode.headYaw + (float)(d2 * 150.0 * (double)f2);
                if ((f %= 360.0f) < 0.0f) {
                    f += 360.0f;
                }
                FlightMode.headYaw = f;
                FlightMode.headPitch = ArcadeBank.clamp(FlightMode.headPitch + (float)(d3 * 110.0 * (double)f2), -85.0f, 85.0f);
                computeCameraAngles.setYaw(FlightMode.headYaw);
                computeCameraAngles.setPitch(FlightMode.headPitch);
            }
        }
        FeedCam.cam(computeCameraAngles);
        float f3 = AirSystemClientConfig.arcadeBank();
        float f4 = AirSystemClientConfig.arcadeBankStrafe();
        float f5 = AirSystemClientConfig.arcadeBankPitch();
        float f6 = FlightMode.headYaw;
        if (f2 > 0.0f && bl) {
            float f7 = ArcadeBank.wrap180(f6 - lastYaw) / f2;
            float f8 = Math.min(35.0f, 18.0f * Math.abs(f3));
            f = ArcadeBank.clamp(f7 * 0.1f * f3, -f8, f8);
            bank += (f - bank) * (1.0f - (float)Math.exp(-f2 / 0.1f));
            int n = l - keysNs < 250000000L ? keys : 0;
            float f9 = ((n & 8) != 0 ? 1.0f : 0.0f) - ((n & 2) != 0 ? 1.0f : 0.0f);
            float f10 = ((n & 1) != 0 ? 1.0f : 0.0f) - ((n & 4) != 0 ? 1.0f : 0.0f);
            float f11 = ArcadeBank.clamp(f9 * 18.0f * f3 * f4, -35.0f, 35.0f);
            float f12 = ArcadeBank.clamp(f10 * 18.0f * f3 * f5, -45.0f, 45.0f);
            float f13 = 1.0f - (float)Math.exp(-f2 / 0.12f);
            keyRoll += (f11 - keyRoll) * f13;
            keyPitch += (f12 - keyPitch) * f13;
        } else {
            bank = 0.0f;
            keyRoll = 0.0f;
            keyPitch = 0.0f;
        }
        have = true;
        lastNs = l;
        lastYaw = f6;
        if (f3 != 0.0f) {
            computeCameraAngles.setRoll(ArcadeBank.clamp(bank + keyRoll, -40.0f, 40.0f));
            if (keyPitch != 0.0f) {
                computeCameraAngles.setPitch(ArcadeBank.clamp(computeCameraAngles.getPitch() + keyPitch, -90.0f, 90.0f));
            }
        }
    }
}

