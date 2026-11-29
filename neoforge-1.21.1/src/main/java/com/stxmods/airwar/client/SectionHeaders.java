/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.registry.SectionMark;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(
   modid = "airwar",
   value = {Dist.CLIENT}
)
public final class SectionHeaders {
   private static boolean hover;
   private static final int BODY = -14275792;
   private static final int EDGE = -15789548;
   private static final int LINE = -13353918;
   private static final int LABEL_BG = -13880262;
   private static final int LABEL_FG = -1380108;
   private static final int ACC_DRONES = -1922757;
   private static final int ACC_EQUIP = -11553879;
   private static final int PAD = -7631989;

   private static List<Slot> slotsOf(Screen var0) {
      AbstractContainerMenu var1 = ((AbstractContainerScreen)var0).getMenu();
      return var1.slots;
   }

   @SubscribeEvent
   public static void onRender(Post var0) {
      hover = false;

      try {
         Screen var1 = var0.getScreen();
         if (!(var1 instanceof CreativeModeInventoryScreen)) {
            return;
         }

         List var2 = slotsOf(var1);
         int var3 = Math.min(var2.size(), 45);
         int var4 = (var1.width - 195) / 2;
         int var5 = (var1.height - 136) / 2;
         int var6 = var0.getMouseX();
         int var7 = var0.getMouseY();
         GuiGraphics var8 = var0.getGuiGraphics();
         var8.pose().pushPose();

         try {
            var8.pose().translate(0.0F, 0.0F, 300.0F);

            for (int var9 = 0; var9 < var3; var9++) {
               Slot var10 = (Slot)var2.get(var9);
               ItemStack var11 = var10.getItem();
               String var12 = SectionMark.kind(var11);
               if (var12 != null) {
                  int var13 = var4 + var10.x;
                  int var14 = var5 + var10.y;
                  if (var6 >= var13 - 1 && var6 < var13 + 17 && var7 >= var14 - 1 && var7 < var14 + 17) {
                     hover = true;
                  }

                  if (var12.equals("pad")) {
                     var8.fill(var13, var14, var13 + 16, var14 + 16, Theme.map(-7631989));
                  } else if (var12.equals("hdr")) {
                     int var15 = var13 - 1;
                     int var16 = var13 + 17;
                     int var17 = SectionMark.title(var11).endsWith("equipment") ? Theme.map(-11553879) : Theme.map(-1922757);
                     var8.fill(var15, var14 - 1, var16, var14 + 17, Theme.map(-14275792));
                     var8.fill(var15, var14 - 1, var16, var14, var17);
                     var8.fill(var15, var14 + 16, var16, var14 + 17, var17);
                     String var18 = SectionMark.idx(var11);
                     if (var18.equals("0")) {
                        var8.fill(var15, var14 - 1, var15 + 1, var14 + 17, var17);
                     }

                     if (var18.equals("8")) {
                        var8.fill(var16 - 1, var14 - 1, var16, var14 + 17, var17);
                     }
                  }
               }
            }

            Font var24 = Minecraft.getInstance().font;

            for (int var25 = 0; var25 < var3; var25++) {
               Slot var26 = (Slot)var2.get(var25);
               ItemStack var27 = var26.getItem();
               String var28 = SectionMark.kind(var27);
               if (var28 != null && var28.equals("hdr") && SectionMark.idx(var27).equals("0")) {
                  int var29 = var4 + var26.x;
                  int var30 = var5 + var26.y;
                  MutableComponent var31 = Component.translatable(SectionMark.title(var27));
                  int var32 = var24.width(var31);
                  int var33 = var29 - 1 + 81;
                  var8.drawString(var24, var31, var33 - var32 / 2, var30 + 4, Theme.map(-1380108), true);
               }
            }
         } finally {
            var8.pose().popPose();
         }
      } catch (Throwable var23) {
      }
   }

   @SubscribeEvent
   public static void onMouse(Pre var0) {
      try {
         Screen var1 = var0.getScreen();
         if (!(var1 instanceof CreativeModeInventoryScreen)) {
            return;
         }

         List var2 = slotsOf(var1);
         int var3 = Math.min(var2.size(), 45);
         int var4 = (var1.width - 195) / 2;
         int var5 = (var1.height - 136) / 2;
         double var6 = var0.getMouseX();
         double var8 = var0.getMouseY();

         for (int var10 = 0; var10 < var3; var10++) {
            Slot var11 = (Slot)var2.get(var10);
            if (SectionMark.kind(var11.getItem()) != null) {
               int var12 = var4 + var11.x;
               int var13 = var5 + var11.y;
               if (var6 >= (double)(var12 - 1) && var6 < (double)(var12 + 17) && var8 >= (double)(var13 - 1) && var8 < (double)(var13 + 17)) {
                  var0.setCanceled(true);
                  return;
               }
            }
         }
      } catch (Throwable var14) {
      }
   }

   @SubscribeEvent
   public static void onKey(net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre var0) {
      try {
         if (!hover) {
            return;
         }

         if (!(var0.getScreen() instanceof CreativeModeInventoryScreen)) {
            return;
         }

         int var1 = var0.getKeyCode();
         if (var1 >= 49 && var1 <= 57 || var1 == 81) {
            var0.setCanceled(true);
         }
      } catch (Throwable var2) {
      }
   }

   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent var0) {
      try {
         if (SectionMark.kind(var0.getItemStack()) != null) {
            var0.getToolTip().clear();
         }
      } catch (Throwable var2) {
      }
   }

   private SectionHeaders() {
   }
}
