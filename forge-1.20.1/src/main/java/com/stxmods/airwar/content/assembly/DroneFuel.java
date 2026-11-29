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
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package com.stxmods.airwar.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModItems;
import com.rbxlu.airsystem.util.AirSystemConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class DroneFuel {
    public static boolean isCombustion(DroneKind droneKind) {
        return droneKind.getEngineSound() != DroneKind.EngineSound.ELECTRIC;
    }

    public static boolean accepts(DroneKind droneKind, ItemStack itemStack) {
        return itemStack.is(DroneFuel.isCombustion(droneKind) ? (Item)ModItems.DRONE_FUEL.get() : (Item)ModItems.BATTERY_PACK.get());
    }

    public static int enduranceOf(DroneKind droneKind, ItemStack itemStack) {
        return DroneFuel.accepts(droneKind, itemStack) ? AirSystemConfig.droneFlightTicks() : 0;
    }

    private DroneFuel() {
    }
}

