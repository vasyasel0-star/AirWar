/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.ArrayList;
import java.util.Locale;

public final class Tweaks {
   private static DroneKind[] cache;

   private Tweaks() {
   }

   public static DroneKind[] kinds() {
      DroneKind[] var0 = cache;
      if (var0 == null) {
         ArrayList<DroneKind> var1 = new ArrayList<>();

         for (DroneKind var5 : DroneKind.values()) {
            if (!"pd_2".equals(var5.getId())) {
               var1.add(var5);
            }
         }

         var0 = var1.toArray(new DroneKind[0]);
         cache = var0;
      }

      return (DroneKind[])var0.clone();
   }

   public static int indexOf(DroneKind var0) {
      DroneKind[] var1 = kinds();

      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2] == var0) {
            return var2;
         }
      }

      return 0;
   }

   public static boolean notBullet(Object var0) {
      return !isBullet(var0);
   }

   public static boolean isBullet(Object var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getClass().getName();
         String var2 = var1.substring(var1.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
         return var2.contains("bullet") ? true : var1.startsWith("com.atsuishio.superbwarfare") && var2.equals("projectileentity");
      }
   }

   private static double crashDistance(double var0) {
      return Math.max(Math.min(var0 * 80.0, 92.0), 10.0);
   }

   public static double glideDecay(double var0, double var2) {
      return 1.0;
   }

   public static double aheadX(double var0, double var2) {
      double var4 = Math.sqrt(var0 * var0 + var2 * var2);
      return var4 < 1.0E-6 ? 0.0 : var0 / var4 * crashDistance(var4);
   }

   public static double aheadZ(double var0, double var2) {
      double var4 = Math.sqrt(var0 * var0 + var2 * var2);
      return var4 < 1.0E-6 ? 0.0 : var2 / var4 * crashDistance(var4);
   }

   public static double sinkK(double var0, double var2, double var4) {
      double var6 = Math.sqrt(var2 * var2 + var4 * var4);
      double var8 = Math.max(20.0, Math.min(400.0, crashDistance(var6) / Math.max(var6, 0.3)));
      return Math.max(var0, 3.0) / (var8 * var8);
   }

   public static double sinkAt(double var0, int var2) {
      return -var0 * (2.0 * (double)var2 - 1.0);
   }

   public static double decay(double var0) {
      return var0 > 0.0 ? var0 : 0.96;
   }
}
