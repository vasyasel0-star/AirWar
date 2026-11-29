/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.model;

import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModModelLayers {
   private static final Map<DroneKind, ModelLayerLocation> DRONES = new EnumMap<>(DroneKind.class);
   public static final ModelLayerLocation AERIAL_BOMB = create("aerial_bomb");
   public static final ModelLayerLocation RADAR = create("radar");
   public static final ModelLayerLocation DEBRIS = create("debris");

   private static ModelLayerLocation create(String var0) {
      return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("airwar", var0), "main");
   }

   public static ModelLayerLocation drone(DroneKind var0) {
      return DRONES.get(var0);
   }

   private ModModelLayers() {
   }

   static {
      for (DroneKind var3 : DroneKind.values()) {
         DRONES.put(var3, create("drone_" + var3.getId()));
      }
   }
}
