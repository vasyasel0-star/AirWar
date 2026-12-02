/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.manual;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Registers the read-only "Flight Manual" book. */
public class ManualMod {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("airwar", "flight_manual");
   private static Item item;

   public ManualMod(IEventBus var1) {
      var1.addListener(ManualMod::onRegister);
      var1.addListener(ManualMod::onTab);
   }

   private static void onRegister(RegisterEvent var0) {
      var0.register(Registries.ITEM, ID, () -> {
         item = new ManualItem(new Properties().stacksTo(1));
         return item;
      });
   }

   private static void onTab(BuildCreativeModeTabContentsEvent var0) {
      if (item != null && "airwar".equals(var0.getTabKey().location().getNamespace()) && "main_disabled".equals(var0.getTabKey().location().getPath())) {
         var0.accept(item);
      }
   }
}
