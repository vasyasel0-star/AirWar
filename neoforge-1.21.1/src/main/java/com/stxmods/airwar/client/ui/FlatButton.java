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
      int edge = Theme.tint(!this.active ? 0xFF3A3D42 : hover ? 0xFFFFFFFF : 0xFF77797D);
      g.fill(x, y, x + w, y + h, edge);
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hover ? 0xFF2A2D32 : 0xFF0C0E11);
      int color = !this.active ? 0x6B7078 : hover ? 0xFFFFFF : 0xD5DAE1;
      this.renderString(g, Minecraft.getInstance().font, Theme.tint(color | 0xFF000000));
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
