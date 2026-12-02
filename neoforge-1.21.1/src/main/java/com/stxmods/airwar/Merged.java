/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar;

public final class Merged {
   private static boolean done;

   private Merged() {
   }

   public static void init(Object var0) {
      if (!done) {
         done = true;
         start("com.stxmods.airwar.chuika.ChuikaMod", var0);
         start("com.airsbw.AirLockMod", var0);
         start("com.stxmods.airwar.manual.ManualMod", var0);
      }
   }

   private static void start(String var0, Object var1) {
      try {
         Class var2 = Class.forName(var0);
         Class var3 = Class.forName("net.neoforged.bus.api.IEventBus");
         var2.getConstructor(var3).newInstance(var1);
      } catch (Throwable var4) {
         System.err.println("[AirWar] could not start " + var0 + ": " + var4);
      }
   }
}
