/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 */
package com.stxmods.airwar.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class CompassHud {
    private CompassHud() {
    }

    private static void ring(GuiGraphics guiGraphics, int n, int n2, int n3, int n4, int n5) {
        for (int i = -n3; i <= n3; ++i) {
            int n6 = (int)Math.floor(Math.sqrt(n3 * n3 - i * i));
            int n7 = n3 - n4;
            int n8 = Math.abs(i) <= n7 ? (int)Math.floor(Math.sqrt(n7 * n7 - i * i)) : -1;
            guiGraphics.fill(n + n8 + 1, n2 + i, n + n6 + 1, n2 + i + 1, n5);
            guiGraphics.fill(n - n6, n2 + i, n - n8, n2 + i + 1, n5);
        }
    }

    private static void disk(GuiGraphics guiGraphics, int n, int n2, int n3, int n4) {
        for (int i = -n3; i <= n3; ++i) {
            int n5 = (int)Math.floor(Math.sqrt(n3 * n3 - i * i));
            guiGraphics.fill(n - n5, n2 + i, n + n5 + 1, n2 + i + 1, n4);
        }
    }

    public static void draw(GuiGraphics guiGraphics, Font font, int n, float f) {
        int n2;
        int n3;
        int n4;
        int n5 = n / 2;
        int n6 = 48;
        int n7 = 22;
        CompassHud.disk(guiGraphics, n5, n6, n7, 0x55000000);
        CompassHud.ring(guiGraphics, n5, n6, n7, 1, -1429680942);
        for (int i = 0; i < 360; i += 30) {
            if (i % 90 == 0) continue;
            double d = Math.toRadians((float)i - f);
            n4 = n5 + (int)Math.round(Math.sin(d) * (double)(n7 - 3));
            n3 = n6 - (int)Math.round(Math.cos(d) * (double)(n7 - 3));
            guiGraphics.fill(n4, n3, n4 + 1, n3 + 1, -1711276033);
        }
        String[] stringArray = new String[]{"N", "E", "S", "W"};
        for (n2 = 0; n2 < 4; ++n2) {
            double d = Math.toRadians((float)(n2 * 90) - f);
            n3 = n5 + (int)Math.round(Math.sin(d) * (double)(n7 - 9));
            int n8 = n6 - (int)Math.round(Math.cos(d) * (double)(n7 - 9));
            guiGraphics.drawCenteredString(font, (Component)Component.literal((String)stringArray[n2]), n3, n8 - 4, n2 == 0 ? -43691 : -522527262);
        }
        n2 = -22488;
        guiGraphics.fill(n5, n6 - 5, n5 + 1, n6 - 4, n2);
        guiGraphics.fill(n5 - 1, n6 - 4, n5 + 2, n6 - 3, n2);
        guiGraphics.fill(n5 - 2, n6 - 3, n5 + 3, n6 - 2, n2);
        guiGraphics.fill(n5 - 3, n6 - 2, n5 + 4, n6 - 1, n2);
        guiGraphics.fill(n5 - 3, n6 - 1, n5 - 1, n6, n2);
        guiGraphics.fill(n5 + 2, n6 - 1, n5 + 4, n6, n2);
        guiGraphics.fill(n5 - 3, n6, n5 - 2, n6 + 1, n2);
        guiGraphics.fill(n5 + 3, n6, n5 + 4, n6 + 1, n2);
        int n9 = -49088;
        guiGraphics.fill(n5 - 2, n6 - n7 - 4, n5 + 3, n6 - n7 - 3, n9);
        guiGraphics.fill(n5 - 1, n6 - n7 - 3, n5 + 2, n6 - n7 - 2, n9);
        guiGraphics.fill(n5, n6 - n7 - 2, n5 + 1, n6 - n7 - 1, n9);
        n4 = (int)Math.floor((f % 360.0f + 360.0f) % 360.0f);
        guiGraphics.drawCenteredString(font, (Component)Component.literal((String)(n4 + "\u00b0")), n5, n6 + n7 + 3, -790962718);
    }
}

