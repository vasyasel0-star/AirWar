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
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.LayeredDraw$Layer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.util.Mth
 */
package com.rbxlu.airsystem.client.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class AlarmHud
implements IGuiOverlay {
    public static final AlarmHud INSTANCE = new AlarmHud();
    private static final int BANNER_TICKS = 180;
    private static int alertTicks;
    private static boolean allClear;

    public static void trigger(boolean bl) {
        alertTicks = 180;
        allClear = !bl;
    }

    public static void tick() {
        if (alertTicks > 0) {
            --alertTicks;
        }
    }

    public static void clear() {
        alertTicks = 0;
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        if (alertTicks <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) {
            return;
        }
        int n = guiGraphics.guiWidth();
        Font font = minecraft.font;
        float f = (Mth.sin((float)((float)(minecraft.player != null ? minecraft.player.tickCount : 0) * 0.25f)) + 1.0f) * 0.5f;
        int n2 = allClear ? -12799119 : 0xFF000000 | (int)(200.0f + 55.0f * f) << 16 | 0x1010;
        MutableComponent mutableComponent = Component.translatable((String)(allClear ? "hud.airwar.all_clear" : "hud.airwar.air_raid"));
        MutableComponent mutableComponent2 = Component.translatable((String)(allClear ? "hud.airwar.all_clear.sub" : "hud.airwar.air_raid.sub"));
        int n3 = 34;
        int n4 = (int)(110.0f + 60.0f * f) << 24;
        guiGraphics.fill(0, 18, n, 18 + n3, n4 | (allClear ? 0x104010 : 0x400000));
        guiGraphics.drawCenteredString(font, (Component)mutableComponent.copy().withStyle(ChatFormatting.BOLD), n / 2, 24, n2);
        guiGraphics.drawCenteredString(font, (Component)mutableComponent2, n / 2, 38, -3355444);
        if (!allClear) {
            int n5 = (int)(48.0f + 32.0f * f) << 24;
            guiGraphics.fill(0, 0, n, 4, n5 | 0xAA0000);
            guiGraphics.fill(0, guiGraphics.guiHeight() - 4, n, guiGraphics.guiHeight(), n5 | 0xAA0000);
        }
    }

    private AlarmHud() {
    }
}

