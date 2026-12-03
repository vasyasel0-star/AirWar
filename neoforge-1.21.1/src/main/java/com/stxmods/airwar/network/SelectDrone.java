/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.network;

import com.rbxlu.airsystem.network.ServerPayloadHandler;

import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class SelectDrone {
   static DataComponentType lf() {
      return (DataComponentType)ModDataComponents.LINKED_FLIGHT.get();
   }

   static DataComponentType gf() {
      return (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get();
   }

   static DataComponentType ld() {
      return (DataComponentType)ModDataComponents.LINKED_DRONE.get();
   }

   static DataComponentType gp() {
      return (DataComponentType)ModDataComponents.GROUP_PADS.get();
   }

   static boolean aliveF(DroneFlightManager var0, UUID var1) {
      DroneFlight var2 = var0.byId(var1);
      return var2 != null && var2.isAlive();
   }

   static boolean pad(ServerLevel var0, BlockPos var1) {
      return var0.getBlockEntity(var1) instanceof DroneBlockEntity;
   }

   static ItemStack held(ServerPlayer var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (!(var1.getItem() instanceof RemoteControlItem)) {
         var1 = var0.getOffhandItem();
      }

      return !var1.isEmpty() && var1.getItem() instanceof RemoteControlItem ? var1 : null;
   }

   static void addPad(ItemStack var0, BlockPos var1) {
      ArrayList var2 = new ArrayList((List)var0.getOrDefault(gp(), List.of()));
      if (!var2.contains(var1)) {
         var2.add(var1);
      }

      var0.set(gp(), List.copyOf(var2));
   }

   static void delPad(ItemStack var0, BlockPos var1) {
      ArrayList var2 = new ArrayList((List)var0.getOrDefault(gp(), List.of()));
      var2.remove(var1);
      if (var2.isEmpty()) {
         var0.remove(gp());
      } else {
         var0.set(gp(), List.copyOf(var2));
      }
   }

   static void addFlight(ItemStack var0, UUID var1) {
      ArrayList var2 = new ArrayList((List)var0.getOrDefault(gf(), List.of()));
      if (!var2.contains(var1)) {
         var2.add(var1);
      }

      var0.set(gf(), List.copyOf(var2));
   }

   public static void onLink(ItemStack var0, BlockPos var1) {
      BlockPos var2 = (BlockPos)var0.get(ld());
      if (var2 != null && !var2.equals(var1)) {
         addPad(var0, var2);
      }

      delPad(var0, var1);
   }

   public static Object noop(ItemStack var0, Object var1) {
      return null;
   }

   static void prune(ServerPlayer var0, ItemStack var1) {
      ServerLevel var2 = var0.serverLevel();
      DroneFlightManager var3 = DroneFlightManager.get(var2);
      UUID var4 = (UUID)var1.get(lf());
      if (var4 != null && !aliveF(var3, var4)) {
         var1.remove(lf());
         var4 = null;
      }

      List<UUID> var5 = (List<UUID>)var1.getOrDefault(gf(), List.of());
      ArrayList<UUID> var6 = new ArrayList<>();

      for (UUID var8 : var5) {
         if (aliveF(var3, var8)) {
            var6.add(var8);
         }
      }

      if (var6.size() != var5.size()) {
         if (var6.isEmpty()) {
            var1.remove(gf());
         } else {
            var1.set(gf(), List.copyOf(var6));
         }
      }

      BlockPos var18 = (BlockPos)var1.get(ld());
      if (var18 != null && !pad(var2, var18)) {
         var1.remove(ld());
      }

      List<BlockPos> var19 = (List<BlockPos>)var1.getOrDefault(gp(), List.of());
      ArrayList<BlockPos> var9 = new ArrayList<>();

      for (BlockPos var11 : var19) {
         if (pad(var2, var11)) {
            var9.add(var11);
         }
      }

      if (var9.size() != var19.size()) {
         if (var9.isEmpty()) {
            var1.remove(gp());
         } else {
            var1.set(gp(), List.copyOf(var9));
         }
      }

      CustomData var20 = (CustomData)var1.get(DataComponents.CUSTOM_DATA);
      CompoundTag var21 = var20 == null ? new CompoundTag() : var20.copyTag();
      boolean var12 = false;
      ArrayList<UUID> var13 = new ArrayList<>(var6);
      if (var4 != null && !var13.contains(var4)) {
         var13.add(var4);
      }

      for (UUID var15 : var13) {
         String var16 = "air_" + var15;
         DroneFlight var17 = var3.byId(var15);
         if (var17 != null && !var21.contains(var16)) {
            var21.putString(var16, var17.kind().getTranslationKey());
            var12 = true;
         }
      }

      if (var12) {
         var1.set(DataComponents.CUSTOM_DATA, CustomData.of(var21));
      }
   }

   public static void run(ServerPlayer var0, String var1) {
      ItemStack var2 = held(var0);
      if (var2 != null) {
         prune(var0, var2);
         if (var1 != null && var1.length() >= 2) {
            char var3 = var1.charAt(0);
            String var4 = var1.substring(1);
            ServerLevel var5 = var0.serverLevel();
            DroneFlightManager var6 = DroneFlightManager.get(var5);

            try {
               if (var3 == 'F') {
                  UUID var7 = UUID.fromString(var4);
                  if (aliveF(var6, var7)) {
                     BlockPos var8 = (BlockPos)var2.get(ld());
                     if (var8 != null) {
                        addPad(var2, var8);
                        var2.remove(ld());
                     }

                     UUID var9 = (UUID)var2.get(lf());
                     if (var9 != null && !var9.equals(var7)) {
                        addFlight(var2, var9);
                     }

                     var2.set(lf(), var7);
                     var0.displayClientMessage(Component.translatable("msg.airwar.select.flying"), true);
                  }
               } else if (var3 == 'P') {
                  String[] var12 = var4.split(" ");
                  BlockPos var13 = new BlockPos(Integer.parseInt(var12[0]), Integer.parseInt(var12[1]), Integer.parseInt(var12[2]));
                  if (pad(var5, var13)) {
                     BlockPos var14 = (BlockPos)var2.get(ld());
                     if (var14 != null && !var14.equals(var13)) {
                        addPad(var2, var14);
                     }

                     delPad(var2, var13);
                     UUID var10 = (UUID)var2.get(lf());
                     if (var10 != null) {
                        if (aliveF(var6, var10)) {
                           addFlight(var2, var10);
                        }

                        var2.remove(lf());
                     }

                     var2.set(ld(), var13);
                     var0.displayClientMessage(Component.translatable("msg.airwar.select.pad", var12[0] + " " + var12[1] + " " + var12[2]), true);
                  }
               }
            } catch (Exception var11) {
            }
         }
      }
   }

   public static void launch(ServerPlayer var0) {
      ItemStack var1 = held(var0);
      if (var1 == null) {
         ServerPayloadHandler.launch(var0);
      } else {
         prune(var0, var1);
         UUID var2 = (UUID)var1.get(lf());
         BlockPos var3 = (BlockPos)var1.get(ld());
         if (var2 == null && var3 != null) {
            Object var4 = var1.get(gf());
            Object var5 = var1.get(gp());
            var1.remove(gf());
            var1.remove(gp());
            ServerPayloadHandler.launch(var0);
            UUID var6 = (UUID)var1.get(lf());
            if (var6 != null) {
               ArrayList var7 = new ArrayList(var4 == null ? List.of() : (List)var4);
               if (!var7.contains(var6)) {
                  var7.add(var6);
               }

               var1.set(gf(), List.copyOf(var7));
               if (var5 != null) {
                  var1.set(gp(), var5);
               }
            } else {
               if (var4 != null) {
                  var1.set(gf(), var4);
               }

               if (var5 != null) {
                  var1.set(gp(), var5);
               }
            }

            prune(var0, var1);
         } else {
            ServerPayloadHandler.launch(var0);
         }
      }
   }
}
