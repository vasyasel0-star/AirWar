/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.content.drone.CargoStore;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Method;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Post;
import net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;

@EventBusSubscriber(
   modid = "airwar",
   value = {Dist.CLIENT}
)
public final class FeedCam {
   private static final String FEED = "com.rbxlu.airsystem.client.screen.DroneFeedScreen";
   private static double BACK = prop("airwar.cam.back", 8.0);
   private static double UP = prop("airwar.cam.up", 3.0);
   private static final String[] F = new String[]{"xo", "yo", "zo", "xOld", "yOld", "zOld"};
   private static long last;
   private static double[] saved;

   private FeedCam() {
   }

   private static double prop(String var0, double var1) {
      try {
         return Double.parseDouble(System.getProperty(var0, String.valueOf(var1)));
      } catch (Throwable var4) {
         RC.log(var4);
         return var1;
      }
   }

   private static Object mc() throws Throwable {
      return RC.getMethod(Class.forName("net.minecraft.client.Minecraft"), "getInstance", new Class[0]).invoke(null);
   }

   private static Object feedScreen() {
      try {
         Object var0 = mc();
         Object var1 = RC.getField(var0.getClass(), "screen").get(var0);
         return var1 != null && var1.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen") ? var1 : null;
      } catch (Throwable var2) {
         RC.log(var2);
         return null;
      }
   }

   private static boolean isQuad(Object var0) {
      try {
         Method var1 = RC.getMethod(var0.getClass(), "drone", new Class[0]);
         var1.setAccessible(true);
         Object var2 = var1.invoke(var0);
         if (var2 == null) {
            return false;
         }

         Method var3 = RC.getDeclaredMethod(var2.getClass(), "kind", new Class[0]);
         var3.setAccessible(true);
         Object var4 = var3.invoke(var2);
         if (var4 instanceof Enum) {
            String var5 = CargoStore.alias(((Enum)var4).name());
            return var5.equals("FPV_SCOUT")
               || var5.equals("FPV_7")
               || var5.equals("FPV_10")
               || var5.equals("STRIZH")
               || var5.equals("QUEEN_HORNET")
               || var5.equals("VAMPIRE");
         }
      } catch (Throwable var6) {
         RC.log(var6);
      }

      return false;
   }

   private static Object opts() throws Throwable {
      Object var0 = mc();
      return RC.getField(var0.getClass(), "options").get(var0);
   }

   private static boolean isFirst() throws Throwable {
      Object var0 = opts();
      Object var1 = RC.getMethod(var0.getClass(), "getCameraType", new Class[0]).invoke(var0);
      return (Boolean)RC.getMethod(((Enum)var1).getDeclaringClass(), "isFirstPerson", new Class[0]).invoke(var1);
   }

   private static void setFirst(boolean var0) throws Throwable {
      Object var1 = opts();
      Object var2 = RC.getMethod(var1.getClass(), "getCameraType", new Class[0]).invoke(var1);
      Class var3 = ((Enum)var2).getDeclaringClass();
      if ((Boolean)RC.getMethod(var3, "isFirstPerson", new Class[0]).invoke(var2) != var0) {
         String var4 = var0 ? "FIRST_PERSON" : "THIRD_PERSON_BACK";

         for (Object var8 : var3.getEnumConstants()) {
            if (((Enum)var8).name().equals(var4)) {
               RC.getMethod(var1.getClass(), "setCameraType", new Class[]{var3}).invoke(var1, var8);
               return;
            }
         }
      }
   }

   private static void hint(String var0) {
      try {
         Object var1 = mc();
         Object var2 = RC.getField(var1.getClass(), "player").get(var1);
         Class var3 = Class.forName("net.minecraft.network.chat.Component");
         Object var4 = RC.getMethod(var3, "literal", new Class[]{String.class}).invoke(null, var0);
         RC.getMethod(var2.getClass(), "displayClientMessage", new Class[]{var3, boolean.class}).invoke(var2, var4, true);
      } catch (Throwable var5) {
         RC.log(var5);
      }
   }

   @SubscribeEvent
   public static void onKey(Pre var0) {
      try {
         int var1 = var0.getKeyCode();
         Screen var2 = var0.getScreen();
         if (var2 == null || !var2.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen")) {
            return;
         }

         if (var1 == 91 || var1 == 93 || var1 == 59 || var1 == 39) {
            if (var1 == 91) {
               BACK = Math.max(0.0, BACK - 2.0);
            }

            if (var1 == 93) {
               BACK += 2.0;
            }

            if (var1 == 59) {
               UP = Math.max(0.0, UP - 1.0);
            }

            if (var1 == 39) {
               UP++;
            }

            var0.setCanceled(true);
            hint("Camera: back " + BACK + "  up " + UP);
            return;
         }

         if (var1 != 294) {
            return;
         }

         var0.setCanceled(true);
         long var3 = System.nanoTime();
         if (var3 - last < 250000000L) {
            return;
         }

         last = var3;
         if (isQuad(var2)) {
            setFirst(true);
            return;
         }

         setFirst(!isFirst());
      } catch (Throwable var5) {
         RC.log(var5);
      }
   }

   public static void cam(ComputeCameraAngles var0) {
      try {
         Object var1 = feedScreen();
         if (var1 != null && !isFirst() && isQuad(var1)) {
            setFirst(true);
         }
      } catch (Throwable var2) {
         RC.log(var2);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onFramePre(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre var0) {
      FeedCamFix.reg();
      FeedCamExt.pre();
      saved = null;

      try {
         Object var1 = feedScreen();
         if (var1 == null || isFirst() || isQuad(var1)) {
            return;
         }

         Object var2 = mc();
         Object var3 = RC.getField(var2.getClass(), "player").get(var2);
         if (var3 == null) {
            return;
         }

         Class var4 = var3.getClass();
         double var5 = (Double)RC.getMethod(var4, "getX", new Class[0]).invoke(var3);
         double var7 = (Double)RC.getMethod(var4, "getY", new Class[0]).invoke(var3);
         double var9 = (Double)RC.getMethod(var4, "getZ", new Class[0]).invoke(var3);
         float var11 = (Float)RC.getMethod(var4, "getYRot", new Class[0]).invoke(var3);
         var11 = FeedCamFix.yaw(var11);
         float var12 = (Float)RC.getMethod(var4, "getXRot", new Class[0]).invoke(var3);
         var12 = FeedCamFix.pitch(var12);
         double[] var13 = new double[9];
         var13[0] = var5;
         var13[1] = var7;
         var13[2] = var9;

         for (int var14 = 0; var14 < 6; var14++) {
            var13[3 + var14] = (Double)RC.getField(var4, F[var14]).get(var3);
         }

         double var36 = Math.toRadians((double)var11);
         double var16 = Math.toRadians((double)var12);
         double var18 = -Math.sin(var36) * Math.cos(var16);
         double var20 = -Math.sin(var16);
         double var22 = Math.cos(var36) * Math.cos(var16);
         double var24 = -var18 * BACK;
         double var26 = -var20 * BACK + UP;
         double var28 = -var22 * BACK;
         RC.getMethod(var4, "setPos", new Class[]{double.class, double.class, double.class}).invoke(var3, var5 + var24, var7 + var26, var9 + var28);

         for (int var30 = 0; var30 < 6; var30++) {
            double var31 = var30 % 3 == 0 ? var24 : (var30 % 3 == 1 ? var26 : var28);
            RC.getField(var4, F[var30]).set(var3, var13[3 + var30] + var31);
         }

         saved = var13;
      } catch (Throwable var33) {
         RC.log(var33);
         saved = null;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onFramePost(Post var0) {
      FeedCamExt.post();
      double[] var1 = saved;
      if (var1 != null) {
         saved = null;

         try {
            Object var2 = mc();
            Object var3 = RC.getField(var2.getClass(), "player").get(var2);
            if (var3 == null) {
               return;
            }

            Class var4 = var3.getClass();
            RC.getMethod(var4, "setPos", new Class[]{double.class, double.class, double.class}).invoke(var3, var1[0], var1[1], var1[2]);

            for (int var5 = 0; var5 < 6; var5++) {
               RC.getField(var4, F[var5]).set(var3, var1[3 + var5]);
            }
         } catch (Throwable var6) {
            RC.log(var6);
         }
      }
   }
}
