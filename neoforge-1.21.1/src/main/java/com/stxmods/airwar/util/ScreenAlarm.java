/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ScreenAlarm {
   private static final Map<Object, AirRaidSirenBlockEntity> OWN = new WeakHashMap<>();

   public static BlockState sirenState() {
      return ((Block)ModBlocks.AIR_RAID_SIREN.get()).defaultBlockState();
   }

   private ScreenAlarm() {
   }

   public static BlockEntityTicker ticker(Level var0, BlockEntityType var1) {
      if (var0 != null) {
         Objects.requireNonNull(var0);
         return var1 != ModBlockEntities.RADAR_SCREEN.get() ? null : (var0x, var1x, var2, var3) -> tick((RadarScreenBlockEntity) var3);
      } else {
         return null;
      }
   }

   private static void tick(RadarScreenBlockEntity var0) {
      try {
         AirRaidSirenBlockEntity var1 = OWN.get(var0);
         if (var1 != null) {
            var1.serverTick();
         }
      } catch (Throwable var2) {
         var2.printStackTrace();
      }
   }

   private static AirRaidSirenBlockEntity own(RadarScreenBlockEntity var0, boolean var1) {
      AirRaidSirenBlockEntity var2 = OWN.get(var0);
      if (var2 == null && var1) {
         var2 = new AirRaidSirenBlockEntity(var0.getBlockPos(), sirenState());
         var2.virtualFlag = true;
         var2.setLevel(var0.getLevel());
         OWN.put(var0, var2);
      }

      return var2;
   }

   public static boolean remote(IPayloadContext var0, RemoteActionPayload var1) {
      try {
         int var2 = var1.action();
         if (var2 != 100 && var2 != 101) {
            return false;
         } else if (!(var0.player() instanceof ServerPlayer var4)) {
            return false;
         } else {
            BlockPos var5 = var1.target();
            Level var6 = var4.level();
            BlockEntity var7 = var6.getBlockEntity(var5);
            if (!(var7 instanceof RadarScreenBlockEntity)) {
               return false;
            } else {
               double var8 = (double)var5.getX() - var4.getX();
               double var10 = (double)var5.getY() - var4.getY();
               double var12 = (double)var5.getZ() - var4.getZ();
               if (var8 * var8 + var10 * var10 + var12 * var12 > 9216.0) {
                  return true;
               } else {
                  RadarScreenBlockEntity var14 = (RadarScreenBlockEntity)var7;
                  boolean var15 = var2 == 100;
                  int var16 = 0;
                  AirRaidSirenBlockEntity var17 = own(var14, var15);
                  if (var17 != null) {
                     if (var15 && !var17.isActive()) {
                        var17.sound(true, null);
                        var16++;
                     } else if (!var15 && var17.isActive()) {
                        var17.sound(false, null);
                        var16++;
                     }
                  }

                  for (BlockPos var19 : var14.stations()) {
                     BlockEntity var20 = var6.getBlockEntity(var19);
                     if (var20 instanceof RadarBlockEntity) {
                        RadarStation.ownSiren((RadarBlockEntity)var20, var15);
                        var16++;
                     }
                  }

                  for (BlockPos var30 : new ArrayList<>(AirRaidSirenBlockEntity.registered(var6))) {
                     double var31 = (double)(var30.getX() - var5.getX());
                     double var22 = (double)(var30.getY() - var5.getY());
                     double var24 = (double)(var30.getZ() - var5.getZ());
                     if (!(var31 * var31 + var22 * var22 + var24 * var24 > 36864.0)) {
                        BlockEntity var26 = var6.getBlockEntity(var30);
                        if (var26 instanceof AirRaidSirenBlockEntity) {
                           AirRaidSirenBlockEntity var27 = (AirRaidSirenBlockEntity)var26;
                           if (var15 && !var27.isActive()) {
                              var27.sound(true, null);
                              var16++;
                           } else if (!var15 && var27.isActive()) {
                              var27.sound(false, null);
                              var16++;
                           }
                        }
                     }
                  }

                  var4.displayClientMessage(Component.literal((var15 ? "ВОЗДУШНАЯ ТРЕВОГА" : "Отбой тревоги") + " — сирен: " + var16), true);
                  return true;
               }
            }
         }
      } catch (Throwable var28) {
         var28.printStackTrace();
         return false;
      }
   }
}
