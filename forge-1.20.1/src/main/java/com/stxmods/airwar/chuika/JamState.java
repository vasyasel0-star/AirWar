/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.chuika;

import java.util.concurrent.ConcurrentHashMap;

public final class JamState {
    private static final ConcurrentHashMap<Integer, float[]> MAP = new ConcurrentHashMap();
    private static final ConcurrentHashMap<Integer, Long> UNTIL = new ConcurrentHashMap();

    private JamState() {
    }

    public static void set(int n, float f) {
        if (f <= 0.0f) {
            MAP.remove(n);
            UNTIL.remove(n);
            return;
        }
        MAP.put(n, new float[]{f});
        UNTIL.put(n, System.currentTimeMillis() + 1500L);
    }

    public static float level(int n) {
        float[] fArray = MAP.get(n);
        if (fArray == null) {
            return 0.0f;
        }
        Long l = UNTIL.get(n);
        if (l == null || l < System.currentTimeMillis()) {
            MAP.remove(n);
            UNTIL.remove(n);
            return 0.0f;
        }
        return fArray[0];
    }
}

