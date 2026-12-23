/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import net.minecraft.world.phys.Vec3;

public final class Lift {
   private static long next;
   private static int lift = 50;
   private static int grav = 100;
   private static int drag = 100;
   private static int thrust = 100;

   private Lift() {
   }

   public static int get(Object var0, boolean var1, int var2) {
      if (var1 && var0 != null) {
         try {
            return (Integer)var0.getClass().getMethod("get").invoke(var0);
         } catch (Throwable var4) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static void refresh() {
      long var0 = System.nanoTime();
      if (var0 >= next) {
         next = var0 + 1000000000L;

         try {
            Class var2 = Class.forName("com.rbxlu.airsystem.util.AirSystemConfig", true, Lift.class.getClassLoader());
            lift = (Integer)var2.getMethod("liftAssist").invoke(null);
            grav = (Integer)var2.getMethod("devGravityPercent").invoke(null);
            drag = (Integer)var2.getMethod("devDragPercent").invoke(null);
            thrust = (Integer)var2.getMethod("devThrustPercent").invoke(null);
         } catch (Throwable var3) {
         }
      }
   }

   public static double extra(double var0, float var2, int var3) {
      if ((var3 & 16) == 0) {
         return 0.0;
      } else {
         refresh();
         double var4 = (double)lift / 100.0;
         double var6 = Math.max(0.0, Math.min(1.0, (double)var2));
         return var0 * var4 * (1.0 - var6);
      }
   }

   public static Vec3 fixVy(Vec3 var0, double var1, int var3) {
      if ((var3 & 16) != 0 && !(var0.y >= var1)) {
         refresh();
         double var4 = (double)lift / 100.0;
         return new Vec3(var0.x, var0.y + (var1 - var0.y) * var4, var0.z);
      } else {
         return var0;
      }
   }

   public static double gravityScale() {
      refresh();
      return (double)grav / 100.0;
   }

   public static double dragScale() {
      refresh();
      return (double)drag / 100.0;
   }

   public static double thrustScale() {
      refresh();
      return (double)thrust / 100.0;
   }

   /** Full space power within 3 blocks of the ground, normal flight above (switches over ~0.4 block). */
   public static double spaceScale(net.minecraft.world.level.Level level, Vec3 pos) {
      try {
         if (level == null || pos == null) {
            return 1.0;
         }

         Vec3 to = pos.add(0.0, -14.0, 0.0);
         net.minecraft.world.phys.BlockHitResult hit = level.clip(
            new net.minecraft.world.level.ClipContext(
               pos, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()
            )
         );
         double agl = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 14.0 : pos.y - hit.getLocation().y;
         double f = Math.max(0.0, Math.min(1.0, (agl - 3.0) / 0.4));
         return 1.0 - f;
      } catch (Throwable t) {
         return 1.0;
      }
   }

   public static Vec3 fixVy(Vec3 v, double prevVy, int input, double scale) {
      if ((input & 16) != 0 && !(v.y >= prevVy)) {
         refresh();
         double k = (double)lift / 100.0 * scale;
         return new Vec3(v.x, v.y + (prevVy - v.y) * k, v.z);
      } else {
         return v;
      }
   }
}
