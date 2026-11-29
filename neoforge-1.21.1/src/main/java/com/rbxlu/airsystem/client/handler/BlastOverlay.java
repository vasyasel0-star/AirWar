/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

public final class BlastOverlay implements Layer {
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

   public static void flash(float var0) {
      flash(var0, null);
   }

   public static void flash(float var0, Vec3 var1) {
      float var2 = Mth.clamp(var0, 0.0F, 1.0F);
      float var3 = var2;
      if (var1 != null) {
         LocalPlayer var4 = Minecraft.getInstance().player;
         if (var4 != null) {
            Vec3 var5 = var4.getEyePosition();
            double var6 = var1.x - var5.x;
            double var8 = var1.y - var5.y;
            double var10 = var1.z - var5.z;
            double var12 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
            if (var12 > 0.001) {
               double var14 = Math.toRadians((double)var4.getYRot());
               double var16 = Math.toRadians((double)var4.getXRot());
               double var18 = Math.cos(var16);
               double var20 = (var6 * -Math.sin(var14) * var18 + var8 * -Math.sin(var16) + var10 * Math.cos(var14) * var18) / var12;
               var3 = var2 * (0.5F + 0.5F * (float)Math.max(0.0, var20));
            }

            if (var2 >= glow) {
               glow = var2;
               srcX = var1.x;
               srcY = var1.y;
               srcZ = var1.z;
               hasSource = true;
            }
         }
      }

      var3 = Math.min(1.0F, var3 * 1.2F);
      intensity = Math.min(1.0F, Math.max(intensity, var3));
      if (var3 > 0.35F) {
         hold = Math.max(hold, var3 > 0.8F ? 3 : 2);
      }

      punch = Math.min(0.22F, Math.max(punch, var0 * 0.18F));
   }

   public static void tick() {
      previousIntensity = intensity;
      previousGlow = glow;
      previousPunch = punch;
      if (hold > 0) {
         hold--;
      } else {
         intensity = intensity * (intensity > 0.55F ? 0.8F : 0.9F);
      }

      glow *= 0.955F;
      punch *= 0.72F;
      if (intensity < 0.004F) {
         intensity = 0.0F;
      }

      if (glow < 0.004F) {
         glow = 0.0F;
         hasSource = false;
      }

      if (punch < 0.002F) {
         punch = 0.0F;
      }
   }

   public static void clear() {
      hold = 0;
      hasSource = false;
      intensity = 0.0F;
      previousIntensity = 0.0F;
      glow = 0.0F;
      previousGlow = 0.0F;
      punch = 0.0F;
      previousPunch = 0.0F;
   }

   public static void onComputeFov(ComputeFovModifierEvent var0) {
      if (!(punch <= 0.0F) || !(previousPunch <= 0.0F)) {
         float var1 = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), previousPunch, punch);
         var0.setNewFovModifier(var0.getNewFovModifier() * (1.0F + var1));
      }
   }

   public void render(GuiGraphics var1, DeltaTracker var2) {
      float var3 = Mth.lerp(var2.getGameTimeDeltaPartialTick(false), previousIntensity, intensity);
      float var4 = Mth.lerp(var2.getGameTimeDeltaPartialTick(false), previousGlow, glow);
      if (!(var3 <= 0.004F) || !(var4 <= 0.004F)) {
         if (!Minecraft.getInstance().options.hideGui) {
            int var5 = var1.guiWidth();
            int var6 = var1.guiHeight();
            if (var4 > 0.06F && hasSource) {
               drawGlow(var1, var5, var6, var4);
            }

            if (var3 > 0.004F) {
               float var7 = Mth.clamp((float)Math.pow((double)var3, 0.7) * 1.15F, 0.0F, 1.0F);
               int var8 = (int)(var7 * 252.0F);
               int var9 = 255 - (int)(6.0F * (1.0F - var7));
               int var10 = 255 - (int)(22.0F * (1.0F - var7));
               var1.fill(0, 0, var5, var6, var8 << 24 | 0xFF0000 | var9 << 8 | var10);
            }
         }
      }
   }

   private static void drawGlow(GuiGraphics var0, int var1, int var2, float var3) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 != null) {
         Vec3 var5 = var4.getEyePosition();
         double var6 = srcX - var5.x;
         double var8 = srcY - var5.y;
         double var10 = srcZ - var5.z;
         double var12 = Math.toRadians((double)var4.getYRot());
         double var14 = Math.toRadians((double)var4.getXRot());
         double var16 = Math.sin(var12);
         double var18 = Math.cos(var12);
         double var20 = Math.sin(var14);
         double var22 = Math.cos(var14);
         double var24 = -var16 * var22;
         double var26 = -var20;
         double var28 = var18 * var22;
         double var30 = -var18;
         double var32 = -var16;
         double var34 = -var32 * var26;
         double var36 = var32 * var24 - var30 * var28;
         double var38 = var30 * var26;
         double var40 = var6 * var24 + var8 * var26 + var10 * var28;
         if (!(var40 < 0.5)) {
            double var42 = var6 * var30 + var10 * var32;
            double var44 = var6 * var34 + var8 * var36 + var10 * var38;
            double var46 = 0.7;
            double var48 = (double)var1 / (double)var2;
            double var50 = var42 / (var40 * var46 * var48);
            double var52 = var44 / (var40 * var46);
            if (!(Math.abs(var50) > 1.8) && !(Math.abs(var52) > 1.8)) {
               int var54 = (int)((double)var1 * 0.5 * (1.0 + var50));
               int var55 = (int)((double)var2 * 0.5 * (1.0 - var52));
               drawBall(var0, var54, var55, var2, var3);
            }
         }
      }
   }

   private static void drawBall(GuiGraphics var0, int var1, int var2, int var3, float var4) {
      float var5 = Math.min(1.0F, var4 * 1.6F);
      int var6 = (int)((float)var3 * (0.08F + 0.22F * var5));
      float var7 = (float)((int)(var4 * 37.0F) & 3) * 512.0F;
      int var8 = (int)((float)var6 * 1.7F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 0.8F + 0.2F * var5, 0.55F + 0.45F * var5, var5);
      var0.blit(
         ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/orange_glow.png"),
         var1 - var6,
         var2 - var6,
         var6 * 2,
         var6 * 2,
         0.0F,
         var7,
         512,
         512,
         512,
         2048
      );
      RenderSystem.blendFunc(770, 1);
      RenderSystem.setShaderColor(1.0F, 0.72F, 0.4F, var5 * 0.45F);
      var0.blit(
         ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/orange_glow.png"),
         var1 - var8,
         var2 - var8,
         var8 * 2,
         var8 * 2,
         0.0F,
         var7,
         512,
         512,
         512,
         2048
      );
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.defaultBlendFunc();
   }
}
