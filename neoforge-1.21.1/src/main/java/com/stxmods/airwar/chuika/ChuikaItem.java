/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class ChuikaItem extends Item {
   public static final double RANGE = 200.0;

   public ChuikaItem(Properties var1) {
      super(var1);
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      JamOrigin.use(var2);
      ItemStack var4 = var2.getItemInHand(var3);
      Objects.requireNonNull(var1);
      if (var2 instanceof ServerPlayer var5) {
         DroneFlight var6 = null;
         double var7 = 40000.0;

         for (DroneFlight var10 : DroneFlightManager.get(var5.serverLevel()).flights()) {
            if (var10.state().isAirborne()) {
               double var11 = ChuikaMod.flat2(var10, var5);
               if (var11 <= var7) {
                  var7 = var11;
                  var6 = var10;
               }
            }
         }

         if (var6 == null) {
            var5.displayClientMessage(Component.translatable("item.airwar.chuika.none"), true);
            return InteractionResultHolder.fail(var4);
         } else {
            DroneFeedSessions.open(var5, var6);
            ChuikaMod.VIEWING.add(var5.getUUID());
            return InteractionResultHolder.success(var4);
         }
      } else {
         return InteractionResultHolder.success(var4);
      }
   }
}
