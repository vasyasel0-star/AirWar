/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.util;

import com.stxmods.airwar.chuika.ChuikaMod;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.stxmods.airwar.content.drone.OperatorEntity;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.network.payload.DroneFeedPayload;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DroneFeedSessions {
   private static final int TRACKING_INTERVAL = 10;
   private static final Map<UUID, DroneFeedSessions.Session> SESSIONS = new HashMap<>();
   public static final Map<UUID, Boolean> QUAD = new ConcurrentHashMap<>();

   public static void open(ServerPlayer var0, DroneFlight var1) {
      note(var0, var1);
      if (SESSIONS.containsKey(var0.getUUID())) {
         close(var0);
      }

      SESSIONS.put(
         var0.getUUID(),
         new DroneFeedSessions.Session(
            var0.level().dimension(), var0.getX(), var0.getY(), var0.getZ(), var0.getYRot(), var0.getXRot(), var0.gameMode.getGameModeForPlayer(), var1.id()
         )
      );
      SESSIONS.get(var0.getUUID()).bodyId = OperatorEntity.spawn(var0).getUUID();
      var0.setGameMode(GameType.SPECTATOR);
      var0.connection.teleport(var1.position().x, var1.position().y, var1.position().z, 0.0F, 0.0F, Set.of(RelativeMovement.X_ROT, RelativeMovement.Y_ROT));
      follow(var0, var1, SESSIONS.get(var0.getUUID()));
      PacketDistributor.sendToPlayer(var0, new DroneFeedPayload(var1.netId(), true), new CustomPacketPayload[0]);
   }

   public static void close(ServerPlayer var0) {
      DroneFeedSessions.Session var1 = SESSIONS.remove(var0.getUUID());
      if (var1 != null) {
         restore(var0, var1);
         PacketDistributor.sendToPlayer(var0, new DroneFeedPayload(-1, false), new CustomPacketPayload[0]);
      }
   }

   private static void restore(ServerPlayer var0, DroneFeedSessions.Session var1) {
      ChuikaMod.VIEWING.remove(var0.getUUID());
      var0.setGameMode(var1.gameType());
      ServerLevel var2 = var0.server.getLevel(var1.dimension());
      double var3 = var1.x();
      double var5 = var1.y();
      double var7 = var1.z();
      float var9 = -1.0F;
      DamageSource var10 = null;
      if (var2 != null && var1.bodyId != null && var2.getEntity(var1.bodyId) instanceof OperatorEntity var11) {
         var3 = var11.getX();
         var5 = var11.getY();
         var7 = var11.getZ();
         var9 = var11.getHealth();
         var10 = var11.getLastDamageSource();
         var11.discard();
      }

      if (var2 == null) {
         var0.teleportTo(var1.x(), var1.y(), var1.z());
      } else {
         var0.teleportTo(var2, var3, var5, var7, Set.of(), var1.yaw(), var1.pitch());
         if (!(var9 < 0.0F) && var1.gameType().isCreative() == false) {
            var0.setHealth(Math.max(var9, 0.5F));
            if (var9 <= 0.0F) {
               var0.hurt(var10 != null ? var10 : pick(var0), Float.MAX_VALUE);
            }
         }
      }
   }

   private static void follow(ServerPlayer var0, DroneFlight var1, DroneFeedSessions.Session var2) {
      ChunkPos var3 = var0.chunkPosition();
      var0.absMoveTo(var1.position().x, var1.position().y, var1.position().z, var0.getYRot(), var0.getXRot());
      if (var0.level() instanceof ServerLevel var4) {
         boolean var6 = !var0.chunkPosition().equals(var3);
         if (var6 || ++var2.lastTrackingUpdate >= 10) {
            var2.lastTrackingUpdate = 0;
            var4.getChunkSource().move(var0);
         }
      }
   }

   public static void tick(MinecraftServer var0) {
      if (!SESSIONS.isEmpty()) {
         Iterator var1 = SESSIONS.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            ServerPlayer var3 = var0.getPlayerList().getPlayer((UUID)var2.getKey());
            if (var3 == null) {
               var1.remove();
            } else {
               ServerLevel var4 = var3.serverLevel();
               DroneFlight var5 = DroneFlightManager.get(var4).byId(((DroneFeedSessions.Session)var2.getValue()).flightId());
               Session held = (Session)(Object)var2.getValue();
               if (var5 != null && var5.isAlive()) {
                  held.last = var5;
                  held.lostTicks = 0;
                  follow(var3, var5, held);
               } else if (held.last != null && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED
                     && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDING
                     && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.IDLE && ++held.lostTicks < 30) {
                  continue;
               } else {
                  var1.remove();
                  restore(var3, (DroneFeedSessions.Session)var2.getValue());
                  PacketDistributor.sendToPlayer(var3, new DroneFeedPayload(-1, false), new CustomPacketPayload[0]);
               }
            }
         }
      }
   }

   public static void handleLogout(ServerPlayer var0) {
      DroneFeedSessions.Session var1 = SESSIONS.remove(var0.getUUID());
      if (var1 != null) {
         restore(var0, var1);
      }
   }

   public static void clear() {
      SESSIONS.clear();
   }

   private DroneFeedSessions() {
   }

   /** Creative (and spectator) pilots leave behind a body that cannot be hurt. */
   public static boolean isCreative(UUID owner) {
      Session session = owner == null ? null : SESSIONS.get(owner);
      return session != null && (session.gameType == GameType.CREATIVE || session.gameType == GameType.SPECTATOR);
   }

   public static boolean isBody(UUID var0, UUID var1) {
      if (var0 != null && var1 != null) {
         DroneFeedSessions.Session var2 = SESSIONS.get(var0);
         if (var2 != null) {
            return var1.equals(var2.bodyId);
         }
      }

      return false;
   }

   public static void note(ServerPlayer var0, DroneFlight var1) {
      QUAD.put(var0.getUUID(), QuadSpec.of(var1.kind()) != null);
   }

   public static DamageSource pick(ServerPlayer var0) {
      int var1 = ThreadLocalRandom.current().nextInt(3);
      Boolean var2 = QUAD.get(var0.getUUID());
      String var3 = var1 == 0 ? (var2 != null && !var2 ? "airwar_uav_kill" : "airwar_drone_kill") : (var1 == 1 ? "airwar_watermelon" : "airwar_trd");
      ResourceKey var4 = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("airwar", var3));
      Reference var5 = var0.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(var4);
      return new DamageSource(var5);
   }

   private static final class Session {
      private final ResourceKey<Level> dimension;
      private final double x;
      private final double y;
      private final double z;
      private final float yaw;
      private final float pitch;
      private final GameType gameType;
      private final UUID flightId;
      private UUID bodyId;
      private int lastTrackingUpdate;
      private DroneFlight last;
      private int lostTicks;

      private Session(ResourceKey<Level> var1, double var2, double var4, double var6, float var8, float var9, GameType var10, UUID var11) {
         this.dimension = var1;
         this.x = var2;
         this.y = var4;
         this.z = var6;
         this.yaw = var8;
         this.pitch = var9;
         this.gameType = var10;
         this.flightId = var11;
      }

      private ResourceKey<Level> dimension() {
         return this.dimension;
      }

      private double x() {
         return this.x;
      }

      private double y() {
         return this.y;
      }

      private double z() {
         return this.z;
      }

      private float yaw() {
         return this.yaw;
      }

      private float pitch() {
         return this.pitch;
      }

      private GameType gameType() {
         return this.gameType;
      }

      private UUID flightId() {
         return this.flightId;
      }
   }
}
