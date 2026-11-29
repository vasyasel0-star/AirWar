/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Closing;
import net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(
   modid = "airwar",
   value = {Dist.CLIENT}
)
public final class ChuikaClient {
   private static Screen bound;
   private static Field manualField;

   private ChuikaClient() {
   }

   private static int argb(int var0, int var1) {
      return var0 << 24 | var1 << 16 | var1 << 8 | var1;
   }

   public static boolean isChuika(Screen var0) {
      if (!(var0 instanceof DroneFeedScreen)) {
         return false;
      } else if (bound == var0) {
         return true;
      } else {
         long var1 = ChuikaMod.ARMED_AT;
         if (var1 != 0L && System.currentTimeMillis() - var1 < 5000L) {
            bound = var0;
            ChuikaMod.ARMED_AT = 0L;
            return true;
         } else {
            return false;
         }
      }
   }

    private static boolean cursorHidden;

    /** ALT in the Chuika view: hide / show the mouse cursor. */
    private static void setCursorHidden(boolean hidden) {
        cursorHidden = hidden;
        try {
            org.lwjgl.glfw.GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), org.lwjgl.glfw.GLFW.GLFW_CURSOR, hidden ? org.lwjgl.glfw.GLFW.GLFW_CURSOR_HIDDEN : org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL);
        } catch (Throwable ignored) {
            cursorHidden = false;
        }
    }

   @SubscribeEvent
   public static void onKey(Pre var0) {
      boolean chuikaKey = isChuika(var0.getScreen());
        JamClient.onKey(var0);
        if (chuikaKey && (var0.getKeyCode() == 342 || var0.getKeyCode() == 346)) {
            setCursorHidden(!cursorHidden);
            var0.setCanceled(true);
            return;
        }
        if ((chuikaKey && var0.getKeyCode() != 256) || Minecraft.getInstance().screen != var0.getScreen()) {
            var0.setCanceled(true);
        }
   }

   @SubscribeEvent
   public static void onMouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre var0) {
      boolean chuikaClick = isChuika(var0.getScreen());
        JamClient.onMouse(var0);
        // the screen may have been closed by the Chuika button: cancel the click so it is not passed to a null screen (crash)
        if (chuikaClick || Minecraft.getInstance().screen != var0.getScreen()) {
            var0.setCanceled(true);
        }
   }

   @SubscribeEvent
   public static void onTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre var0) {
      JamClient.tick();
      Screen var1 = Minecraft.getInstance().screen;
      if (var1 != null && var1 == bound && var1 instanceof DroneFeedScreen var2) {
         ClientDroneStore.ClientDrone var3 = var2.drone();
         if (var3 != null) {
            try {
               if (manualField == null) {
                  manualField = RC.getDeclaredField(var3.getClass(), "manual");
                  manualField.setAccessible(true);
               }

               manualField.setBoolean(var3, false);
            } catch (Throwable var5) {
               RC.log(var5);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClosing(Closing var0) {
      JamPanel.beforeClosing();
        if (cursorHidden) {
            setCursorHidden(false);
        }
      if (bound != null && var0.getScreen() == bound) {
         bound = null;
         PacketDistributor.sendToServer(new ChuikaExitPayload(), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public static void onRender(Post var0) {
      JamClient.onRender(var0);
   }
}
