/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class ArcadeFlight {
   public static final int INPUT_ARCADE = 512;
   private static final float TURN_DEG = 4.0F;
    /** FPV arcade: share of the gap to the wanted velocity closed each tick. Smaller = more drift. */
    private static final double FPV_GRIP = 0.09;
    /** Same, with the sticks released. Smaller = longer glide (0.1 = the original braking). */
    private static final double FPV_COAST = 0.1;
    /** Fast glide: below FROM braking is unchanged, at TO and above it is the softest. Blocks per tick, x72 = km/h. */
    private static final double FAST_FROM = 1.1;
    private static final double FAST_TO = 2.1;
    /** Braking at full speed. Smaller = more inertia. */
    private static final double FPV_COAST_FAST = 0.045;
   private static final Map<DroneFlight, float[]> STATE = new WeakHashMap<>();
    /** FPV: smoothed target speed, so acceleration starts gently. */
    private static final java.util.Map<DroneFlight, double[]> TARGET = new java.util.WeakHashMap<DroneFlight, double[]>();


   private ArcadeFlight() {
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

   public static void apply(DroneFlight var0, ServerLevel var1) {
      int var2 = var0.input;
      if ((var2 & 512) == 0) {
         if (!STATE.isEmpty()) {
            STATE.remove(var0);
         }
      } else {
         Vec3 var3 = var0.velocity;
         float[] var4 = STATE.get(var0);
         if (var4 == null) {
            var4 = new float[]{var0.pitch, var0.roll, (float)var3.x, (float)var3.y, (float)var3.z};
            STATE.put(var0, var4);
         } else {
            double var5 = var3.x - (double)var4[2];
            double var7 = var3.y - (double)var4[3];
            double var9 = var3.z - (double)var4[4];
            com.stxmods.airwar.content.drone.QuadSpec q = com.stxmods.airwar.content.drone.QuadSpec.of(var0.kind());
            double kept = (double) var4[2] * var4[2] + (double) var4[3] * var4[3] + (double) var4[4] * var4[4];
            boolean hit = q != null && !q.selfLevel()
                    ? kept > 0.09 && var3.lengthSqr() < kept * 0.09
                    : var5 * var5 + var7 * var7 + var9 * var9 > 0.0625;
            if (hit) {
                TARGET.remove(var0);
               var4[2] = (float)var3.x;
               var4[3] = (float)var3.y;
               var4[4] = (float)var3.z;
            }
         }

         float var41 = ((var2 & 1) != 0 ? 1.0F : 0.0F) - ((var2 & 4) != 0 ? 1.0F : 0.0F);
         float var6 = ((var2 & 8) != 0 ? 1.0F : 0.0F) - ((var2 & 2) != 0 ? 1.0F : 0.0F);
         float var42 = ((var2 & 16) != 0 ? 1.0F : 0.0F) - ((var2 & 32) != 0 ? 1.0F : 0.0F);
         boolean var8 = var2 < 0;
         com.stxmods.airwar.content.drone.QuadSpec spec = com.stxmods.airwar.content.drone.QuadSpec.of(var0.kind());
         boolean fpv = spec != null && !spec.selfLevel();
         double var43 = (double)var0.kind().getCruiseSpeed() * (fpv ? 1.35 : 0.6);
         double var11 = var41 > 0.0F ? var43 : var43 * 0.5;
         float var19 = 0.0F;
         double var13;
         double var15;
         double var17;
         if (var8) {
            float var20 = (float)(var2 >>> 10 & 2047) * 0.17578125F;
            float var21 = (float)(var2 >>> 21 & 1023) * 0.17595308F - 90.0F;
            var21 = Math.max(-85.0F, Math.min(85.0F, var21));
            var19 = wrap180(var20 - var0.yaw) * 0.5F;
            var19 = Math.max(-45.0F, Math.min(45.0F, var19));
            var0.yaw += var19;
            var4[0] += (var21 - var4[0]) * 0.5F;
            double var22 = Math.toRadians((double)var0.yaw);
            double var24 = Math.toRadians((double)var4[0]);
            double var26 = 1.0;
            double var28 = -Math.sin(var22) * var26;
            double var30 = 0.0;
            double var32 = Math.cos(var22) * var26;
            double var34 = -Math.cos(var22);
            double var36 = -Math.sin(var22);
            double var38 = var43 * 0.7;
            var13 = var28 * (double)var41 * var11 + var34 * (double)var6 * var38;
            var15 = var30 * (double)var41 * var11 + (double)var42 * (fpv ? 0.5 : 0.42);
            var17 = var32 * (double)var41 * var11 + var36 * (double)var6 * var38;
            float var40 = Math.max(-40.0F, Math.min(40.0F, var19 * 3.0F + var6 * 10.0F));
            var4[1] += (var40 - var4[1]) * 0.3F;
         } else {
            var0.yaw += var6 * (spec != null && !spec.selfLevel() ? 2.0f : 4.0f);
            double var46 = Math.toRadians((double)var0.yaw);
            var13 = -Math.sin(var46) * (double)var41 * var11;
            var15 = (double)var42 * (fpv ? 0.5 : 0.42);
            var17 = Math.cos(var46) * (double)var41 * var11;
            var4[0] += (var41 * 14.0F - var4[0]) * 0.25F;
            var4[1] += (var6 * 12.0F - var4[1]) * 0.2F;
         }

         if (var15 > 0.0 && var0.position.y > (double)(var1.getMaxBuildHeight() - 4)) {
            var15 = 0.0;
         }

         double var47 = fpv ? 0.06 : (var8 ? 0.07 : 0.12);
         double var49 = fpv ? 0.025 : (var8 ? 0.16 : 0.12);
         double var50 = fpv ? 0.3 : 0.2;
         double var51 = fpv ? 0.22 : (var8 ? 0.25 : 0.2);
         if (fpv) {
            // inertia: the velocity lives in world space, so a quick turn drifts instead of snapping to the new heading
            double rad = Math.toRadians(var0.yaw);
            double sin = Math.sin(rad);
            double cos = Math.cos(rad);
            double[] t = TARGET.get(var0);
            if (t == null) {
                // smoothed stick input: [0] forward, [1] side
                t = new double[]{-sin * var4[2] + cos * var4[4], -cos * var4[2] - sin * var4[4]};
                TARGET.put(var0, t);
            }
            boolean pushing = var41 != 0.0f || (var8 && var6 != 0.0f);
            // released sticks brake exactly like before the inertia change
            double ease = pushing ? 0.3 : 0.36;
            t[0] += ((double)var41 * var11 - t[0]) * ease;
            t[1] += ((var8 ? (double)var6 * var43 * 0.467 : 0.0) - t[1]) * ease;
            double wantX = -sin * t[0] - cos * t[1];
            double wantZ = cos * t[0] - sin * t[1];
            double grip = pushing ? FPV_GRIP : FPV_COAST;
            // no W/S at high speed: the drone keeps some momentum; it fades out as the drone slows down
            if (var41 == 0.0f) {
                double fast = (Math.hypot(var4[2], var4[4]) - FAST_FROM) / (FAST_TO - FAST_FROM);
                fast = Math.max(0.0, Math.min(1.0, fast));
                grip += (FPV_COAST_FAST - grip) * fast;
            }
            var4[2] = (float)(var4[2] + (wantX - var4[2]) * grip);
            var4[4] = (float)(var4[4] + (wantZ - var4[4]) * grip);
        } else {
            var4[2] = (float)((double)var4[2] + (var13 - (double)var4[2]) * (Math.abs(var13) > (double)Math.abs(var4[2]) ? var47 : var49));
            var4[4] = (float)((double)var4[4] + (var17 - (double)var4[4]) * (Math.abs(var17) > (double)Math.abs(var4[4]) ? var47 : var49));
         }
         var4[3] = (float)((double)var4[3] + (var15 - (double)var4[3]) * (Math.abs(var15) > (double)Math.abs(var4[3]) ? var50 : var51));
         var0.pitch = var4[0];
         var0.roll = var4[1];
         var0.pitchRate = 0.0F;
         var0.rollRate = 0.0F;
         var0.yawRate = 0.0F;
         var0.velocity = new Vec3((double)var4[2], (double)var4[3], (double)var4[4]);
         var0.thrust = var0.throttle = 0.5F + 0.3F * var42;
      }
   }
}
