/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlockEntity;
import com.stxmods.airwar.content.assembly.AssemblyBenchBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, "airwar");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AirRaidSirenBlockEntity>> AIR_RAID_SIREN = BLOCK_ENTITIES.register(
      "air_raid_siren", () -> Builder.of(AirRaidSirenBlockEntity::new, new Block[]{(Block)ModBlocks.AIR_RAID_SIREN.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlarmButtonBlockEntity>> ALARM_BUTTON = BLOCK_ENTITIES.register(
      "alarm_button", () -> Builder.of(AlarmButtonBlockEntity::new, new Block[]{(Block)ModBlocks.ALARM_BUTTON.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DroneBlockEntity>> DRONE = BLOCK_ENTITIES.register(
      "drone", () -> Builder.of(DroneBlockEntity::new, new Block[]{(Block)ModBlocks.DRONE.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarBlockEntity>> RADAR = BLOCK_ENTITIES.register(
      "radar", () -> Builder.of(RadarBlockEntity::new, new Block[]{(Block)ModBlocks.RADAR.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarScreenBlockEntity>> RADAR_SCREEN = BLOCK_ENTITIES.register(
      "radar_screen", () -> Builder.of(RadarScreenBlockEntity::new, new Block[]{(Block)ModBlocks.RADAR_SCREEN.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyBenchBlockEntity>> ASSEMBLY_BENCH = BLOCK_ENTITIES.register(
      "assembly_bench", () -> Builder.of(AssemblyBenchBlockEntity::new, new Block[]{(Block)ModBlocks.ASSEMBLY_BENCH.get()}).build(null)
   );

   public static void register(IEventBus var0) {
      BLOCK_ENTITIES.register(var0);
   }

   private ModBlockEntities() {
   }
}
