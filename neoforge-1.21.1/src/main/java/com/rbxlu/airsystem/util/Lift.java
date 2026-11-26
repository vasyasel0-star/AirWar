package com.rbxlu.airsystem.util;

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
}
