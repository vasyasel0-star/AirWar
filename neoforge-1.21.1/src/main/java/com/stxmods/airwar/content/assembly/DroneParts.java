/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.util.Mth;

public record DroneParts(int frames, int engines) {
   public static DroneParts of(DroneKind var0) {
      int var1 = Mth.clamp(1 + (int)(var0.getLength() / 1.8F), 1, 5);

      int var2 = switch (var0.getEngineSound()) {
         case JET -> 2;
         default -> var0.isMultirotor() ? 2 : 1;
      };
      return new DroneParts(var1, var2);
   }
}
