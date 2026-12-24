/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.stxmods.airwar.registry.NetRoofReg;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlock;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlock;
import com.stxmods.airwar.content.assembly.AssemblyBenchBlock;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.rbxlu.airsystem.content.net.NetMountBlock;
import com.rbxlu.airsystem.content.radar.RadarBlock;
import com.rbxlu.airsystem.content.radar.RadarScreenBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, "airwar");
   public static final DeferredHolder<Block, AirRaidSirenBlock> AIR_RAID_SIREN = BLOCKS.register(
      "air_raid_siren",
      () -> new AirRaidSirenBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_GRAY)
               .strength(3.0F, 6.0F)
               .sound(SoundType.METAL)
               .noOcclusion()
               .lightLevel(var0 -> var0.getValue(AirRaidSirenBlock.ACTIVE) ? 7 : 0)
         )
   );
   public static final DeferredHolder<Block, AlarmButtonBlock> ALARM_BUTTON = BLOCKS.register(
      "alarm_button",
      () -> new AlarmButtonBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_RED)
               .strength(2.5F, 6.0F)
               .sound(SoundType.METAL)
               .noOcclusion()
               .lightLevel(var0 -> var0.getValue(AlarmButtonBlock.TRIGGERED) ? 10 : 3)
         )
   );
   public static final DeferredHolder<Block, DroneBlock> DRONE = BLOCKS.register(
      "drone",
      () -> new DroneBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_LIGHT_GRAY)
               .strength(1.5F, 3.0F)
               .sound(SoundType.METAL)
               .noOcclusion()
               .isViewBlocking((var0, var1, var2) -> false)
               .pushReaction(PushReaction.DESTROY)
         )
   );
   public static final DeferredHolder<Block, com.stxmods.airwar.content.drone.LauncherBlock> SHAHED_LAUNCHER = BLOCKS.register(
      "shahed_launcher",
      () -> new com.stxmods.airwar.content.drone.LauncherBlock(
            Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().randomTicks()
         )
   );
   public static final DeferredHolder<Block, com.stxmods.airwar.content.drone.HeavyLauncherBlock> HEAVY_LAUNCHER = BLOCKS.register(
      "heavy_launcher",
      () -> new com.stxmods.airwar.content.drone.HeavyLauncherBlock(
            Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().randomTicks()
         )
   );
   public static final DeferredHolder<Block, RadarBlock> RADAR = BLOCKS.register(
      "radar",
      () -> new RadarBlock(
            Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5F, 8.0F).sound(SoundType.METAL).noOcclusion().isViewBlocking((var0, var1, var2) -> false)
         )
   );
   public static final DeferredHolder<Block, RadarScreenBlock> RADAR_SCREEN = BLOCKS.register(
      "radar_screen",
      () -> new RadarScreenBlock(Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().lightLevel(var0 -> 6))
   );
   public static final DeferredHolder<Block, NetMountBlock> NET_MOUNT = BLOCKS.register(
      "net_mount", () -> new NetMountBlock(Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion())
   );
   public static final DeferredHolder<Block, DroneNetBlock> DRONE_NET = BLOCKS.register(
      "drone_net",
      () -> new DroneNetBlock(
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_GRAY)
               .strength(1.0F, 2.0F)
               .sound(SoundType.WOOL)
               .noOcclusion()
               .isViewBlocking((var0, var1, var2) -> false)
               .isSuffocating((var0, var1, var2) -> false)
         )
   );
   public static final DeferredHolder<Block, AssemblyBenchBlock> ASSEMBLY_BENCH = BLOCKS.register(
      "assembly_bench", () -> new AssemblyBenchBlock(Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK))
   );
   public static final DeferredHolder<Block, com.stxmods.airwar.content.drone.LauncherPartBlock> LAUNCHER_PART = BLOCKS.register("launcher_part", () -> new com.stxmods.airwar.content.drone.LauncherPartBlock(Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().dynamicShape().noLootTable().isViewBlocking((s, g, p) -> false).isSuffocating((s, g, p) -> false).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));


   public static void register(IEventBus var0) {
      BLOCKS.register(var0);
   }

   private ModBlocks() {
   }

   static {
      NetRoofReg.blocks(BLOCKS);
   }
}
