/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.animal.Bee
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.scores.PlayerTeam
 *  net.minecraft.world.scores.Scoreboard
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
 *  net.neoforged.neoforge.event.server.ServerStoppingEvent
 *  net.neoforged.neoforge.event.tick.LevelTickEvent$Post
 */
package com.airsbw;

import com.airsbw.AirLockPlace;
import com.rbxlu.airsystem.client.FeedCamFix;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public class AirLock {
    static final String TAG = "airsbw_proxy";
    static final String TEAM = "airsbw_drone";
    static final Map<UUID, Bee> PROXY = new HashMap<UUID, Bee>();
    static final Set<UUID> KNOWN = new HashSet<UUID>();

    static void register() {
        NeoForge.EVENT_BUS.addListener(AirLock::onTick);
        NeoForge.EVENT_BUS.addListener(AirLock::onJoin);
        NeoForge.EVENT_BUS.addListener(AirLock::onStopping);
    }

    private static void onTick(LevelTickEvent.Post post) {
        Vec3 vec3;
        Object object = post.getLevel();
        if (!(object instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)object;
        object = DroneFlightManager.get(serverLevel);
        Scoreboard scoreboard = serverLevel.getScoreboard();
        HashSet<UUID> hashSet = new HashSet<UUID>();
        for (DroneFlight object2 : new ArrayList<DroneFlight>(((DroneFlightManager)((Object)object)).flights())) {
            if (!object2.isAlive() || !object2.state().isAirborne()) continue;
            vec3 = object2.box().getCenter();
            int n = (int)Math.floor(vec3.x) >> 4;
            int n2 = (int)Math.floor(vec3.z) >> 4;
            if (serverLevel.getChunkSource().getChunkNow(n, n2) == null) continue;
            UUID uUID = object2.id();
            Bee bee = PROXY.get(uUID);
            if (bee != null && (bee.isRemoved() || bee.level() != serverLevel)) {
                AirLock.forget(scoreboard, (Entity)bee);
                PROXY.remove(uUID);
                bee = null;
            }
            if (bee != null && (bee.isDeadOrDying() || bee.getHealth() < bee.getMaxHealth())) {
                if (FeedCamFix.heal(bee)) continue;
                AirLock.forget(scoreboard, (Entity)bee);
                PROXY.remove(uUID);
                bee.discard();
                continue;
            }
            if (bee == null) {
                bee = AirLock.spawn(serverLevel, scoreboard, object2, vec3);
                if (bee == null) continue;
                PROXY.put(uUID, bee);
            }
            hashSet.add(uUID);
            AirLockPlace.place(bee, vec3, object2.velocity(), object2.box());
            bee.setDeltaMovement(object2.velocity());
        }
        Iterator<Map.Entry<UUID, Bee>> iterator = PROXY.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Bee> entry = iterator.next();
            Bee bee = entry.getValue();
            if (bee.level() != serverLevel || hashSet.contains(entry.getKey())) continue;
            AirLock.forget(scoreboard, (Entity)bee);
            bee.discard();
            iterator.remove();
        }
    }

    private static Bee spawn(ServerLevel serverLevel, Scoreboard scoreboard, DroneFlight droneFlight, Vec3 vec3) {
        PlayerTeam playerTeam;
        Entity entity = EntityType.BEE.create((Level)serverLevel);
        if (!(entity instanceof Bee)) {
            return null;
        }
        Bee bee = (Bee)entity;
        bee.setNoAi(true);
        bee.setNoGravity(true);
        bee.setInvisible(true);
        bee.setSilent(true);
        bee.setPersistenceRequired();
        bee.noPhysics = true;
        bee.addTag(TAG);
        AirLockPlace.place(bee, vec3, droneFlight.velocity(), droneFlight.box());
        String string = TEAM;
        UUID uUID = droneFlight.operator();
        if (uUID != null && (playerTeam = serverLevel.getServer().getPlayerList().getPlayer(uUID)) != null && playerTeam.getTeam() != null) {
            string = playerTeam.getTeam().getName();
        }
        if ((playerTeam = scoreboard.getPlayerTeam(string)) == null) {
            playerTeam = scoreboard.addPlayerTeam(string);
        }
        KNOWN.add(bee.getUUID());
        if (!serverLevel.addFreshEntity((Entity)bee)) {
            KNOWN.remove(bee.getUUID());
            return null;
        }
        scoreboard.addPlayerToTeam(bee.getScoreboardName(), playerTeam);
        return bee;
    }

    private static void forget(Scoreboard scoreboard, Entity entity) {
        KNOWN.remove(entity.getUUID());
        String string = entity.getScoreboardName();
        PlayerTeam playerTeam = scoreboard.getPlayersTeam(string);
        if (playerTeam != null) {
            scoreboard.removePlayerFromTeam(string, playerTeam);
        }
    }

    private static void onJoin(EntityJoinLevelEvent entityJoinLevelEvent) {
        Level level = entityJoinLevelEvent.getLevel();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        level = entityJoinLevelEvent.getEntity();
        if (level.getTags().contains(TAG) && !KNOWN.contains(level.getUUID())) {
            String string;
            Scoreboard scoreboard = serverLevel.getScoreboard();
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(string = level.getScoreboardName());
            if (playerTeam != null) {
                scoreboard.removePlayerFromTeam(string, playerTeam);
            }
            entityJoinLevelEvent.setCanceled(true);
        }
    }

    private static void onStopping(ServerStoppingEvent serverStoppingEvent) {
        for (Bee bee : PROXY.values()) {
            bee.discard();
        }
        PROXY.clear();
        KNOWN.clear();
    }
}

