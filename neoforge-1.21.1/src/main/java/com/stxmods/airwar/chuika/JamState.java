/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import java.util.concurrent.ConcurrentHashMap;

public final class JamState {
   private static final ConcurrentHashMap<Integer, float[]> MAP = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<Integer, Long> UNTIL = new ConcurrentHashMap<>();

   private JamState() {
   }

   public static void set(int var0, float var1) {
      if (var1 <= 0.0F) {
         MAP.remove(var0);
         UNTIL.remove(var0);
      } else {
         MAP.put(var0, new float[]{var1});
         UNTIL.put(var0, System.currentTimeMillis() + 1500L);
      }
   }

   public static float level(int var0) {
      float[] var1 = MAP.get(var0);
      if (var1 == null) {
         return 0.0F;
      } else {
         Long var2 = UNTIL.get(var0);
         if (var2 != null && var2 >= System.currentTimeMillis()) {
            return var1[0];
         } else {
            MAP.remove(var0);
            UNTIL.remove(var0);
            return 0.0F;
         }
      }
   }
}
