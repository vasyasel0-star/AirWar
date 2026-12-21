/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.chuika.ChuikaClient;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.content.drone.QuadSpec;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Beginner-friendly flight helpers: cursor capture, strike controls, hints, tutorial. */
public final class PilotHud {
   private static int manualTicks;
   private static int capturedTicks;
   private static int tutorialTicks;
   private static long toastUntil;
   private static String toastKey = "";
   private static long lastFire;

   private PilotHud() {
   }

   private static boolean off(DroneFeedScreen screen) {
      return ChuikaClient.isChuika(screen) || JamClient.locked();
   }

   /** Drones that drop or fire something in manual flight; kamikazes only dive on a route, from the feed button. */
   private static boolean armed(ClientDroneStore.ClientDrone d) {
      return d.kind().getRole() == DroneKind.Role.STRIKE || d.kind() == DroneKind.BABA_YAGA;
   }

   private static boolean hornet(ClientDroneStore.ClientDrone d) {
      return d.kind().name().equals("QUEEN_HORNET");
   }

   /** Telemetry, control hints and the tutorial show only while the cursor is free (always for planes). */
   public static boolean details(ClientDroneStore.ClientDrone d) {
      return !FlightMode.cursorHidden || QuadSpec.of(d.kind()) == null;
   }

   private static String key(int bind) {
      return KeyBinds.name(KeyBinds.get(bind));
   }

   private static void toast(String key) {
      toastKey = key;
      toastUntil = System.currentTimeMillis() + 4000L;
   }

   public static void tick(DroneFeedScreen screen, ClientDroneStore.ClientDrone d) {
      if (d == null || off(screen)) {
         return;
      }
      if (!d.manual()) {
         if (manualTicks > 0) {
            FlightMode.grab(false);
         }
         manualTicks = 0;
         capturedTicks = 0;
         return;
      }
      manualTicks++;
      boolean quad = QuadSpec.of(d.kind()) != null;
      if (quad && !FlightMode.userFree && Minecraft.getInstance().isWindowActive()) {
         FlightMode.grab(true);
      }
      capturedTicks = FlightMode.cursorHidden ? capturedTicks + 1 : 0;
      if (!PilotPrefs.tutorialDone() && ++tutorialTicks >= 400) {
         PilotPrefs.setTutorialDone(true);
         tutorialTicks = 0;
      }
   }

   public static void closed() {
      manualTicks = 0;
      capturedTicks = 0;
      FlightMode.onClose();
   }

   /** Buttons cannot be clicked while the cursor is captured, so they are hidden then. */
   public static void buttons(DroneFeedScreen screen) {
      if (off(screen)) {
         return;
      }
      for (GuiEventListener child : screen.children()) {
         if (child instanceof AbstractWidget w) {
            w.visible = !FlightMode.cursorHidden;
         }
      }
   }

   public static boolean keyPressed(DroneFeedScreen screen, ClientDroneStore.ClientDrone d, int code, int scan) {
      if (off(screen) || d == null) {
         return false;
      }
      if (code == KeyBinds.get(KeyBinds.STRIKE) && armed(d)) {
         fire(screen, d.kind() == DroneKind.BABA_YAGA ? 8 : 1);
         return true;
      }
      return false;
   }

   public static void click(DroneFeedScreen screen, ClientDroneStore.ClientDrone d) {
      // Queen Hornet fires on the left button in HornetClient already.
      if (d != null && !off(screen) && d.manual() && armed(d) && capturedTicks > 10 && !hornet(d)) {
         fire(screen, 1);
      }
   }

   private static void fire(DroneFeedScreen screen, int command) {
      long now = System.currentTimeMillis();
      if (now - lastFire >= 500L) {
         lastFire = now;
         screen.pilotCommand(command);
      }
   }

   public static void modeChanged(boolean arcade) {
      if (!arcade) {
         toast("airwar.pilot.acro_warning");
      }
   }

   private static void box(GuiGraphics g, Font font, Component text, int width, int y, float scale, int color, int border) {
      float s = Math.min(scale, (float)(width - 20) / (float)(font.width(text) + 12));
      int half = font.width(text) / 2 + 6;
      g.pose().pushPose();
      g.pose().translate((float)(width / 2), (float)y, 0.0F);
      g.pose().scale(s, s, 1.0F);
      if (border != 0) {
         g.fill(-half - 1, -5, half + 1, 13, border);
      }
      g.fill(-half, -4, half, 12, 0xD0000000);
      g.drawCenteredString(font, text, 0, 0, color);
      g.pose().popPose();
   }

   public static void draw(GuiGraphics g, Font font, int width, int height, DroneFeedScreen screen, ClientDroneStore.ClientDrone d) {
      if (off(screen)) {
         return;
      }
      if (System.currentTimeMillis() < toastUntil) {
         box(g, font, Component.translatable(toastKey), width, height / 2 - 40, 1.0F, 0xFFFFD040, 0);
      }
      if (!d.manual()) {
         return;
      }
      boolean quad = QuadSpec.of(d.kind()) != null;
      boolean details = details(d);
      if (details) {
         Component c;
         if (!quad) {
            c = Component.translatable("airwar.pilot.plane", key(0), key(2), key(1), key(3), key(4), key(5));
         } else if (FlightMode.mode == 2) {
            c = Component.translatable("airwar.pilot.arcade", key(0), key(2), key(1), key(3), key(4), key(5));
         } else {
            c = Component.translatable("airwar.pilot.acro", key(1), key(3), key(4), key(5), key(0), key(2));
         }
         box(g, font, c, width, height - 52, 1.0F, 0xFFFFFFFF, 0);
      }
      MutableComponent legend = Component.empty();
      if (armed(d)) {
         String strike = d.kind() == DroneKind.BABA_YAGA ? "airwar.pilot.legend_cargo"
            : hornet(d) ? "airwar.pilot.legend_hornet" : quad ? "airwar.pilot.legend_strike" : "airwar.pilot.legend_key";
         legend.append(Component.translatable(strike, key(KeyBinds.STRIKE))).append("   ");
      }
      if (quad) {
         legend.append(Component.translatable("airwar.pilot.cursor", key(KeyBinds.CURSOR)).withStyle(ChatFormatting.BOLD))
            .append(Component.translatable(FlightMode.cursorHidden ? "airwar.pilot.cursor_off" : "airwar.pilot.cursor_on"))
            .append("   ");
      }
      legend.append(Component.translatable("airwar.pilot.legend"));
      box(g, font, legend, width, height - 20, 0.85F, 0xFFC0C0C0, 0);
      if (details && !PilotPrefs.tutorialDone()) {
         int step = Math.min(3, tutorialTicks / 100);
         Component c = switch (step) {
            case 0 -> Component.translatable("airwar.pilot.tut1", key(4), key(5));
            case 1 -> Component.translatable(quad ? "airwar.pilot.tut2" : "airwar.pilot.tut2_plane", key(0), key(1), key(2), key(3));
            case 2 -> Component.translatable(quad ? "airwar.pilot.tut3" : "airwar.pilot.tut3_plane", key(KeyBinds.STRIKE));
            default -> Component.translatable("airwar.pilot.tut4", key(KeyBinds.CURSOR));
         };
         box(g, font, c, width, height / 2 + 36, 1.2F, 0xFF80FF80, 0);
      }
   }
}
