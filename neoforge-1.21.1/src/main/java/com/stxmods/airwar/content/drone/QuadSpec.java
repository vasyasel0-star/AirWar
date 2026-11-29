/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.content.drone.DroneKind;

import com.stxmods.airwar.client.FlightMode;

public record QuadSpec(float thrustToWeight, float rate, float yawRate, float uptilt, boolean selfLevel) {
   public static QuadSpec of(DroneKind var0) {
      if (DroneKind.isCargo(var0)) {
         var0 = DroneKind.VAMPIRE;
      }

      if (var0 == DroneKind.QUEEN_HORNET) {
         var0 = DroneKind.FPV_10;
      }

      if (var0 == DroneKind.STRIZH) {
         var0 = DroneKind.FPV_10;
      }

      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.name();

         return switch (var1) {
            case "FPV_SCOUT" -> new QuadSpec(5.0F, 26.0F, 24.0F, 35.0F, false);
            case "FPV_7" -> new QuadSpec(3.2F, 24.0F, 22.0F, 30.0F, false);
            case "FPV_10" -> new QuadSpec(2.4F, 22.0F, 20.0F, 25.0F, false);
            case "VAMPIRE" -> new QuadSpec(1.8F, 18.0F, 16.0F, 0.0F, true);
            default -> null;
         };
      }
   }

   public float hoverThrottle() {
      return 1.0F / this.thrustToWeight;
   }

   public float uptilt() {
      return FlightMode.getCameraPitch(this.uptilt);
   }
}
