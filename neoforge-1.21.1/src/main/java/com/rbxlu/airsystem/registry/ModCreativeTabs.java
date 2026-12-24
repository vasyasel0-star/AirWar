/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.stxmods.airwar.registry.NetRoofReg;
import com.stxmods.airwar.registry.SectionMark;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.Tweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "airwar");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register(
      "main",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.airwar.main"))
            .icon(() -> new ItemStack((ItemLike)ModItems.droneItem(DroneKind.SHAHED_136).get()))
            .displayItems((var0, var1) -> {
               header(var1, "itemGroup.airwar.section.drones");
               DroneKind[] var2 = ordered();

               for (DroneKind var6 : var2) {
                  var1.accept((ItemLike)ModItems.droneItem(var6).get());
               }

               pad(var1, (9 - var2.length % 9) % 9);
               header(var1, "itemGroup.airwar.section.equipment");
               var1.accept((ItemLike)ModItems.REMOTE_CONTROL.get());
               var1.accept((ItemLike)ModItems.TARGET_DESIGNATOR.get());
               var1.accept((ItemLike)ModItems.ASSEMBLY_BENCH.get());
               acceptById(var1, "chuika");
               acceptById(var1, "signal_jammer");
               var1.accept((ItemLike)ModItems.SHAHED_LAUNCHER.get());
               var1.accept((ItemLike)ModItems.HEAVY_LAUNCHER.get());
               var1.accept((ItemLike)ModItems.RADAR.get());
               var1.accept((ItemLike)ModItems.DRONE_NET.get());
               NetRoofReg.tab(var1);
               var1.accept((ItemLike)ModItems.DRONE_FUEL.get());
               var1.accept((ItemLike)ModItems.BATTERY_PACK.get());
               var1.accept((ItemLike)ModItems.DRONE_FRAME.get());
               var1.accept((ItemLike)ModItems.ENGINE_MODULE.get());
               var1.accept((ItemLike)ModItems.WARHEAD_MODULE.get());
               var1.accept((ItemLike)ModItems.CAMERA_MODULE.get());
               var1.accept((ItemLike)ModItems.GUIDANCE_MODULE.get());
            })
            .build()
   );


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

   private static void header(Output var0, String var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         var0.accept(SectionMark.make("hdr", var1, var2), TabVisibility.PARENT_TAB_ONLY);
      }
   }

   private static void pad(Output var0, int var1) {
      for (int var2 = 0; var2 < var1; var2++) {
         var0.accept(SectionMark.make("pad", "", var2), TabVisibility.PARENT_TAB_ONLY);
      }
   }

   private static void acceptById(Output var0, String var1) {
      Item var2 = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("airwar", var1));
      if (var2 != null && var2 != BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", "air"))) {
         var0.accept(var2);
      }
   }

   public static void register(IEventBus var0) {
      TABS.register(var0);
   }

   private ModCreativeTabs() {
   }
}
