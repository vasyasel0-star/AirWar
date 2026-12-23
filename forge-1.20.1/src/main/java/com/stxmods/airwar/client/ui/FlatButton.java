/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.ui;

import com.stxmods.airwar.client.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Flat minimal button used by all AirWar menus. */
public class FlatButton extends Button {
   protected FlatButton(int x, int y, int w, int h, Component text, Button.OnPress press) {
      super(x, y, w, h, text, press, DEFAULT_NARRATION);
   }

   public static Flat flat(Component text, Button.OnPress press) {
      return new Flat(text, press);
   }

   @Override
   public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
      int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();
      boolean hover = this.active && this.isHoveredOrFocused();
      // square HUD-style button: thin outline in the interface color chosen in the settings
      int accent = Theme.map(0xFF5AA9FF);
      int rgb = accent & 0xFFFFFF;
      int edge = !this.active ? 0x28FFFFFF : hover ? accent : 0x70000000 | rgb;
      g.fill(x, y, x + w, y + h, 0xB0080A0C);
      if (hover) {
         g.fill(x, y, x + w, y + h, 0x38000000 | rgb);
         g.fill(x, y, x + 2, y + h, accent);
      }
      g.fill(x, y, x + w, y + 1, edge);
      g.fill(x, y + h - 1, x + w, y + h, edge);
      g.fill(x, y + 1, x + 1, y + h - 1, edge);
      g.fill(x + w - 1, y + 1, x + w, y + h - 1, edge);
      int color = !this.active ? 0x5B6370 : hover ? 0xFFFFFF : 0xD5DAE1;
      this.renderString(g, Minecraft.getInstance().font, color | 0xFF000000);
   }

   public static final class Flat {
      private final Component text;
      private final Button.OnPress press;
      private int x, y, w = 150, h = 20;
      private Tooltip tooltip;

      private Flat(Component text, Button.OnPress press) {
         this.text = text;
         this.press = press;
      }

      public Flat bounds(int x, int y, int w, int h) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         return this;
      }

      public Flat tooltip(Tooltip tooltip) {
         this.tooltip = tooltip;
         return this;
      }

      public Button build() {
         Button button = new FlatButton(this.x, this.y, this.w, this.h, this.text, this.press);
         button.setTooltip(this.tooltip);
         return button;
      }
   }
}
