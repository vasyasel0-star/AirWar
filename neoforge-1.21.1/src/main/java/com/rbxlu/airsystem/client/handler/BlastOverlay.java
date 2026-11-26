/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.LayeredDraw$Layer
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.neoforge.client.event.ComputeFovModifierEvent
 */
package com.rbxlu.airsystem.client.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

public final class BlastOverlay
implements LayeredDraw.Layer {
    public static final BlastOverlay INSTANCE = new BlastOverlay();
    private static float intensity;
    private static float previousIntensity;
    private static float glow;
    private static float previousGlow;
    private static float punch;
    private static float previousPunch;
    private static int hold;
    private static boolean hasSource;
    private static double srcX;
    private static double srcY;
    private static double srcZ;

    private BlastOverlay() {
    }

    public static void flash(float f) {
        BlastOverlay.flash(f, null);
    }

    public static void flash(float f, Vec3 vec3) {
        LocalPlayer localPlayer;
        float f2;
        float f3 = f2 = Mth.clamp((float)f, (float)0.0f, (float)1.0f);
        if (vec3 != null && (localPlayer = Minecraft.getInstance().player) != null) {
            Vec3 vec32 = localPlayer.getEyePosition();
            double d = vec3.x - vec32.x;
            double d2 = vec3.y - vec32.y;
            double d3 = vec3.z - vec32.z;
            double d4 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
            if (d4 > 0.001) {
                double d5 = Math.toRadians(localPlayer.getYRot());
                double d6 = Math.toRadians(localPlayer.getXRot());
                double d7 = Math.cos(d6);
                double d8 = (d * (-Math.sin(d5) * d7) + d2 * -Math.sin(d6) + d3 * (Math.cos(d5) * d7)) / d4;
                f3 *= 0.5f + 0.5f * (float)Math.max(0.0, d8);
            }
            if (f2 >= glow) {
                glow = f2;
                srcX = vec3.x;
                srcY = vec3.y;
                srcZ = vec3.z;
                hasSource = true;
            }
        }
        f3 = Math.min(1.0f, f3 * 1.2f);
        intensity = Math.min(1.0f, Math.max(intensity, f3));
        if (f3 > 0.35f) {
            hold = Math.max(hold, f3 > 0.8f ? 3 : 2);
        }
        punch = Math.min(0.22f, Math.max(punch, f * 0.18f));
    }

    public static void tick() {
        previousIntensity = intensity;
        previousGlow = glow;
        previousPunch = punch;
        if (hold > 0) {
            --hold;
        } else {
            intensity *= intensity > 0.55f ? 0.8f : 0.9f;
        }
        glow *= 0.955f;
        punch *= 0.72f;
        if (intensity < 0.004f) {
            intensity = 0.0f;
        }
        if (glow < 0.004f) {
            glow = 0.0f;
            hasSource = false;
        }
        if (punch < 0.002f) {
            punch = 0.0f;
        }
    }

    public static void clear() {
        hold = 0;
        hasSource = false;
        intensity = 0.0f;
        previousIntensity = 0.0f;
        glow = 0.0f;
        previousGlow = 0.0f;
        punch = 0.0f;
        previousPunch = 0.0f;
    }

    public static void onComputeFov(ComputeFovModifierEvent computeFovModifierEvent) {
        if (punch <= 0.0f && previousPunch <= 0.0f) {
            return;
        }
        float f = Mth.lerp((float)Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), (float)previousPunch, (float)punch);
        computeFovModifierEvent.setNewFovModifier(computeFovModifierEvent.getNewFovModifier() * (1.0f + f));
    }

    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        float f = Mth.lerp((float)deltaTracker.getGameTimeDeltaPartialTick(false), (float)previousIntensity, (float)intensity);
        float f2 = Mth.lerp((float)deltaTracker.getGameTimeDeltaPartialTick(false), (float)previousGlow, (float)glow);
        if (f <= 0.004f && f2 <= 0.004f) {
            return;
        }
        if (Minecraft.getInstance().options.hideGui) {
            return;
        }
        int n = guiGraphics.guiWidth();
        int n2 = guiGraphics.guiHeight();
        if (f2 > 0.06f && hasSource) {
            BlastOverlay.drawGlow(guiGraphics, n, n2, f2);
        }
        if (f > 0.004f) {
            float f3 = Mth.clamp((float)((float)Math.pow(f, 0.7) * 1.15f), (float)0.0f, (float)1.0f);
            int n3 = (int)(f3 * 252.0f);
            int n4 = 255 - (int)(6.0f * (1.0f - f3));
            int n5 = 255 - (int)(22.0f * (1.0f - f3));
            guiGraphics.fill(0, 0, n, n2, n3 << 24 | 0xFF0000 | n4 << 8 | n5);
        }
    }

    private static void drawGlow(GuiGraphics guiGraphics, int n, int n2, float f) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) {
            return;
        }
        Vec3 vec3 = localPlayer.getEyePosition();
        double d = srcX - vec3.x;
        double d2 = srcY - vec3.y;
        double d3 = srcZ - vec3.z;
        double d4 = Math.toRadians(localPlayer.getYRot());
        double d5 = Math.toRadians(localPlayer.getXRot());
        double d6 = Math.sin(d4);
        double d7 = Math.cos(d4);
        double d8 = Math.sin(d5);
        double d9 = Math.cos(d5);
        double d10 = -d6 * d9;
        double d11 = -d8;
        double d12 = d7 * d9;
        double d13 = -d7;
        double d14 = -d6;
        double d15 = -d14 * d11;
        double d16 = d14 * d10 - d13 * d12;
        double d17 = d13 * d11;
        double d18 = d * d10 + d2 * d11 + d3 * d12;
        if (d18 < 0.5) {
            return;
        }
        double d19 = d * d13 + d3 * d14;
        double d20 = d * d15 + d2 * d16 + d3 * d17;
        double d21 = 0.7;
        double d22 = (double)n / (double)n2;
        double d23 = d19 / (d18 * d21 * d22);
        double d24 = d20 / (d18 * d21);
        if (Math.abs(d23) > 1.8 || Math.abs(d24) > 1.8) {
            return;
        }
        int n3 = (int)((double)n * 0.5 * (1.0 + d23));
        int n4 = (int)((double)n2 * 0.5 * (1.0 - d24));
        BlastOverlay.drawBall(guiGraphics, n3, n4, n2, f);
    }

    private static void drawBall(GuiGraphics guiGraphics, int n, int n2, int n3, float f) {
        float f2 = Math.min(1.0f, f * 1.6f);
        int n4 = (int)((float)n3 * (0.08f + 0.22f * f2));
        float f3 = (float)((int)(f * 37.0f) & 3) * 512.0f;
        int n5 = (int)((float)n4 * 1.7f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor((float)1.0f, (float)(0.8f + 0.2f * f2), (float)(0.55f + 0.45f * f2), (float)f2);
        guiGraphics.blit(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"textures/effect/orange_glow.png"), n - n4, n2 - n4, n4 * 2, n4 * 2, 0.0f, f3, 512, 512, 512, 2048);
        RenderSystem.blendFunc((int)770, (int)1);
        RenderSystem.setShaderColor((float)1.0f, (float)0.72f, (float)0.4f, (float)(f2 * 0.45f));
        guiGraphics.blit(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"textures/effect/orange_glow.png"), n - n5, n2 - n5, n5 * 2, n5 * 2, 0.0f, f3, 512, 512, 512, 2048);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        RenderSystem.defaultBlendFunc();
    }
}

