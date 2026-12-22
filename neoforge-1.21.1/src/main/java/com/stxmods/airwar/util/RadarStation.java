/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;

import com.rbxlu.airsystem.client.ClientHooks;
import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class RadarStation {
   private static final double SIREN_RANGE = 192.0;
   private static final Map<Object, Boolean> OFF = new WeakHashMap<>();
   private static final Map<Object, AirRaidSirenBlockEntity> SIREN = new WeakHashMap<>();

   private RadarStation() {
   }

   public static boolean isAuto(Object var0) {
      return !OFF.containsKey(var0);
   }

   private static AirRaidSirenBlockEntity siren(RadarBlockEntity var0, boolean var1) {
      AirRaidSirenBlockEntity var2 = SIREN.get(var0);
      if (var2 == null && var1) {
         AirRaidSirenBlockEntity var10000 = new AirRaidSirenBlockEntity(var0.getBlockPos(), ScreenAlarm.sirenState());
         var10000.virtualFlag = true;
         var2 = var10000;
         var2.setLevel(var0.getLevel());
         SIREN.put(var0, var2);
      }

      return var2;
   }

   public static void tick(RadarBlockEntity var0) {
      try {
         Level var1 = var0.getLevel();
         if (var1 == null || var1.isClientSide) {
            return;
         }

         AirRaidSirenBlockEntity var2 = SIREN.get(var0);
         if (var2 != null) {
            var2.serverTick();
         }
      } catch (Throwable var3) {
         var3.printStackTrace();
      }
   }

   public static void ownSiren(RadarBlockEntity var0, boolean var1) {
      AirRaidSirenBlockEntity var2 = siren(var0, var1);
      if (var2 != null) {
         if (var1) {
            if (!var2.isActive() && !var2.isAllClear()) {
               var2.sound(true, null);
            }
         } else if (var2.isActive()) {
            var2.sound(false, null);
         }
      }
   }

   public static void afterSweep(RadarBlockEntity var0) {
      try {
         Level var1 = var0.getLevel();
         if (var1 == null || var1.isClientSide || OFF.containsKey(var0)) {
            return;
         }

         List<RadarContact> var2 = var0.contacts();
         if (var2 == null) {
            return;
         }

         boolean var3 = false;

         for (RadarContact var5 : var2) {
            if (true) {
               var3 = true;
               break;
            }
         }

         if (!var3) {
            return;
         }

         ownSiren(var0, true);
         BlockPos var16 = var0.getBlockPos();

         for (BlockPos var6 : new ArrayList<>(AirRaidSirenBlockEntity.registered(var1))) {
            double var7 = (double)(var6.getX() - var16.getX());
            double var9 = (double)(var6.getY() - var16.getY());
            double var11 = (double)(var6.getZ() - var16.getZ());
            if (!(var7 * var7 + var9 * var9 + var11 * var11 > 36864.0)) {
               BlockEntity var13 = var1.getBlockEntity(var6);
               if (var13 instanceof AirRaidSirenBlockEntity) {
                  AirRaidSirenBlockEntity var14 = (AirRaidSirenBlockEntity)var13;
                  if (!var14.isActive() && !var14.isAllClear()) {
                     var14.sound(true, null);
                  }
               }
            }
         }
      } catch (Throwable var15) {
         var15.printStackTrace();
      }
   }

   public static InteractionResult use(BlockState var0, Level var1, BlockPos var2, Player var3, BlockHitResult var4) {
      try {
         if (var1.isClientSide) {
            ClientHooks.openRadarScreen(var2);
         }

         return InteractionResult.SUCCESS;
      } catch (Throwable var6) {
         return InteractionResult.PASS;
      }
   }

   public static boolean query(IPayloadContext var0, RadarQueryPayload var1) {
      try {
         if (!(var0.player() instanceof ServerPlayer var3)) {
            return false;
         }

         if (var3.level().getBlockEntity(var1.screen()) instanceof RadarBlockEntity var5) {
            List var6 = var5.contacts();
            PacketDistributor.sendToPlayer(
               var3,
               new RadarContactsPayload(var1.screen(), AirSystemConfig.radarRange(), 1, (List<RadarContact>)(var6 == null ? new ArrayList<>() : var6)),
               new CustomPacketPayload[0]
            );
            return true;
         }
      } catch (Throwable var7) {
      }

      return false;
   }

   public static boolean remote(IPayloadContext var0, RemoteActionPayload var1) {
      if (ScreenAlarm.remote(var0, var1)) {
         return true;
      } else {
         try {
            int var2 = var1.action();
            if (var2 < 100 || var2 > 102) {
               return false;
            }

            if (!(var0.player() instanceof ServerPlayer var4)) {
               return true;
            }

            BlockPos var5 = var1.target();
            Level var6 = var4.level();
            double var7 = (double)var5.getX() - var4.getX();
            double var9 = (double)var5.getY() - var4.getY();
            double var11 = (double)var5.getZ() - var4.getZ();
            if (var7 * var7 + var9 * var9 + var11 * var11 > 9216.0) {
               return true;
            }

            BlockEntity var13 = var6.getBlockEntity(var5);
            if (var2 == 102) {
               if (var13 instanceof RadarBlockEntity) {
                  toggle(var13, var4);
               } else if (var13 instanceof RadarScreenBlockEntity var26) {
                  boolean var28 = false;

                  for (BlockPos var30 : var26.stations()) {
                     BlockEntity var18 = var6.getBlockEntity(var30);
                     if (var18 instanceof RadarBlockEntity) {
                        toggle(var18, null);
                        var28 = true;
                     }
                  }

                  var4.displayClientMessage(Component.translatable(var28 ? "msg.airwar.radar.auto_toggled" : "msg.airwar.radar.no_stations"), true);
               }

               return true;
            }

            int var14 = 0;
            if (var13 instanceof RadarBlockEntity var15) {
               ownSiren(var15, var2 == 100);
               var14++;
            }

            for (BlockPos var16 : new ArrayList<>(AirRaidSirenBlockEntity.registered(var6))) {
               double var17 = (double)(var16.getX() - var5.getX());
               double var19 = (double)(var16.getY() - var5.getY());
               double var21 = (double)(var16.getZ() - var5.getZ());
               if (!(var17 * var17 + var19 * var19 + var21 * var21 > 36864.0)) {
                  BlockEntity var23 = var6.getBlockEntity(var16);
                  if (var23 instanceof AirRaidSirenBlockEntity) {
                     AirRaidSirenBlockEntity var24 = (AirRaidSirenBlockEntity)var23;
                     if (var2 == 100 && !var24.isActive()) {
                        var24.sound(true, null);
                        var14++;
                     } else if (var2 == 101 && var24.isActive()) {
                        var24.sound(false, null);
                        var14++;
                     }
                  }
               }
            }

            var4.displayClientMessage(Component.translatable(var2 == 100 ? "msg.airwar.radar.alarm_on" : "msg.airwar.radar.alarm_off", var14), true);
         } catch (Throwable var25) {
            var25.printStackTrace();
         }

         return true;
      }
   }

   private static void toggle(BlockEntity var0, ServerPlayer var1) {
      boolean var2;
      if (OFF.containsKey(var0)) {
         OFF.remove(var0);
         var2 = false;
      } else {
         OFF.put(var0, Boolean.TRUE);
         var2 = true;
      }

      if (var1 != null) {
         var1.displayClientMessage(Component.translatable(var2 ? "msg.airwar.radar.auto_off" : "msg.airwar.radar.auto_on"), true);
      }
   }

   public static Button button(int var0, BlockPos var1, int var2, int var3) {
      try {
         int var4 = 100 + var0;
         String var5 = var0 == 0 ? "screen.airwar.radar.alert" : (var0 == 1 ? "screen.airwar.radar.clear" : "screen.airwar.radar.auto");
         int var6 = var2 - 168 + 8;
         int var7 = var3 - 66 + var0 * 21;
         return com.stxmods.airwar.client.ui.FlatButton.flat(
               Component.translatable(var5), var2x -> PacketDistributor.sendToServer(new RemoteActionPayload(var4, var1, ""), new CustomPacketPayload[0])
            )
            .bounds(var6, var7, 152, 19)
            .build();
      } catch (Throwable var8) {
         return null;
      }
   }
}
