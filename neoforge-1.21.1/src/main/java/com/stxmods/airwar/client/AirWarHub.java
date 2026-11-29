/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.lang.reflect.Constructor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AirWarHub extends Screen {
   private final Screen parent;
   private final Constructor<?> ctor;
   private final Object container;

   private AirWarHub(Screen var1, Constructor<?> var2, Object var3) {
      super(Component.translatable("airwar.hub.title"));
      this.parent = var1;
      this.ctor = var2;
      this.container = var3;
   }

   public static Object create(Constructor<?> var0, Object var1, Object var2) throws Exception {
      return new AirWarHub((Screen)var2, var0, var1);
   }

   private void openFull() {
      try {
         Object var1 = this.ctor.newInstance(this.container, this);
         this.minecraft.setScreen((Screen)var1);
      } catch (Throwable var2) {
         System.err.println("[AirWar] cannot open full config: " + var2);
      }
   }

   protected void init() {
      int var1 = this.width / 2;
      int var2 = this.height / 2 - 52;
      this.addRenderableWidget(Button.builder(Component.translatable("airwar.hub.main"), var1x -> this.openFull()).bounds(var1 - 110, var2, 220, 20).build());
      this.addRenderableWidget(
         Button.builder(Component.translatable("airwar.hub.pad"), var1x -> this.minecraft.setScreen(new PadScreen(this, null)))
            .bounds(var1 - 110, var2 + 26, 220, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("airwar.hub.color"), var1x -> this.minecraft.setScreen(new ColorScreen(this)))
            .bounds(var1 - 110, var2 + 52, 220, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("Бинды дальнобойных БПЛА / Drone keybinds"), var1x -> this.minecraft.setScreen(new KeyBindScreen(this)))
            .bounds(var1 - 110, var2 + 78, 220, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("airwar.hub.done"), var1x -> this.onClose()).bounds(var1 - 110, var2 + 114, 220, 20).build()
      );
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      int var5 = this.width / 2;
      int var6 = this.height / 2 - 52;
      var1.drawCenteredString(this.font, Component.translatable("airwar.hub.title"), var5, var6 - 40, -1);
      var1.drawCenteredString(this.font, PadNames.status(), var5, var6 - 22, -1);
   }
}
