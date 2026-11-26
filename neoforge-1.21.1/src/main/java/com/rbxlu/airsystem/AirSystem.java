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
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.fml.ModContainer
 *  net.neoforged.fml.common.Mod
 *  net.neoforged.fml.config.IConfigSpec
 *  net.neoforged.fml.config.ModConfig$Type
 *  net.neoforged.fml.event.config.ModConfigEvent$Loading
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
 *  net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.neoforged.neoforge.event.level.ExplosionEvent$Detonate
 *  net.neoforged.neoforge.event.server.ServerStoppingEvent
 *  net.neoforged.neoforge.event.tick.LevelTickEvent$Post
 *  net.neoforged.neoforge.event.tick.ServerTickEvent$Post
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.rbxlu.airsystem;

import com.rbxlu.airsystem.Merged;
import com.rbxlu.airsystem.command.AirSystemCommands;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.OperatorEntity;
import com.rbxlu.airsystem.network.ModNetwork;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModCreativeTabs;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModEntities;
import com.rbxlu.airsystem.registry.ModItems;
import com.rbxlu.airsystem.registry.ModMenus;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ChunkForcing;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import com.rbxlu.airsystem.util.DroneKill;
import com.rbxlu.airsystem.util.ImpactEffects;
import com.rbxlu.airsystem.worldgen.RuinedWorld;
import com.rbxlu.airsystem.worldgen.SettlementLife;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value="airwar")
public class AirSystem {
    public static final String MODID = "airwar";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"AirSystem");

    public AirSystem(IEventBus iEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, (IConfigSpec)AirSystemConfig.SPEC);
        ModSounds.register(iEventBus);
        ModDataComponents.register(iEventBus);
        ModBlocks.register(iEventBus);
        ModBlockEntities.register(iEventBus);
        ModItems.register(iEventBus);
        ModEntities.register(iEventBus);
        ModMenus.register(iEventBus);
        ModCreativeTabs.register(iEventBus);
        iEventBus.addListener(ModNetwork::register);
        iEventBus.addListener(ChunkForcing::register);
        iEventBus.addListener(AirSystem::onConfigLoad);
        iEventBus.addListener(AirSystem::onEntityAttributes);
        NeoForge.EVENT_BUS.addListener(AirSystem::onLevelTick);
        NeoForge.EVENT_BUS.addListener(AirSystem::onServerTick);
        NeoForge.EVENT_BUS.addListener(AirSystem::onServerStopping);
        NeoForge.EVENT_BUS.addListener(AirSystem::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(AirSystem::onExplosion);
        NeoForge.EVENT_BUS.addListener(RuinedWorld::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(AirSystemCommands::register);
        DroneKill.register();
        LOGGER.info("Project AirWar loaded: UAVs and air defence ready");
        Merged.init(iEventBus);
    }

    private static void onEntityAttributes(EntityAttributeCreationEvent entityAttributeCreationEvent) {
        entityAttributeCreationEvent.put((EntityType)ModEntities.OPERATOR.get(), OperatorEntity.attributes().build());
    }

    private static void onConfigLoad(ModConfigEvent.Loading loading) {
        if (loading.getConfig().getSpec() == AirSystemConfig.SPEC) {
            AirSystemConfig.markLoaded();
        }
    }

    private static void onLevelTick(LevelTickEvent.Post post) {
        Level level = post.getLevel();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            DroneFlightManager.get(serverLevel).tick(serverLevel);
        }
    }

    private static void onServerTick(ServerTickEvent.Post post) {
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
        level = detonate.getExplosion().center();
        double d = 8.0;
        AABB aABB = new AABB((Vec3)level, (Vec3)level).inflate(d);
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

