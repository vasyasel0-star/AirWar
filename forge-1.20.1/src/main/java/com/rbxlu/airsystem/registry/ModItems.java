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
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.item.DroneItem;
import com.rbxlu.airsystem.content.item.LinkingCableItem;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.stxmods.airwar.content.item.TargetDesignatorItem;
import com.rbxlu.airsystem.content.item.WorldMapItem;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.stxmods.airwar.registry.NetRoofReg;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, (String)"airwar");
    private static final Map<DroneKind, RegistryObject<DroneItem>> DRONE_ITEMS = new EnumMap<DroneKind, RegistryObject<DroneItem>>(DroneKind.class);
    public static final RegistryObject<WorldMapItem> WORLD_MAP = ITEMS.register("world_map", () -> new WorldMapItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<RemoteControlItem> REMOTE_CONTROL = ITEMS.register("remote_control", () -> new RemoteControlItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<TargetDesignatorItem> TARGET_DESIGNATOR = ITEMS.register("target_designator", () -> new TargetDesignatorItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LinkingCableItem> LINKING_CABLE = ITEMS.register("linking_cable", () -> new LinkingCableItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> DRONE_FRAME = ITEMS.register("drone_frame", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENGINE_MODULE = ITEMS.register("engine_module", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WARHEAD_MODULE = ITEMS.register("warhead_module", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CAMERA_MODULE = ITEMS.register("camera_module", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUIDANCE_MODULE = ITEMS.register("guidance_module", () -> new Item(new Item.Properties()));
    public static final RegistryObject<BlockItem> AIR_RAID_SIREN = ITEMS.register("air_raid_siren", () -> new BlockItem((Block)ModBlocks.AIR_RAID_SIREN.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> ALARM_BUTTON = ITEMS.register("alarm_button", () -> new BlockItem((Block)ModBlocks.ALARM_BUTTON.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> RADAR = ITEMS.register("radar", () -> new BlockItem((Block)ModBlocks.RADAR.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> RADAR_SCREEN = ITEMS.register("radar_screen", () -> new BlockItem((Block)ModBlocks.RADAR_SCREEN.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> NET_MOUNT = ITEMS.register("net_mount", () -> new BlockItem((Block)ModBlocks.NET_MOUNT.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> DRONE_NET = ITEMS.register("drone_net", () -> new BlockItem((Block)ModBlocks.DRONE_NET.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> ASSEMBLY_BENCH = ITEMS.register("assembly_bench", () -> new BlockItem((Block)ModBlocks.ASSEMBLY_BENCH.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> SHAHED_LAUNCHER = ITEMS.register("shahed_launcher", () -> new BlockItem((Block)ModBlocks.SHAHED_LAUNCHER.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> HEAVY_LAUNCHER = ITEMS.register("heavy_launcher", () -> new BlockItem((Block)ModBlocks.HEAVY_LAUNCHER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DRONE_FUEL = ITEMS.register("drone_fuel", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BATTERY_PACK = ITEMS.register("battery_pack", () -> new Item(new Item.Properties()));

    public static RegistryObject<DroneItem> droneItem(DroneKind droneKind) {
        return DRONE_ITEMS.get((Object)droneKind);
    }

    public static void register(IEventBus iEventBus) {
        ITEMS.register(iEventBus);
    }

    private ModItems() {
    }

    static {
        for (DroneKind droneKind : DroneKind.values()) {
            DRONE_ITEMS.put(droneKind, (RegistryObject<DroneItem>)ITEMS.register(droneKind.getId(), () -> new DroneItem(droneKind, new Item.Properties().stacksTo(1))));
        }
        NetRoofReg.items(ITEMS);
    }
}

