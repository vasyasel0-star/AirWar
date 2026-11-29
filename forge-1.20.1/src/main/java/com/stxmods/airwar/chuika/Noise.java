/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package com.stxmods.airwar.chuika;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiGraphics;

public final class Noise {
    private Noise() {
    }

    private static int argb(int n, int n2) {
        return n << 24 | n2 << 16 | n2 << 8 | n2;
    }

    public static void draw(GuiGraphics guiGraphics, int n, int n2, float f) {
        int n3;
        int n4;
        int n5;
        int n6;
        int n7;
        if (f <= 0.0f) {
            return;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        int n8 = (int)(Math.pow(f, 1.6) * 215.0);
        if (n8 > 0) {
            guiGraphics.fill(0, 0, n, n2, Noise.argb(Math.min(n8, 235), 120));
        }
        int n9 = (int)(260.0f + f * 2600.0f);
        for (int i = 0; i < n9; ++i) {
            int n10 = threadLocalRandom.nextInt(n);
            n7 = threadLocalRandom.nextInt(n2);
            n6 = 1 + (threadLocalRandom.nextFloat() < f * 0.9f ? 1 : 0) + (threadLocalRandom.nextFloat() < f * 0.45f ? 1 : 0);
            n5 = Math.min(235, 45 + threadLocalRandom.nextInt(95) + (int)(f * 85.0f));
            guiGraphics.fill(n10, n7, n10 + n6, n7 + n6, Noise.argb(n5, 90 + threadLocalRandom.nextInt(165)));
        }
        long l = System.currentTimeMillis();
        n7 = 1 + (int)(f * 4.0f);
        for (n6 = 0; n6 < n7; ++n6) {
            n5 = 6 + n6 * 3;
            n4 = (int)((l / (long)n5 + (long)n6 * 97L) % (long)(n2 + 40)) - 20;
            n3 = 3 + (int)(f * 12.0f);
            guiGraphics.fill(0, n4, n, n4 + n3, Noise.argb(Math.min(200, 22 + (int)(f * 95.0f)), 175 + n6 * 20 % 70));
        }
        n6 = Math.max(2, (int)(14.0f - f * 11.0f));
        n5 = 1 + (int)(f * 3.0f);
        for (n4 = 0; n4 < n5; ++n4) {
            if (threadLocalRandom.nextInt(n6) != 0) continue;
            n3 = threadLocalRandom.nextInt(n2);
            int n11 = threadLocalRandom.nextInt(Math.max(1, n / 2));
            int n12 = n / 6 + threadLocalRandom.nextInt(Math.max(1, n / 3));
            guiGraphics.fill(n11, n3, Math.min(n, n11 + n12), n3 + 1 + threadLocalRandom.nextInt(2), Noise.argb(80 + threadLocalRandom.nextInt(150), 215));
        }
    }
}

