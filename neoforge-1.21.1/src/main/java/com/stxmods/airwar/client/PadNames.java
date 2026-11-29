/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class PadNames {
   static final int XBOX = 0;
   static final int PS = 1;
   static final int OTHER = 2;
   static boolean gamepad;
   static boolean present;
   static String name = "";
   static int type = 2;
   private static long lastScan;

   private PadNames() {
   }

   static void scan() {
      long var0 = System.nanoTime();
      if (lastScan == 0L || var0 - lastScan >= 400000000L) {
         lastScan = var0;

         try {
            gamepad = false;
            present = false;
            String var2 = null;

            for (int var3 = 0; var3 < 16; var3++) {
               if (GLFW.glfwJoystickIsGamepad(var3)) {
                  gamepad = true;
                  present = true;
                  var2 = GLFW.glfwGetGamepadName(var3);
                  break;
               }
            }

            if (!gamepad) {
               for (int var5 = 0; var5 < 16; var5++) {
                  if (GLFW.glfwJoystickPresent(var5)) {
                     present = true;
                     var2 = GLFW.glfwGetJoystickName(var5);
                     break;
                  }
               }
            }

            name = var2 == null ? "?" : var2;
            type = detect(name);
         } catch (Throwable var4) {
            gamepad = false;
            present = false;
            name = "";
            type = 2;
         }
      }
   }

   private static int detect(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      if (var1.contains("xbox") || var1.contains("x-box") || var1.contains("xinput")) {
         return 0;
      } else {
         return !var1.contains("playstation")
               && !var1.contains("ps3")
               && !var1.contains("ps4")
               && !var1.contains("ps5")
               && !var1.contains("dualshock")
               && !var1.contains("dualsense")
               && !var1.contains("sony")
               && !var1.contains("wireless controller")
            ? 2
            : 1;
      }
   }

   static int layout() {
      try {
         return Math.max(0, Math.min(3, AirSystemClientConfig.padLayout()));
      } catch (Throwable var1) {
         return 0;
      }
   }

   static int eff() {
      int var0 = layout();
      if (var0 == 1) {
         return 0;
      } else if (var0 == 2) {
         return 1;
      } else {
         return var0 == 3 ? 2 : type;
      }
   }

   static Component typeLabel() {
      int var0 = eff();
      String var1 = var0 == 0 ? "xbox" : (var0 == 1 ? "ps" : "neutral");
      return Component.translatable("airwar.pad.type." + var1 + (layout() != 0 ? ".manual" : ""));
   }

   static Component status() {
      scan();
      if (gamepad) {
         return Component.translatable("airwar.pad.status.ok", new Object[]{name, typeLabel()});
      } else {
         return present ? Component.translatable("airwar.pad.status.unmapped", new Object[]{name}) : Component.translatable("airwar.pad.status.none");
      }
   }

   static Component bind(String var0) {
      if (var0.equals("NONE")) {
         return Component.translatable("airwar.pad.name.NONE");
      } else {
         int var1 = eff();
         return Component.translatable("airwar.pad.name." + (var1 == 1 ? "ps" : (var1 == 0 ? "xbox" : "neutral")) + "." + var0);
      }
   }
}
