/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiGraphics;

public final class Noise {
   private Noise() {
   }

   private static int argb(int var0, int var1) {
      return var0 << 24 | var1 << 16 | var1 << 8 | var1;
   }

   public static void draw(GuiGraphics var0, int var1, int var2, float var3) {
      if (!(var3 <= 0.0F)) {
         if (var3 > 1.0F) {
            var3 = 1.0F;
         }

         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         int var5 = (int)(Math.pow((double)var3, 1.6) * 215.0);
         if (var5 > 0) {
            var0.fill(0, 0, var1, var2, argb(Math.min(var5, 235), 120));
         }

         int var6 = (int)(260.0F + var3 * 2600.0F);

         for (int var7 = 0; var7 < var6; var7++) {
            int var8 = var4.nextInt(var1);
            int var9 = var4.nextInt(var2);
            int var10 = 1 + (var4.nextFloat() < var3 * 0.9F ? 1 : 0) + (var4.nextFloat() < var3 * 0.45F ? 1 : 0);
            int var11 = Math.min(235, 45 + var4.nextInt(95) + (int)(var3 * 85.0F));
            var0.fill(var8, var9, var8 + var10, var9 + var10, argb(var11, 90 + var4.nextInt(165)));
         }

         long var16 = System.currentTimeMillis();
         int var17 = 1 + (int)(var3 * 4.0F);

         for (int var18 = 0; var18 < var17; var18++) {
            int var20 = 6 + var18 * 3;
            int var12 = (int)((var16 / (long)var20 + (long)var18 * 97L) % (long)(var2 + 40)) - 20;
            int var13 = 3 + (int)(var3 * 12.0F);
            var0.fill(0, var12, var1, var12 + var13, argb(Math.min(200, 22 + (int)(var3 * 95.0F)), 175 + var18 * 20 % 70));
         }

         int var19 = Math.max(2, (int)(14.0F - var3 * 11.0F));
         int var21 = 1 + (int)(var3 * 3.0F);

         for (int var22 = 0; var22 < var21; var22++) {
            if (var4.nextInt(var19) == 0) {
               int var23 = var4.nextInt(var2);
               int var14 = var4.nextInt(Math.max(1, var1 / 2));
               int var15 = var1 / 6 + var4.nextInt(Math.max(1, var1 / 3));
               var0.fill(var14, var23, Math.min(var1, var14 + var15), var23 + 1 + var4.nextInt(2), argb(80 + var4.nextInt(150), 215));
            }
         }
      }
   }
}
