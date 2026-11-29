/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;

public final class MavicFix {
   public static final float S = 0.74F;
   private static int idx;
   private static final float[][] ROPE = new float[][]{{-1.3F, -1.1F}, {1.2F, -1.1F}, {-1.3F, 1.0F}, {1.2F, 1.0F}};

   private MavicFix() {
   }

   public static void reset() {
      idx = 0;
   }

   public static int next() {
      return idx++;
   }

   private static float[] fac(int var0) {
      switch (var0) {
         case 19:
         case 23:
            return new float[]{1.0F, 0.55F, 0.5F};
         case 20:
         case 21:
         case 24:
         case 25:
            return new float[]{0.55F, 1.0F, 0.5F};
         case 22:
         case 26:
            return new float[]{1.0F, 0.55F, 0.5F};
         case 38:
            return new float[]{1.0F, 0.5F, 0.6F};
         case 63:
         case 68:
         case 80:
         case 85:
            return new float[]{0.001F, 0.001F, 0.001F};
         default:
            return null;
      }
   }

   public static float[] xf(int var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = var0 >= 64 && var0 <= 67 ? var0 - 64 : (var0 >= 81 && var0 <= 84 ? var0 - 81 : -1);
      if (var7 >= 0) {
         var1 = ROPE[var7][0];
         var3 = ROPE[var7][1];
         var2 = 2.6F;
         var4 = 0.14F;
         var5 = 3.6F;
         var6 = 0.14F;
      } else {
         float[] var8 = fac(var0);
         if (var8 != null) {
            var1 += (1.0F - var8[0]) * var4 / 2.0F;
            var2 += (1.0F - var8[1]) * var5 / 2.0F;
            var3 += (1.0F - var8[2]) * var6 / 2.0F;
            var4 *= var8[0];
            var5 *= var8[1];
            var6 *= var8[2];
         }

         if (var0 >= 69 && var0 <= 79 || var0 >= 86 && var0 <= 96) {
            var2 += 2.2F;
         }
      }

      return new float[]{var1 * 0.74F, var2 * 0.74F, var3 * 0.74F, var4 * 0.74F, var5 * 0.74F, var6 * 0.74F};
   }

   public static PartPose off(float var0, float var1, float var2) {
      return PartPose.offset(var0 * 0.74F, var1 * 0.74F, var2 * 0.74F);
   }

   public static PartPose offRot(float var0, float var1, float var2, float var3, float var4, float var5) {
      return PartPose.offsetAndRotation(var0 * 0.74F, var1 * 0.74F, var2 * 0.74F, var3, var4, var5);
   }
}
