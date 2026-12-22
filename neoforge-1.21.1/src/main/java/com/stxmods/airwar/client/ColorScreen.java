/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ColorScreen extends Screen {
   private final Screen parent;

   public ColorScreen(Screen var1) {
      super(Component.translatable("airwar.color.title"));
      this.parent = var1;
   }

   protected void init() {
      int var1 = this.width / 2;
      int var2 = this.height / 2 - 40;
      this.addRenderableWidget(new PadSlider(var1 - 110, var2, 220, 20, "airwar.color.hue", PadPref.HUE, null));
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.tune.reset"), var1x -> {
         PadPref.HUE.set(215);
         PadPref.flush();
         this.minecraft.setScreen(new ColorScreen(this.parent));
      }).bounds(var1 - 110, var2 + 90, 108, 20).build());
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.done"), var1x -> this.onClose()).bounds(var1 + 2, var2 + 90, 108, 20).build());
   }

   public void onClose() {
      PadPref.flush();
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      int var5 = this.width / 2;
      int var6 = this.height / 2 - 40;
      var1.drawCenteredString(this.font, Component.translatable("airwar.color.title"), var5, var6 - 26, -1);
      var1.fill(var5 - 110, var6 + 30, var5 + 110, var6 + 82, Theme.map(-15787469));
      var1.fill(var5 - 108, var6 + 32, var5 + 108, var6 + 36, Theme.map(-12605953));
      var1.fill(var5 - 104, var6 + 44, var5 - 60, var6 + 76, Theme.map(-14927253));
      var1.fill(var5 - 54, var6 + 44, var5 - 10, var6 + 76, Theme.map(-13668400));
      var1.fill(var5 - 4, var6 + 44, var5 + 40, var6 + 76, Theme.map(-11162881));
      var1.fill(var5 + 46, var6 + 44, var5 + 104, var6 + 76, Theme.map(-7419649));
   }
}
