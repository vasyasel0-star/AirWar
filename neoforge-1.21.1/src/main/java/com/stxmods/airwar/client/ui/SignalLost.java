/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/** Short gray "signal lost" screen after the controlled drone is destroyed. */
public final class SignalLost {
   private static final long DURATION = 1500L;
   private static final long FADE = 250L;
   private static long start;
   private static boolean pending;

   private SignalLost() {
   }

   public static void show() {
      pending = true;
   }

   /** The feed was reopened on another drone: nothing was lost. */
   public static void cancel() {
      pending = false;
      start = 0L;
   }

   /** HUD fallback for when the feed is already closed; over the feed it is drawn by the screen itself. */
   public static void renderHud(GuiGraphics g) {
      if (!(Minecraft.getInstance().screen instanceof com.rbxlu.airsystem.client.screen.DroneFeedScreen)) {
         render(g);
      }
   }

   public static void render(GuiGraphics g) {
      // the timer starts with the first drawn frame, so a lag spike on the way back cannot eat it
      if (pending) {
         pending = false;
         start = System.currentTimeMillis();
      }
      long left = start + DURATION - System.currentTimeMillis();
      if (left <= 0L) {
         return;
      }
      int a = (int)(255L * Math.min(left, FADE) / FADE);
      if (a < 8) {
         return;
      }
      int w = g.guiWidth(), h = g.guiHeight();
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 500.0F);
      g.fill(0, 0, w, h, (a * 110 / 255) << 24 | 0x6A6D72); // see-through: the instruments stay readable
      long seed = System.currentTimeMillis() / 50L;
      java.util.Random r = new java.util.Random(seed);
      for (int i = 0; i < 40; i++) {
         int y = r.nextInt(Math.max(1, h));
         g.fill(0, y, w, y + 1, (a / 6) << 24 | (r.nextBoolean() ? 0xFFFFFF : 0x000000));
      }
      Font font = Minecraft.getInstance().font;
      g.fill(0, h / 2 - 18, w, h / 2 + 16, (a * 160 / 255) << 24);
      g.pose().translate(w / 2.0F, h / 2.0F - 8.0F, 0.0F);
      g.pose().scale(2.0F, 2.0F, 1.0F);
      g.drawCenteredString(font, Component.translatable("hud.airwar.remote.signal_lost"), 0, 0, a << 24 | 0xFFFFFF);
      g.pose().popPose();
   }
}
