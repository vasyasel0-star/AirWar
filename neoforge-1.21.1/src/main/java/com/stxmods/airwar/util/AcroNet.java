/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

public final class AcroNet {
   public static final int TAG = 1073741824;
   private static final long FRESH_NS = 500000000L;
   private static final float INV = 0.70710677F;
   public static final double BOOST = 2.9;
   private static final Map<DroneFlight, AcroNet.Q> M = Collections.synchronizedMap(new WeakHashMap<>());

   private AcroNet() {
   }

   public static void deliver(DroneFlight var0, DroneInputPayload var1) {
      int var2 = var1.entityId();
      if ((var2 & 1073741824) == 0) {
         var0.setInput(var1.inputMask());
         AcroNet.Q var13 = M.get(var0);
         if (var13 == null) {
            var13 = new AcroNet.Q();
            M.put(var0, var13);
         }

         var13.seq++;
      } else {
         int var3 = var1.inputMask();
         int var4 = var3 >>> 30;
         double[] var5 = new double[4];
         double var6 = 0.0;
         byte var8 = 20;

         for (int var9 = 0; var9 < 4; var9++) {
            if (var9 != var4) {
               int var10 = var3 >>> var8 & 1023;
               var8 -= 10;
               double var11 = ((double)var10 / 1023.0 - 0.5) * 2.0 * 0.70710677F;
               var5[var9] = var11;
               var6 += var11 * var11;
            }
         }

         var5[var4] = Math.sqrt(Math.max(0.0, 1.0 - var6));
         AcroNet.Q var14 = M.get(var0);
         if (var14 == null) {
            var14 = new AcroNet.Q();
            M.put(var0, var14);
         }

         var14.x = var5[0];
         var14.y = var5[1];
         var14.z = var5[2];
         var14.w = var5[3];
         var14.ns = System.nanoTime();
      }
   }

   public static boolean up(DroneFlight var0) {
      AcroNet.Q var1 = M.get(var0);
      return var1 != null && var1.active && var1.up;
   }

   public static void pre(DroneFlight var0) {
      int var1 = var0.input;
      if ((var1 & ~(var1 >>> 1) & 1073741824) != 0) {
         AcroNet.Q var2 = M.get(var0);
         if (var2 != null) {
            var2.active = false;
         }

         if (var2 != null && System.nanoTime() - var2.ns <= 500000000L) {
            if (var2.seq != var2.lastSeq) {
               var2.lastSeq = var2.seq;
               int var3 = var0.input;
               var2.up = (var3 & 16) != 0;
               var2.down = !var2.up && (var3 & 32) != 0;
               var2.brake = (var3 & 4) != 0;
               int var4 = var3 >> 26 & 15;
               var2.mag = var4 == 0 ? 15 : var4;
            }

            var0.input &= -53;
            var2.active = true;
            double var25 = Math.sqrt(var2.w * var2.w + var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
            if (var25 > 1.0E-6) {
               double var5 = var2.w / var25;
               double var7 = var2.x / var25;
               double var9 = var2.y / var25;
               double var11 = var2.z / var25;
               double var13 = 2.0 * (var9 * var11 - var5 * var7);
               double var15 = Math.asin(Math.max(-1.0, Math.min(1.0, -var13)));
               double var17;
               double var19;
               if (Math.abs(var13) > 0.999999999) {
                  double var21 = 1.0 - 2.0 * (var9 * var9 + var11 * var11);
                  double var23 = 2.0 * (var7 * var11 - var5 * var9);
                  var17 = -Math.atan2(-var23, var21);
                  var19 = 0.0;
               } else {
                  var17 = -Math.atan2(2.0 * (var7 * var11 + var5 * var9), 1.0 - 2.0 * (var7 * var7 + var9 * var9));
                  var19 = Math.atan2(2.0 * (var7 * var9 + var5 * var11), 1.0 - 2.0 * (var7 * var7 + var11 * var11));
               }

               var0.yaw = (float)Math.toDegrees(var17);
               var0.pitch = (float)Math.toDegrees(var15);
               var0.roll = (float)Math.toDegrees(var19);
               var0.yawRate = 0.0F;
               var0.pitchRate = 0.0F;
               var0.rollRate = 0.0F;
            }
         }
      }
   }

   public static boolean post(DroneFlight var0, net.minecraft.server.level.ServerLevel level) {
      AcroNet.Q var1 = M.get(var0);
      if (var1 != null && var1.active) {
         var1.active = false;
         QuadSpec var2 = QuadSpec.of(var0.kind());
         if (var2 == null) {
            return false;
         } else {
            float var3 = var2.thrustToWeight();
            if (var3 <= 0.01F) {
               return false;
            } else {
               Vec3 var4 = var0.velocity;
               if (var1.brake) {
                  var4 = new Vec3(var4.x * 0.8, var4.y, var4.z * 0.8);
                  var0.velocity = var4;
               }

               double var5 = var1.up ? 1.0 : (var1.down ? -1.0 : 0.0);
               double var7 = var5 * ((double)var1.mag / 15.0) * (var5 > 0.0 ? 0.8 - 0.2 * Lift.spaceScale(level, var0.position) : 0.22);
               var1.vt = var1.vt + (var7 - var1.vt) * (var1.up ? 0.6 : 0.25);
               double var9 = Math.cos(Math.toRadians((double)var0.pitch)) * Math.cos(Math.toRadians((double)var0.roll));
               if (var9 < 0.3) {
                  if (var1.up && var9 > 0.0) {
                     var0.throttle = 1.0F;
                     var0.thrust = Math.max(var0.thrust, 0.6F);
                  }

                  return true;
               } else {
                  double var15 = var1.up ? 1.5 + (BOOST - 1.5) * Lift.spaceScale(level, var0.position) : 1.0;
                  double var11 = (var1.up ? 0.45 : 0.2) / 0.024525;
                  double var13 = (1.0 / var9 + (var1.vt - var4.y) * var11) / ((double)var3 * var15);
                  var13 = Math.max(0.0, Math.min(1.0, var13));
                  var0.throttle = (float)var13;
                  var0.thrust = (float)var13;
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private static final class Q {
      double w = 1.0;
      double x;
      double y;
      double z;
      long ns;
      int seq;
      int lastSeq;
      boolean up;
      boolean down;
      boolean brake;
      boolean active;
      int mag = 15;
      double vt;
   }
}
