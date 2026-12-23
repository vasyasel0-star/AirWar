/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import com.stxmods.airwar.content.drone.CargoStore;

import com.rbxlu.airsystem.network.payload.DroneRemovePayload;
import com.rbxlu.airsystem.network.payload.DroneSyncPayload;
import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ChunkForcing;
import com.stxmods.airwar.util.DroneKill;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class DroneFlightManager extends SavedData {
   private static final String NAME = "airwar_flights";
   private static final double PROJECTILE_WATCH = 160.0;
   private static final int SYNC_INTERVAL = 2;
   private final Map<UUID, DroneFlight> flights = new HashMap<>();
   private int syncCounter;
   private final List<Munition> munitions = new ArrayList<>();
   private int nextNetId = 1;

   public static Factory<DroneFlightManager> factory() {
      return new Factory<>(DroneFlightManager::new, DroneFlightManager::load, null);
   }

   public static DroneFlightManager get(ServerLevel var0) {
      return (DroneFlightManager)var0.getDataStorage().computeIfAbsent(factory(), "airwar_flights");
   }

    public int countOf(UUID player) {
        int count = 0;
        for (DroneFlight flight : this.flights.values()) {
            if (player.equals(flight.operator())) {
                ++count;
            }
        }
        return count;
    }

   public Collection<DroneFlight> flights() {
      return this.flights.values();
   }

   @Nullable
   public DroneFlight byId(UUID var1) {
      return this.flights.get(var1);
   }

   @Nullable
   public DroneFlight byNetId(int var1) {
      for (DroneFlight var3 : this.flights.values()) {
         if (var3.netId() == var1) {
            return var3;
         }
      }

      return null;
   }

   @Nullable
   public DroneFlight nearestAirborne(Vec3 var1, double var2) {
      DroneFlight var4 = null;
      double var5 = var2 * var2;

      for (DroneFlight var8 : this.flights.values()) {
         if (var8.state().isAirborne()) {
            double var9 = var8.position().distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   public static boolean isFriendly(DroneFlight var0, Vec3 var1, double var2) {
      return var2 > 0.0 && var0.hasHome() && var0.home().distToCenterSqr(var1) <= var2 * var2;
   }


   public List<DroneFlight> inBox(AABB var1) {
      ArrayList var2 = new ArrayList();

      for (DroneFlight var4 : this.flights.values()) {
         if (var1.intersects(var4.box())) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public DroneFlight launch(ServerLevel var1, DroneKind var2, Vec3 var3, float var4, BlockPos var5, @Nullable ServerPlayer var6) {
      return this.launch(var1, var2, var3, var4, var5, BlockPos.containing(var3), var6);
   }

   public DroneFlight launch(ServerLevel var1, DroneKind var2, Vec3 var3, float var4, BlockPos var5, BlockPos var6, @Nullable ServerPlayer var7) {
      DroneFlight var8 = new DroneFlight(UUID.randomUUID(), this.nextNetId++, var2, var3, var4);
      var8.setTarget(var5);
      var8.setHome(var6);
      if (var7 != null) {
         var8.setOperator(var7.getUUID());
      }

      this.flights.put(var8.id(), var8);
      this.setDirty();
      return var8;
   }

   public void tick(ServerLevel var1) {
      if (!this.flights.isEmpty() || !this.munitions.isEmpty()) {
         ArrayList var2 = null;
         Iterator var3 = this.flights.values().iterator();

         while (var3.hasNext()) {
            DroneFlight var4 = (DroneFlight)var3.next();
            ChunkForcing.follow(var1, var4.id(), var4.position().x, var4.position().z, var4.velocity().x, var4.velocity().z);
            this.checkProjectiles(var1, var4);
            if (var4.tick(var1, this)) {
               ChunkForcing.release(var1, var4.id());
               if (var4.state() == DroneState.LANDED) {
                  this.rebindRemote(var1, var4);
                  this.sendLanded(var1, var4);
               }

               if (var2 == null) {
                  var2 = new ArrayList();
               }

               var2.add(var4.netId());
               var3.remove();
            }
         }

         Iterator var6 = this.munitions.iterator();

         while (var6.hasNext()) {
            Munition var5 = (Munition)var6.next();
            if (var5.tick(var1)) {
               if (var2 == null) {
                  var2 = new ArrayList();
               }

               var2.add(var5.netId());
               var6.remove();
            }
         }

         if (var2 != null) {
            this.broadcast(var1, new DroneRemovePayload(var2));
         }

         this.sync(var1);
         this.setDirty();
      }
   }

   private void rebindRemote(ServerLevel var1, DroneFlight var2) {
      if (var2.operator() != null) {
         ServerPlayer var3 = var1.getServer().getPlayerList().getPlayer(var2.operator());
         if (var3 != null) {
            BlockPos var4 = BlockPos.containing(var2.position());

            for (ItemStack var6 : var3.getInventory().items) {
               UUID var7 = (UUID)var6.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
               if (var7 != null && var7.equals(var2.id())) {
                  var6.remove((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
                  var6.set((DataComponentType)ModDataComponents.LINKED_DRONE.get(), var4);
               }
            }

            var3.displayClientMessage(
               Component.translatable("message.airwar.drone.landed", new Object[]{var4.getX(), var4.getY(), var4.getZ()}).withStyle(ChatFormatting.GREEN), true
            );
         }
      }
   }

   public void addMunition(Munition var1) {
      this.munitions.add(var1);
      this.setDirty();
   }

   public int nextNetId() {
      return this.nextNetId++;
   }

   private void checkProjectiles(ServerLevel var1, DroneFlight var2) {
      DroneKill.scan(var1, var2);
   }

   /** Tells clients the drone landed before it is removed, so they do not treat the removal as a lost signal. */
   private void sendLanded(ServerLevel level, DroneFlight flight) {
      double range = AirSystemConfig.syncRange();
      DroneSyncPayload payload = new DroneSyncPayload(
            java.util.List.of(DroneSyncPayload.Snapshot.of(flight)), java.util.List.of());

      for (ServerPlayer player : level.players()) {
         if (player.getUUID().equals(flight.operator()) || player.position().distanceToSqr(flight.position()) <= range * range) {
            PacketDistributor.sendToPlayer(player, payload, new CustomPacketPayload[0]);
         }
      }
   }

   private void sync(ServerLevel var1) {
      if (!var1.players().isEmpty()) {
         if (++this.syncCounter % 1 == 0) {
            double var2 = AirSystemConfig.syncRange();
            double var4 = var2 * var2;
            ArrayList<DroneFlight> var6 = new ArrayList<>(this.flights.values());
            ArrayList var7 = new ArrayList(var6.size());

            for (DroneFlight var9 : var6) {
               var7.add(DroneSyncPayload.Snapshot.of(var9));
            }

            ArrayList var17 = new ArrayList(this.munitions.size());

            for (Munition var10 : this.munitions) {
               var17.add(DroneSyncPayload.MunitionSnapshot.of(var10));
            }

            for (ServerPlayer var20 : var1.players()) {
               Vec3 var11 = var20.position();
               UUID var12 = var20.getUUID();
               ArrayList var13 = new ArrayList(var6.size());

               for (int var14 = 0; var14 < var6.size(); var14++) {
                  DroneFlight var15 = (DroneFlight)var6.get(var14);
                  boolean var16 = var12.equals(var15.operator());
                  if (var16 || var11.distanceToSqr(var15.position()) <= var4) {
                     boolean far = !var16 && var11.distanceToSqr(var15.position()) > 9216.0;
                     if (!far || ((var1.getGameTime() + var15.netId()) & 1L) == 0L) {
                        DroneSyncPayload.Snapshot snapshot = (DroneSyncPayload.Snapshot)var7.get(var14);
                        var13.add(far ? snapshot.asHalf() : snapshot);
                     }
                  }
               }

               ArrayList var21 = new ArrayList(this.munitions.size());

               for (int var22 = 0; var22 < this.munitions.size(); var22++) {
                  if (var11.distanceToSqr(this.munitions.get(var22).position()) <= var4) {
                     var21.add((DroneSyncPayload.MunitionSnapshot)var17.get(var22));
                  }
               }

               if (!var13.isEmpty() || !var21.isEmpty()) {
                  PacketDistributor.sendToPlayer(var20, new DroneSyncPayload(var13, var21), new CustomPacketPayload[0]);
               }

               this.sendTelemetry(var20);
            }
         }
      }
   }

   private void sendTelemetry(ServerPlayer var1) {
      if (var1.tickCount % 5 == 0) {
         for (DroneFlight var3 : this.flights.values()) {
            if (var3.operator() != null && var3.operator().equals(var1.getUUID())) {
               PacketDistributor.sendToPlayer(
                  var1,
                  new DroneTelemetryPayload(
                     var3.netId(), var3.target(), var3.fuel(), var3.munitions(), var3.kind().getCoreHits() - var3.coreHits(), 0
                  ),
                  new CustomPacketPayload[0]
               );
            }
         }
      }
   }

   private void broadcast(ServerLevel var1, DroneRemovePayload var2) {
      for (ServerPlayer var4 : var1.players()) {
         PacketDistributor.sendToPlayer(var4, var2, new CustomPacketPayload[0]);
      }
   }

   public int abortAll(ServerLevel var1) {
      int var2 = this.flights.size();
      ArrayList var3 = new ArrayList();

      for (DroneFlight var5 : this.flights.values()) {
         ChunkForcing.release(var1, var5.id());
         var3.add(var5.netId());
      }

      this.flights.clear();

      for (Munition var7 : this.munitions) {
         var3.add(var7.netId());
      }

      this.munitions.clear();
      if (!var3.isEmpty()) {
         this.broadcast(var1, new DroneRemovePayload(var3));
      }

      this.setDirty();
      return var2;
   }

   public void remove(ServerLevel var1, DroneFlight var2) {
      if (this.flights.remove(var2.id()) != null) {
         ChunkForcing.release(var1, var2.id());
         this.broadcast(var1, new DroneRemovePayload(List.of(var2.netId())));
         this.setDirty();
      }
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      CargoStore.saveFlights(var1, var2);
      ListTag var3 = new ListTag();

      for (DroneFlight var5 : this.flights.values()) {
         var3.add(var5.save());
      }

      var1.put("Flights", var3);
      ListTag var7 = new ListTag();

      for (Munition var6 : this.munitions) {
         var7.add(var6.save());
      }

      var1.put("Munitions", var7);
      var1.putInt("NextNetId", this.nextNetId);
      return var1;
   }

   private static DroneFlightManager load(CompoundTag var0, Provider var1) {
      CargoStore.loadFlights(var0, var1);
      DroneFlightManager var2 = new DroneFlightManager();
      var2.nextNetId = Math.max(1, var0.getInt("NextNetId"));
      ListTag var3 = var0.getList("Flights", 10);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         DroneFlight var5 = DroneFlight.load(var3.getCompound(var4), var2.nextNetId++);
         var2.flights.put(var5.id(), var5);
      }

      ListTag var6 = var0.getList("Munitions", 10);

      for (int var7 = 0; var7 < var6.size(); var7++) {
         var2.munitions.add(Munition.load(var6.getCompound(var7), var2.nextNetId++));
      }

      return var2;
   }
}
