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
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlock;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlock;
import com.stxmods.airwar.content.assembly.AssemblyBenchBlock;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.stxmods.airwar.content.drone.LauncherBlock;
import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.rbxlu.airsystem.content.net.NetMountBlock;
import com.rbxlu.airsystem.content.radar.RadarBlock;
import com.rbxlu.airsystem.content.radar.RadarScreenBlock;
import com.stxmods.airwar.registry.NetRoofReg;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, (String)"airwar");
    public static final RegistryObject<AirRaidSirenBlock> AIR_RAID_SIREN = BLOCKS.register("air_raid_siren", () -> new AirRaidSirenBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 6.0f).sound(SoundType.METAL).noOcclusion().lightLevel(blockState -> (Boolean)blockState.getValue((Property)AirRaidSirenBlock.ACTIVE) != false ? 7 : 0)));
    public static final RegistryObject<AlarmButtonBlock> ALARM_BUTTON = BLOCKS.register("alarm_button", () -> new AlarmButtonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion().lightLevel(blockState -> (Boolean)blockState.getValue((Property)AlarmButtonBlock.TRIGGERED) != false ? 10 : 3)));
    public static final RegistryObject<DroneBlock> DRONE = BLOCKS.register("drone", () -> new DroneBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.5f, 3.0f).sound(SoundType.METAL).noOcclusion().isViewBlocking((blockState, blockGetter, blockPos) -> false).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<RadarBlock> RADAR = BLOCKS.register("radar", () -> new RadarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 8.0f).sound(SoundType.METAL).noOcclusion().isViewBlocking((blockState, blockGetter, blockPos) -> false)));
    public static final RegistryObject<RadarScreenBlock> RADAR_SCREEN = BLOCKS.register("radar_screen", () -> new RadarScreenBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion().lightLevel(blockState -> 6)));
    public static final RegistryObject<NetMountBlock> NET_MOUNT = BLOCKS.register("net_mount", () -> new NetMountBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0f, 4.0f).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<DroneNetBlock> DRONE_NET = BLOCKS.register("drone_net", () -> new DroneNetBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.0f, 2.0f).sound(SoundType.WOOL).noOcclusion().isViewBlocking((blockState, blockGetter, blockPos) -> false).isSuffocating((blockState, blockGetter, blockPos) -> false)));
    public static final RegistryObject<AssemblyBenchBlock> ASSEMBLY_BENCH = BLOCKS.register("assembly_bench", () -> new AssemblyBenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final RegistryObject<LauncherBlock> SHAHED_LAUNCHER = BLOCKS.register("shahed_launcher", () -> new LauncherBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion().randomTicks()));
    public static final RegistryObject<com.stxmods.airwar.content.drone.HeavyLauncherBlock> HEAVY_LAUNCHER = BLOCKS.register("heavy_launcher", () -> new com.stxmods.airwar.content.drone.HeavyLauncherBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion().randomTicks()));
    public static final RegistryObject<com.stxmods.airwar.content.drone.LauncherPartBlock> LAUNCHER_PART = BLOCKS.register("launcher_part", () -> new com.stxmods.airwar.content.drone.LauncherPartBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().dynamicShape().noLootTable().isViewBlocking((s, g, p) -> false).isSuffocating((s, g, p) -> false).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));


    public static void register(IEventBus iEventBus) {
        BLOCKS.register(iEventBus);
    }

    private ModBlocks() {
    }

    static {
        NetRoofReg.blocks(BLOCKS);
    }
}

