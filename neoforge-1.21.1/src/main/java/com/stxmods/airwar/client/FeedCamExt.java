/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

public final class FeedCamExt {
   private static Method feedScreen;
   private static Method isFirst;
   private static Method isQuad;
   private static Method mc;
   private static Field back;
   private static Field up;
   private static boolean registered = false;

   private static void init() throws Exception {
      if (feedScreen == null) {
         Class<FeedCam> var0 = FeedCam.class;
         feedScreen = RC.getDeclaredMethod(var0, "feedScreen", new Class[0]);
         feedScreen.setAccessible(true);
         isFirst = RC.getDeclaredMethod(var0, "isFirst", new Class[0]);
         isFirst.setAccessible(true);
         isQuad = RC.getDeclaredMethod(var0, "isQuad", new Class[]{Object.class});
         isQuad.setAccessible(true);
         mc = RC.getDeclaredMethod(var0, "mc", new Class[0]);
         mc.setAccessible(true);
         back = RC.getDeclaredField(var0, "BACK");
         back.setAccessible(true);
         up = RC.getDeclaredField(var0, "UP");
         up.setAccessible(true);
      }
   }

   private static boolean feedOpen() {
      try {
         init();
         return feedScreen.invoke(null) != null;
      } catch (Throwable var1) {
         RC.log(var1);
         return false;
      }
   }

   public static boolean zoomActive() {
      return feedOpen();
   }

   public static boolean skipPoll(long var0) {
      try {
         init();
         Object var2 = feedScreen.invoke(null);
         if (var2 == null) {
            return false;
         } else if ((Boolean)isQuad.invoke(null, var2)) {
            return false;
         } else {
            FlightMode.cursorHidden = false;
            Class var3 = Class.forName("org.lwjgl.glfw.GLFW");
            int var4 = (Integer)RC.getMethod(var3, "glfwGetInputMode", new Class[]{long.class, int.class}).invoke(null, var0, 208897);
            if (var4 == 212995) {
               RC.getMethod(var3, "glfwSetInputMode", new Class[]{long.class, int.class, int.class}).invoke(null, var0, 208897, 212993);
            }

            return true;
         }
      } catch (Throwable var5) {
         RC.log(var5);
         return false;
      }
   }

   public static boolean scrolled(double var0) {
      try {
         init();
         if (feedScreen.invoke(null) == null) {
            return false;
         } else if ((Boolean)isFirst.invoke(null)) {
            return false;
         } else {
            double var2 = back.getDouble(null) - var0 * 1.0;
            var2 = Math.max(2.5, Math.min(30.0, var2));
            back.setDouble(null, var2);
            up.setDouble(null, var2 * 0.375);
            return true;
         }
      } catch (Throwable var4) {
         RC.log(var4);
         return false;
      }
   }

   private static void register() {
      if (!registered) {
         registered = true;

         try {
            Class var0 = Class.forName("net.neoforged.neoforge.common.NeoForge");
            Object var1 = RC.getField(var0, "EVENT_BUS").get(null);
            Class var2 = Class.forName("net.neoforged.bus.api.EventPriority");
            Object var3 = null;

            for (Object var7 : var2.getEnumConstants()) {
               if (var7.toString().equals("NORMAL")) {
                  var3 = var7;
               }
            }

            Class var13 = Class.forName("net.neoforged.neoforge.client.event.RenderPlayerEvent$Pre");
            Class<Consumer> var14 = Consumer.class;
            Object var15 = Proxy.newProxyInstance(var14.getClassLoader(), new Class[]{var14}, (var0x, var1x, var2x) -> {
               if (var1x.getName().equals("accept") && feedOpen()
                     && var2x[0] instanceof net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre playerEvent
                     && playerEvent.getEntity() == net.minecraft.client.Minecraft.getInstance().player) {
                  // hide only OUR OWN body while the drone feed is open; other players must stay visible
                  try {
                     RC.getMethod(var2x[0].getClass(), "setCanceled", new Class[]{boolean.class}).invoke(var2x[0], true);
                  } catch (Throwable var4) {
                     RC.log(var4);
                  }
               }

               return null;
            });
            Method var16 = null;

            for (Method var11 : var1.getClass().getMethods()) {
               if (var11.getName().equals("addListener") && var11.getParameterCount() == 4) {
                  var16 = var11;
               }
            }

            var16.invoke(var1, var3, Boolean.FALSE, var13, var15);
         } catch (Throwable var12) {
            RC.log(var12);
         }
      }
   }

   public static void pre() {
      register();
   }

   public static void post() {
   }
}
