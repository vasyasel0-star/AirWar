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
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.client.model;

import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModModelLayers {
    private static final Map<DroneKind, ModelLayerLocation> DRONES = new EnumMap<DroneKind, ModelLayerLocation>(DroneKind.class);
    public static final ModelLayerLocation AERIAL_BOMB = ModModelLayers.create("aerial_bomb");
    public static final ModelLayerLocation RADAR = ModModelLayers.create("radar");
    public static final ModelLayerLocation DEBRIS = ModModelLayers.create("debris");

    private static ModelLayerLocation create(String string) {
        return new ModelLayerLocation(new ResourceLocation((String)"airwar", (String)string), "main");
    }

    public static ModelLayerLocation drone(DroneKind droneKind) {
        return DRONES.get((Object)droneKind);
    }

    private ModModelLayers() {
    }

    static {
        for (DroneKind droneKind : DroneKind.values()) {
            DRONES.put(droneKind, ModModelLayers.create("drone_" + droneKind.getId()));
        }
    }
}

