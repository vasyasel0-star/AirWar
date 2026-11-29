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
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlockEntity;
import com.stxmods.airwar.content.assembly.AssemblyBenchBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.registry.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, (String)"airwar");
    public static final RegistryObject<BlockEntityType<AirRaidSirenBlockEntity>> AIR_RAID_SIREN = BLOCK_ENTITIES.register("air_raid_siren", () -> BlockEntityType.Builder.of(AirRaidSirenBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.AIR_RAID_SIREN.get()}).build(null));
    public static final RegistryObject<BlockEntityType<AlarmButtonBlockEntity>> ALARM_BUTTON = BLOCK_ENTITIES.register("alarm_button", () -> BlockEntityType.Builder.of(AlarmButtonBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.ALARM_BUTTON.get()}).build(null));
    public static final RegistryObject<BlockEntityType<DroneBlockEntity>> DRONE = BLOCK_ENTITIES.register("drone", () -> BlockEntityType.Builder.of(DroneBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.DRONE.get()}).build(null));
    public static final RegistryObject<BlockEntityType<RadarBlockEntity>> RADAR = BLOCK_ENTITIES.register("radar", () -> BlockEntityType.Builder.of(RadarBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.RADAR.get()}).build(null));
    public static final RegistryObject<BlockEntityType<RadarScreenBlockEntity>> RADAR_SCREEN = BLOCK_ENTITIES.register("radar_screen", () -> BlockEntityType.Builder.of(RadarScreenBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.RADAR_SCREEN.get()}).build(null));
    public static final RegistryObject<BlockEntityType<AssemblyBenchBlockEntity>> ASSEMBLY_BENCH = BLOCK_ENTITIES.register("assembly_bench", () -> BlockEntityType.Builder.of(AssemblyBenchBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.ASSEMBLY_BENCH.get()}).build(null));

    public static void register(IEventBus iEventBus) {
        BLOCK_ENTITIES.register(iEventBus);
    }

    private ModBlockEntities() {
    }
}

