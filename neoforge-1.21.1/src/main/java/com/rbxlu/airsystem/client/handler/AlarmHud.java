/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

public final class AlarmHud implements Layer {
   public static final AlarmHud INSTANCE = new AlarmHud();
   private static final int BANNER_TICKS = 180;
   private static int alertTicks;
   private static boolean allClear;

   public static void trigger(boolean var0) {
      alertTicks = 180;
      allClear = !var0;
   }

   public static void tick() {
      if (alertTicks > 0) {
         alertTicks--;
      }
   }

   public static void clear() {
      alertTicks = 0;
   }

   public void render(GuiGraphics var1, DeltaTracker var2) {
      if (alertTicks > 0) {
         Minecraft var3 = Minecraft.getInstance();
         if (!var3.options.hideGui) {
            int var4 = var1.guiWidth();
            Font var5 = var3.font;
            float var6 = (Mth.sin((float)(var3.player != null ? var3.player.tickCount : 0) * 0.25F) + 1.0F) * 0.5F;
            int var7 = allClear ? -12799119 : 0xFF000000 | (int)(200.0F + 55.0F * var6) << 16 | 4112;
            MutableComponent var8 = Component.translatable(allClear ? "hud.airwar.all_clear" : "hud.airwar.air_raid");
            MutableComponent var9 = Component.translatable(allClear ? "hud.airwar.all_clear.sub" : "hud.airwar.air_raid.sub");
            byte var10 = 34;
            int var11 = (int)(110.0F + 60.0F * var6) << 24;
            var1.fill(0, 18, var4, 18 + var10, var11 | (allClear ? 1064976 : 4194304));
            var1.drawCenteredString(var5, var8.copy().withStyle(ChatFormatting.BOLD), var4 / 2, 24, var7);
            var1.drawCenteredString(var5, var9, var4 / 2, 38, -3355444);
            if (!allClear) {
               int var12 = (int)(48.0F + 32.0F * var6) << 24;
               var1.fill(0, 0, var4, 4, var12 | 11141120);
               var1.fill(0, var1.guiHeight() - 4, var4, var1.guiHeight(), var12 | 11141120);
            }
         }
      }
   }

   private AlarmHud() {
   }
}
