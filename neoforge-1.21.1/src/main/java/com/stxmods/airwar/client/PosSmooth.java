/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.util.RC;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

public final class PosSmooth {
   private static final int CAP = 16;
   private static final double DELAY = 3.0; // jitter buffer in ticks (was 1.0): smooths uneven packets over e4mc / internet
   private static final double TPS = 20.0;
   private static final Map<Object, S> STATES = new WeakHashMap<>();

   private static final class S {
      final double[] x = new double[16];
      final double[] y = new double[16];
      final double[] z = new double[16];
      long newest;
      int count;
      double clock;
      boolean clockInit;
      long lastNs;
      boolean haveR;
      double rx;
      double ry;
      double rz;
   }

   private PosSmooth() {
   }

   public static void push(Object var0, double var1, double var3, double var5) {
      try {
         S var7;
         synchronized (STATES) {
            var7 = STATES.computeIfAbsent(var0, var0x -> new S());
         }

         if (var7.count > 0) {
            int var17 = (int)(var7.newest % 16L);
            double var9 = var1 - var7.x[var17];
            double var11 = var3 - var7.y[var17];
            double var13 = var5 - var7.z[var17];
            if (var9 * var9 + var11 * var11 + var13 * var13 > 4096.0) {
               var7.count = 0;
               var7.clockInit = false;
               var7.haveR = false;
            }
         }

         var7.newest++;
         int var18 = (int)(var7.newest % 16L);
         var7.x[var18] = var1;
         var7.y[var18] = var3;
         var7.z[var18] = var5;
         if (var7.count < 16) {
            var7.count++;
         }
      } catch (Throwable var16) {
         RC.log(var16);
      }
   }

   public static Vec3 render(Object var0, Vec3 var1, Vec3 var2, float var3) {
      Vec3 var4 = new Vec3(var1.x + (var2.x - var1.x) * (double)var3, var1.y + (var2.y - var1.y) * (double)var3, var1.z + (var2.z - var1.z) * (double)var3);

      try {
         S var5;
         synchronized (STATES) {
            var5 = STATES.get(var0);
         }

         if (var5 != null && var5.count >= 3) {
            long var26 = FeedCamFix.now();
            if (!var5.clockInit) {
               var5.clock = (double)var5.newest - DELAY;
               var5.clockInit = true;
               var5.lastNs = var26;
            }

            double var8 = (double)(var26 - var5.lastNs) / 1.0E9;
            if (var8 > 0.002 || !var5.haveR) {
               if (var8 > 0.25) {
                  var8 = 0.25;
               }

               var5.lastNs = var26;
               var5.clock += var8 * 20.0;
               double var10 = (double)var5.newest - DELAY - var5.clock;
               if (Math.abs(var10) > DELAY + 3.0) {
                  var5.clock = (double)var5.newest - DELAY;
               } else {
                  var5.clock = var5.clock + var10 * Math.min(1.0, var8 * 1.2);
               }

               double var12 = var5.clock;
               long var14 = var5.newest - (long)var5.count + 1L;
               if (var12 < (double)var14) {
                  var12 = (double)var14;
               }

               long var16 = (long)Math.floor(var12);
               double var18 = var12 - (double)var16;
               if (var16 >= var5.newest) {
                  int var20 = (int)(var5.newest % 16L);
                  int var21 = (int)((var5.newest - 1L) % 16L);
                  double var22 = Math.min(1.0, var12 - (double)var5.newest);
                  var5.rx = var5.x[var20] + (var5.x[var20] - var5.x[var21]) * var22;
                  var5.ry = var5.y[var20] + (var5.y[var20] - var5.y[var21]) * var22;
                  var5.rz = var5.z[var20] + (var5.z[var20] - var5.z[var21]) * var22;
               } else {
                  int var27 = (int)(var16 % 16L);
                  int var28 = (int)((var16 + 1L) % 16L);
                  var5.rx = var5.x[var27] + (var5.x[var28] - var5.x[var27]) * var18;
                  var5.ry = var5.y[var27] + (var5.y[var28] - var5.y[var27]) * var18;
                  var5.rz = var5.z[var27] + (var5.z[var28] - var5.z[var27]) * var18;
               }

               var5.haveR = true;
            }

            return new Vec3(var5.rx, var5.ry, var5.rz);
         } else {
            return var4;
         }
      } catch (Throwable var25) {
         RC.log(var25);
         return var4;
      }
   }
}
