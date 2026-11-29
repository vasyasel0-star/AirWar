/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Supplier;

public final class ConfigScreenHook {
   private static boolean done;

   private ConfigScreenHook() {
   }

   public static void register(Object var0) {
      if (!done && var0 != null) {
         done = true;

         try {
            Class var1 = Class.forName("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
            Class var2 = Class.forName("net.neoforged.neoforge.client.gui.ConfigurationScreen");
            Class var3 = Class.forName("net.neoforged.fml.ModContainer");
            Class var4 = Class.forName("net.minecraft.client.gui.screens.Screen");
            Constructor var5 = var2.getConstructor(var3, var4);
            Object var6 = Proxy.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var1x, var2x, var3x) -> {
               String var4x = var2x.getName();
               if (var4x.equals("createScreen")) {
                  return AirWarHub.create(var5, var3x[0], var3x[1]);
               } else if (var4x.equals("hashCode")) {
                  return System.identityHashCode(var1x);
               } else if (var4x.equals("equals")) {
                  return var1x == var3x[0];
               } else {
                  return var4x.equals("toString") ? "AirWarConfigScreenFactory" : null;
               }
            });
            Method var7 = null;

            for (Method var11 : var0.getClass().getMethods()) {
               if (var11.getName().equals("registerExtensionPoint") && var11.getParameterCount() == 2) {
                  var7 = var11;
                  break;
               }
            }

            if (var7 == null) {
               throw new NoSuchMethodException("registerExtensionPoint");
            }

            Object var13 = Supplier.class.isAssignableFrom(var7.getParameterTypes()[1]) ? (Supplier<?>)(() -> var6) : var6;
            var7.invoke(var0, var1, var13);
         } catch (Throwable var12) {
            System.err.println("[AirWar] could not register config screen: " + var12);
         }
      }
   }
}
