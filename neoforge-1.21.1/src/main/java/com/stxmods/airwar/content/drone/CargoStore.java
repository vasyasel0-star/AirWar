/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;

import com.rbxlu.airsystem.client.ClientDroneStore;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class CargoStore {
   private static final int SIZE = 27;
   private static final String KEY = "AirwarCargo";
   private static final String FLIGHTS = "AirwarCargoFlights";
   private static final Map<DroneBlockEntity, SimpleContainer> BOXES = new WeakHashMap<>();
   private static final Map<UUID, NonNullList<ItemStack>> IN_FLIGHT = new HashMap<>();
   private static final List<CargoStore.Pend> PENDING = new ArrayList<>();
   private static final List<CargoStore.Recent> RECENT = new ArrayList<>();
   private static final Map<DroneFlight, Boolean> AIRBORNE = new WeakHashMap<>();

   private CargoStore() {
   }

   private static void log(String var0) {
      System.out.println("AIRWAR-CARGO " + var0);
   }

   private static int count(List<ItemStack> var0) {
      int var1 = 0;

      for (ItemStack var3 : var0) {
         if (!var3.isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   private static boolean isCargo(DroneBlockEntity var0) {
      return DroneKind.isCargo(var0.getKind());
   }

   private static SimpleContainer box(DroneBlockEntity var0) {
      SimpleContainer var1 = BOXES.get(var0);
      if (var1 == null) {
         var1 = new SimpleContainer(27);
         WeakReference var2 = new WeakReference<>(var0);
         var1.addListener(var1x -> {
            DroneBlockEntity var2x = (DroneBlockEntity)var2.get();
            if (var2x != null) {
               var2x.setChanged();
            }
         });
         BOXES.put(var0, var1);
      }

      return var1;
   }

   private static NonNullList<ItemStack> snapshot(SimpleContainer var0) {
      NonNullList var1 = NonNullList.withSize(27, ItemStack.EMPTY);

      for (int var2 = 0; var2 < 27; var2++) {
         var1.set(var2, var0.getItem(var2));
      }

      return var1;
   }

   public static void saveBE(DroneBlockEntity var0, CompoundTag var1, Provider var2) {
      if (isCargo(var0)) {
         CompoundTag var3 = new CompoundTag();
         ContainerHelper.saveAllItems(var3, snapshot(box(var0)), var2);
         var1.put("AirwarCargo", var3);
      }
   }

   public static void loadBE(DroneBlockEntity var0, CompoundTag var1, Provider var2) {
      if (var1.contains("AirwarCargo")) {
         NonNullList var3 = NonNullList.withSize(27, ItemStack.EMPTY);
         ContainerHelper.loadAllItems(var1.getCompound("AirwarCargo"), var3, var2);
         SimpleContainer var4 = box(var0);

         for (int var5 = 0; var5 < 27; var5++) {
            var4.setItem(var5, (ItemStack)var3.get(var5));
         }
      }
   }

   public static boolean open(Level var0, BlockPos var1, Player var2) {
      if (!(var0.getBlockEntity(var1) instanceof DroneBlockEntity var4)) {
         return false;
      } else if (!isCargo(var4)) {
         return false;
      } else if (!var2.isShiftKeyDown()) {
         return false;
      } else {
         if (!var0.isClientSide()) {
            var2.openMenu(
               new SimpleMenuProvider(
                  (var1x, var2x, var3) -> ChestMenu.threeRows(var1x, var2x, box(var4)), Component.translatable("container.airwar." + var4.getKind().getId())
               )
            );
         }

         return true;
      }
   }

   public static void dropAt(Level var0, BlockPos var1) {
      if (!var0.isClientSide()) {
         if (var0.getBlockEntity(var1) instanceof DroneBlockEntity var3) {
            if (isCargo(var3)) {
               SimpleContainer var4 = box(var3);

               for (int var5 = 0; var5 < 27; var5++) {
                  ItemStack var6 = var4.getItem(var5);
                  if (!var6.isEmpty()) {
                     Containers.dropItemStack(var0, (double)var1.getX() + 0.5, (double)var1.getY() + 0.5, (double)var1.getZ() + 0.5, var6);
                     var4.setItem(var5, ItemStack.EMPTY);
                     var4.setItem(var5, ItemStack.EMPTY);
                  }
               }
            }
         }
      }
   }

   public static void onRemoved(DroneBlockEntity var0) {
      if (isCargo(var0)) {
         Level var1 = var0.getLevel();
         if (var1 != null && !var1.isClientSide()) {
            SimpleContainer var2 = BOXES.get(var0);
            if (var2 != null) {
               boolean var3 = false;

               for (int var4 = 0; var4 < 27; var4++) {
                  if (!var2.getItem(var4).isEmpty()) {
                     var3 = true;
                  }
               }

               if (var3) {
                  long var21 = System.currentTimeMillis();
                  PENDING.removeIf(var2x -> var21 - var2x.t > 5000L);
                  BlockPos var6 = var0.getBlockPos();
                  CargoStore.Pend var7 = new CargoStore.Pend();
                  var7.x = (double)var6.getX() + 0.5;
                  var7.y = (double)var6.getY() + 0.5;
                  var7.z = (double)var6.getZ() + 0.5;
                  var7.t = var21;
                  var7.items = snapshot(var2);
                  var7.owner = var0;
                  RECENT.removeIf(var2x -> var21 - var2x.t > 5000L);
                  CargoStore.Recent var8 = null;
                  double var9 = 64.0;

                  for (CargoStore.Recent var12 : RECENT) {
                     double var13 = var12.x - var7.x;
                     double var15 = var12.y - var7.y;
                     double var17 = var12.z - var7.z;
                     double var19 = var13 * var13 + var15 * var15 + var17 * var17;
                     if (var19 < var9) {
                        var9 = var19;
                        var8 = var12;
                     }
                  }

                  if (var8 != null) {
                     RECENT.remove(var8);
                     IN_FLIGHT.put(var8.id, var7.items);
                     log("removal gave cargo to flight items=" + count(var7.items));
                  } else {
                     log("removal stored PENDING items=" + count(var7.items));
                     PENDING.add(var7);
                  }
               }
            }
         }
      }
   }

   public static void onFlightCreated(DroneFlight var0) {
      if (DroneKind.isCargo(var0.kind())) {
         Vec3 var1 = var0.position();
         log("flight created id=" + var0.id() + " boxes=" + BOXES.size() + " pending=" + PENDING.size());
         double var2 = 4.0;
         Object var4 = null;
         CargoStore.Pend var5 = null;
         long var6 = System.currentTimeMillis();

         for (DroneBlockEntity var9 : new ArrayList<>(BOXES.keySet())) {
            if (isCargo(var9) && !var9.isRemoved()) {
               boolean var10 = false;

               for (CargoStore.Pend var12 : PENDING) {
                  if (var12.owner == var9) {
                     var10 = true;
                  }
               }

               if (!var10) {
                  BlockPos var24 = var9.getBlockPos();
                  double var26 = (double)var24.getX() + 0.5 - var1.x;
                  double var14 = (double)var24.getY() + 0.5 - var1.y;
                  double var16 = (double)var24.getZ() + 0.5 - var1.z;
                  double var18 = var26 * var26 + var14 * var14 + var16 * var16;
                  if (var18 < var2) {
                     var2 = var18;
                     var5 = null;
                  }
               }
            }
         }

         double var21 = 64.0;

         for (CargoStore.Pend var25 : PENDING) {
            if (var6 - var25.t <= 5000L) {
               double var27 = var25.x - var1.x;
               double var28 = var25.y - var1.y;
               double var29 = var25.z - var1.z;
               double var30 = var27 * var27 + var28 * var28 + var29 * var29;
               if (var30 < var21) {
                  var21 = var30;
                  var5 = var25;
               }
            }
         }

         if (var5 != null) {
            var4 = null;
         }

         if (var5 != null) {
            PENDING.remove(var5);
            IN_FLIGHT.put(var0.id(), var5.items);
            log("took cargo from PENDING items=" + count(var5.items));
         } else {
            log("no box near, waiting for removal");
            RECENT.removeIf(var2x -> var6 - var2x.t > 5000L);
            CargoStore.Recent var23 = new CargoStore.Recent();
            var23.id = var0.id();
            var23.x = var1.x;
            var23.y = var1.y;
            var23.z = var1.z;
            var23.t = var6;
            RECENT.add(var23);
         }
      }
   }

   public static void onLanded(DroneFlight var0, DroneBlockEntity var1) {
      NonNullList var2 = IN_FLIGHT.remove(var0.id());
      log("landed id=" + var0.id() + " list=" + (var2 == null ? "null" : count(var2)) + " isCargo=" + isCargo(var1));
      if (var2 != null && isCargo(var1)) {
         SimpleContainer var3 = box(var1);

         for (int var4 = 0; var4 < 27; var4++) {
            var3.setItem(var4, (ItemStack)var2.get(var4));
         }
      }
   }

   public static void saveFlights(CompoundTag var0, Provider var1) {
      if (!IN_FLIGHT.isEmpty()) {
         ListTag var2 = new ListTag();
         ListTag var3 = var2;

         for (Entry var5 : IN_FLIGHT.entrySet()) {
            CompoundTag var6 = new CompoundTag();
            var6.putUUID("id", (UUID)var5.getKey());
            var6.put("items", ContainerHelper.saveAllItems(new CompoundTag(), (NonNullList)var5.getValue(), var1));
            var3.add(var6);
         }

         var0.put("AirwarCargoFlights", var2);
      }
   }

   public static void loadFlights(CompoundTag var0, Provider var1) {
      if (var0.contains("AirwarCargoFlights")) {
         ListTag var2 = var0.getList("AirwarCargoFlights", 10);

         for (int var3 = 0; var3 < var2.size(); var3++) {
            CompoundTag var4 = var2.getCompound(var3);
            NonNullList var5 = NonNullList.withSize(27, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(var4.getCompound("items"), var5, var1);
            IN_FLIGHT.putIfAbsent(var4.getUUID("id"), var5);
         }
      }
   }

   public static boolean autoLand(DroneFlight var0, ServerLevel var1) {
      if (DroneKind.isCargo(var0.kind()) && !var0.manual() && !var0.recovering() && var0.hasTarget()) {
         var0.setHome(var0.target());
         var0.setState(DroneState.LANDING);
         return true;
      } else {
         return false;
      }
   }

    public static boolean dropOne(DroneFlight flight, ServerLevel level) {
        NonNullList<ItemStack> items = IN_FLIGHT.get(flight.id());
        if (items == null) {
            return false;
        }
        for (ItemStack stack : items) {
            if (stack.isEmpty()) {
                continue;
            }
            Vec3 pos = flight.position();
            net.minecraft.world.entity.item.ItemEntity entity = new net.minecraft.world.entity.item.ItemEntity(level, pos.x, pos.y - 0.9, pos.z, stack.split(1));
            entity.setDeltaMovement(flight.velocity().x * 0.5, -0.05, flight.velocity().z * 0.5);
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
            return true;
        }
        return false;
    }

    public static boolean dropCommand(DroneFlight flight, net.minecraft.server.level.ServerPlayer player) {
        if (flight.kind() != DroneKind.BABA_YAGA) {
            return false;
        }
        if (!flight.state().isAirborne()) {
            player.displayClientMessage(Component.translatable("message.airwar.drone.drop_ground"), true);
            return true;
        }
        NonNullList<ItemStack> items = IN_FLIGHT.get(flight.id());
        int dropped = 0;
        if (items != null) {
            ServerLevel level = player.serverLevel();
            Vec3 pos = flight.position();
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = items.get(i);
                if (stack.isEmpty()) {
                    continue;
                }
                dropped++;
                net.minecraft.world.entity.item.ItemEntity entity = new net.minecraft.world.entity.item.ItemEntity(level, pos.x, pos.y - 0.9, pos.z, stack.copy());
                entity.setDeltaMovement(flight.velocity().x * 0.5 + (level.random.nextDouble() - 0.5) * 0.06, -0.05, flight.velocity().z * 0.5 + (level.random.nextDouble() - 0.5) * 0.06);
                entity.setDefaultPickUpDelay();
                level.addFreshEntity(entity);
                items.set(i, ItemStack.EMPTY);
            }
        }
        player.displayClientMessage(Component.translatable(dropped > 0 ? "message.airwar.drone.dropped" : "message.airwar.drone.drop_empty"), true);
        return true;
    }


   public static String alias(String var0) {
      return ("CARGO".equals(var0) || "BABA_YAGA".equals(var0)) ? "FPV_SCOUT" : var0;
   }

   public static String feedKey(String var0, ClientDroneStore.ClientDrone var1) {
      return var1 != null && DroneKind.isCargo(var1.kind()) && var1.state() == DroneState.LANDING ? "screen.airwar.feed.landing" : var0;
   }

   public static boolean relaxedTouch(DroneFlight var0, ServerLevel var1) {
      try {
         if (DroneKind.isCargo(var0.kind()) && var0.manual()) {
            if (var0.throttle() > 0.6F) {
               return false;
            } else {
               Vec3 var2 = var0.velocity();
               Vec3 var3 = var0.position();
               if (var2 != null && var3 != null) {
                  double var4 = Math.sqrt(var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
                  if (!(var2.y < -0.6) && !(var4 > 0.9)) {
                     BlockPos var6 = BlockPos.containing(var3.x, var3.y + 0.05, var3.z);
                     if (!var1.getBlockState(var6.below()).isSolid()) {
                        return false;
                     } else {
                        var0.touchDown(var1, var6);
                        return true;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      } catch (Throwable var7) {
         return false;
      }
   }

   public static boolean groundCheck(DroneFlight var0, ServerLevel var1) {
      try {
         if (DroneKind.isCargo(var0.kind()) && var0.manual()) {
            Vec3 var2 = var0.velocity();
            Vec3 var3 = var0.position();
            if (var2 != null && var3 != null) {
               if (!var1.getBlockState(BlockPos.containing(var3.x, var3.y - 1.5, var3.z)).isSolid()) {
                  AIRBORNE.put(var0, Boolean.TRUE);
               }

               if (AIRBORNE.get(var0) == null) {
                  return false;
               } else {
                  double var4 = Math.sqrt(var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
                  if (!(var4 > 0.4) && !(var2.y > 0.08)) {
                     if (!var1.getBlockState(BlockPos.containing(var3.x, var3.y - 0.3, var3.z)).isSolid()) {
                        return false;
                     } else {
                        AIRBORNE.remove(var0);
                        var0.touchDown(var1, BlockPos.containing(var3.x, var3.y + 0.05, var3.z));
                        return true;
                     }
                  } else {
                     return false;
                  }
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } catch (Throwable var6) {
         return false;
      }
   }

   private static final class Pend {
      double x;
      double y;
      double z;
      long t;
      NonNullList<ItemStack> items;
      DroneBlockEntity owner;
   }

   private static final class Recent {
      UUID id;
      double x;
      double y;
      double z;
      long t;
   }
}
