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

public final class PadTuneScreen extends Screen {
   private final Screen parent;
   private Button invertBtn;

   public PadTuneScreen(Screen var1) {
      super(Component.translatable("airwar.tune.title"));
      this.parent = var1;
   }

   private Component invertText() {
      return Component.translatable(PadPref.INVERT.bool() ? "airwar.tune.invert.on" : "airwar.tune.invert.off");
   }

   protected void init() {
      int var1 = this.width / 2;
      int var2 = this.height / 2 - 66;
      this.addRenderableWidget(new PadSlider(var1 - 110, var2, 220, 20, "airwar.tune.sens", PadPref.SENS, null));
      this.addRenderableWidget(new PadSlider(var1 - 110, var2 + 26, 220, 20, "airwar.tune.deadzone", PadPref.DEADZONE, null));
      this.addRenderableWidget(new PadSlider(var1 - 110, var2 + 52, 220, 20, "airwar.tune.curve", PadPref.CURVE, null));
      this.invertBtn = (Button)this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(this.invertText(), var1x -> {
         PadPref.INVERT.set(!PadPref.INVERT.bool());
         PadPref.INVERT.save();
         var1x.setMessage(this.invertText());
      }).bounds(var1 - 110, var2 + 78, 220, 20).build());
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.tune.reset"), var1x -> {
         PadPref.SENS.set(60);
         PadPref.DEADZONE.set(10);
         PadPref.CURVE.set(40);
         PadPref.INVERT.set(false);
         PadPref.flush();
         this.rebuild();
      }).bounds(var1 - 110, var2 + 110, 108, 20).build());
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.done"), var1x -> this.onClose()).bounds(var1 + 2, var2 + 110, 108, 20).build());
   }

   private void rebuild() {
      this.minecraft.setScreen(new PadTuneScreen(this.parent));
   }

   public void onClose() {
      PadPref.flush();
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawCenteredString(this.font, this.title(), this.width / 2, this.height / 2 - 90, -1);
   }

   private Component title() {
      return Component.translatable("airwar.tune.title");
   }
}
