/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlockEntity;
import com.rbxlu.airsystem.content.assembly.AssemblyBenchBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.registry.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create((Registry)BuiltInRegistries.BLOCK_ENTITY_TYPE, (String)"airwar");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AirRaidSirenBlockEntity>> AIR_RAID_SIREN = BLOCK_ENTITIES.register("air_raid_siren", () -> BlockEntityType.Builder.of(AirRaidSirenBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.AIR_RAID_SIREN.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlarmButtonBlockEntity>> ALARM_BUTTON = BLOCK_ENTITIES.register("alarm_button", () -> BlockEntityType.Builder.of(AlarmButtonBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.ALARM_BUTTON.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DroneBlockEntity>> DRONE = BLOCK_ENTITIES.register("drone", () -> BlockEntityType.Builder.of(DroneBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.DRONE.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarBlockEntity>> RADAR = BLOCK_ENTITIES.register("radar", () -> BlockEntityType.Builder.of(RadarBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.RADAR.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarScreenBlockEntity>> RADAR_SCREEN = BLOCK_ENTITIES.register("radar_screen", () -> BlockEntityType.Builder.of(RadarScreenBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.RADAR_SCREEN.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyBenchBlockEntity>> ASSEMBLY_BENCH = BLOCK_ENTITIES.register("assembly_bench", () -> BlockEntityType.Builder.of(AssemblyBenchBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.ASSEMBLY_BENCH.get()}).build(null));

    public static void register(IEventBus iEventBus) {
        BLOCK_ENTITIES.register(iEventBus);
    }

    private ModBlockEntities() {
    }
}

