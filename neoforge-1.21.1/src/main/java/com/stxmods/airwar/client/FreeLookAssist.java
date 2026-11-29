/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

final class FreeLookAssist {
   private static boolean forward;

   private FreeLookAssist() {
   }

   static void tick(int var0, int var1, double var2, double var4) {
      forward = (var0 & 1) != 0;
      FreeLook.tick(var0, var1, var2, var4);
   }

   static void advance(double var0, double var2, double var4, double var6) {
      double var8 = (double)AirSystemClientConfig.wAssist();
      double var10 = 1.0 + (var8 - 1.0) * 0.27;
      if (forward && !(var8 <= 1.0001)) {
         double var12 = var6 * var10;
         double var14 = var4 > 1.0E-4 && var12 > 1.0E-4 ? var0 / (var4 * var12) : 0.0;
         var14 = Math.max(-1.0, Math.min(1.0, var14));
         double var16 = FreeLook.padYaw;
         double var18 = FreeLook.yawSpeed;

         try {
            FreeLook.padYaw = var16 + var14;
            FreeLook.yawSpeed = Math.min(1.0, var18 * var10);
            FreeLook.advance(var0, var2, var4, var12);
         } finally {
            FreeLook.padYaw = var16;
            FreeLook.yawSpeed = var18;
         }
      } else {
         FreeLook.advance(var0, var2, var4, var6);
      }
   }
}
