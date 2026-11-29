/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class AutoPilot {
   private static final Map<Object, long[]> LAND = new WeakHashMap<>();
   private static final Map<Object, long[]> RTB = new WeakHashMap<>();
   private static final Map<Object, Boolean> COMMANDED = new WeakHashMap<>();

   private AutoPilot() {
   }

   private static long count(Map<Object, long[]> var0, DroneFlight var1, boolean var2) {
      long var3 = System.currentTimeMillis();
      long[] var5 = (long[])var0.get(var1);
      if (var5 == null || var3 - var5[1] > 1500L) {
         var5 = new long[]{0L, var3};
         var0.put(var1, var5);
      }

      if (var2) {
         var5[0]++;
         var5[1] = var3;
      }

      return var5[0];
   }

   public static double landRadius(DroneFlight var0) {
      try {
         long var1 = count(LAND, var0, true);
         return Math.min(28.0, 3.0 + (double)Math.max(0L, var1 - 60L) * 0.12);
      } catch (Throwable var3) {
         return 3.0;
      }
   }

   public static double captureRadius(DroneFlight var0) {
      try {
         long var1 = count(RTB, var0, true);
         return Math.min(70.0, 26.0 + (double)Math.max(0L, var1 - 100L) * 0.15);
      } catch (Throwable var3) {
         return 26.0;
      }
   }

   public static double captureAlt(DroneFlight var0) {
      try {
         long var1 = count(RTB, var0, false);
         return Math.min(40.0, 10.0 + (double)Math.max(0L, var1 - 100L) * 0.12);
      } catch (Throwable var3) {
         return 10.0;
      }
   }

   public static boolean homeOk(DroneFlight var0) {
      try {
         return var0.hasHome() || var0.kind().getRecovery() == DroneKind.Recovery.RUNWAY;
      } catch (Throwable var2) {
         return var0.hasHome();
      }
   }

   public static void ensureHome(DroneFlight var0, ServerLevel var1) {
      try {
         boolean var2 = COMMANDED.containsKey(var0);
         if (var0.hasHome() && !var2) {
            return;
         }

         if (var0.kind().getRecovery() != DroneKind.Recovery.RUNWAY) {
            return;
         }

         Vec3 var3 = var0.position();
         Vec3 var4 = var0.forward();
         double var5 = Math.sqrt(var4.x * var4.x + var4.z * var4.z);
         int var7 = (int)Math.floor(var3.x);
         int var8 = (int)Math.floor(var3.z);
         if (var5 > 1.0E-4) {
            int var9 = (int)Math.floor(var3.x + var4.x / var5 * 70.0);
            int var10 = (int)Math.floor(var3.z + var4.z / var5 * 70.0);
            if (var1.hasChunkAt(new BlockPos(var9, 64, var10))) {
               var7 = var9;
               var8 = var10;
            }
         }

         BlockPos var12 = var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(var7, 0, var8));
         var0.setHome(var12);
      } catch (Throwable var11) {
      }
   }

   public static boolean commandLand(DroneFlight var0, ServerLevel var1) {
      COMMANDED.put(var0, Boolean.TRUE);

      boolean var2;
      try {
         var2 = var0.beginReturn(var1);
      } finally {
         COMMANDED.remove(var0);
      }

      return var2;
   }

   public static boolean softTouch(DroneFlight var0, ServerLevel var1) {
      if (CargoStore.relaxedTouch(var0, var1)) {
         return true;
      } else {
         try {
            if (!var0.kind().canRecover()) {
               return false;
            } else if (!var0.state().isControllable()) {
               return false;
            } else if (var0.manual() && (var0.input & 32) != 0 && !(var0.throttle > 0.5F)) {
               Vec3 var2 = var0.velocity();
               Vec3 var3 = var0.position();
               if (var2 != null && var3 != null) {
                  double var4 = Math.sqrt(var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
                  double var6 = Math.max((double)var0.kind().getApproachSpeed() * 1.4, 0.55);
                  if (!(var2.y < -0.45) && !(var4 > var6)) {
                     BlockPos var8 = BlockPos.containing(var3.x, var3.y + 0.05, var3.z);
                     if (!var1.getBlockState(var8.below()).isSolid()) {
                        return false;
                     } else {
                        var0.touchDown(var1, var8);
                        return true;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } catch (Throwable var9) {
            return false;
         }
      }
   }
}
