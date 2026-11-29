/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WAssist {
   private static final int TAG = 1073741824;

   private WAssist() {
   }

   public static void assist(DroneFlight var0, Quaternionf var1, float var2) {
      AcroQuat.assist(var0, var1, var2);
      int var3 = var0.input;
      if ((var3 & ~(var3 >>> 1) & 1073741824) != 0 && (var3 & 1) != 0) {
         double var4 = k((double)AirSystemClientConfig.wAssist());
         if (!(var4 <= 0.0)) {
            Vec3 var6 = var0.velocity;
            Vector3f var7 = var1.transform(new Vector3f(0.0F, 0.0F, 1.0F));
            double[] var8 = target((double)var7.x, (double)var7.y, (double)var7.z, (var3 & 16) != 0);
            double[] var9 = steer(var6.x, var6.y, var6.z, var8[0], var8[1], var8[2], var4);
            var0.velocity = new Vec3(var9[0], var9[1], var9[2]);
         }
      }
   }

   static double k(double var0) {
      return Math.max(0.0, Math.min(0.5, 0.0667 * (var0 - 1.0)));
   }

   static double[] target(double var0, double var2, double var4, boolean var6) {
      double var7 = Math.sqrt(var0 * var0 + var2 * var2 + var4 * var4);
      if (var7 < 1.0E-6) {
         return new double[]{var0, var2, var4};
      } else {
         var0 /= var7;
         var2 /= var7;
         var4 /= var7;
         double var9 = Math.asin(Math.max(-1.0, Math.min(1.0, var2)));
         if (var9 >= 0.0) {
            return new double[]{var0, var2, var4};
         } else {
            double var11 = Math.toRadians(var6 ? 35.0 : 10.0);
            double var13 = Math.min(0.0, var9 + var11);
            double var15 = Math.sqrt(var0 * var0 + var4 * var4);
            if (var15 < 0.001) {
               return new double[]{var0, var2, var4};
            } else {
               double var17 = Math.cos(var13);
               return new double[]{var0 / var15 * var17, Math.sin(var13), var4 / var15 * var17};
            }
         }
      }
   }

   static double[] steer(double var0, double var2, double var4, double var6, double var8, double var10, double var12) {
      double var14 = Math.sqrt(var0 * var0 + var2 * var2 + var4 * var4);
      double var16 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
      if (!(var14 < 0.02) && !(var16 < 1.0E-6)) {
         double var18 = var0 / var14 * (1.0 - var12) + var6 / var16 * var12;
         double var20 = var2 / var14 * (1.0 - var12) + var8 / var16 * var12;
         double var22 = var4 / var14 * (1.0 - var12) + var10 / var16 * var12;
         double var24 = Math.sqrt(var18 * var18 + var20 * var20 + var22 * var22);
         return var24 < 1.0E-6 ? new double[]{var0, var2, var4} : new double[]{var18 / var24 * var14, var20 / var24 * var14, var22 / var24 * var14};
      } else {
         return new double[]{var0, var2, var4};
      }
   }
}
