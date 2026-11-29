/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

public final class RC {
   private static final Object MISS = new Object();
   private static final ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, Object>> C = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<String, Boolean> SEEN = new ConcurrentHashMap<>();

   private static String key(String var0, String var1, Class<?>[] var2) {
      StringBuilder var3 = new StringBuilder(var0).append(':').append(var1);
      if (var2 != null) {
         for (Class var7 : var2) {
            var3.append(',').append(var7 == null ? "null" : var7.getName());
         }
      }

      return var3.toString();
   }

   private static Object look(int var0, Class<?> var1, String var2, Class<?>[] var3) throws NoSuchMethodException, NoSuchFieldException {
      ConcurrentHashMap var4 = C.computeIfAbsent(var1, var0x -> new ConcurrentHashMap<>());
      String var5 = key(String.valueOf(var0), var2, var3);
      Object var6 = var4.get(var5);
      if (var6 == null) {
         try {
            switch (var0) {
               case 0:
                  var6 = var1.getMethod(var2, var3);
                  break;
               case 1:
                  var6 = var1.getDeclaredMethod(var2, var3);
                  break;
               case 2:
                  var6 = var1.getField(var2);
                  break;
               default:
                  var6 = var1.getDeclaredField(var2);
            }
         } catch (NoSuchFieldException | SecurityException | NoSuchMethodException var8) {
            var6 = MISS;
         }

         var4.put(var5, var6);
      }

      if (var6 == MISS) {
         if (var0 < 2) {
            throw new NoSuchMethodException(var1.getName() + "." + var2);
         } else {
            throw new NoSuchFieldException(var2);
         }
      } else {
         return var6;
      }
   }

   public static Method getMethod(Class<?> var0, String var1, Class<?>[] var2) throws NoSuchMethodException {
      try {
         return (Method)look(0, var0, var1, var2);
      } catch (NoSuchFieldException var4) {
         throw new NoSuchMethodException(var1);
      }
   }

   public static Method getDeclaredMethod(Class<?> var0, String var1, Class<?>[] var2) throws NoSuchMethodException {
      try {
         return (Method)look(1, var0, var1, var2);
      } catch (NoSuchFieldException var4) {
         throw new NoSuchMethodException(var1);
      }
   }

   public static Field getField(Class<?> var0, String var1) throws NoSuchFieldException {
      try {
         return (Field)look(2, var0, var1, null);
      } catch (NoSuchMethodException var3) {
         throw new NoSuchFieldException(var1);
      }
   }

   public static Field getDeclaredField(Class<?> var0, String var1) throws NoSuchFieldException {
      try {
         return (Field)look(3, var0, var1, null);
      } catch (NoSuchMethodException var3) {
         throw new NoSuchFieldException(var1);
      }
   }

   public static void log(Throwable var0) {
      try {
         StackTraceElement[] var1 = var0.getStackTrace();
         String var2 = var0.getClass().getName() + "@" + (var1.length > 0 ? var1[0].toString() : "?");
         if (SEEN.size() < 200 && SEEN.putIfAbsent(var2, Boolean.TRUE) == null) {
            System.err.println("[AirSystem] swallowed error (logged once): " + var0);
            if (var1.length > 0) {
               System.err.println("    at " + var1[0] + (var1.length > 1 ? "\n    at " + var1[1] : ""));
            }
         }
      } catch (Throwable var3) {
      }
   }
}
