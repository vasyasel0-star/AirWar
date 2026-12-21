/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.util.RC;
import org.lwjgl.glfw.GLFW;

public final class FreeLookFix {
   private static final int GLFW_CURSOR = 208897;
   private static final int CURSOR_DISABLED = 212995;
   private static boolean userFree;
   private static long lastCallNs;

   private FreeLookFix() {
   }

   public static void ensureGrab() {
      if (FlightMode.userFree) {
         return;
      }
      if (!JamClient.locked()) {
         try {
            long var0 = System.nanoTime();
            if (var0 - lastCallNs > 1000000000L) {
               userFree = false;
            }

            lastCallNs = var0;
            long var2 = GLFW.glfwGetCurrentContext();
            if (var2 == 0L) {
               return;
            }

            boolean var4 = GLFW.glfwGetKey(var2, 342) == 1 || GLFW.glfwGetKey(var2, 346) == 1;
            int var5 = GLFW.glfwGetInputMode(var2, 208897);
            if (var4) {
               userFree = true;
            } else if (var5 == 212995) {
               userFree = false;
            }

            if (var5 != 212995 && !userFree) {
               GLFW.glfwSetInputMode(var2, 208897, 212995);
            }
         } catch (Throwable var6) {
            RC.log(var6);
         }
      }
   }

   public static double[] toEuler(double var0, double var2, double var4, double var6) {
      double var8 = 2.0 * (var2 * var6 + var0 * var4);
      double var10 = 1.0 - 2.0 * (var2 * var2 + var4 * var4);
      double var12 = 2.0 * (var4 * var6 - var0 * var2);
      double var14 = 2.0 * (var2 * var4 + var0 * var6);
      double var16 = 1.0 - 2.0 * (var2 * var2 + var6 * var6);
      double var18 = Math.asin(Math.max(-1.0, Math.min(1.0, -var12)));
      double var20;
      double var22;
      if (Math.abs(var12) > 0.999999999) {
         double var24 = 1.0 - 2.0 * (var4 * var4 + var6 * var6);
         double var26 = 2.0 * (var2 * var6 - var0 * var4);
         var20 = -Math.atan2(-var26, var24);
         var22 = 0.0;
      } else {
         var20 = -Math.atan2(var8, var10);
         var22 = Math.atan2(var14, var16);
      }

      return new double[]{Math.toDegrees(var20), Math.toDegrees(var18), Math.toDegrees(var22)};
   }
}
