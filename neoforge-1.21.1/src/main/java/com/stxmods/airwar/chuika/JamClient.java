/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.mojang.blaze3d.platform.Window;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class JamClient {
   public static final float CHUIKA_BASE = 0.3F;
   private static final int BW = 120;
   private static final int BH = 20;
   private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm:ss");
   private static Method clear;
   private static boolean closing;
   private static boolean thermal;
   private static boolean fxOn;
   private static int glowTimer;
   private static boolean tDown;
   private static boolean fxOk;
   private static long lastToggle;
   private static final List<Entity> GLOWED = new ArrayList<>();

   private static boolean eligible(ClientDroneStore.ClientDrone var0) {
      return JamPanel.eligible(var0);
   }

   private static void fx(boolean var0) {
      JamFx.fx(false); // the chain is drawn by FeedWeather, with or without a shader pack
        fxOk = !com.stxmods.airwar.client.FeedWeather.thermalBroken();
   }

   private static void toggle() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastToggle >= 250L) {
         lastToggle = var0;
         thermal = !thermal;
      }
   }

   private static void unglow() {
      for (Entity var1 : GLOWED) {
         try {
            var1.setGlowingTag(false);
         } catch (Throwable var3) {
            RC.log(var3);
         }
      }

      GLOWED.clear();
   }

   public static void onKey(Pre var0) {
      JamPanel.onKey(var0);
      Screen var1 = var0.getScreen();
      int var2 = var0.getKeyCode();
      if ((var2 == 9999 || var2 == 9999 || var2 == 9999 || var2 == 9999) && var1 instanceof DroneFeedScreen var3 && ChuikaClient.isChuika(var1)) {
         ClientDroneStore.ClientDrone var4 = var3.drone();
         if (var4 != null) {
            PacketDistributor.sendToServer(new SwitchPayload(var4.netId(), var2 != 9999 && var2 != 9999 ? -1 : 1), new CustomPacketPayload[0]);
         }

         var0.setCanceled(true);
         return;
      }

      if (var0.getKeyCode() != 84 || !(var1 instanceof DroneFeedScreen var5) || ChuikaClient.isChuika(var1)) {
         return;
      }

      if (eligible(var5.drone())) {
         toggle();
         var0.setCanceled(true);
      }
   }

   public static boolean isThermalOn() {
        return fxOn;
    }

    public static void tick() {
      Minecraft var0;
      boolean var2;
      ClientDroneStore.ClientDrone var3;
      label72: {
         var0 = Minecraft.getInstance();
         Screen var1 = var0.screen;
         var2 = false;
         var3 = null;
         if (var1 instanceof DroneFeedScreen var4 && !ChuikaClient.isChuika(var1)) {
            var3 = var4.drone();
            if (eligible(var3)) {
               boolean var5 = GLFW.glfwGetKey(var0.getWindow().getWindow(), 84) == 1;
               if (var5 && !tDown) {
                  toggle();
               }

               tDown = var5;
            }

            var2 = thermal && eligible(var3);
            break label72;
         }

         thermal = false;
      }

      if (var2 != fxOn) {
         fx(var2);
         fxOn = var2;
         if (!var2) {
            unglow();
         }
      }

      if (var2 && var0.level != null && var3 != null && false && ++glowTimer >= 10) {
         glowTimer = 0;
         Vec3 var13 = var3.position();

         for (Entity var6 : var0.level.entitiesForRendering()) {
            if (var6 instanceof LivingEntity && var6 != var0.player && !var6.getClass().getSimpleName().equals("ArmorStand")) {
               double var7 = var6.getX() - var13.x;
               double var9 = var6.getY() - var13.y;
               double var11 = var6.getZ() - var13.z;
               if (!(var7 * var7 + var9 * var9 + var11 * var11 > 90000.0)) {
                  var6.setGlowingTag(true);
                  if (!GLOWED.contains(var6)) {
                     GLOWED.add(var6);
                  }
               }
            }
         }
      }
   }

   private JamClient() {
   }

   private static void hideButtons(Screen var0) {
      try {
         if (clear == null) {
            clear = RC.getDeclaredMethod(Screen.class, "clearWidgets", new Class[0]);
            clear.setAccessible(true);
         }

         clear.invoke(var0);
      } catch (Throwable var2) {
         RC.log(var2);
      }
   }

   public static boolean locked() {
      Screen var0 = Minecraft.getInstance().screen;
      return var0 instanceof DroneFeedScreen && ChuikaClient.isChuika(var0);
   }

   private static double[] mouse() {
      Minecraft var0 = Minecraft.getInstance();
      Window var1 = var0.getWindow();
      return new double[]{
         var0.mouseHandler.xpos() * (double)var1.getGuiScaledWidth() / (double)var1.getScreenWidth(),
         var0.mouseHandler.ypos() * (double)var1.getGuiScaledHeight() / (double)var1.getScreenHeight()
      };
   }

   private static boolean overButton(Screen var0) {
      double[] var1 = mouse();
      int var2 = var0.width / 2 - 60;
      int var3 = var0.height - 38;
      return var1[0] >= (double)var2 && var1[0] <= (double)(var2 + 120) && var1[1] >= (double)var3 && var1[1] <= (double)(var3 + 20);
   }

   public static void onMouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre var0) {
      JamPanel.onMouse(var0);
      Screen var1 = var0.getScreen();
      if (var1 instanceof DroneFeedScreen && ChuikaClient.isChuika(var1)) {
         if (overButton(var1)) {
            Minecraft.getInstance().execute(() -> var1.onClose());
         }
      }
   }

   public static void onRender(Post var0) {
      Screen var1 = var0.getScreen();
      if (var1 instanceof DroneFeedScreen var2) {
         boolean var3 = ChuikaClient.isChuika(var1);
         if (!var3) {
            closing = false;
         }

         float var4 = 0.0F;
         ClientDroneStore.ClientDrone var5 = var2.drone();
         if (var5 != null) {
            var4 = JamState.level(var5.netId());
         }

         GuiGraphics var6 = var0.getGuiGraphics();
         Minecraft var7 = Minecraft.getInstance();
         if (var3) {
            hideButtons(var1);
         }

         if (var3 && var5 != null && var7.player != null) {
            Vec3 var8 = var5.position();
            double var9 = var8.x - var7.player.getX();
            double var11 = var8.z - var7.player.getZ();
            if (var9 * var9 + var11 * var11 > 40000.0) {
               if (!closing) {
                  closing = true;
                  var7.execute(() -> var7.setScreen(null));
               }

               JamPanel.render(var0);
               return;
            }
         }

         if (var3) {
            if (var4 < 0.3F) {
               var4 = 0.3F;
            }

            long var13 = System.currentTimeMillis() % 5000L;
            if (var13 < 1300L) {
               float var10 = 1.0F - (float)Math.abs(var13 - 650L) / 650.0F;
               var4 = Math.max(var4, 0.3F + 0.6F * var10);
            }

            camera(var6, var1.width, var1.height);
            if (var5 != null) {
               Vec3 var15 = var5.position();
               var6.drawString(var7.font, String.format("X: %.0f   Y: %.0f   Z: %.0f", var15.x, var15.y, var15.z), 52, 42, Theme.map(-1644826));
            }
         }

         if (!var3 && eligible(var5)) {
            if (thermal && !fxOk) {
               var6.fill(0, 0, var1.width, var1.height, Theme.map(-1872732064));
            }

            String var14 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.thermal", net.minecraft.client.resources.language.I18n.get(thermal ? "screen.airwar.chuika.on" : "screen.airwar.chuika.off"));
            var6.drawString(var7.font, var14, (var1.width - var7.font.width(var14)) / 2, var1.height - 34, thermal ? -1 : Theme.map(-5592406));
            if (thermal) {
               var6.drawString(var7.font, "THERMAL  WHT", var1.width - 90, 10, -1);
            }
         }

         if (var4 > 0.01F) {
            Noise.draw(var6, var1.width, var1.height, var4);
         }

         if (var3) {
            button(var6, var1);
         }

         JamPanel.render(var0);
      } else {
         JamPanel.render(var0);
      }
   }

   private static void camera(GuiGraphics var0, int var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();

      for (int var4 = 0; var4 < var2; var4 += 3) {
         var0.fill(0, var4, var1, var4 + 1, Theme.map(369098752));
      }

      for (int var8 = 0; var8 < 12; var8++) {
         int var5 = (int)(84.0 * Math.pow(1.0 - (double)var8 / 12.0, 2.0));
         int var6 = var5 << 24;
         int var7 = var8 * 3;
         var0.fill(0, var7, var1, var7 + 3, var6);
         var0.fill(0, var2 - var7 - 3, var1, var2 - var7, var6);
         var0.fill(var7, 0, var7 + 3, var2, var6);
         var0.fill(var1 - var7 - 3, 0, var1 - var7, var2, var6);
      }

      int var9 = 16;
      int var10 = 28;
      int var11 = 2;
      int var12 = Theme.map(-855638017);
      var0.fill(var9, var9, var9 + var10, var9 + var11, var12);
      var0.fill(var9, var9, var9 + var11, var9 + var10, var12);
      var0.fill(var1 - var9 - var10, var9, var1 - var9, var9 + var11, var12);
      var0.fill(var1 - var9 - var11, var9, var1 - var9, var9 + var10, var12);
      var0.fill(var9, var2 - var9 - var11, var9 + var10, var2 - var9, var12);
      var0.fill(var9, var2 - var9 - var10, var9 + var11, var2 - var9, var12);
      var0.fill(var1 - var9 - var10, var2 - var9 - var11, var1 - var9, var2 - var9, var12);
      var0.fill(var1 - var9 - var11, var2 - var9 - var10, var1 - var9, var2 - var9, var12);
      if (System.currentTimeMillis() / 600L % 2L == 0L) {
         var0.fill(var1 - 66, 24, var1 - 58, 32, Theme.map(-2088928));
      }

      var0.drawString(var3.font, "REC", var1 - 54, 24, Theme.map(-1644826));
      var0.drawString(var3.font, "CAM 01", 52, 30, Theme.map(-4210753));
      var0.drawString(var3.font, LocalDateTime.now().format(FMT), 52, var2 - 40, Theme.map(-1644826));
   }

   private static void button(GuiGraphics var0, Screen var1) {
      Minecraft var2 = Minecraft.getInstance();
      int var3 = var1.width / 2 - 60;
      int var4 = var1.height - 38;
      boolean var5 = overButton(var1);
      var0.fill(var3 - 1, var4 - 1, var3 + 120 + 1, var4 + 20 + 1, Theme.map(-5592406));
      var0.fill(var3, var4, var3 + 120, var4 + 20, var5 ? Theme.map(-11918814) : Theme.map(-15329770));
      String var6 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.tab_pick");
      var0.drawString(var2.font, var6, (var1.width - var2.font.width(var6)) / 2, var4 - 14, Theme.map(-4210753));
      String var7 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.disconnect");
      var0.drawString(var2.font, var7, var3 + (120 - var2.font.width(var7)) / 2, var4 + 6, Theme.map(-986896));
   }
}
