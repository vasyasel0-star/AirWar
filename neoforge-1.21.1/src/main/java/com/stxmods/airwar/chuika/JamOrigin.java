/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class JamOrigin {
   public static volatile double cx;
   public static volatile double cz;
   public static volatile boolean has;
   private static Field sessionsF;
   private static Field xF;
   private static Field zF;
   private static boolean tried;

   private JamOrigin() {
   }

   public static void use(Player var0) {
      try {
         if (var0 != null && var0.level() != null && var0.level().isClientSide()) {
            cx = var0.getX();
            cz = var0.getZ();
            has = true;
         }
      } catch (Throwable var2) {
         RC.log(var2);
      }
   }

   public static Vec3 pos(ServerPlayer var0) {
      try {
         if (!tried) {
            tried = true;
            Class var1 = Class.forName("com.rbxlu.airsystem.util.DroneFeedSessions");
            sessionsF = RC.getDeclaredField(var1, "SESSIONS");
            sessionsF.setAccessible(true);
            Class var2 = Class.forName("com.rbxlu.airsystem.util.DroneFeedSessions$Session");
            xF = RC.getDeclaredField(var2, "x");
            zF = RC.getDeclaredField(var2, "z");
            xF.setAccessible(true);
            zF.setAccessible(true);
         }

         if (sessionsF != null) {
            Object var4 = sessionsF.get(null);
            Object var5 = ((Map)var4).get(var0.getUUID());
            if (var5 != null) {
               return new Vec3(xF.getDouble(var5), 0.0, zF.getDouble(var5));
            }
         }
      } catch (Throwable var3) {
         RC.log(var3);
      }

      return var0.position();
   }

   public static int off(int var0) {
      return var0 == 2 ? 0 : (var0 >= 0 ? 1 : -1);
   }
}
