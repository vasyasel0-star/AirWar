/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

public enum DroneState {
   IDLE,
   LAUNCH,
   CRUISE,
   ORBIT,
   DIVE,
   FALLING,
   DESTROYED,
   RTB,
   LANDING,
   LANDED;

   public boolean isAirborne() {
      return this == LAUNCH || this == CRUISE || this == ORBIT || this == DIVE || this == FALLING || this == RTB || this == LANDING;
   }

   public boolean isControllable() {
      return this == LAUNCH || this == CRUISE || this == ORBIT || this == DIVE || this == RTB || this == LANDING;
   }

   public boolean isRecovering() {
      return this == RTB || this == LANDING;
   }

   public boolean isFinished() {
      return this == DESTROYED || this == LANDED;
   }

   public static DroneState byOrdinal(int var0) {
      DroneState[] var1 = values();
      return var0 >= 0 && var0 < var1.length ? var1[var0] : IDLE;
   }
}
