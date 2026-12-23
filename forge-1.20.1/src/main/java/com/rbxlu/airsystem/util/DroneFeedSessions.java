/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Holder$Reference
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.RelativeMovement
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  com.rbxlu.airsystem.network.ModNetwork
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import com.rbxlu.airsystem.network.ModNetwork;

public final class DroneFeedSessions {
    private static final int TRACKING_INTERVAL = 10;
    private static final Map<UUID, Session> SESSIONS;
    public static final Map<UUID, Boolean> QUAD;

    public static void open(ServerPlayer serverPlayer, DroneFlight droneFlight) {
        DroneFeedSessions.note(serverPlayer, droneFlight);
        if (SESSIONS.containsKey(serverPlayer.getUUID())) {
            DroneFeedSessions.close(serverPlayer);
        }
        SESSIONS.put(serverPlayer.getUUID(), new Session((ResourceKey<Level>)serverPlayer.level().dimension(), serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot(), serverPlayer.gameMode.getGameModeForPlayer(), droneFlight.id()));
        DroneFeedSessions.SESSIONS.get((Object)serverPlayer.getUUID()).bodyId = OperatorEntity.spawn(serverPlayer).getUUID();
        serverPlayer.setGameMode(GameType.SPECTATOR);
        serverPlayer.connection.teleport(droneFlight.position().x, droneFlight.position().y, droneFlight.position().z, 0.0f, 0.0f, Set.of(RelativeMovement.X_ROT, RelativeMovement.Y_ROT));
        DroneFeedSessions.follow(serverPlayer, droneFlight, SESSIONS.get(serverPlayer.getUUID()));
        ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, new DroneFeedPayload(droneFlight.netId(), true));
    }

    public static void close(ServerPlayer serverPlayer) {
        Session session = SESSIONS.remove(serverPlayer.getUUID());
        if (session == null) {
            return;
        }
        DroneFeedSessions.restore(serverPlayer, session);
        ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, new DroneFeedPayload(-1, false));
    }

    private static void restore(ServerPlayer serverPlayer, Session session) {
        Entity entity;
        ChuikaMod.VIEWING.remove(serverPlayer.getUUID());
        serverPlayer.setGameMode(session.gameType());
        ServerLevel serverLevel = serverPlayer.server.getLevel(session.dimension());
        double d = session.x();
        double d2 = session.y();
        double d3 = session.z();
        float f = -1.0f;
        DamageSource damageSource = null;
        if (serverLevel != null && session.bodyId != null && (entity = serverLevel.getEntity(session.bodyId)) instanceof OperatorEntity) {
            OperatorEntity operatorEntity = (OperatorEntity)entity;
            d = operatorEntity.getX();
            d2 = operatorEntity.getY();
            d3 = operatorEntity.getZ();
            f = operatorEntity.getHealth();
            damageSource = operatorEntity.getLastDamageSource();
            operatorEntity.discard();
        }
        if (serverLevel == null) {
            serverPlayer.teleportTo(session.x(), session.y(), session.z());
            return;
        }
        serverPlayer.teleportTo(serverLevel, d, d2, d3, Set.of(), session.yaw(), session.pitch());
        if (f < 0.0f) {
            return;
        }
        if (!session.gameType().isCreative()) serverPlayer.setHealth(Math.max(f, 0.5f));
        if (f <= 0.0f && !session.gameType().isCreative()) {
            serverPlayer.hurt(damageSource != null ? damageSource : DroneFeedSessions.pick(serverPlayer), Float.MAX_VALUE);
        }
    }

    private static void follow(ServerPlayer serverPlayer, DroneFlight droneFlight, Session session) {
        boolean bl;
        ChunkPos chunkPos = serverPlayer.chunkPosition();
        serverPlayer.absMoveTo(droneFlight.position().x, droneFlight.position().y, droneFlight.position().z, serverPlayer.getYRot(), serverPlayer.getXRot());
        Level level = serverPlayer.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        boolean bl2 = bl = !serverPlayer.chunkPosition().equals((Object)chunkPos);
        if (bl || ++session.lastTrackingUpdate >= 10) {
            session.lastTrackingUpdate = 0;
            serverLevel.getChunkSource().move(serverPlayer);
        }
    }

    public static void tick(MinecraftServer minecraftServer) {
        if (SESSIONS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Session>> iterator = SESSIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Session> entry = iterator.next();
            ServerPlayer serverPlayer = minecraftServer.getPlayerList().getPlayer(entry.getKey());
            if (serverPlayer == null) {
                iterator.remove();
                continue;
            }
            ServerLevel serverLevel = serverPlayer.serverLevel();
            DroneFlight droneFlight = DroneFlightManager.get(serverLevel).byId(entry.getValue().flightId());
            Session held = entry.getValue();
            if (droneFlight == null || !droneFlight.isAlive()) {
                // keep the pilot on the camera for 0.75 s (the static screen, see SignalLost) after the drone is destroyed (not after a landing)
                if (held.last != null && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED
                        && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDING
                        && held.last.state() != com.rbxlu.airsystem.content.drone.DroneState.IDLE && ++held.lostTicks < 15) {
                    continue;
                }
                iterator.remove();
                DroneFeedSessions.restore(serverPlayer, entry.getValue());
                ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, new DroneFeedPayload(-1, false));
                continue;
            }
            held.last = droneFlight;
            held.lostTicks = 0;
            DroneFeedSessions.follow(serverPlayer, droneFlight, held);
        }
    }

    public static void handleLogout(ServerPlayer serverPlayer) {
        Session session = SESSIONS.remove(serverPlayer.getUUID());
        if (session != null) {
            DroneFeedSessions.restore(serverPlayer, session);
        }
    }

    public static void clear() {
        SESSIONS.clear();
    }

    private DroneFeedSessions() {
    }

    static {
        QUAD = new ConcurrentHashMap<UUID, Boolean>();
        SESSIONS = new HashMap<UUID, Session>();
    }

    /** Creative (and spectator) pilots leave behind a body that cannot be hurt. */
   public static boolean isCreative(UUID owner) {
      Session session = owner == null ? null : SESSIONS.get(owner);
      return session != null && (session.gameType == GameType.CREATIVE || session.gameType == GameType.SPECTATOR);
   }

   public static boolean isBody(UUID uUID, UUID uUID2) {
        Session session;
        if (uUID != null && uUID2 != null && (session = SESSIONS.get(uUID)) != null) {
            return uUID2.equals(session.bodyId);
        }
        return false;
    }

    public static void note(ServerPlayer serverPlayer, DroneFlight droneFlight) {
        QUAD.put(serverPlayer.getUUID(), QuadSpec.of(droneFlight.kind()) != null);
    }

    public static DamageSource pick(ServerPlayer serverPlayer) {
        int n = ThreadLocalRandom.current().nextInt(3);
        Boolean bl = QUAD.get(serverPlayer.getUUID());
        String string = n == 0 ? (bl != null && !bl.booleanValue() ? "airwar_uav_kill" : "airwar_drone_kill") : (n == 1 ? "airwar_watermelon" : "airwar_trd");
        ResourceKey resourceKey = ResourceKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)new ResourceLocation((String)"airwar", (String)string));
        Holder.Reference reference = serverPlayer.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(resourceKey);
        return new DamageSource((Holder)reference);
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

        private Session(ResourceKey<Level> resourceKey, double d, double d2, double d3, float f, float f2, GameType gameType, UUID uUID) {
            this.dimension = resourceKey;
            this.x = d;
            this.y = d2;
            this.z = d3;
            this.yaw = f;
            this.pitch = f2;
            this.gameType = gameType;
            this.flightId = uUID;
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

