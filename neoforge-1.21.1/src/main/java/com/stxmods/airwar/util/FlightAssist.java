/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.content.drone.QuadSpec;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

public final class FlightAssist {
   private static final Map<DroneFlight, Float> YAW = new WeakHashMap<>();
   private static final Map<DroneFlight, int[]> DESCENT = new WeakHashMap<>();
   private static final double GRAVITY = 0.024525;
   private static final double DAMP_K = 0.102;
   private static final double SMOOTH = 0.5;
   private static final double SINK_SPEED = -0.09;

   private FlightAssist() {
   }

   public static void apply$orig(DroneFlight var0, ServerLevel var1) {
      int var2 = var0.input;
      boolean var3 = (var2 & 512) != 0;
      if (var3) {
         Float var4 = YAW.get(var0);
         if (var4 != null) {
            var0.yaw = var4;
         }
      }

      ArcadeFlight.apply(var0, var1);
      if (var3) {
         YAW.put(var0, var0.yaw);
         DESCENT.remove(var0);
      } else {
         if (!YAW.isEmpty()) {
            YAW.remove(var0);
         }

         int[] var19 = DESCENT.get(var0);
         if ((var2 & 16) != 0) {
            if (var19 != null) {
               DESCENT.remove(var0);
            }
         } else if ((var2 & 32) != 0) {
            if (var19 == null) {
               DESCENT.put(var0, new int[]{0});
            } else {
               var19[0] = 0;
            }
         } else {
            QuadSpec var5 = QuadSpec.of(var0.kind());
            if (var5 != null) {
               float var6 = var5.thrustToWeight();
               if (!(var6 <= 0.01F)) {
                  double var7 = var0.velocity.y;
                  double var9 = 0.0;
                  if (var19 != null) {
                     var19[0]++;
                     if (var19[0] > 10 && Math.abs(var7) < 0.004) {
                        DESCENT.remove(var0);
                     } else {
                        var9 = -0.09;
                     }
                  }

                  double var11 = Math.cos(Math.toRadians((double)var0.pitch)) * Math.cos(Math.toRadians((double)var0.roll));
                  if (!(var11 < 0.3)) {
                     double var13 = 1.0 / (double)var6 / var11;
                     double var15 = (var7 - var9) * 0.102 / ((double)var6 * 0.024525);
                     double var17 = var13 - var15;
                     if (var17 < 0.0) {
                        var17 = 0.0;
                     }

                     if (var17 > 1.0) {
                        var17 = 1.0;
                     }

                     var0.throttle = var0.throttle + (float)((var17 - (double)var0.throttle) * 0.5);
                  }
               }
            }
         }
      }
   }

   public static void apply(DroneFlight var0, ServerLevel var1) {
      if (!AcroNet.post(var0, var1)) {
         apply$orig(var0, var1);
      }
   }
}
