/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.TaczCompat;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent.Start;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Pre;

public final class DroneKill {
   private static final Map<Level, List<Entity>> TRACKED = new IdentityHashMap<>();
   private static final List<Object[]> PENDING = new ArrayList<>();
   private static final int MAX_DEPTH = 32;
   private static final double MAX_SEGMENT_SQR = 1048576.0;
   private static final double BLAST_RADIUS = 8.0;
   private static int depth;
   private static final ClassValue<Integer> MODE = new ClassValue<Integer>() {
      protected Integer computeValue(Class<?> var1) {
         if (Projectile.class.isAssignableFrom(var1)) {
            return 1;
         } else {
            String var2 = var1.getName();
            return !var2.startsWith("net.minecraft.") && !var2.startsWith("com.rbxlu.") && !var2.startsWith("com.stxmods.") && !var2.startsWith("java.") ? 2 : 0;
         }
      }
   };
   private static final ClassValue<Boolean> GUN = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         String var2 = var1.getName();
         return var2.startsWith("com.tacz.guns") || var2.startsWith("com.atsuishio.superbwarfare");
      }
   };

   private DroneKill() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(DroneKill::onJoin);
      NeoForge.EVENT_BUS.addListener(DroneKill::onLevelPre);
      NeoForge.EVENT_BUS.addListener(DroneKill::onExplosionStart);
      NeoForge.EVENT_BUS.addListener(DroneKill::onStopping);
   }

   private static void onJoin(EntityJoinLevelEvent var0) {
      Level var1 = var0.getLevel();
      if (var1 instanceof ServerLevel) {
         Entity var2 = var0.getEntity();
         int var3 = MODE.get(var2.getClass());
         if (var3 != 0 && (var3 != 2 || TaczCompat.isGunProjectile(var2))) {
            TRACKED.computeIfAbsent(var1, var0x -> new ArrayList<>()).add(var2);
         }
      }
   }

   private static void onLevelPre(Pre var0) {
      Level var1 = var0.getLevel();
      List<Entity> var2 = TRACKED.get(var1);
      if (var2 != null && !var2.isEmpty()) {
         var2.removeIf(Entity::isRemoved);
      }

      if (!PENDING.isEmpty()) {
         ArrayList<Object[]> var3 = new ArrayList<>(PENDING);
         PENDING.clear();

         for (Object[] var5 : var3) {
            destroy((DroneFlight)var5[0], (ServerLevel)var5[1]);
         }
      }
   }

   private static void onExplosionStart(Start var0) {
      if (var0.getLevel() instanceof ServerLevel var2) {
         chain(var2, var0.getExplosion().center());
      }
   }

   private static void onStopping(ServerStoppingEvent var0) {
      TRACKED.clear();
      PENDING.clear();
      depth = 0;
   }

   public static void chain(ServerLevel var0, Vec3 var1) {
      AABB var2 = new AABB(var1, var1).inflate(8.0);

      for (DroneFlight var4 : DroneFlightManager.get(var0).inBox(var2)) {
         destroy(var4, var0);
      }
   }

   public static void destroy(DroneFlight var0, ServerLevel var1) {
      if (!var0.state().isFinished()) {
         if (depth >= 32) {
            PENDING.add(new Object[]{var0, var1});
         } else {
            depth++;

            try {
               var0.blowUpRaw(var1);
            } finally {
               depth--;
            }
         }
      }
   }

   public static void scan(ServerLevel var0, DroneFlight var1) {
      List var2 = TRACKED.get(var0);
      if (var2 != null && !var2.isEmpty()) {
         AABB var3 = var1.box();
         AABB var4 = null;
         int var5 = 0;

         for (int var6 = var2.size(); var5 < var6; var5++) {
            Entity var7 = (Entity)var2.get(var5);
            if (var7.tickCount >= 1) {
               boolean var8 = !(var7 instanceof Projectile) || GUN.get(var7.getClass());
               boolean var9 = var7.isRemoved();
               if (!var9 || var8) {
                  Vec3 var10 = var7.position();
                  Vec3 var11 = new Vec3(var7.xo, var7.yo, var7.zo);
                  Vec3 var12;
                  if (var8) {
                     if (var4 == null) {
                        var4 = var3.inflate(0.35);
                     }

                     var12 = sweep(var4, var11, var10, true);
                  } else {
                     var12 = sweep(var3, var11, var10, false);
                     if (var12 == null) {
                        var12 = sweep(var3, var10.subtract(var7.getDeltaMovement()), var10, false);
                     }
                  }

                  if (var12 != null) {
                     if (var8 & Tweaks.notBullet(var7)) {
                        if (!var9) {
                           var7.discard();
                        }

                        destroy(var1, var0);
                        return;
                     }

                     Entity var13 = var7 instanceof Projectile var14 ? var14.getOwner() : null;
                     if (var1.hit(var0, var12, true, var13)) {
                        var7.discard();
                     }
                  }
               }
            }
         }
      }
   }

   private static Vec3 sweep(AABB var0, Vec3 var1, Vec3 var2, boolean var3) {
      double var4 = var2.x - var1.x;
      double var6 = var2.y - var1.y;
      double var8 = var2.z - var1.z;
      if (var4 * var4 + var6 * var6 + var8 * var8 > 1048576.0) {
         return null;
      } else if (var3 && var0.contains(var1)) {
         return var1;
      } else {
         Optional var10 = var0.clip(var1, var2);
         if (var10.isPresent()) {
            return (Vec3)var10.get();
         } else {
            return var3 && var0.contains(var2) ? var2 : null;
         }
      }
   }
}
