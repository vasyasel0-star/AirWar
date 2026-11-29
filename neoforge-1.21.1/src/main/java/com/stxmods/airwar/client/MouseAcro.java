/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;

import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.stxmods.airwar.util.RC;
import org.lwjgl.glfw.GLFW;

public final class MouseAcro {
   public static boolean enabled;
   private static boolean grabbed;
   private static long lastApplyNs;

   private MouseAcro() {
   }

   public static void add(double var0, double var2) {
   }

   public static void reset() {
      grabbed = false;
      FreeLook.reset();
   }

   public static int apply(int var0, boolean var1) {
      if (JamClient.locked()) {
         return var0;
      } else {
         FreeLookFix.ensureGrab();
         double var2 = 24.0;
         double var4 = 22.0;

         try {
            ClientDroneStore.ClientDrone var6 = ClientDroneStore.byNetId(FlightMode.feedNetId);
            if (var6 != null) {
               QuadSpec var7 = QuadSpec.of(var6.kind());
               if (var7 != null) {
                  var2 = (double)var7.rate();
                  var4 = (double)var7.yawRate();
               }
            }
         } catch (Throwable var13) {
            RC.log(var13);
         }

         long var16 = System.nanoTime();
         if (var16 - lastApplyNs > 1000000000L) {
            grabbed = false;
         }

         lastApplyNs = var16;
         if (!grabbed) {
            grabbed = true;

            try {
               long var8 = GLFW.glfwGetCurrentContext();
               if (var8 != 0L && GLFW.glfwGetInputMode(var8, 208897) != 212995) {
                  GLFW.glfwSetInputMode(var8, 208897, 212995);
               }
            } catch (Throwable var12) {
               RC.log(var12);
            }
         }

         int var17 = var0 & 48;
         int var9 = FreeLook.padBits();
         int var10 = 0;
         if (var17 != 0) {
            var10 = FreeLook.precise() ? 6 : 15;
         } else if ((var9 & 48) != 0) {
            var10 = FreeLook.padMag();
         }

         var0 |= var9;
         short var11 = 0;
         if ((var0 & 136) != 0) {
            var11 |= 128;
         }

         if ((var0 & 66) != 0) {
            var11 |= 64;
         }

         var0 &= -203;
         FreeLookAssist.tick(var0 | var11, FlightMode.feedNetId, var2, var4);
         FreeLook.send(FlightMode.feedNetId);
         return var0 | 1073741824 | 131072 | 33554432 | (var10 & 15) << 26;
      }
   }

   public static String acroKey() {
      return FeedUi.modeKey(enabled ? "screen.airwar.feed.mode_acro_mouse" : "screen.airwar.feed.mode_acro");
   }
}
