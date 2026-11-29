/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;

public final class KeyboardAcro {
    private KeyboardAcro() {
    }

    public static float k(DroneFlight droneFlight) {
        int n = droneFlight.input;
        if ((n & 0xC0000000) != 0 || (n & 0x100) != 0) {
            return 1.0f;
        }
        int n2 = n >>> 10 & 0x1FF;
        if (n2 < 10 || n2 > 300) {
            return 1.0f;
        }
        return (float)n2 / 100.0f;
    }

    public static float turn(float f) {
        return f * 110.0f;
    }

    public static float pitchUp(DroneFlight droneFlight) {
        return droneFlight.pitch + 2.0f;
    }

    public static float pitchDown(DroneFlight droneFlight) {
        return droneFlight.pitch - 2.0f;
    }
}

