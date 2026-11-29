/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.PadPref;
import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;

public final class Theme {
    public static final int BASE_HUE = 215;
    public static final int WHITE_MIN = 361;
    public static final int BLACK_MIN = 391;
    private static volatile int hue = -1;
    private static final ConcurrentHashMap<Integer, Integer> CACHE = new ConcurrentHashMap();

    private Theme() {
    }

    public static int hue() {
        int n = hue;
        if (n < 0) {
            try {
                n = PadPref.HUE.intValue();
            }
            catch (Throwable throwable) {
                n = 215;
            }
            hue = n;
        }
        return n;
    }

    public static void invalidate() {
        hue = -1;
        CACHE.clear();
    }

    public static int map(int n) {
        int n2 = Theme.hue();
        if (n2 == 215) {
            return n;
        }
        Integer n3 = CACHE.get(n);
        if (n3 != null) {
            return n3;
        }
        int n4 = Theme.compute(n, n2);
        if (CACHE.size() > 4096) {
            CACHE.clear();
        }
        CACHE.put(n, n4);
        return n4;
    }

    private static int compute(int n, int n2) {
        int n3;
        int n4 = n >>> 24;
        if (n4 < 16) {
            return n;
        }
        float[] fArray = Color.RGBtoHSB(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, null);
        float f = fArray[0] * 360.0f;
        if (fArray[1] < 0.2f || f < 170.0f || f > 270.0f) {
            return n;
        }
        if (n2 >= 391) {
            n3 = Color.HSBtoRGB(0.0f, 0.0f, fArray[2] * 0.35f);
        } else if (n2 >= 361) {
            n3 = Color.HSBtoRGB(0.0f, 0.0f, fArray[2]);
        } else {
            float f2 = ((f + (float)(n2 - 215)) % 360.0f + 360.0f) % 360.0f;
            n3 = Color.HSBtoRGB(f2 / 360.0f, fArray[1], fArray[2]);
        }
        return n4 << 24 | n3 & 0xFFFFFF;
    }
}

