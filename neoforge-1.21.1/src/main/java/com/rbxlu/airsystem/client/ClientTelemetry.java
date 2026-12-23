/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import net.minecraft.core.BlockPos;

public final class ClientTelemetry {
   private static int netId = -1;
   private static BlockPos target = BlockPos.ZERO;
   private static int fuel;
   private static int munitions;
   private static int hitsLeft;
   private static int followers;

   public static void accept(DroneTelemetryPayload var0) {
      netId = var0.netId();
      ClientDroneStore.OWN.add(netId);
      target = var0.target();
      fuel = var0.fuel();
      munitions = var0.munitions();
      hitsLeft = var0.hitsLeft();
      followers = var0.followers();
   }

   public static boolean isFor(int var0) {
      return netId == var0;
   }

   public static BlockPos target() {
      return target;
   }

   public static boolean hasTarget() {
      return !BlockPos.ZERO.equals(target);
   }

   public static int fuel() {
      return fuel;
   }

   public static int munitions() {
      return munitions;
   }

   public static int hitsLeft() {
      return hitsLeft;
   }

   public static int followers() {
      return followers;
   }

   public static void clear() {
      netId = -1;
      target = BlockPos.ZERO;
      fuel = 0;
      munitions = 0;
      hitsLeft = 0;
      followers = 0;
   }

   private ClientTelemetry() {
   }
}
