/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.ScreenEvent.MouseScrolled.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;

@EventBusSubscriber(
   modid = "airwar",
   value = {Dist.CLIENT}
)
public final class FeedZoom {
   private static double zoom = 1.0;

   private FeedZoom() {
   }

   private static boolean active() {
      if (FeedCamExt.zoomActive()) {
         return true;
      } else {
         try {
            return Minecraft.getInstance().screen instanceof DroneFeedScreen && (GimbalCam.active() || FlightMode.cursorHidden || FreeLook.active());
         } catch (Throwable var1) {
            RC.log(var1);
            return false;
         }
      }
   }

   public static double zoom() {
      return zoom;
   }

   public static void reset() {
      zoom = 1.0;
   }

   private static void scroll(double var0) {
      if (GimbalCam.active()) {
         zoom = Math.max(0.06, Math.min(1.0, zoom * Math.pow(0.85, var0)));
         return;
      }
      if (!FeedCamExt.scrolled(var0)) {
         if (var0 != 0.0) {
            zoom = Math.max(0.12, Math.min(1.0, zoom * Math.pow(0.88, var0)));
         }
      }
   }

   @SubscribeEvent
   public static void onScroll(MouseScrollingEvent var0) {
      if (active()) {
         scroll(var0.getScrollDeltaY());
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onScreenScroll(Pre var0) {
      if (active()) {
         scroll(var0.getScrollDeltaY());
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onFov(ComputeFov var0) {
      if (!active()) {
         zoom = 1.0;
      } else {
         if (zoom < 1.0) {
            var0.setFOV(var0.getFOV() * zoom);
         }
      }
   }
}
