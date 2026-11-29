/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MapLink {
   private MapLink() {
   }

   public static void afterMark(WorldMapScreen var0) {
      var0.copyMarker();

      try {
         BlockPos var1 = var0.marker;
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var1 == null || var2 == null) {
            return;
         }

         InteractionHand var3 = var0.hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         if (var2.getItemInHand(var3).getItem() instanceof RemoteControlItem) {
            PacketDistributor.sendToServer(new RemoteActionPayload(0, var1, var3.name()), new CustomPacketPayload[0]);
            var2.displayClientMessage(Component.translatable("message.airwar.map.target_sent", new Object[]{var1.getX(), var1.getY(), var1.getZ()}), true);
         }
      } catch (Throwable var4) {
      }
   }
}
