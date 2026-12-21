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
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.neoforged.fml.ModContainer
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.config.ModConfigEvent$Loading
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.entity.EntityAttributeCreationEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.level.ExplosionEvent$Detonate
 *  net.minecraftforge.event.server.ServerStoppingEvent
 *  net.minecraftforge.event.tick.LevelTickEvent$Post
 *  net.minecraftforge.event.tick.ServerTickEvent$Post
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value="airwar")
public class AirSystem {
    public static final String MODID = "airwar";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"AirSystem");

    public AirSystem() {
        IEventBus iEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (IConfigSpec)AirSystemConfig.SPEC);
        ModSounds.register(iEventBus);
        ModBlocks.register(iEventBus);
        ModBlockEntities.register(iEventBus);
        ModItems.register(iEventBus);
        ModEntities.register(iEventBus);
        ModMenus.register(iEventBus);
        ModCreativeTabs.register(iEventBus);
        ModNetwork.register();
        ChunkForcing.register(iEventBus);
        iEventBus.addListener(AirSystem::onConfigLoad);
        iEventBus.addListener(AirSystem::onEntityAttributes);
        MinecraftForge.EVENT_BUS.addListener(AirSystem::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(AirSystem::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(AirSystem::onServerStopping);
        MinecraftForge.EVENT_BUS.addListener(AirSystem::onPlayerLogout);
        MinecraftForge.EVENT_BUS.addListener(AirSystem::onExplosion);
        MinecraftForge.EVENT_BUS.addListener(RuinedWorld::onChunkLoad);
        MinecraftForge.EVENT_BUS.addListener(AirSystemCommands::register);
        DroneKill.register();
        LOGGER.info("Project AirWar loaded: UAVs and air defence ready");
        Merged.init(iEventBus);
    }

    private static void onEntityAttributes(EntityAttributeCreationEvent entityAttributeCreationEvent) {
        entityAttributeCreationEvent.put((EntityType)ModEntities.OPERATOR.get(), OperatorEntity.attributes().build());
        entityAttributeCreationEvent.put((EntityType)ModEntities.PROXY.get(), com.stxmods.airwar.content.drone.ProxyEntity.attributes().build());
    }

    private static void onConfigLoad(ModConfigEvent.Loading loading) {
        if (loading.getConfig().getSpec() == AirSystemConfig.SPEC) {
            AirSystemConfig.markLoaded();
        }
    }

    private static void onLevelTick(TickEvent.LevelTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        Level level = post.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            DroneFlightManager.get(serverLevel).tick(serverLevel);
            com.stxmods.airwar.util.VillagerFear.tick(serverLevel);
        }
    }

    private static void onServerTick(TickEvent.ServerTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        ImpactEffects.tick();
        DroneFeedSessions.tick(post.getServer());
        SettlementLife.tick(post.getServer());
    }

    private static void onExplosion(ExplosionEvent.Detonate detonate) {
        Level level = detonate.getLevel();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Vec3 pos = detonate.getExplosion().getPosition();
        double d = 8.0;
        AABB aABB = new AABB(pos, pos).inflate(d);
        for (DroneFlight droneFlight : DroneFlightManager.get(serverLevel).inBox(aABB)) {
            DroneKill.destroy(droneFlight, serverLevel);
        }
    }

    private static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            DroneFeedSessions.handleLogout(serverPlayer);
        }
    }

    private static void onServerStopping(ServerStoppingEvent serverStoppingEvent) {
        ImpactEffects.clear();
        DroneFeedSessions.clear();
        ChunkForcing.clear();
    }
}

