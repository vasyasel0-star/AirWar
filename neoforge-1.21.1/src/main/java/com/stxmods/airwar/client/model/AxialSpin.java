/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.ModelPart;

public final class AxialSpin {
   private AxialSpin() {
   }

   public static void spin(ModelPart var0, float var1) {
      if (var0.hasChild("axial")) {
         var0.zRot = var1;
      } else {
         var0.yRot = var1;
      }
   }
}
