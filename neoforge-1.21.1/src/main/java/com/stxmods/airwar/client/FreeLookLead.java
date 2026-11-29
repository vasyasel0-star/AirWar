/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

public final class FreeLookLead {
   private FreeLookLead() {
   }

   private static double[] mul(double[] var0, double[] var1) {
      return new double[]{
         var0[0] * var1[0] - var0[1] * var1[1] - var0[2] * var1[2] - var0[3] * var1[3],
         var0[0] * var1[1] + var0[1] * var1[0] + var0[2] * var1[3] - var0[3] * var1[2],
         var0[0] * var1[2] - var0[1] * var1[3] + var0[2] * var1[0] + var0[3] * var1[1],
         var0[0] * var1[3] + var0[1] * var1[2] - var0[2] * var1[1] + var0[3] * var1[0]
      };
   }

   public static double[] lead(double var0, double var2, double var4, double var6, double var8, double var10, double var12, double var14) {
      double[] var16 = new double[]{var0, var2, var4, var6};
      double var17 = var8 * 1.5;
      double var19 = Math.max(-var17, Math.min(var17, var10));
      double var21 = Math.toRadians(-var19) * 0.5;
      var16 = mul(var16, new double[]{Math.cos(var21), 0.0, Math.sin(var21), 0.0});
      double var23 = Math.toRadians(var12);
      double var25 = Math.toRadians(var14);
      double var27 = Math.sqrt(var23 * var23 + var25 * var25);
      if (var27 > 1.0E-9) {
         double var29 = Math.sin(var27 * 0.5) / var27;
         var16 = mul(var16, new double[]{Math.cos(var27 * 0.5), var23 * var29, 0.0, var25 * var29});
      }

      double var33 = Math.sqrt(var16[0] * var16[0] + var16[1] * var16[1] + var16[2] * var16[2] + var16[3] * var16[3]);
      if (var33 > 1.0E-9) {
         for (int var31 = 0; var31 < 4; var31++) {
            var16[var31] /= var33;
         }
      } else {
         var16 = new double[]{1.0, 0.0, 0.0, 0.0};
      }

      return var16;
   }
}
