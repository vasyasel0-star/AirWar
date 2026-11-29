/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;

public final class Theme {
   public static final int BASE_HUE = 215;
   public static final int WHITE_MIN = 361;
   public static final int BLACK_MIN = 391;
   private static volatile int hue = -1;
   private static final ConcurrentHashMap<Integer, Integer> CACHE = new ConcurrentHashMap<>();

   private Theme() {
   }

   public static int hue() {
      int var0 = hue;
      if (var0 < 0) {
         try {
            var0 = PadPref.HUE.intValue();
         } catch (Throwable var2) {
            var0 = 215;
         }

         hue = var0;
      }

      return var0;
   }

   public static void invalidate() {
      hue = -1;
      CACHE.clear();
   }

   public static int map(int var0) {
      int var1 = hue();
      if (var1 == 215) {
         return var0;
      } else {
         Integer var2 = CACHE.get(var0);
         if (var2 != null) {
            return var2;
         } else {
            int var3 = compute(var0, var1);
            if (CACHE.size() > 4096) {
               CACHE.clear();
            }

            CACHE.put(var0, var3);
            return var3;
         }
      }
   }

   private static int compute(int var0, int var1) {
      int var2 = var0 >>> 24;
      if (var2 < 16) {
         return var0;
      } else {
         float[] var3 = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
         float var4 = var3[0] * 360.0F;
         if (!(var3[1] < 0.2F) && !(var4 < 170.0F) && !(var4 > 270.0F)) {
            int var5;
            if (var1 >= 391) {
               var5 = Color.HSBtoRGB(0.0F, 0.0F, var3[2] * 0.35F);
            } else if (var1 >= 361) {
               var5 = Color.HSBtoRGB(0.0F, 0.0F, var3[2]);
            } else {
               float var6 = ((var4 + (float)(var1 - 215)) % 360.0F + 360.0F) % 360.0F;
               var5 = Color.HSBtoRGB(var6 / 360.0F, var3[1], var3[2]);
            }

            return var2 << 24 | var5 & 16777215;
         } else {
            return var0;
         }
      }
   }
}
