/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import net.minecraft.world.phys.Vec3;

public final class TracerFix {
   private static double head(double var0, int var2) {
      return Math.min(var0, (double)(var2 + 1) * Math.max(var0 / 3.0, 24.0));
   }

   public static Vec3 start(Vec3 var0, Vec3 var1, int var2) {
      Vec3 var3 = var1.subtract(var0);
      double var4 = var3.length();
      if (var4 < 1.0E-4) {
         return var0;
      } else {
         double var6 = Math.max(0.0, head(var4, var2) - 2.2);
         return var0.add(var3.scale(var6 / var4));
      }
   }

   public static Vec3 end(Vec3 var0, Vec3 var1, int var2) {
      Vec3 var3 = var1.subtract(var0);
      double var4 = var3.length();
      return var4 < 1.0E-4 ? var1 : var0.add(var3.scale(head(var4, var2) / var4));
   }
}
