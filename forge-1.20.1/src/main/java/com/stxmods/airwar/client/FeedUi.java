/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 */
package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.Theme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

public final class FeedUi {
    private static final Map<Object, Integer> PRI = Collections.synchronizedMap(new WeakHashMap());

    private FeedUi() {
    }

    private static int classify(int n, int n2) {
        if (n2 == 8 && n == -154) {
            return 0;
        }
        if (n2 == 32 && n == -154) {
            return 1;
        }
        if (n2 == 8 && n == -80) {
            return 2;
        }
        if (n2 == 32 && n == 84) {
            return 3;
        }
        if (n2 == 8 && n == 84) {
            return 4;
        }
        if (n2 == 56 && n == -154) {
            return 5;
        }
        if (n2 == 32 && n == -100) {
            return 6;
        }
        if (n2 == 56 && n == 84) {
            return 9;
        }
        if (n2 == 32 && n == -76) {
            return 7;
        }
        if (n2 == 32 && n == 80) {
            return 8;
        }
        return -1;
    }

    public static void arrange(Screen screen, Font font, int n) {
        int n2;
        int n3;
        Object object2;
        ArrayList<AbstractWidget> arrayList = new ArrayList<AbstractWidget>();
        int n4 = n / 2;
        for (Object child : screen.children()) {
            if (!(child instanceof AbstractWidget)) continue;
            AbstractWidget abstractWidget2 = (AbstractWidget)child;
            Integer n5 = PRI.get(abstractWidget2);
            if (n5 == null) {
                n3 = FeedUi.classify(abstractWidget2.getX() - n4, abstractWidget2.getY());
                if (n3 < 0) continue;
                PRI.put(abstractWidget2, n3);
            }
            arrayList.add(abstractWidget2);
        }
        if (arrayList.isEmpty()) {
            return;
        }
        arrayList.sort(Comparator.comparingInt(abstractWidget -> PRI.get(abstractWidget)));
        int n6 = arrayList.size();
        int[] widths = new int[n6];
        for (n2 = 0; n2 < n6; ++n2) {
            int n7 = PRI.get(arrayList.get(n2));
            widths[n2] = (n7 == 6 || n7 == 8 ? 20 : Math.max(24, font.width((FormattedText)((AbstractWidget)arrayList.get(n2)).getMessage()) + 12));
        }
        n2 = 4;
        int n8 = n - 16;
        n3 = 0;
        int n9 = 0;
        while (n9 < n6) {
            int n10;
            int n11 = 0;
            for (n10 = n9; n10 < n6 && (n10 == n9 || n11 + n2 + widths[n10] <= n8); ++n10) {
                n11 += (n10 == n9 ? 0 : n2) + widths[n10];
            }
            int n12 = (n - n11) / 2;
            for (int i = n9; i < n10; ++i) {
                AbstractWidget abstractWidget3 = (AbstractWidget)arrayList.get(i);
                abstractWidget3.setWidth(widths[i]);
                abstractWidget3.setX(n12);
                abstractWidget3.setY(4 + n3 * 22);
                n12 += widths[i] + n2;
            }
            ++n3;
            n9 = n10;
        }
    }

    public static void hint(GuiGraphics guiGraphics, Font font, Component component, int n, int n2, int n3) {
        int n4;
        if (JamClient.locked()) {
            return;
        }
        if (n3 == Theme.map(-1184275) && FlightMode.cursorHidden) {
            return;
        }
        int n5 = font.width((FormattedText)component);
        if (n5 <= (n4 = n * 2 - 40) || n5 <= 0) {
            guiGraphics.drawCenteredString(font, component, n, n2, n3);
            return;
        }
        float f = Math.max(0.5f, (float)n4 / (float)n5);
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate((float)n, (float)n2, 0.0f);
        poseStack.scale(f, f, 1.0f);
        guiGraphics.drawCenteredString(font, component, 0, 0, n3);
        poseStack.popPose();
    }

    public static String modeKey(String string) {
        return FlightMode.mode == 2 ? "screen.airwar.feed.mode_arcade" : string;
    }
}

