/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

public final class PadInput {
   private static GLFWGamepadState state;
   private static int jid = -1;
   private static boolean ok;
   private static boolean failed;
   private static long lastNs;

   private PadInput() {
   }

   static boolean refresh() {
      long var0 = System.nanoTime();
      if (var0 - lastNs < 2000000L) {
         return ok;
      } else {
         lastNs = var0;
         ok = false;
         if (failed) {
            return false;
         } else {
            try {
               if (state == null) {
                  state = GLFWGamepadState.calloc();
               }

               if (jid < 0 || !GLFW.glfwJoystickIsGamepad(jid)) {
                  jid = -1;

                  for (int var2 = 0; var2 < 16; var2++) {
                     if (GLFW.glfwJoystickIsGamepad(var2)) {
                        jid = var2;
                        break;
                     }
                  }
               }

               if (jid < 0) {
                  return false;
               }

               ok = GLFW.glfwGetGamepadState(jid, state);
            } catch (Throwable var3) {
               failed = true;
               ok = false;
            }

            return ok;
         }
      }
   }

   private static float trig(int var0) {
      return (state.axes(var0) + 1.0F) * 0.5F;
   }

   static double raw(PadAxis var0) {
      switch (var0) {
         case LEFT_STICK_X:
            return (double)state.axes(0);
         case LEFT_STICK_Y:
            return (double)(-state.axes(1));
         case RIGHT_STICK_X:
            return (double)state.axes(2);
         case RIGHT_STICK_Y:
            return (double)(-state.axes(3));
         case TRIGGERS:
            return (double)(trig(5) - trig(4));
         case BUMPERS:
            return (state.buttons(5) == 1 ? 1.0 : 0.0) - (state.buttons(4) == 1 ? 1.0 : 0.0);
         case DPAD_X:
            return (state.buttons(12) == 1 ? 1.0 : 0.0) - (state.buttons(14) == 1 ? 1.0 : 0.0);
         case DPAD_Y:
            return (state.buttons(11) == 1 ? 1.0 : 0.0) - (state.buttons(13) == 1 ? 1.0 : 0.0);
         default:
            return 0.0;
      }
   }

   static double shape(double var0) {
      double var2 = AirSystemClientConfig.padDeadzone();
      double var4 = Math.abs(var0);
      if (var4 <= var2) {
         return 0.0;
      } else {
         double var6 = Math.min(1.0, (var4 - var2) / (1.0 - var2));
         double var8 = AirSystemClientConfig.padCurve();
         var6 = (1.0 - var8) * var6 + var8 * var6 * var6 * var6;
         return var0 < 0.0 ? -var6 : var6;
      }
   }

   static double axis(PadAxis var0) {
      return shape(raw(var0));
   }

   static boolean pressed(PadButton var0) {
      switch (var0) {
         case A:
            return state.buttons(0) == 1;
         case B:
            return state.buttons(1) == 1;
         case X:
            return state.buttons(2) == 1;
         case Y:
            return state.buttons(3) == 1;
         case LB:
            return state.buttons(4) == 1;
         case RB:
            return state.buttons(5) == 1;
         case BACK:
            return state.buttons(6) == 1;
         case START:
            return state.buttons(7) == 1;
         case LEFT_STICK_CLICK:
            return state.buttons(9) == 1;
         case RIGHT_STICK_CLICK:
            return state.buttons(10) == 1;
         case DPAD_UP:
            return state.buttons(11) == 1;
         case DPAD_RIGHT:
            return state.buttons(12) == 1;
         case DPAD_DOWN:
            return state.buttons(13) == 1;
         case DPAD_LEFT:
            return state.buttons(14) == 1;
         case LT:
            return trig(4) > 0.35F;
         case RT:
            return trig(5) > 0.35F;
         default:
            return false;
      }
   }

   static double pitch() {
      double var0 = axis(AirSystemClientConfig.bindPitch());
      return AirSystemClientConfig.padInvertPitch() ? var0 : -var0;
   }

   static void poll() {
      FreeLook.padRoll = 0.0;
      FreeLook.padPitch = 0.0;
      FreeLook.padYaw = 0.0;
      FreeLook.padBits = 0;
      if (refresh()) {
         double var0 = AirSystemClientConfig.padSensitivity();
         FreeLook.padRoll = axis(AirSystemClientConfig.bindRoll()) * var0;
         FreeLook.padPitch = pitch() * var0;
         FreeLook.padYaw = axis(AirSystemClientConfig.bindYaw()) * var0;
         double var2 = axis(AirSystemClientConfig.bindThrottle());
         int var4 = 0;
         if (Math.abs(var2) > 0.05) {
            var4 |= var2 > 0.0 ? 16 : 32;
            FreeLook.padMag = (int)Math.max(1L, Math.round(Math.abs(var2) * 15.0));
         }

         if (pressed(AirSystemClientConfig.bindForward())) {
            var4 |= 1;
         }

         if (pressed(AirSystemClientConfig.bindBrake())) {
            var4 |= 4;
         }

         FreeLook.padBits = var4;
      }
   }

   public static boolean keyDown(long var0, int var2) {
      if (GLFW.glfwGetKey(var0, var2) == 1) {
         return true;
      } else if (!refresh()) {
         return false;
      } else {
         switch (var2) {
            case 32:
               return axis(AirSystemClientConfig.bindThrottle()) > 0.4;
            case 65:
               return axis(AirSystemClientConfig.bindYaw()) < -0.5;
            case 68:
               return axis(AirSystemClientConfig.bindYaw()) > 0.5;
            case 69:
               return pressed(PadButton.RB);
            case 81:
               return pressed(PadButton.LB);
            case 83:
               return pressed(AirSystemClientConfig.bindBrake());
            case 87:
               return pressed(AirSystemClientConfig.bindForward());
            case 340:
               return axis(AirSystemClientConfig.bindThrottle()) < -0.4;
            default:
               return false;
         }
      }
   }
}
