/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;

import com.stxmods.airwar.content.drone.QuadSpec;

public final class KeyboardAcroClient {
   private KeyboardAcroClient() {
   }

   public static int tag(int var0, ClientDroneStore.ClientDrone var1) {
      try {
         if ((var0 & -1073741824) != 0 || (var0 & 768) != 0) {
            return var0;
         } else if ((var0 & 1023) == 0) {
            return var0;
         } else if (var1 != null && QuadSpec.of(var1.kind()) != null) {
            int var2 = Math.round(AirSystemClientConfig.keyboardAcro() * 100.0F);
            return var2 >= 10 && var2 <= 300 && var2 != 100 ? var0 & -523265 | var2 << 10 : var0;
         } else {
            return var0;
         }
      } catch (Throwable var3) {
         return var0;
      }
   }
}
