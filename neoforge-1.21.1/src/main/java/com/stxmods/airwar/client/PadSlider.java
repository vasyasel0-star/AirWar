/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class PadSlider extends AbstractSliderButton {
   private final PadPref pref;
   private final String key;
   private final Runnable onChange;

   PadSlider(int var1, int var2, int var3, int var4, String var5, PadPref var6, Runnable var7) {
      super(var1, var2, var3, var4, Component.literal(""), (double)(var6.intValue() - var6.min()) / (double)(var6.max() - var6.min()));
      this.pref = var6;
      this.key = var5;
      this.onChange = var7;
      this.updateMessage();
   }

   private int current() {
      return this.pref.min() + (int)Math.round(this.value * (double)(this.pref.max() - this.pref.min()));
   }

   protected void updateMessage() {
      this.setMessage(Component.translatable(this.key, new Object[]{this.current()}));
   }

   protected void applyValue() {
      this.pref.set(this.current());
      if (this.onChange != null) {
         this.onChange.run();
      }
   }

   public void onRelease(double var1, double var3) {
      super.onRelease(var1, var3);
      this.pref.save();
   }
}
