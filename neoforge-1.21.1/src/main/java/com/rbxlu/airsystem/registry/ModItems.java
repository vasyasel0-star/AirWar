/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.stxmods.airwar.registry.NetRoofReg;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.item.DroneItem;
import com.rbxlu.airsystem.content.item.LinkingCableItem;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.stxmods.airwar.content.item.TargetDesignatorItem;
import com.rbxlu.airsystem.content.item.WorldMapItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, "airwar");
   private static final Map<DroneKind, DeferredHolder<Item, DroneItem>> DRONE_ITEMS = new EnumMap<>(DroneKind.class);
   public static final DeferredHolder<Item, WorldMapItem> WORLD_MAP = ITEMS.register("world_map", () -> new WorldMapItem(new Properties().stacksTo(1)));
   public static final DeferredHolder<Item, RemoteControlItem> REMOTE_CONTROL = ITEMS.register(
      "remote_control", () -> new RemoteControlItem(new Properties().stacksTo(1))
   );
   public static final DeferredHolder<Item, TargetDesignatorItem> TARGET_DESIGNATOR = ITEMS.register(
      "target_designator", () -> new TargetDesignatorItem(new Properties().stacksTo(1))
   );
   public static final DeferredHolder<Item, LinkingCableItem> LINKING_CABLE = ITEMS.register(
      "linking_cable", () -> new LinkingCableItem(new Properties().stacksTo(16))
   );
   public static final DeferredHolder<Item, Item> DRONE_FRAME = ITEMS.register("drone_frame", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> ENGINE_MODULE = ITEMS.register("engine_module", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> WARHEAD_MODULE = ITEMS.register("warhead_module", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> CAMERA_MODULE = ITEMS.register("camera_module", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> GUIDANCE_MODULE = ITEMS.register("guidance_module", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, BlockItem> AIR_RAID_SIREN = ITEMS.register(
      "air_raid_siren", () -> new BlockItem((Block)ModBlocks.AIR_RAID_SIREN.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> ALARM_BUTTON = ITEMS.register(
      "alarm_button", () -> new BlockItem((Block)ModBlocks.ALARM_BUTTON.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> SHAHED_LAUNCHER = ITEMS.register(
      "shahed_launcher", () -> new BlockItem((Block)ModBlocks.SHAHED_LAUNCHER.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> HEAVY_LAUNCHER = ITEMS.register(
      "heavy_launcher", () -> new BlockItem((Block)ModBlocks.HEAVY_LAUNCHER.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> RADAR = ITEMS.register("radar", () -> new BlockItem((Block)ModBlocks.RADAR.get(), new Properties()));
   public static final DeferredHolder<Item, BlockItem> RADAR_SCREEN = ITEMS.register(
      "radar_screen", () -> new BlockItem((Block)ModBlocks.RADAR_SCREEN.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> NET_MOUNT = ITEMS.register(
      "net_mount", () -> new BlockItem((Block)ModBlocks.NET_MOUNT.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> DRONE_NET = ITEMS.register(
      "drone_net", () -> new BlockItem((Block)ModBlocks.DRONE_NET.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> ASSEMBLY_BENCH = ITEMS.register(
      "assembly_bench", () -> new BlockItem((Block)ModBlocks.ASSEMBLY_BENCH.get(), new Properties())
   );
   public static final DeferredHolder<Item, Item> DRONE_FUEL = ITEMS.register("drone_fuel", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> BATTERY_PACK = ITEMS.register("battery_pack", () -> new Item(new Properties()));

   public static DeferredHolder<Item, DroneItem> droneItem(DroneKind var0) {
      return DRONE_ITEMS.get(var0);
   }

   public static void register(IEventBus var0) {
      ITEMS.register(var0);
   }

   private ModItems() {
   }

   static {
      for (DroneKind var3 : DroneKind.values()) {
         DRONE_ITEMS.put(var3, ITEMS.register(var3.getId(), () -> new DroneItem(var3, new Properties().stacksTo(1))));
      }

      NetRoofReg.items(ITEMS);
   }
}
