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
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.world.Container
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package com.stxmods.airwar.content.assembly;

import com.stxmods.airwar.content.assembly.DroneFuel;
import com.stxmods.airwar.content.assembly.DroneParts;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModItems;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class AssemblyRecipes {
    public static ItemStack preview(Container container, DroneKind droneKind) {
        return AssemblyRecipes.aircraft(container, droneKind);
    }

    private static ItemStack aircraft(Container container, DroneKind droneKind) {
        DroneParts droneParts = DroneParts.of(droneKind);
        if (!AssemblyRecipes.enough(container, 0, (Item)ModItems.DRONE_FRAME.get(), droneParts.frames()) || !AssemblyRecipes.enough(container, 1, (Item)ModItems.ENGINE_MODULE.get(), droneParts.engines())) {
            return ItemStack.EMPTY;
        }
        ItemStack itemStack = new ItemStack((ItemLike)ModItems.droneItem(droneKind).get());
        com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.DRONE_FIT.get(), (Object)new DroneFit(container.getItem(2).is((Item)ModItems.CAMERA_MODULE.get()), container.getItem(3).is((Item)ModItems.GUIDANCE_MODULE.get()), droneKind.hasWarhead() && container.getItem(4).is((Item)ModItems.WARHEAD_MODULE.get()), DroneFuel.enduranceOf(droneKind, container.getItem(5))));
        return itemStack;
    }

    private static boolean enough(Container container, int n, Item item, int n2) {
        ItemStack itemStack = container.getItem(n);
        return n2 <= 0 || itemStack.is(item) && itemStack.getCount() >= n2;
    }

    private AssemblyRecipes() {
    }
}

