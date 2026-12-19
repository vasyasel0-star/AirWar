/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

public final class BlastOverlay implements Layer {
   public static final BlastOverlay INSTANCE = new BlastOverlay();
   private static float intensity;
   private static float previousIntensity;
   private static float punch;
   private static float previousPunch;
   private static int hold;

   private BlastOverlay() {
   }

   public static void flash(float var0) {
      flash(var0, null);
   }

   /** Full-screen flash; weaker when the blast at {@code var1} is behind the player. */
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
         }
      }

      var3 = Math.min(1.0F, var3 * 1.2F);
      intensity = Math.min(1.0F, Math.max(intensity, var3));
      if (var3 > 0.35F) {
         hold = Math.max(hold, 4);
      }

      punch = Math.min(0.22F, Math.max(punch, var0 * 0.18F));
   }

   public static void tick() {
      previousIntensity = intensity;
      previousPunch = punch;
      if (hold > 0) {
         hold--;
      } else {
         intensity = intensity * 0.86F; // ~1.2 s warm tail instead of a blink
      }

      punch *= 0.72F;
      if (intensity < 0.004F) {
         intensity = 0.0F;
      }

      if (punch < 0.002F) {
         punch = 0.0F;
      }
   }

   public static void clear() {
      hold = 0;
      intensity = 0.0F;
      previousIntensity = 0.0F;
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
      com.stxmods.airwar.client.handler.BlastGlow.render(var1, var2.getGameTimeDeltaPartialTick(false));
      float var3 = Mth.lerp(var2.getGameTimeDeltaPartialTick(false), previousIntensity, intensity);
      if (var3 > 0.004F && !Minecraft.getInstance().options.hideGui) {
         // like the reference video: cream-white at the peak, an orange wash over the world while it fades
         // (the glowing ball itself is drawn in the world by BlastFx, same as on Forge)
         float var7 = Mth.clamp((float)Math.pow((double)var3, 0.7) * 1.15F, 0.0F, 1.0F);
         int var8 = (int)(var7 * 240.0F);
         int var9 = (int)Mth.lerp(var7 * var7, 150.0F, 247.0F);
         int var10 = (int)Mth.lerp(var7 * var7, 40.0F, 230.0F);
         var1.fill(0, 0, var1.guiWidth(), var1.guiHeight(), var8 << 24 | 0xFF0000 | var9 << 8 | var10);
      }
   }
}
