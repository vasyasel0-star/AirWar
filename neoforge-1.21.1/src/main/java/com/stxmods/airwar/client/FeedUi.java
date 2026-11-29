/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stxmods.airwar.chuika.JamClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FeedUi {
   private static final Map<Object, Integer> PRI = Collections.synchronizedMap(new WeakHashMap<>());

   private FeedUi() {
   }

   private static int classify(int var0, int var1) {
      if (var1 == 8 && var0 == -154) {
         return 0;
      } else if (var1 == 32 && var0 == -154) {
         return 1;
      } else if (var1 == 8 && var0 == -80) {
         return 2;
      } else if (var1 == 32 && var0 == 84) {
         return 3;
      } else if (var1 == 8 && var0 == 84) {
         return 4;
      } else if (var1 == 56 && var0 == -154) {
         return 5;
      } else if (var1 == 32 && var0 == -100) {
         return 6;
      } else if (var1 == 56 && var0 == 84) {
         return 9;
      } else if (var1 == 32 && var0 == -76) {
         return 7;
      } else {
         return var1 == 32 && var0 == 80 ? 8 : -1;
      }
   }

   public static void arrange(Screen var0, Font var1, int var2) {
      ArrayList var3 = new ArrayList();
      int var4 = var2 / 2;

      for (GuiEventListener var6 : var0.children()) {
         if (var6 instanceof AbstractWidget) {
            AbstractWidget var7 = (AbstractWidget)var6;
            Integer var8 = PRI.get(var7);
            if (var8 == null) {
               int var9 = classify(var7.getX() - var4, var7.getY());
               if (var9 < 0) {
                  continue;
               }

               PRI.put(var7, var9);
            }

            var3.add(var7);
         }
      }

      if (!var3.isEmpty()) {
         var3.sort(Comparator.comparingInt(var0x -> PRI.get(var0x)));
         int var16 = var3.size();
         int[] var17 = new int[var16];

         for (int var18 = 0; var18 < var16; var18++) {
            int var20 = PRI.get(var3.get(var18));
            var17[var18] = var20 != 6 && var20 != 8 ? Math.max(24, var1.width(((AbstractWidget)var3.get(var18)).getMessage()) + 12) : 20;
         }

         byte var19 = 4;
         int var21 = var2 - 16;
         int var22 = 0;
         int var10 = 0;

         while (var10 < var16) {
            int var11 = var10;

            int var12;
            for (var12 = 0; var11 < var16 && (var11 == var10 || var12 + var19 + var17[var11] <= var21); var11++) {
               var12 += (var11 == var10 ? 0 : var19) + var17[var11];
            }

            int var13 = (var2 - var12) / 2;

            for (int var14 = var10; var14 < var11; var14++) {
               AbstractWidget var15 = (AbstractWidget)var3.get(var14);
               var15.setWidth(var17[var14]);
               var15.setX(var13);
               var15.setY(4 + var22 * 22);
               var13 += var17[var14] + var19;
            }

            var22++;
            var10 = var11;
         }
      }
   }

   public static void hint(GuiGraphics var0, Font var1, Component var2, int var3, int var4, int var5) {
      if (!JamClient.locked()) {
         if (var5 != Theme.map(-1184275) || !FlightMode.cursorHidden) {
            int var6 = var1.width(var2);
            int var7 = var3 * 2 - 40;
            if (var6 > var7 && var6 > 0) {
               float var8 = Math.max(0.5F, (float)var7 / (float)var6);
               PoseStack var9 = var0.pose();
               var9.pushPose();
               var9.translate((float)var3, (float)var4, 0.0F);
               var9.scale(var8, var8, 1.0F);
               var0.drawCenteredString(var1, var2, 0, 0, var5);
               var9.popPose();
            } else {
               var0.drawCenteredString(var1, var2, var3, var4, var5);
            }
         }
      }
   }

   public static String modeKey(String var0) {
      return FlightMode.mode == 2 ? "screen.airwar.feed.mode_arcade" : var0;
   }
}
