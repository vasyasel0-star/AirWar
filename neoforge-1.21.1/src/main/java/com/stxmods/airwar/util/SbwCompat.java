/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SbwCompat {
   private static final String SBW_PKG = "com.atsuishio.superbwarfare";
   private static final float DAMAGE_PER_POWER = 60.0F;
   private static final float RADIUS_PER_POWER = 1.8F;
   private static final Map<Class<?>, Boolean> VEHICLE = new HashMap<>();
   private static final Map<Class<?>, Method[]> METHODS = new HashMap<>();

   private SbwCompat() {
   }

   public static void damageVehicles(ServerLevel var0, Vec3 var1, float var2, Entity var3) {
      try {
         float var4 = var2 * AirSystemConfig.blastPower();
         if (var4 <= 0.0F) {
            return;
         }

         double var5 = Math.max(4.0, (double)(var4 * 1.8F));
         AABB var7 = new AABB(var1.x - var5, var1.y - var5, var1.z - var5, var1.x + var5, var1.y + var5, var1.z + var5);
         List<Entity> var8 = var0.getEntitiesOfClass(Entity.class, var7);
         if (var8 == null) {
            return;
         }

         for (Entity var10 : var8) {
            if (var10 != null && var10 != var3 && isVehicle(var10)) {
               AABB var11 = var10.getBoundingBox();
               double var12 = Math.max(Math.max(var11.minX - var1.x, 0.0), var1.x - var11.maxX);
               double var14 = Math.max(Math.max(var11.minY - var1.y, 0.0), var1.y - var11.maxY);
               double var16 = Math.max(Math.max(var11.minZ - var1.z, 0.0), var1.z - var11.maxZ);
               double var18 = Math.sqrt(var12 * var12 + var14 * var14 + var16 * var16);
               if (!(var18 > var5)) {
                  double var20 = 1.0 - 0.7 * (var18 / var5);
                  float var22 = (float)((double)(var4 * 60.0F) * var20);
                  apply(var0, var10, var22, var3);
               }
            }
         }
      } catch (Throwable var23) {
         RC.log(var23);
      }
   }

   private static synchronized boolean isVehicle(Entity var0) {
      Class var1 = var0.getClass();
      Boolean var2 = VEHICLE.get(var1);
      if (var2 == null) {
         boolean var3 = false;
         if (var1.getName().startsWith("com.atsuishio.superbwarfare")) {
            for (Class var4 = var1; var4 != null; var4 = var4.getSuperclass()) {
               if (var4.getSimpleName().equals("VehicleEntity")) {
                  var3 = true;
                  break;
               }
            }
         }

         var2 = var3;
         VEHICLE.put(var1, var2);
      }

      return var2;
   }

   private static synchronized Method[] methods(Class<?> var0) {
      Method[] var1 = METHODS.get(var0);
      if (var1 == null) {
         var1 = new Method[]{find(var0, "getHealth"), find(var0, "setHealth", float.class), find(var0, "destroy")};
         METHODS.put(var0, var1);
      }

      return var1;
   }

   private static Method find(Class<?> var0, String var1, Class<?>... var2) {
      try {
         Method var3 = RC.getMethod(var0, var1, var2);

         try {
            var3.setAccessible(true);
         } catch (Throwable var5) {
            RC.log(var5);
         }

         return var3;
      } catch (Throwable var6) {
         RC.log(var6);
         return null;
      }
   }

   private static Float health(Entity var0, Method[] var1) {
      try {
         if (var1[0] == null) {
            return null;
         } else {
            Object var2 = var1[0].invoke(var0);
            return var2 instanceof Number ? ((Number)var2).floatValue() : null;
         }
      } catch (Throwable var3) {
         RC.log(var3);
         return null;
      }
   }

   private static void apply(ServerLevel var0, Entity var1, float var2, Entity var3) {
      Method[] var4 = methods(var1.getClass());
      Float var5 = health(var1, var4);

      try {
         DamageSource var6 = var0.damageSources().explosion(var3, null);
         var1.hurt(var6, var2);
      } catch (Throwable var11) {
         RC.log(var11);
      }

      if (var5 != null && var1.isAlive()) {
         Float var12 = health(var1, var4);
         if (var12 != null) {
            if (var12 > var5 - var2 * 0.5F && var4[1] != null) {
               float var7 = var5 - var2;

               try {
                  var4[1].invoke(var1, var7);
                  var12 = var7;
               } catch (Throwable var10) {
                  RC.log(var10);
               }
            }

            if (!(var5 <= 0.0F) && var12 <= 0.0F && var1.isAlive() && var4[2] != null) {
               try {
                  var4[2].invoke(var1);
               } catch (Throwable var9) {
                  RC.log(var9);
               }
            }
         }
      }
   }
}
