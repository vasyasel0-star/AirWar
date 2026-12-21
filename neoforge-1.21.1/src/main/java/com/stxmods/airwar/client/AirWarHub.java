/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.lang.reflect.Constructor;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Single AirWar menu with tabs. */
public final class AirWarHub extends Screen {
   private static int tab;
   private final Screen parent;
   private final Constructor<?> ctor;
   private final Object container;

   private AirWarHub(Screen parent, Constructor<?> ctor, Object container) {
      super(Component.translatable("airwar.hub.title"));
      this.parent = parent;
      this.ctor = ctor;
      this.container = container;
   }

   public AirWarHub(Screen parent) {
      this(parent, null, null);
   }

   public static Object create(Constructor<?> ctor, Object container, Object parent) throws Exception {
      return new AirWarHub((Screen)parent, ctor, container);
   }

   private void openFull() {
      try {
         Screen s = this.ctor != null ? (Screen)this.ctor.newInstance(this.container, this)
            : new net.neoforged.neoforge.client.gui.ConfigurationScreen(net.neoforged.fml.ModList.get().getModContainerById("airwar").orElseThrow(), this);
         this.minecraft.setScreen(s);
      } catch (Throwable t) {
         System.err.println("[AirWar] cannot open full config: " + t);
      }
   }

   private void button(int x, int y, int w, Component text, Button.OnPress press) {
      this.addRenderableWidget(Button.builder(text, press).bounds(x, y, w, 20).build());
   }

   private void slider(int y, String key, int min, int max, int value, IntConsumer set) {
      int x = this.width / 2 - 110;
      this.addRenderableWidget(new AbstractSliderButton(x, y, 220, 20, Component.translatable(key, value), (double)(value - min) / (max - min)) {
         private int now() {
            return min + (int)Math.round(this.value * (max - min));
         }

         protected void updateMessage() {
            this.setMessage(Component.translatable(key, this.now()));
         }

         protected void applyValue() {
            set.accept(this.now());
         }
      });
   }

   protected void init() {
      int cx = this.width / 2;
      int x = cx - 110;
      String[] tabs = {"controls", "pad", "camera", "hud"};
      for (int i = 0; i < tabs.length; i++) {
         final int n = i;
         Button b = Button.builder(Component.translatable("airwar.hub.tab." + tabs[i]), p -> {
            tab = n;
            this.rebuildWidgets();
         }).bounds(cx - 158 + i * 80, 30, 76, 20).build();
         b.active = i != tab;
         this.addRenderableWidget(b);
      }
      int y = 62;
      if (tab == 0) {
         FreeLook.loadConfig();
         this.button(x, y, 220, Component.translatable("airwar.hub.level." + PilotPrefs.level()), p -> {
            PilotPrefs.setLevel((PilotPrefs.level() + 1) % 3);
            this.rebuildWidgets();
         });
         this.slider(y + 36, "airwar.hub.sens", 5, 500, AirSystemClientConfig.raw(0), v -> AirSystemClientConfig.setRaw(0, v));
         this.button(x, y + 60, 220, Component.translatable(FreeLook.invertPitch ? "airwar.tune.invert.on" : "airwar.tune.invert.off"), p -> {
            FreeLook.invertPitch = !FreeLook.invertPitch;
            FreeLook.saveConfig();
            this.rebuildWidgets();
         });
         this.slider(y + 84, "airwar.hub.tilt", 0, 60, (int)Math.round(FreeLook.cameraTilt), v -> {
            FreeLook.cameraTilt = v;
            FreeLook.saveConfig();
         });
         this.button(x, y + 108, 220, Component.translatable("airwar.hub.keys"), p -> this.minecraft.setScreen(new KeyBindScreen(this)));
      } else if (tab == 1) {
         this.button(x, y, 220, Component.translatable("airwar.hub.pad"), p -> this.minecraft.setScreen(new PadScreen(this, null)));
         this.button(x, y + 24, 220, Component.translatable("airwar.tune.title"), p -> this.minecraft.setScreen(new PadTuneScreen(this)));
      } else if (tab == 2) {
         String[] keys = {"airwar.hub.bank", "airwar.hub.vol_drone", "airwar.hub.vol_alarm", "airwar.hub.vol_call"};
         for (int i = 0; i < keys.length; i++) {
            final int id = i + 1;
            this.slider(y + i * 24, keys[i], i == 0 ? -200 : 0, i == 0 ? 200 : 100, AirSystemClientConfig.raw(id), v -> AirSystemClientConfig.setRaw(id, v));
         }
      } else {
         this.button(x, y, 220, Component.translatable("airwar.hub.color"), p -> this.minecraft.setScreen(new ColorScreen(this)));
         this.button(x, y + 24, 220, Component.translatable("airwar.hub.tutorial"), p -> {
            PilotPrefs.setTutorialDone(false);
            p.active = false;
         });
      }
      this.button(x, this.height - 28, 108, Component.translatable("airwar.hub.main"), p -> this.openFull());
      this.button(cx + 2, this.height - 28, 108, Component.translatable("airwar.hub.done"), p -> this.onClose());
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      super.render(g, mx, my, pt);
      g.drawCenteredString(this.font, this.title, this.width / 2, 14, -1);
      if (tab == 0) {
         g.drawCenteredString(this.font, Component.translatable("airwar.hub.level_hint." + PilotPrefs.level()), this.width / 2, 85, 0xFFAAAAAA);
      } else if (tab == 1) {
         g.drawCenteredString(this.font, PadNames.status(), this.width / 2, 116, -1);
      }
   }
}
