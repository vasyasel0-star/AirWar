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

/** Settings screen for the keyboard binds of manually flown (long-range) drones. */
public final class KeyBindScreen extends Screen {
   private final Screen parent;
   private final Button[] btn = new Button[KeyBinds.COUNT];
   private int listening = -1;
   private final boolean plane;

   public KeyBindScreen(Screen parent, boolean plane) {
      super(Component.literal("AirWar"));
      this.plane = plane;
      this.parent = parent;
   }

   private boolean ru() {
      try {
         return this.minecraft.getLanguageManager().getSelected().startsWith("ru");
      } catch (Throwable t) {
         return false;
      }
   }

   private String label(int i) {
      return this.ru() ? KeyBinds.RU[i] : KeyBinds.EN[i];
   }

   private int first() {
      return this.plane ? KeyBinds.PLANE : 0;
   }

   private int size() {
      return this.plane ? KeyBinds.COUNT - KeyBinds.PLANE : KeyBinds.PLANE;
   }

   private void refresh() {
      for (int i = 0; i < KeyBinds.COUNT; i++) {
         if (this.btn[i] != null) {
            String t = i == this.listening ? "> ... <" : KeyBinds.name(KeyBinds.get(i));
            this.btn[i].setMessage(Component.literal(t));
         }
      }
   }

   protected void init() {
      int cx = this.width / 2;
      int top = 52;
      int rowH = 24;
      int rows = 6;

      for (int n = 0; n < this.size(); n++) {
         final int i = this.first() + n;
         final int idx = i;
         int col = n / rows;
         int row = n % rows;
         int x = cx - 220 + col * 230;
         int y = top + row * rowH;
         this.btn[i] = (Button)this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(""), b -> {
            this.listening = idx;
            this.refresh();
         }).bounds(x + 120, y, 100, 20).build());
      }

      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(this.ru() ? "Сбросить всё" : "Reset all"), b -> {
         KeyBinds.resetAll();
         this.listening = -1;
         this.refresh();
      }).bounds(cx - 110, this.height - 28, 105, 20).build());
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(this.ru() ? "Готово" : "Done"), b -> this.onClose()).bounds(cx + 5, this.height - 28, 105, 20).build());
      this.refresh();
   }

   public boolean keyPressed(int key, int scan, int mods) {
      if (this.listening >= 0) {
         if (key != 256) {
            KeyBinds.set(this.listening, key);
         }

         this.listening = -1;
         this.refresh();
         return true;
      }

      return super.keyPressed(key, scan, mods);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      this.renderBackground(g);
      int cx = this.width / 2;
      g.drawCenteredString(this.font, Component.literal(this.plane ? (this.ru() ? "Управление: дальние БПЛА" : "Controls: long-range UAVs") : (this.ru() ? "Управление: FPV дроны" : "Controls: FPV drones")), cx, 18, -1);
      g.drawCenteredString(
         this.font,
         Component.literal(this.ru() ? "Нажми на кнопку, затем нужную клавишу. Esc — отмена." : "Click a button, then press the key. Esc cancels."),
         cx,
         32,
         -5592406
      );
      int rows = 6;

      for (int n = 0; n < this.size(); n++) {
         int i = this.first() + n;
         int col = n / rows;
         int row = n % rows;
         int x = cx - 220 + col * 230;
         int y = 52 + row * 24;
         g.drawString(this.font, this.label(i), x, y + 6, i == this.listening ? -256 : -1);
      }

      super.render(g, mx, my, pt);
   }
}
