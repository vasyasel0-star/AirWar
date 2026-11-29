/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import net.minecraft.client.Minecraft;

public final class PendingFeed {
   private static final int TIMEOUT = 100;
   private static int netId = -1;
   private static int waitedTicks;

   public static void request(int var0) {
      netId = var0;
      waitedTicks = 0;
      tryOpen();
   }

   public static void cancel() {
      netId = -1;
      waitedTicks = 0;
   }

   public static void tick() {
      if (netId >= 0) {
         if (++waitedTicks > 100) {
            cancel();
         } else {
            tryOpen();
         }
      }
   }

   private static void tryOpen() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.level != null && ClientDroneStore.byNetId(netId) != null) {
         int var1 = netId;
         netId = -1;
         waitedTicks = 0;
         if (!(var0.screen instanceof DroneFeedScreen)) {
            var0.setScreen(new DroneFeedScreen(var1));
         }
      }
   }

   private PendingFeed() {
   }
}
