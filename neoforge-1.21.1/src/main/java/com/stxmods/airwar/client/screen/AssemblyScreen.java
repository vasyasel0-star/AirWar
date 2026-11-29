/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.screen;

import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.content.assembly.AssemblyMenu;
import com.stxmods.airwar.content.assembly.DroneFuel;
import com.stxmods.airwar.content.assembly.DroneParts;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.Tweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AssemblyScreen extends AbstractContainerScreen<AssemblyMenu> {
   private static final int LIST_X = 8;
   private static final int LIST_Y = 20;
   private static final int LIST_WIDTH = 122;
   private static final int ROW_HEIGHT = 11;
   private static final int ROWS = 7;
   private static final int INFO_Y = 102;
   private static final int INFO_LINE = 11;
   private static final int BUILD_X = 146;
   private static final int BUILD_Y = 86;
   private static final int BUILD_WIDTH = 68;
   private static final int BUILD_HEIGHT = 16;
   private static final int PANEL = -15263209;
   private static final int PANEL_EDGE = -13747666;
   private static final int SLOT = -16250360;
   private static final int SLOT_EDGE = -14010836;
   private static final int TEXT = -6367066;
   private static final int TEXT_DIM = -10519965;
   private static final int PICKED = -13874638;
   private static final int READY = -13734340;
   private static final int BLOCKED = -10868186;
   private int scroll;

   public AssemblyScreen(AssemblyMenu var1, Inventory var2, Component var3) {
      super(var1, var2, var3);
      this.imageWidth = 256;
      this.imageHeight = 222;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   protected void init() {
      super.init();
      this.scroll = Mth.clamp(this.chosenEntry() - 3, 0, Math.max(0, this.entries() - 7));
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1, var2, var3, var4);
      super.render(var1, var2, var3, var4);
      this.renderTooltip(var1, var2, var3);
   }

   protected void renderBg(GuiGraphics var1, float var2, int var3, int var4) {
      var1.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, Theme.map(-15590876));
      var1.renderOutline(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, Theme.map(-14139302));
      this.roster(var1, var3, var4);
      this.bay(var1);
      this.buildButton(var1, var3, var4);

      for (Slot var6 : ((AssemblyMenu)this.menu).slots) {
         var1.fill(this.leftPos + var6.x - 1, this.topPos + var6.y - 1, this.leftPos + var6.x + 17, this.topPos + var6.y + 17, Theme.map(-16117994));
         var1.renderOutline(this.leftPos + var6.x - 1, this.topPos + var6.y - 1, 18, 18, Theme.map(-14535606));
      }
   }

   private int entries() {
      return Tweaks.kinds().length;
   }

   private Component entryName(int var1) {
      return Component.translatable(Tweaks.kinds()[var1].getTranslationKey());
   }

   private int chosenEntry() {
      return Tweaks.indexOf(((AssemblyMenu)this.menu).selected());
   }

   private void roster(GuiGraphics var1, int var2, int var3) {
      var1.fill(this.leftPos + 8 - 2, this.topPos + 20 - 2, this.leftPos + 8 + 122 + 2, this.topPos + 20 + 77 + 2, Theme.map(-16117994));
      int var4 = this.entries();

      for (int var5 = 0; var5 < 7 && var5 + this.scroll < var4; var5++) {
         int var6 = var5 + this.scroll;
         int var7 = this.topPos + 20 + var5 * 11;
         boolean var8 = var6 == this.chosenEntry();
         boolean var9 = var2 >= this.leftPos + 8 && var2 < this.leftPos + 8 + 122 && var3 >= var7 && var3 < var7 + 11;
         if (var8 || var9) {
            var1.fill(this.leftPos + 8, var7, this.leftPos + 8 + 122, var7 + 11, var8 ? Theme.map(-14135186) : Theme.map(-15195600));
         }

         var1.drawString(this.font, this.entryName(var6), this.leftPos + 8 + 3, var7 + 2, var8 ? Theme.map(-4729616) : Theme.map(-8744019), false);
      }

      if (var4 > 7) {
         int var10 = this.topPos + 20;
         byte var11 = 77;
         int var12 = Math.max(8, var11 * 7 / var4);
         int var13 = var11 - var12;
         int var14 = var13 * this.scroll / Math.max(1, var4 - 7);
         var1.fill(this.leftPos + 8 + 122 + 2, var10 + var14, this.leftPos + 8 + 122 + 5, var10 + var14 + var12, Theme.map(-14139302));
      }
   }

   private void bay(GuiGraphics var1) {
      MutableComponent var2 = Component.translatable(((AssemblyMenu)this.menu).selected().getTranslationKey());
      var1.drawString(this.font, var2.copy().withStyle(ChatFormatting.BOLD), this.leftPos + 146, this.topPos + 20, Theme.map(-4729616), false);
      DroneKind var3 = ((AssemblyMenu)this.menu).selected();
      DroneParts var4 = DroneParts.of(var3);
      this.info(var1, 0, Component.translatable("screen.airwar.assembly.needs", new Object[]{partList(var4.frames(), var4.engines(), 0, 0)}));
      this.info(var1, 1, Component.translatable(DroneFuel.isCombustion(var3) ? "screen.airwar.assembly.fuel_canister" : "screen.airwar.assembly.fuel_battery"));
      this.info(var1, 2, Component.translatable("screen.airwar.assembly.optional"));
   }

   private static Component partList(int var0, int var1, int var2, int var3) {
      MutableComponent var4 = Component.empty();
      appendPart(var4, "screen.airwar.assembly.part_frame", var0);
      appendPart(var4, "screen.airwar.assembly.part_engine", var1);
      appendPart(var4, "screen.airwar.assembly.part_optics", var2);
      appendPart(var4, "screen.airwar.assembly.part_guidance", var3);
      return var4;
   }

   private static void appendPart(MutableComponent var0, String var1, int var2) {
      if (var2 > 0) {
         if (!var0.getSiblings().isEmpty()) {
            var0.append(", ");
         }

         var0.append(Component.translatable(var1, new Object[]{var2}));
      }
   }

   private void info(GuiGraphics var1, int var2, Component var3) {
      var1.drawString(this.font, var3, this.leftPos + 8, this.topPos + 102 + var2 * 11, Theme.map(-8744019), false);
   }

   private void buildButton(GuiGraphics var1, int var2, int var3) {
      ItemStack var4 = ((AssemblyMenu)this.menu).preview();
      boolean var5 = !var4.isEmpty();
      boolean var6 = this.overBuild((double)var2, (double)var3);
      int var7 = this.leftPos + 146;
      int var8 = this.topPos + 86;
      var1.fill(var7, var8, var7 + 68, var8 + 16, var5 ? (var6 ? Theme.map(-12605441) : Theme.map(-13992000)) : Theme.map(-10868186));
      MutableComponent var9 = Component.translatable(var5 ? "screen.airwar.assembly.build" : "screen.airwar.assembly.missing");
      var1.drawCenteredString(this.font, var9, var7 + 34, var8 + 4, Theme.map(-1379590));
      if (var5) {
         var1.renderItem(var4, var7 + 68 + 6, var8);
      }
   }

   private boolean overBuild(double var1, double var3) {
      return var1 >= (double)(this.leftPos + 146)
         && var1 < (double)(this.leftPos + 146 + 68)
         && var3 >= (double)(this.topPos + 86)
         && var3 < (double)(this.topPos + 86 + 16);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      int var6 = this.entries();

      for (int var7 = 0; var7 < 7 && var7 + this.scroll < var6; var7++) {
         int var8 = this.topPos + 20 + var7 * 11;
         if (var1 >= (double)(this.leftPos + 8) && var1 < (double)(this.leftPos + 8 + 122) && var3 >= (double)var8 && var3 < (double)(var8 + 11)) {
            int var9 = var7 + this.scroll;
            this.send(var9);
            return true;
         }
      }

      if (this.overBuild(var1, var3) && !((AssemblyMenu)this.menu).preview().isEmpty()) {
         this.send(-1);
         return true;
      } else {
         return super.mouseClicked(var1, var3, var5);
      }
   }

   private void send(int var1) {
      if (this.minecraft != null && this.minecraft.gameMode != null && this.minecraft.player != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((AssemblyMenu)this.menu).containerId, var1);
         this.minecraft.player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, 1.2F);
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      int var9 = Math.max(0, this.entries() - 7);
      this.scroll = Mth.clamp(this.scroll - (int)Math.signum(var7), 0, var9);
      return true;
   }

   protected void renderLabels(GuiGraphics var1, int var2, int var3) {
   }
}
