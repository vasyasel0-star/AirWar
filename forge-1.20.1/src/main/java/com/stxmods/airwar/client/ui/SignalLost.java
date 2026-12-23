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

   private static int alpha() {
      // the timer starts with the first drawn frame, so a lag spike cannot eat it
      if (pending) {
         pending = false;
         start = System.currentTimeMillis();
      }
      long left = start + DURATION - System.currentTimeMillis();
      return left <= 0L ? 0 : (int)(255L * Math.min(left, FADE) / FADE);
   }

   /** Solid gray with static; drawn before the drone instruments. */
   public static void background(GuiGraphics g) {
      int a = alpha();
      if (a < 8) {
         return;
      }
      int w = g.guiWidth(), h = g.guiHeight();
      g.fill(0, 0, w, h, a << 24 | 0x55585D);
      java.util.Random r = new java.util.Random(System.currentTimeMillis() / 50L);
      for (int i = 0; i < 90; i++) {
         int y = r.nextInt(Math.max(1, h));
         g.fill(0, y, w, y + 1, (a / 7) << 24 | (r.nextBoolean() ? 0xFFFFFF : 0x000000));
      }
   }

   public static void text(GuiGraphics g) {
      int a = alpha();
      if (a < 8) {
         return;
      }
      int w = g.guiWidth(), h = g.guiHeight();
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 500.0F);
      Font font = Minecraft.getInstance().font;
      Component label = Component.translatable("hud.airwar.remote.signal_lost");
      g.fill(w / 2 - font.width(label) - 10, h / 2 - 34, w / 2 + font.width(label) + 10, h / 2 - 12, (a * 200 / 255) << 24);
      g.pose().translate(w / 2.0F, h / 2.0F - 30.0F, 0.0F);
      g.pose().scale(2.0F, 2.0F, 1.0F);
      g.drawCenteredString(font, label, 0, 0, a << 24 | 0xFFFFFF);
      g.pose().popPose();
   }

   /** HUD fallback for when the feed is already closed. */
   public static void renderHud(GuiGraphics g) {
      if (!(Minecraft.getInstance().screen instanceof com.rbxlu.airsystem.client.screen.DroneFeedScreen)) {
         background(g);
         text(g);
      }
   }
}
