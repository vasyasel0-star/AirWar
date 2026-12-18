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
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.LayeredDraw$Layer
 *  net.minecraft.util.Mth
 *  net.minecraftforge.client.event.ComputeFovModifierEvent
 */
package com.rbxlu.airsystem.client.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class BlastOverlay
implements IGuiOverlay {
    public static final BlastOverlay INSTANCE = new BlastOverlay();
    private static float intensity;
    private static int flicker;
    private static float previousIntensity;
    private static float punch;
    private static float previousPunch;

    public static void flash(float f) {
        intensity = Math.min(1.0f, Math.max(intensity, f));
        flicker = f > 0.25f ? 5 : 0;
        punch = Math.min(0.22f, Math.max(punch, f * 0.18f));
    }

    public static void tick() {
        previousIntensity = intensity;
        previousPunch = punch;
        intensity *= intensity > 0.35f ? 0.55f : 0.8f;
        if (flicker > 0 && --flicker % 2 == 0) {
            intensity = Math.min(1.0f, intensity * 1.9f);
        }
        punch *= 0.72f;
        if (intensity < 0.004f) {
            intensity = 0.0f;
        }
        if (punch < 0.002f) {
            punch = 0.0f;
        }
    }

    public static void clear() {
        flicker = 0;
        intensity = 0.0f;
        previousIntensity = 0.0f;
        punch = 0.0f;
        previousPunch = 0.0f;
    }

    public static void onComputeFov(ComputeFovModifierEvent computeFovModifierEvent) {
        if (punch <= 0.0f && previousPunch <= 0.0f) {
            return;
        }
        float f = Mth.lerp((float)Minecraft.getInstance().getFrameTime(), (float)previousPunch, (float)punch);
        computeFovModifierEvent.setNewFovModifier(computeFovModifierEvent.getNewFovModifier() * (1.0f + f));
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        float f = Mth.lerp((float)partialTick, (float)previousIntensity, (float)intensity);
        if (f <= 0.004f) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) {
            return;
        }
        float f2 = Mth.clamp((float)(1.0f - f), (float)0.0f, (float)1.0f);
        int n = 255;
        // orange flash instead of the old near-white yellow fill, and much weaker
        int n2 = (int)(90.0f + 60.0f * f - 30.0f * f2 * f);
        int n3 = (int)(30.0f + 40.0f * f - 20.0f * f2 * f);
        int n4 = (int)(Mth.clamp((float)f, (float)0.0f, (float)1.0f) * 140.0f);
        int n5 = n4 << 24 | n << 16 | Mth.clamp((int)n2, (int)0, (int)255) << 8 | Mth.clamp((int)n3, (int)0, (int)255);
        guiGraphics.fill(0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), n5);
    }

    private BlastOverlay() {
    }
}

