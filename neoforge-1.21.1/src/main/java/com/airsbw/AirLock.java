/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.airsbw;

import com.stxmods.airwar.client.FeedCamFix;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

public class AirLock {
   static final String TAG = "airsbw_proxy";
   static final String TEAM = "airsbw_drone";
   static final Map<UUID, Bee> PROXY = new HashMap<>();
   static final Set<UUID> KNOWN = new HashSet<>();

   static void register() {
      NeoForge.EVENT_BUS.addListener(AirLock::onTick);
      NeoForge.EVENT_BUS.addListener(AirLock::onJoin);
      NeoForge.EVENT_BUS.addListener(AirLock::onStopping);
   }

   private static void onTick(Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         DroneFlightManager var12 = DroneFlightManager.get(var1);
         Scoreboard var3 = var1.getScoreboard();
         HashSet var4 = new HashSet();

         for (DroneFlight var6 : new ArrayList<>(var12.flights())) {
            if (var6.isAlive() && var6.state().isAirborne()) {
               Vec3 var7 = var6.box().getCenter();
               int var8 = (int)Math.floor(var7.x) >> 4;
               int var9 = (int)Math.floor(var7.z) >> 4;
               if (var1.getChunkSource().getChunkNow(var8, var9) != null) {
                  UUID var10 = var6.id();
                  Bee var11 = PROXY.get(var10);
                  if (var11 != null && (var11.isRemoved() || var11.level() != var1)) {
                     forget(var3, var11);
                     PROXY.remove(var10);
                     var11 = null;
                  }

                  if (var11 == null || !var11.isDeadOrDying() && !(var11.getHealth() < var11.getMaxHealth())) {
                     if (var11 == null) {
                        var11 = spawn(var1, var3, var6, var7);
                        if (var11 == null) {
                           continue;
                        }

                        PROXY.put(var10, var11);
                     }

                     var4.add(var10);
                     AirLockPlace.place(var11, var7, var6.velocity(), var6.box());
                     var11.setDeltaMovement(var6.velocity());
                  } else if (!FeedCamFix.heal(var11)) {
                     forget(var3, var11);
                     PROXY.remove(var10);
                     var11.discard();
                  }
               }
            }
         }

         Iterator var13 = PROXY.entrySet().iterator();

         while (var13.hasNext()) {
            Entry var14 = (Entry)var13.next();
            Bee var15 = (Bee)var14.getValue();
            if (var15.level() == var1 && !var4.contains(var14.getKey())) {
               forget(var3, var15);
               var15.discard();
               var13.remove();
            }
         }
      }
   }

   private static Bee spawn(ServerLevel var0, Scoreboard var1, DroneFlight var2, Vec3 var3) {
      if (EntityType.BEE.create(var0) instanceof Bee var5) {
         var5.setNoAi(true);
         var5.setNoGravity(true);
         var5.setInvisible(true);
         var5.setSilent(true);
         var5.setPersistenceRequired();
         var5.noPhysics = true;
         var5.addTag("airsbw_proxy");
         AirLockPlace.place(var5, var3, var2.velocity(), var2.box());
         String var6 = "airsbw_drone";
         UUID var7 = var2.operator();
         if (var7 != null) {
            ServerPlayer var8 = var0.getServer().getPlayerList().getPlayer(var7);
            if (var8 != null && var8.getTeam() != null) {
               var6 = var8.getTeam().getName();
            }
         }

         PlayerTeam var9 = var1.getPlayerTeam(var6);
         if (var9 == null) {
            var9 = var1.addPlayerTeam(var6);
         }

         KNOWN.add(var5.getUUID());
         if (!var0.addFreshEntity(var5)) {
            KNOWN.remove(var5.getUUID());
            return null;
         } else {
            var1.addPlayerToTeam(var5.getScoreboardName(), var9);
            return var5;
         }
      } else {
         return null;
      }
   }

   private static void forget(Scoreboard var0, Entity var1) {
      KNOWN.remove(var1.getUUID());
      String var2 = var1.getScoreboardName();
      PlayerTeam var3 = var0.getPlayersTeam(var2);
      if (var3 != null) {
         var0.removePlayerFromTeam(var2, var3);
      }
   }

   private static void onJoin(EntityJoinLevelEvent var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         Entity var6 = var0.getEntity();
         if (var6.getTags().contains("airsbw_proxy") && !KNOWN.contains(var6.getUUID())) {
            Scoreboard var3 = var1.getScoreboard();
            String var4 = var6.getScoreboardName();
            PlayerTeam var5 = var3.getPlayersTeam(var4);
            if (var5 != null) {
               var3.removePlayerFromTeam(var4, var5);
            }

            var0.setCanceled(true);
         }
      }
   }

   private static void onStopping(ServerStoppingEvent var0) {
      for (Bee var2 : PROXY.values()) {
         var2.discard();
      }

      PROXY.clear();
      KNOWN.clear();
   }
}
