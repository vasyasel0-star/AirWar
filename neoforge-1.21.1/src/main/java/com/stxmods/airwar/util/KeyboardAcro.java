/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;

public final class KeyboardAcro {
   private KeyboardAcro() {
   }

   public static float k(DroneFlight var0) {
      int var1 = var0.input;
      if ((var1 & -1073741824) == 0 && (var1 & 256) == 0) {
         int var2 = var1 >>> 10 & 511;
         return var2 >= 10 && var2 <= 300 ? (float)var2 / 100.0F : 1.0F;
      } else {
         return 1.0F;
      }
   }

   public static float turn(float var0) {
      return var0 * 110.0F;
   }

   public static float pitchUp(DroneFlight var0) {
      return var0.pitch + 2.0F;
   }

   public static float pitchDown(DroneFlight var0) {
      return var0.pitch - 2.0F;
   }
}
