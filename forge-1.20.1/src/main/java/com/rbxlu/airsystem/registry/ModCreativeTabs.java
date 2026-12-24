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
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.CreativeModeTab$Output
 *  net.minecraft.world.item.CreativeModeTab$TabVisibility
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModItems;
import com.stxmods.airwar.registry.NetRoofReg;
import com.stxmods.airwar.registry.SectionMark;
import com.stxmods.airwar.util.Tweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"airwar");
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder().title((Component)Component.translatable((String)"itemGroup.airwar.main")).icon(() -> new ItemStack((ItemLike)ModItems.droneItem(DroneKind.SHAHED_136).get())).displayItems((itemDisplayParameters, output) -> {
        DroneKind[] droneKindArray;
        ModCreativeTabs.header(output, "itemGroup.airwar.section.drones");
        for (DroneKind droneKind : droneKindArray = ModCreativeTabs.ordered()) {
            output.accept((ItemLike)ModItems.droneItem(droneKind).get());
        }
        ModCreativeTabs.pad(output, (9 - droneKindArray.length % 9) % 9);
        ModCreativeTabs.header(output, "itemGroup.airwar.section.equipment");
        output.accept((ItemLike)ModItems.REMOTE_CONTROL.get());
        output.accept((ItemLike)ModItems.TARGET_DESIGNATOR.get());
        output.accept((ItemLike)ModItems.ASSEMBLY_BENCH.get());
        output.accept((ItemLike)ModItems.SHAHED_LAUNCHER.get());
        output.accept((ItemLike)ModItems.HEAVY_LAUNCHER.get());
        ModCreativeTabs.acceptById(output, "chuika");
        ModCreativeTabs.acceptById(output, "signal_jammer");
        output.accept((ItemLike)ModItems.RADAR.get());
        output.accept((ItemLike)ModItems.DRONE_NET.get());
        NetRoofReg.tab(output);
        output.accept((ItemLike)ModItems.DRONE_FUEL.get());
        output.accept((ItemLike)ModItems.BATTERY_PACK.get());
        output.accept((ItemLike)ModItems.DRONE_FRAME.get());
        output.accept((ItemLike)ModItems.ENGINE_MODULE.get());
        output.accept((ItemLike)ModItems.WARHEAD_MODULE.get());
        output.accept((ItemLike)ModItems.CAMERA_MODULE.get());
        output.accept((ItemLike)ModItems.GUIDANCE_MODULE.get());
    }).build());

    private static DroneKind[] ordered() {
        DroneKind[] all = Tweaks.kinds();
        String[] order = new String[]{
            "fpv_7", "fpv_10", "fpv_scout", "strizh", "queen_hornet", "vampire", "cargo_drone", "baba_yaga",
            "shahed_101", "shahed_107", "shahed_131", "shahed_136", "shahed_238", "geran_2", "geran_3", "garpiya_a1", "gerbera",
            "shahed_129", "s_70", "orion", "bayraktar_tb2", "tb_01", "bober", "uj_22",
            "lancet_1", "lancet_3", "molniya", "orlan_10", "orlan_30", "tu_141", "fp_5", "palianytsia", "geran_5"
        };
        java.util.List<DroneKind> out = new java.util.ArrayList<>();
        for (String id : order) {
            for (DroneKind k : all) {
                if (k.getId().equals(id) && !out.contains(k)) {
                    out.add(k);
                }
            }
        }
        for (DroneKind k : all) {
            if (!out.contains(k)) {
                out.add(k);
            }
        }
        return out.toArray(new DroneKind[0]);
    }

    private static void header(CreativeModeTab.Output output, String string) {
        for (int i = 0; i < 9; ++i) {
            output.accept(SectionMark.make("hdr", string, i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        }
    }

    private static void pad(CreativeModeTab.Output output, int n) {
        for (int i = 0; i < n; ++i) {
            output.accept(SectionMark.make("pad", "", i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        }
    }

    private static void acceptById(CreativeModeTab.Output output, String string) {
        Item item = (Item)BuiltInRegistries.ITEM.get(new ResourceLocation((String)"airwar", (String)string));
        if (item != null && item != BuiltInRegistries.ITEM.get(new ResourceLocation((String)"minecraft", (String)"air"))) {
            output.accept((ItemLike)item);
        }
    }

    public static void register(IEventBus iEventBus) {
        TABS.register(iEventBus);
    }

    private ModCreativeTabs() {
    }
}

