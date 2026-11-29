/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;

final class ArcadeBank {
   private static boolean have;
   private static long lastNs;
   private static float lastYaw;
   private static float bank;
   private static float keyRoll;
   private static float keyPitch;
   private static int keys;
   private static long keysNs;

   private ArcadeBank() {
   }

   static void keys(int var0) {
      keys = var0;
      keysNs = System.nanoTime();
   }

   private static float wrap180(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   static void cam(ComputeCameraAngles var0) {
      long var1 = System.nanoTime();
      float var3 = have ? Math.min(0.1F, (float)(var1 - lastNs) / 1.0E9F) : 0.0F;
      boolean var4 = have && var1 - lastNs < 250000000L;
      if (var3 > 0.0F && PadInput.refresh()) {
         double var5 = AirSystemClientConfig.padSensitivity();
         double var7 = PadInput.axis(AirSystemClientConfig.bindRoll()) * var5;
         double var9 = PadInput.pitch() * var5;
         if (var7 != 0.0 || var9 != 0.0) {
            float var11 = FlightMode.headYaw + (float)(var7 * 150.0 * (double)var3);
            var11 %= 360.0F;
            if (var11 < 0.0F) {
               var11 += 360.0F;
            }

            FlightMode.headYaw = var11;
            FlightMode.headPitch = clamp(FlightMode.headPitch + (float)(var9 * 110.0 * (double)var3), -85.0F, 85.0F);
            var0.setYaw(FlightMode.headYaw);
            var0.setPitch(FlightMode.headPitch);
         }
      }

      FeedCam.cam(var0);
      float var18 = AirSystemClientConfig.arcadeBank();
      float var6 = AirSystemClientConfig.arcadeBankStrafe();
      float var19 = AirSystemClientConfig.arcadeBankPitch();
      float var8 = FlightMode.headYaw;
      if (var3 > 0.0F && var4) {
         float var20 = wrap180(var8 - lastYaw) / var3;
         float var10 = Math.min(35.0F, 18.0F * Math.abs(var18));
         float var22 = clamp(var20 * 0.1F * var18, -var10, var10);
         bank = bank + (var22 - bank) * (1.0F - (float)Math.exp((double)(-var3 / 0.1F)));
         int var12 = var1 - keysNs < 250000000L ? keys : 0;
         float var13 = ((var12 & 8) != 0 ? 1.0F : 0.0F) - ((var12 & 2) != 0 ? 1.0F : 0.0F);
         float var14 = ((var12 & 1) != 0 ? 1.0F : 0.0F) - ((var12 & 4) != 0 ? 1.0F : 0.0F);
         float var15 = clamp(var13 * 18.0F * var18 * var6, -35.0F, 35.0F);
         float var16 = clamp(var14 * 18.0F * var18 * var19, -45.0F, 45.0F);
         float var17 = 1.0F - (float)Math.exp((double)(-var3 / 0.12F));
         keyRoll = keyRoll + (var15 - keyRoll) * var17;
         keyPitch = keyPitch + (var16 - keyPitch) * var17;
      } else {
         bank = 0.0F;
         keyRoll = 0.0F;
         keyPitch = 0.0F;
      }

      have = true;
      lastNs = var1;
      lastYaw = var8;
      if (var18 != 0.0F) {
         var0.setRoll(clamp(bank + keyRoll, -40.0F, 40.0F));
         if (keyPitch != 0.0F) {
            var0.setPitch(clamp(var0.getPitch() + keyPitch, -90.0F, 90.0F));
         }
      }
   }
}
