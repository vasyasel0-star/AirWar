/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneKind;

/**
 * Tuning of the "shot down / engine dead" fall.
 * <ul>
 *   <li>heavy UAV ({@link DroneKind#isHeavy()}): same glide as before, but a visible slow roll;</li>
 *   <li>light UAV (everything else that is not a multirotor/FPV): falls faster and rolls a bit faster;</li>
 *   <li>multirotors / FPV: untouched (legacy values).</li>
 * </ul>
 * Everything is in one place on purpose - change the numbers here only.
 */
public final class FallTune {
   /** Light UAV: how long the glide takes compared to the old one (0.6 = 40% shorter). */
   /** Heavy UAV: glide duration multiplier (1.35 = 35% longer = slower sink). */
   public static final double HEAVY_FALL_TIME = 1.35;
   public static final double LIGHT_FALL_TIME = 1.0;
   /** Light UAV: roll step, degrees per tick (was 4.0). */
   public static final float LIGHT_ROLL = 5.0F;
   /** Heavy UAV: roll step at the start / extra gained over time, degrees per tick (was 0.3 .. 0.8). */
   public static final float HEAVY_ROLL_START = 0.25F;
   public static final float HEAVY_ROLL_GAIN = 0.003F;
   public static final float HEAVY_ROLL_MAX_EXTRA = 0.35F;
   /** Client-side extra spin (FeedCamFix) multiplier. */
   public static final float LIGHT_CLIENT_SPIN = 1.15F;
   public static final float HEAVY_CLIENT_SPIN = 0.10F;

   private FallTune() {
   }

   public static boolean isLight(DroneKind kind) {
      return kind != null && !kind.isHeavy() && !kind.isMultirotor();
   }

   /** Multiplier for the sink coefficient (Tweaks.sinkK). Time ~ 1/sqrt(k). */
   public static double sinkMul(DroneKind kind) {
      if (kind != null && kind.isHeavy()) {
         return 1.0 / (HEAVY_FALL_TIME * HEAVY_FALL_TIME);
      }

      return isLight(kind) ? 1.0 / (LIGHT_FALL_TIME * LIGHT_FALL_TIME) : 1.0;
   }

   /** Roll step (deg/tick) of a heavy UAV on the given fall tick. */
   public static float heavyRoll(int fallTicks) {
      return HEAVY_ROLL_START + Math.min((float)fallTicks * HEAVY_ROLL_GAIN, HEAVY_ROLL_MAX_EXTRA);
   }

   /** Multiplier of the client-side time based spin. */
   public static float clientSpin(DroneKind kind) {
      if (kind == null) {
         return 1.0F;
      }

      if (kind.isHeavy()) {
         return HEAVY_CLIENT_SPIN;
      }

      return isLight(kind) ? LIGHT_CLIENT_SPIN : 1.0F;
   }
}
