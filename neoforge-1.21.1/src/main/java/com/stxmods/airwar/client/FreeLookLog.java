/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;

public final class FreeLookLog {
   private static int n;
   private static long lastDump;

   private FreeLookLog() {
   }

   public static void report(Throwable var0) {
      if (n++ < 5) {
         System.err.println("[AirSystem/FreeLook] exception in frame(): " + var0);
         var0.printStackTrace();
      }
   }

   private static String f(String var0) {
      try {
         Field var1 = RC.getDeclaredField(FreeLook.class, var0);
         var1.setAccessible(true);
         return String.valueOf(var1.get(null));
      } catch (Throwable var2) {
         RC.log(var2);
         return "?";
      }
   }

   public static void tick() {
   }
}
