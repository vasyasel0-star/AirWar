/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem;

import com.stxmods.airwar.Merged;

import com.rbxlu.airsystem.command.AirSystemCommands;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.stxmods.airwar.content.drone.OperatorEntity;
import com.rbxlu.airsystem.network.ModNetwork;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModCreativeTabs;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModEntities;
import com.rbxlu.airsystem.registry.ModItems;
import com.stxmods.airwar.registry.ModMenus;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ChunkForcing;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import com.stxmods.airwar.util.DroneKill;
import com.rbxlu.airsystem.util.ImpactEffects;
import com.stxmods.airwar.worldgen.RuinedWorld;
import com.stxmods.airwar.worldgen.SettlementLife;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("airwar")
public class AirSystem {
   public static final String MODID = "airwar";
   public static final Logger LOGGER = LoggerFactory.getLogger("AirSystem");

   public AirSystem(IEventBus var1, ModContainer var2) {
      var2.registerConfig(Type.COMMON, AirSystemConfig.SPEC);
      ModSounds.register(var1);
      ModDataComponents.register(var1);
      ModBlocks.register(var1);
      ModBlockEntities.register(var1);
      ModItems.register(var1);
      ModEntities.register(var1);
      ModMenus.register(var1);
      ModCreativeTabs.register(var1);
      var1.addListener(ModNetwork::register);
      var1.addListener(ChunkForcing::register);
      var1.addListener(AirSystem::onConfigLoad);
      var1.addListener(AirSystem::onEntityAttributes);
      NeoForge.EVENT_BUS.addListener(AirSystem::onLevelTick);
      NeoForge.EVENT_BUS.addListener(AirSystem::onServerTick);
      NeoForge.EVENT_BUS.addListener(AirSystem::onServerStopping);
      NeoForge.EVENT_BUS.addListener(AirSystem::onPlayerLogout);
      NeoForge.EVENT_BUS.addListener(AirSystem::onExplosion);
      NeoForge.EVENT_BUS.addListener(RuinedWorld::onChunkLoad);
      NeoForge.EVENT_BUS.addListener(AirSystemCommands::register);
      DroneKill.register();
      LOGGER.info("Project AirWar loaded: UAVs and air defence ready");
      Merged.init(var1);
   }

   private static void onEntityAttributes(EntityAttributeCreationEvent var0) {
      var0.put((EntityType)ModEntities.OPERATOR.get(), OperatorEntity.attributes().build());
      var0.put((EntityType)ModEntities.PROXY.get(), com.stxmods.airwar.content.drone.ProxyEntity.attributes().build());
   }

   private static void onConfigLoad(Loading var0) {
      if (var0.getConfig().getSpec() == AirSystemConfig.SPEC) {
         AirSystemConfig.markLoaded();
      }
   }

   private static void onLevelTick(Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         DroneFlightManager.get(var1).tick(var1);
         com.stxmods.airwar.util.VillagerFear.tick(var1);
      }
   }

   private static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post var0) {
      ImpactEffects.tick();
      DroneFeedSessions.tick(var0.getServer());
      SettlementLife.tick(var0.getServer());
   }

   private static void onExplosion(Detonate var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         Vec3 var8 = var0.getExplosion().center();
         double var3 = 8.0;
         AABB var5 = new AABB(var8, var8).inflate(var3);

         for (DroneFlight var7 : DroneFlightManager.get(var1).inBox(var5)) {
            DroneKill.destroy(var7, var1);
         }
      }
   }

   private static void onPlayerLogout(PlayerLoggedOutEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         DroneFeedSessions.handleLogout(var1);
      }
   }

   private static void onServerStopping(ServerStoppingEvent var0) {
      ImpactEffects.clear();
      DroneFeedSessions.clear();
      ChunkForcing.clear();
   }
}
