/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client;

import com.stxmods.airwar.client.screen.DronePickScreen;
import com.stxmods.airwar.client.screen.TargetDesignatorScreen;
import com.rbxlu.airsystem.client.screen.RadarScreen;
import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

public final class ClientHooks {
   public static void openRemoteControl(InteractionHand var0) {
      Minecraft.getInstance().setScreen(new DronePickScreen(var0));
   }

   public static void openTargetDesignator(InteractionHand var0, @javax.annotation.Nullable net.minecraft.core.BlockPos aimedPos) {
      Minecraft.getInstance().setScreen(new TargetDesignatorScreen(var0, aimedPos));
   }

   public static void openWorldMap(InteractionHand var0) {
      Minecraft.getInstance().setScreen(new WorldMapScreen(var0));
   }

   public static void openRadarScreen(BlockPos var0) {
      Minecraft.getInstance().setScreen(new RadarScreen(var0));
   }

   private ClientHooks() {
   }
}
