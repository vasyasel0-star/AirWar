/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.manual;

import com.stxmods.airwar.client.KeyBinds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/** Black "Detroit: Become Human"-style flight manual, 3 pages, RU/EN by game language. Read-only. */
public final class ManualScreen extends Screen {
   private static final ResourceLocation IMG_DRONE = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/manual_drone.png");
   private static final ResourceLocation IMG_KEYS = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/manual_keys.png");
   private static final int CYAN = 0xFF00E5FF;
   private static final int PW = 300;
   private static final int PH = 196;
   private int page;
   private boolean ru;
   private Button prev;
   private Button next;

   public ManualScreen() {
      super(Component.literal("AirWar"));
   }

   protected void init() {
      try {
         this.ru = this.minecraft.getLanguageManager().getSelected().startsWith("ru");
      } catch (Throwable t) {
         this.ru = false;
      }

      int x = (this.width - PW) / 2;
      int y = (this.height - PH) / 2;
      this.prev = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.go(-1)).bounds(x + 8, y + PH - 24, 24, 16).build());
      this.next = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.go(1)).bounds(x + PW - 32, y + PH - 24, 24, 16).build());
      this.addRenderableWidget(Button.builder(Component.literal(this.ru ? "Закрыть" : "Close"), b -> this.onClose()).bounds(x + PW / 2 - 35, y + PH - 24, 70, 16).build());
      this.go(0);
   }

   private void go(int d) {
      this.page = Math.max(0, Math.min(2, this.page + d));
      this.prev.active = this.page > 0;
      this.next.active = this.page < 2;
   }

   public boolean keyPressed(int key, int scan, int mods) {
      if (key == 262 || key == 68) {
         this.go(1);
         return true;
      }

      if (key == 263 || key == 65) {
         this.go(-1);
         return true;
      }

      return super.keyPressed(key, scan, mods);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private String k(int i) {
      try {
         return KeyBinds.name(KeyBinds.get(i));
      } catch (Throwable t) {
         return "?";
      }
   }

   private void text(GuiGraphics g, String s, int x, int y, int w, int col) {
      List<FormattedCharSequence> lines = new ArrayList<>(this.font.split(Component.literal(s), w));
      for (FormattedCharSequence l : lines) {
         g.drawString(this.font, l, x, y, col, false);
         y += 10;
      }
   }

   private int textH(String s, int w) {
      return this.font.split(Component.literal(s), w).size() * 10;
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      this.renderBackground(g, mx, my, pt);
      int x = (this.width - PW) / 2;
      int y = (this.height - PH) / 2;
      g.fill(x - 2, y - 2, x + PW + 2, y + PH + 2, 0xFF1C1F24);
      g.fill(x, y, x + PW, y + PH, 0xFF08090B);
      g.fill(x, y, x + PW, y + 1, CYAN);
      g.fill(x, y, x + 24, y + 3, CYAN);
      g.fill(x + PW - 24, y + PH - 3, x + PW, y + PH, CYAN);
      g.fill(x + 12, y + 28, x + PW - 12, y + 29, 0xFF2A2F36);

      String[] head = this.ru
         ? new String[]{"РУКОВОДСТВО ПО ПОЛЁТУ // 01", "РЕЖИМЫ И ПИЛОТИРОВАНИЕ // 02", "ТАКТИКА И ЗАЩИТА // 03"}
         : new String[]{"FLIGHT MANUAL // 01", "MODES & PILOTING // 02", "TACTICS & DEFENCE // 03"};
      g.drawString(this.font, head[this.page], x + 12, y + 12, CYAN, false);
      g.drawString(this.font, "AIRWAR", x + PW - 12 - this.font.width("AIRWAR"), y + 12, 0xFF5A626C, false);

      int tx = x + 12;
      int ty = y + 36;
      int tw = PW - 24;
      int white = 0xFFDCE1E6;
      if (this.page == 0) {
         g.blit(IMG_DRONE, tx, ty, 150, 75, 0.0F, 0.0F, 512, 256, 512, 256);
         g.renderOutline(tx - 1, ty - 1, 152, 77, 0xFF2A2F36);
         this.text(g, this.ru
            ? "Fig.1 — БПЛА, вид сверху. Стрелка — нос."
            : "Fig.1 — UAV, top view. Arrow marks the nose.", tx + 156, ty, tw - 156, 0xFF8A929C);
         this.text(g, this.ru
            ? "1. Собери БПЛА на сборочном столе.\n2. Возьми пульт и запусти аппарат.\n3. Управляй с камеры: мышь — обзор, клавиши — полёт."
              .replace("\n", " ")
            : "1. Build the UAV at the assembly bench. 2. Take the remote and launch. 3. Fly from the camera feed: mouse looks, keys fly.",
            tx + 156, ty + 24, tw - 156, white);
         int yy = ty + 84;
         this.text(g, this.ru
            ? "Пульт связывается с дроном по радио. Вышка радара и сигнал-детектор «Чуйка» помогут заметить чужие аппараты. Глушилка обрывает связь — дрон теряет управление."
            : "The remote links to the drone by radio. A radar and the Chuika detector reveal hostile UAVs. A jammer cuts the link and the drone loses control.",
            tx, yy, tw, white);
      } else if (this.page == 1) {
         g.blit(IMG_KEYS, tx, ty, 150, 75, 0.0F, 0.0F, 512, 256, 512, 256);
         g.renderOutline(tx - 1, ty - 1, 152, 77, 0xFF2A2F36);
         String[] r = new String[]{
            (this.ru ? "Вперёд: " : "Forward: ") + k(0),
            (this.ru ? "Влево: " : "Left: ") + k(1),
            (this.ru ? "Назад: " : "Back: ") + k(2),
            (this.ru ? "Вправо: " : "Right: ") + k(3),
            (this.ru ? "Вверх: " : "Up: ") + k(4),
            (this.ru ? "Вниз: " : "Down: ") + k(5),
            (this.ru ? "Крен/рыскание: " : "Roll/yaw: ") + k(6) + " / " + k(7),
            (this.ru ? "Режим полёта: " : "Flight mode: ") + k(8),
            (this.ru ? "Группа: " : "Group: ") + k(9),
            (this.ru ? "Удар: " : "Strike: ") + k(10)
         };
         int ry = ty;
         for (int i = 0; i < r.length; i++) {
            int cx = i < 5 ? tx + 156 : tx + 156 + 70;
            if (i == 5) {
               ry = ty;
            }
            g.drawString(this.font, r[i], i < 5 ? tx + 156 : tx + 156, ry + (i % 5) * 0 + (i < 5 ? i * 10 : (i - 5) * 10 + 52 - 0), white, false);
         }
         int yy = ty + 108;
         this.text(g, this.ru
            ? "ARCADE — дрон сам держит высоту и стабилизируется. ACRO — ручной режим: крены и петли, нужен опыт. Клавиши меняются в настройках мода. Геймпад: экран «Геймпад: статус и кнопки»."
            : "ARCADE — the drone holds altitude and self-levels. ACRO — manual rate mode: rolls and loops, takes practice. Keys are rebindable in mod settings. Gamepad: see the gamepad status screen.",
            tx, yy, tw, white);
      } else {
         String[] t = this.ru
            ? new String[]{
               "- Бери высоту: у земли дрон цепляет блоки.",
               "- Следи за зарядом: батарея и топливо не бесконечны.",
               "- «Удар» — только когда цель в прицеле; боевая часть расходуется.",
               "- Груз (Mavic, Баба Яга): сброс по команде, не над своими.",
               "- Защита: сеть против дронов, глушилка, «Чуйка» (радиус 200 блоков), радар.",
               "- Потерял связь — отпусти управление и жди: дрон может вернуться сам."}
            : new String[]{
               "- Gain altitude: near the ground the drone clips blocks.",
               "- Watch the charge: battery and fuel are finite.",
               "- Strike only with the target in view; the warhead is consumed.",
               "- Cargo (Mavic, Baba Yaga): drop on command, never over friendlies.",
               "- Defence: anti-drone net, jammer, Chuika (200 block radius), radar.",
               "- Link lost — release the controls and wait: the drone may return on its own."};
         int yy = ty;
         for (String s : t) {
            this.text(g, s, tx, yy, tw, white);
            yy += this.textH(s, tw) + 6;
         }
      }

      g.drawCenteredString(this.font, (this.page + 1) + " / 3", x + PW / 2, y + PH - 38, 0xFF5A626C);
      super.render(g, mx, my, pt);
   }
}
