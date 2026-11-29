/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class CompassHud {
   private CompassHud() {
   }

   private static void ring(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      for (int var6 = -var3; var6 <= var3; var6++) {
         int var7 = (int)Math.floor(Math.sqrt((double)(var3 * var3 - var6 * var6)));
         int var8 = var3 - var4;
         int var9 = Math.abs(var6) <= var8 ? (int)Math.floor(Math.sqrt((double)(var8 * var8 - var6 * var6))) : -1;
         var0.fill(var1 + var9 + 1, var2 + var6, var1 + var7 + 1, var2 + var6 + 1, var5);
         var0.fill(var1 - var7, var2 + var6, var1 - var9, var2 + var6 + 1, var5);
      }
   }

   private static void disk(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      for (int var5 = -var3; var5 <= var3; var5++) {
         int var6 = (int)Math.floor(Math.sqrt((double)(var3 * var3 - var5 * var5)));
         var0.fill(var1 - var6, var2 + var5, var1 + var6 + 1, var2 + var5 + 1, var4);
      }
   }

   public static void draw(GuiGraphics var0, Font var1, int var2, float var3) {
      int var4 = var2 / 2;
      byte var5 = 48;
      byte var6 = 22;
      disk(var0, var4, var5, var6, 1426063360);
      ring(var0, var4, var5, var6, 1, -1429680942);

      for (int var7 = 0; var7 < 360; var7 += 30) {
         if (var7 % 90 != 0) {
            double var8 = Math.toRadians((double)((float)var7 - var3));
            int var10 = var4 + (int)Math.round(Math.sin(var8) * (double)(var6 - 3));
            int var11 = var5 - (int)Math.round(Math.cos(var8) * (double)(var6 - 3));
            var0.fill(var10, var11, var10 + 1, var11 + 1, -1711276033);
         }
      }

      String[] var13 = new String[]{"N", "E", "S", "W"};

      for (int var14 = 0; var14 < 4; var14++) {
         double var9 = Math.toRadians((double)((float)(var14 * 90) - var3));
         int var18 = var4 + (int)Math.round(Math.sin(var9) * (double)(var6 - 9));
         int var12 = var5 - (int)Math.round(Math.cos(var9) * (double)(var6 - 9));
         var0.drawCenteredString(var1, Component.literal(var13[var14]), var18, var12 - 4, var14 == 0 ? -43691 : -522527262);
      }

      short var15 = -22488;
      var0.fill(var4, var5 - 5, var4 + 1, var5 - 4, var15);
      var0.fill(var4 - 1, var5 - 4, var4 + 2, var5 - 3, var15);
      var0.fill(var4 - 2, var5 - 3, var4 + 3, var5 - 2, var15);
      var0.fill(var4 - 3, var5 - 2, var4 + 4, var5 - 1, var15);
      var0.fill(var4 - 3, var5 - 1, var4 - 1, var5, var15);
      var0.fill(var4 + 2, var5 - 1, var4 + 4, var5, var15);
      var0.fill(var4 - 3, var5, var4 - 2, var5 + 1, var15);
      var0.fill(var4 + 3, var5, var4 + 4, var5 + 1, var15);
      int var16 = -49088;
      var0.fill(var4 - 2, var5 - var6 - 4, var4 + 3, var5 - var6 - 3, var16);
      var0.fill(var4 - 1, var5 - var6 - 3, var4 + 2, var5 - var6 - 2, var16);
      var0.fill(var4, var5 - var6 - 2, var4 + 1, var5 - var6 - 1, var16);
      int var17 = (int)Math.floor((double)((var3 % 360.0F + 360.0F) % 360.0F));
      var0.drawCenteredString(var1, Component.literal(var17 + "°"), var4, var5 + var6 + 3, -790962718);
   }
}
