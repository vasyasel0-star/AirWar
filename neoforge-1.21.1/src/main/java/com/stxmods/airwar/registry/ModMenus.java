/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.registry;

import com.stxmods.airwar.content.assembly.AssemblyMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, "airwar");
   public static final DeferredHolder<MenuType<?>, MenuType<AssemblyMenu>> ASSEMBLY = MENUS.register(
      "assembly", () -> new MenuType(AssemblyMenu::new, FeatureFlags.DEFAULT_FLAGS)
   );

   public static void register(IEventBus var0) {
      MENUS.register(var0);
   }

   private ModMenus() {
   }
}
