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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Read-only portrait "tablet" manual in a Detroit: Become Human style. Pages are auto-paginated, nothing can overflow. */
public final class ManualScreen extends Screen {
   private static final int PW = 200;
   private static final int PH = 260;
   private static final int SIDE = 50;
   private static final int TOTAL_W = PW + 6 + SIDE;
   private static final int BODY_TOP = 24;
   private static final int BODY_BOTTOM = PH - 22;
   private static final int TXT_W = PW - 28;
   private static final int WHITE = 0xFFFFFFFF;
   private static final int BODY = 0xFFDDE7F0;
   private static final int GREY = 0xFF8FA5BA;
   private static final int BLUE = 0xFF58B8F0;
   private static final int LINE = 0xFF3C5470;

   /** kind: 0 title, 1 subtitle, 2 paragraph, 3 pictures, 4 gap, 5 label (blue) */
   private record Block(int kind, String text, String[] items) {
   }

   private final List<List<Block>> pages = new ArrayList<>();
   private int page;
   private int prevPage;
   private long flipAt;
   private boolean ru;
   private float scale = 1.0F;
   private float ox;
   private float oy;

   public ManualScreen() {
      super(Component.literal("AirWar"));
   }

   protected void init() {
      try {
         this.ru = this.minecraft.getLanguageManager().getSelected().startsWith("ru");
      } catch (Throwable t) {
         this.ru = false;
      }

      this.build();
      this.page = Math.max(0, Math.min(this.page, this.pages.size() - 1));
   }

   private String t(String ruText, String enText) {
      return this.ru ? ruText : enText;
   }

   private String k(int i) {
      try {
         return KeyBinds.name(KeyBinds.get(i));
      } catch (Throwable e) {
         return "?";
      }
   }

   // ---------------------------------------------------------------- content
   private void build() {
      List<Block> all = new ArrayList<>();
      all.add(new Block(0, this.t("РУКОВОДСТВО ПО ПОЛЁТУ", "FLIGHT MANUAL"), null));
      all.add(new Block(1, this.t("Всё, что нужно оператору БПЛА", "Everything a UAV operator needs"), null));
      all.add(new Block(3, "", new String[]{"remote_control", "assembly_bench", "battery_pack"}));
      all.add(new Block(2, this.t(
         "Это руководство описывает основные устройства мода AirWar и управление дроном. Листай страницы стрелками на клавиатуре или кнопками справа. Esc — выйти.",
         "This manual covers the main AirWar devices and how to fly a drone. Turn pages with the arrow keys or the buttons on the right. Esc closes it."), null));
      all.add(new Block(4, "", null));
      all.add(new Block(5, this.t("С ЧЕГО НАЧАТЬ", "GETTING STARTED"), null));
      all.add(new Block(2, this.t(
         "1. Собери дрон на сборочном столе.\n2. Возьми пульт управления и запусти аппарат.\n3. Управляй через камеру дрона: мышь задаёт обзор, клавиши — полёт.",
         "1. Build a drone at the assembly bench.\n2. Take the remote control and launch the aircraft.\n3. Fly through the drone camera: the mouse looks around, the keys fly."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("УПРАВЛЕНИЕ", "CONTROLS"), null));
      all.add(new Block(1, this.t("Твои текущие клавиши (меняются в настройках мода)", "Your current keys (rebind in mod settings)"), null));
      all.add(new Block(2, this.t("Вперёд: ", "Forward: ") + this.k(0) + "\n" + this.t("Влево: ", "Left: ") + this.k(1) + "\n"
         + this.t("Назад: ", "Back: ") + this.k(2) + "\n" + this.t("Вправо: ", "Right: ") + this.k(3) + "\n"
         + this.t("Вверх: ", "Up: ") + this.k(4) + "\n" + this.t("Вниз: ", "Down: ") + this.k(5) + "\n"
         + this.t("Крен / рыскание: ", "Roll / yaw: ") + this.k(6) + " / " + this.k(7) + "\n"
         + this.t("Режим полёта: ", "Flight mode: ") + this.k(8) + "\n" + this.t("Группа: ", "Group: ") + this.k(9) + "\n"
         + this.t("Удар: ", "Strike: ") + this.k(10) + "\n" + this.t("Курсор вкл/выкл: ", "Cursor on/off: ") + this.k(11), null));
      all.add(new Block(4, "", null));
      all.add(new Block(5, this.t("РЕЖИМЫ ПОЛЁТА", "FLIGHT MODES"), null));
      all.add(new Block(2, this.t(
         "ARCADE — дрон сам держит высоту и выравнивается. Лучший выбор для новичка.",
         "ARCADE — the drone holds altitude and levels itself. Best for beginners."), null));
      all.add(new Block(2, this.t(
         "ACRO — ручной режим: крены, петли, резкие развороты. Требует опыта. Чувствительность мыши и помощь при повороте настраиваются в конфиге.",
         "ACRO — manual mode: rolls, loops, sharp turns. Takes practice. Mouse sensitivity and turn assist are set in the config."), null));
      all.add(new Block(2, this.t("Геймпад: открой экран «Геймпад: статус и кнопки».", "Gamepad: open the gamepad status and buttons screen."), null));
      all.add(new Block(4, "", null));
      all.add(new Block(5, this.t("ПОСАДКА НА ШАССИ", "WHEEL LANDING"), null));
      all.add(new Block(2, this.t(
         "БПЛА с колёсами (Bayraktar TB2, Иноходец, С-70 «Охотник», Шахед-129, UJ-22 Airborne, Лютый, Бобер) можно посадить прямо на землю в ручном режиме. Условия: газ на минимуме (не больше 50 %), зажата клавиша " + this.k(5) + ", снижение пологое, без пикирования, и под колёсами твёрдый блок.",
         "Wheeled UAVs (Bayraktar TB2, Orion, S-70 Okhotnik, Shahed-129, UJ-22 Airborne, Liutyi, Bober) can land right on the ground in manual flight. Conditions: throttle at minimum (50 % or less), " + this.k(5) + " held, a shallow descent with no dive, and a solid block under the wheels."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("ЧУЙКА", "CHUIKA"), null));
      all.add(new Block(1, this.t("Детектор вражеских дронов", "Hostile drone detector"), null));
      all.add(new Block(3, "", new String[]{"chuika"}));
      all.add(new Block(2, this.t(
         "Носи в инвентаре: предупреждает, когда чужой дрон в воздухе подлетает ближе 200 блоков, и показывает, что дронов поблизости нет. Правый клик по предмету подключает к камере ближайшего дрона в этой зоне, если он есть.",
         "Keep it in your inventory: it warns when a hostile airborne drone comes within 200 blocks and tells you when none are near. Use it to link to the camera of the nearest drone in that zone, if any."), null));
      all.add(new Block(2, this.t("Крафт: медь, железо, модуль наведения, батарея.", "Recipe: copper, iron, guidance module, battery pack."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("ГЛУШИЛКА СИГНАЛА", "SIGNAL JAMMER"), null));
      all.add(new Block(1, this.t("Блок радиоподавления", "Radio suppression block"), null));
      all.add(new Block(3, "", new String[]{"signal_jammer"}));
      all.add(new Block(2, this.t(
         "Глушит сигнал дронов: в радиусе 100 блоков связь начинает пропадать, помехи растут к центру. В радиусе 40 блоков дрон теряет связь полностью и падает. Ставь вокруг базы, чтобы закрыть небо.",
         "Jams drone signals: within 100 blocks the link starts to degrade and interference grows toward the centre. Within 40 blocks the drone loses the link completely and goes down. Place it around your base to cover the sky."), null));
      all.add(new Block(2, this.t("Крафт: медь, железо, модуль наведения, редстоун, батарея.", "Recipe: copper, iron, guidance module, redstone, battery pack."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("РАДАР И СЕТЬ", "RADAR & NET"), null));
      all.add(new Block(1, this.t("Наблюдение и физическая защита", "Detection and physical defence"), null));
      all.add(new Block(3, "", new String[]{"radar", "drone_net"}));
      all.add(new Block(2, this.t(
         "Радар показывает воздушные цели на экране. Сеть против дронов перехватывает аппараты, которые в неё влетают, — натягивай её над важными зонами.",
         "The radar shows air targets on its scope. The anti-drone net catches aircraft that fly into it — stretch it over important areas."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("ПУСКОВАЯ И ШАХЕДЫ", "LAUNCHER & SHAHEDS"), null));
      all.add(new Block(1, this.t("Одноразовые дальние ударные дроны", "One-way long-range strike drones"), null));
      all.add(new Block(3, "", new String[]{"shahed_launcher", "shahed_136", "geran_2"}));
      all.add(new Block(3, "", new String[]{"heavy_launcher", "tu_141", "palianytsia"}));
      all.add(new Block(3, "", new String[]{"heavy_launcher", "fp_5"}));
      all.add(new Block(2, this.t(
         "Пусковая установка для ракет: только с неё стартуют TU-141, FP-5 Фламинго, Паляница и Герань-5.",
         "Missile launcher: the only way to start the TU-141, FP-5 Flamingo, Palianytsia and Geran-5."), null));
      all.add(new Block(5, this.t("ПУСКОВАЯ УСТАНОВКА", "LAUNCH RAIL"), null));
      all.add(new Block(2, this.t(
         "Рельс для старта Шахедов. Ставь на открытой площадке направляющей в сторону пуска, над ней не должно быть блоков.",
         "A rail for launching Shaheds. Place it in the open with the rail pointing the way you launch; keep the space above clear."), null));
      all.add(new Block(2, this.t("Крафт: 7 железных слитков и железный блок.", "Recipe: 7 iron ingots and an iron block."), null));
      all.add(new Block(5, this.t("ШАХЕДЫ И ГЕРАНИ", "SHAHEDS & GERANS"), null));
      all.add(new Block(2, this.t(
         "Семейство дальних дронов-камикадзе: Shahed-101, 107, 129, 131, 136, 238 и Geran-2, 3. Летят по заданным координатам и взрываются при попадании. Возврата нет — планируй маршрут заранее.",
         "A family of long-range kamikaze drones: Shahed-101, 107, 129, 131, 136, 238 and Geran-2, 3. They fly to set coordinates and explode on impact. There is no return — plan the route in advance."), null));
      all.add(new Block(2, this.t(
         "Против них работают глушилка, сеть против дронов и радар с «Чуйкой».",
         "Jammers, the anti-drone net, and the radar with the Chuika work against them."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("ГРУЗОВЫЕ ДРОНЫ", "CARGO DRONES"), null));
      all.add(new Block(1, this.t("Mavic и Баба Яга", "Mavic and Baba Yaga"), null));
      all.add(new Block(3, "", new String[]{"mavic", "baba_yaga", "cargo_drone"}));
      all.add(new Block(2, this.t(
         "Переносят груз и сбрасывают его по команде. Баба Яга садится где угодно, Shift открывает её хранилище. Не сбрасывай груз над своими.",
         "They carry cargo and drop it on command. Baba Yaga lands anywhere; Shift opens its storage. Never drop cargo over friendlies."), null));
      all.add(new Block(4, "", null));

      all.add(new Block(0, this.t("ПРО ЗАРЯД И СОВЕТЫ", "POWER & TIPS"), null));
      all.add(new Block(1, this.t("Чтобы дрон долетел", "So the drone makes it back"), null));
      all.add(new Block(3, "", new String[]{"battery_pack", "drone_fuel"}));
      all.add(new Block(2, this.t(
         "Батарея и топливо ограничены — следи за зарядом. У земли дрон цепляет блоки, набирай высоту. Потерял связь — отпусти управление и жди.",
         "Battery and fuel are finite — watch your charge. Near the ground the drone clips blocks, so gain altitude. Link lost — release the controls and wait."), null));

      this.paginate(all);
   }

   private int height(Block b) {
      switch (b.kind) {
         case 0:
            return 14;
         case 1:
            return this.font.split(Component.literal(b.text), TXT_W).size() * 9 + 6;
         case 2:
            return this.lines(b.text).size() * 9 + 5;
         case 3:
            return 58;
         case 5:
            return 13;
         default:
            return 6;
      }
   }

   private List<FormattedCharSequence> lines(String s) {
      List<FormattedCharSequence> out = new ArrayList<>();
      for (String part : s.split("\n")) {
         out.addAll(this.font.split(Component.literal(part), TXT_W));
      }

      return out;
   }

   private void paginate(List<Block> all) {
      this.pages.clear();
      int avail = BODY_BOTTOM - BODY_TOP;
      List<Block> cur = new ArrayList<>();
      int used = 0;
      for (int i = 0; i < all.size(); i++) {
         Block b = all.get(i);
         // a title always starts a new page, so each topic gets its own page
         if (b.kind == 0 && !cur.isEmpty()) {
            this.pages.add(cur);
            cur = new ArrayList<>();
            used = 0;
         }

         if (b.kind == 4 && cur.isEmpty()) {
            continue;
         }

         int h = this.height(b);
         if (used + h > avail && !cur.isEmpty()) {
            this.pages.add(cur);
            cur = new ArrayList<>();
            used = 0;
         }

         cur.add(b);
         used += h;
      }

      if (!cur.isEmpty()) {
         this.pages.add(cur);
      }
   }

   // ---------------------------------------------------------------- input
   private void go(int p) {
      int np = Math.max(0, Math.min(this.pages.size() - 1, p));
      if (np != this.page) {
         this.prevPage = this.page;
         this.page = np;
         this.flipAt = System.currentTimeMillis();
      }
   }

   public boolean keyPressed(int key, int scan, int mods) {
      if (key == 262 || key == 264 || key == 68 || key == 83 || key == 267) {
         this.go(this.page + 1);
         return true;
      }

      if (key == 263 || key == 265 || key == 65 || key == 87 || key == 266) {
         this.go(this.page - 1);
         return true;
      }

      return super.keyPressed(key, scan, mods);
   }

   public boolean mouseScrolled(double mx, double my, double sx, double sy) {
      this.go(this.page + (sy < 0 ? 1 : -1));
      return true;
   }

   public boolean mouseClicked(double mx, double my, int button) {
      double lx = (mx - this.ox) / this.scale;
      double ly = (my - this.oy) / this.scale;
      int bx = PW + 6;
      if (lx >= bx && lx <= bx + SIDE) {
         if (ly >= 0 && ly < 34) {
            this.go(0);
            return true;
         }

         if (ly >= 40 && ly < 74) {
            this.go(this.page - 1);
            return true;
         }

         if (ly >= 80 && ly < 114) {
            this.go(this.page + 1);
            return true;
         }

         if (ly >= PH - 34 && ly <= PH) {
            this.onClose();
            return true;
         }
      }

      return super.mouseClicked(mx, my, button);
   }

   public boolean isPauseScreen() {
      return false;
   }

   // ---------------------------------------------------------------- render
   private void sideButton(GuiGraphics g, int y, String top, String label, boolean active) {
      int x = PW + 6;
      int col = active ? 0xFFEAF4FF : 0xFF4A5A6C;
      g.fill(x, y, x + SIDE, y + 34, 0xB0101A26);
      g.renderOutline(x, y, SIDE, 34, active ? 0xFFBFD6EA : 0xFF33414F);
      if (top.isEmpty()) {
         g.drawCenteredString(this.font, label, x + SIDE / 2, y + 13, col);
      } else {
         g.drawCenteredString(this.font, top, x + SIDE / 2, y + 6, col);
         g.drawCenteredString(this.font, label, x + SIDE / 2, y + 21, col);
      }
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      this.renderBackground(g, mx, my, pt);
      this.scale = Math.max(0.5F, Math.min(1.8F, Math.min((this.height - 16.0F) / PH, (this.width - 16.0F) / TOTAL_W)));
      this.ox = (this.width - TOTAL_W * this.scale) / 2.0F;
      this.oy = (this.height - PH * this.scale) / 2.0F;
      g.pose().pushPose();
      g.pose().translate(this.ox, this.oy, 0.0F);
      g.pose().scale(this.scale, this.scale, 1.0F);

      // tablet body: blue-grey gradient, thin light frame
      g.fillGradient(0, 0, PW, PH, 0xFF2B4560, 0xFF0F1A27);
      g.fillGradient(0, 0, PW, 70, 0x40AFD4F5, 0x00000000);
      g.renderOutline(0, 0, PW, PH, 0xFF9DB6CE);
      g.renderOutline(3, 3, PW - 6, PH - 6, 0x40FFFFFF);
      g.drawString(this.font, "AIRWAR", 14, 9, BLUE, false);
      String hdr = this.t("РУКОВОДСТВО", "MANUAL");
      g.drawString(this.font, hdr, PW - 14 - this.font.width(hdr), 9, GREY, false);
      g.fill(14, 20, PW - 14, 21, LINE);

      // page content with a short slide-in on page change
      float anim = Math.min(1.0F, (System.currentTimeMillis() - this.flipAt) / 180.0F);
      float dir = this.page >= this.prevPage ? 1.0F : -1.0F;
      float off = (1.0F - anim) * 14.0F * dir;
      g.pose().pushPose();
      g.pose().translate(off, 0.0F, 0.0F);
      if (!this.pages.isEmpty()) {
         int y = BODY_TOP + 4;
         for (Block b : this.pages.get(this.page)) {
            y = this.drawBlock(g, b, y);
         }
      }

      g.pose().popPose();

      g.fill(14, PH - 20, PW - 14, PH - 19, LINE);
      String pn = this.t("СТРАНИЦА ", "PAGE ") + (this.page + 1) + " / " + this.pages.size();
      g.drawString(this.font, pn, 14, PH - 14, GREY, false);

      boolean hasPrev = this.page > 0;
      boolean hasNext = this.page < this.pages.size() - 1;
      this.sideButton(g, 0, "^", this.t("ОБЛОЖКА", "COVER"), this.page > 0);
      this.sideButton(g, 40, "<", this.t("НАЗАД", "BACK"), hasPrev);
      this.sideButton(g, 80, "v", this.t("ДАЛЕЕ", "NEXT"), hasNext);
      this.sideButton(g, PH - 34, "", this.t("ВЫЙТИ", "EXIT"), true);
      g.pose().popPose();
   }

   private int drawBlock(GuiGraphics g, Block b, int y) {
      int x = 14;
      switch (b.kind) {
         case 0: {
            g.pose().pushPose();
            g.pose().translate(x, y, 0.0F);
            g.pose().scale(1.35F, 1.35F, 1.0F);
            g.drawString(this.font, b.text, 0, 0, WHITE, false);
            g.pose().popPose();
            break;
         }

         case 1: {
            int yy = y;
            for (FormattedCharSequence l : this.font.split(Component.literal(b.text), TXT_W)) {
               g.drawString(this.font, l, x, yy, GREY, false);
               yy += 9;
            }

            g.fill(x, yy + 1, x + 60, yy + 2, WHITE);
            break;
         }

         case 2: {
            int yy = y;
            for (FormattedCharSequence l : this.lines(b.text)) {
               g.drawString(this.font, l, x, yy, BODY, false);
               yy += 9;
            }

            break;
         }

         case 3: {
            int w = TXT_W;
            g.fill(x, y, x + w, y + 54, 0xA0070D14);
            g.renderOutline(x, y, w, 54, LINE);
            List<ItemStack> st = new ArrayList<>();
            for (String id : b.items) {
               Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("airwar", id));
               if (it != null && it != net.minecraft.world.item.Items.AIR) {
                  st.add(new ItemStack(it));
               }
            }

            int n = st.size();
            int cell = 44;
            int sx = x + (w - n * cell) / 2;
            for (int i = 0; i < n; i++) {
               g.pose().pushPose();
               g.pose().translate(sx + i * cell + 2, y + 3, 0.0F);
               g.pose().scale(2.6F, 2.6F, 1.0F);
               g.renderItem(st.get(i), 0, 0);
               g.pose().popPose();
            }

            break;
         }

         case 5: {
            g.drawString(this.font, b.text, x, y + 2, BLUE, false);
            break;
         }

         default:
            break;
      }

      return y + this.height(b);
   }
}
