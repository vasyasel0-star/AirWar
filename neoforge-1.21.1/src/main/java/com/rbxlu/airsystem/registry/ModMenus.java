/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.world.flag.FeatureFlags
 *  net.minecraft.world.inventory.MenuType
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.assembly.AssemblyMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create((Registry)BuiltInRegistries.MENU, (String)"airwar");
    public static final DeferredHolder<MenuType<?>, MenuType<AssemblyMenu>> ASSEMBLY = MENUS.register("assembly", () -> new MenuType(AssemblyMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus iEventBus) {
        MENUS.register(iEventBus);
    }

    private ModMenus() {
    }
}

