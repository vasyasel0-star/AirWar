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

    private static int holdTicks;

    public static void flash(float f) {
        float clamped = Mth.clamp(f, 0.0f, 1.0f);
        intensity = Math.max(intensity, clamped);
        previousIntensity = Math.max(previousIntensity, clamped);
        holdTicks = clamped > 0.35f ? 4 : 0;
        punch = Math.min(0.22f, Math.max(punch, clamped * 0.18f));
    }

    public static void tick() {
        previousIntensity = intensity;
        previousPunch = punch;
        if (holdTicks > 0) {
            holdTicks--;
        } else {
            intensity *= 0.82f; // ~1 s tail instead of a blink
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
        holdTicks = 0;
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
        // warm cream-white (#FFF7E6) flash like in the reference video
        int n = 255;
        int n2 = (int)Mth.lerp(f, 232.0f, 247.0f);
        int n3 = (int)Mth.lerp(f, 198.0f, 230.0f);
        int n4 = (int)(Mth.clamp((float)f, (float)0.0f, (float)1.0f) * 240.0f);
        int n5 = n4 << 24 | n << 16 | n2 << 8 | n3;
        guiGraphics.fill(0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), n5);
    }

    private BlastOverlay() {
    }
}

