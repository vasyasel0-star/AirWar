/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.content.drone.OperatorEntity;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

public final class Collide {
   private static final double MIN_SPEED = 0.25;

   private Collide() {
   }

   private static boolean active(DroneFlight var0) {
      DroneState var1 = var0.state();
      return var1.isAirborne() && !var1.isFinished() && !var0.engineDead()
         ? var1 != DroneState.IDLE && var1 != DroneState.LAUNCH && var1 != DroneState.LANDING && var1 != DroneState.LANDED && var1 != DroneState.FALLING
         : false;
   }

   private static boolean boom(DroneFlight var0) {
      return var0.kind().getRole() == DroneKind.Role.KAMIKAZE || var0.kind().isMultirotor();
   }

   private static AABB sweep(DroneFlight var0) {
      return var0.box().expandTowards(var0.velocity()).inflate(0.2);
   }

   static void onTick(Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         ArrayList<DroneFlight> var11 = new ArrayList<>();

         for (DroneFlight var4 : new ArrayList<>(DroneFlightManager.get(var1).flights())) {
            if (active(var4)) {
               var11.add(var4);
            }
         }

         if (!var11.isEmpty()) {
            for (DroneFlight var14 : var11) {
               if (active(var14) && !(var14.velocity().length() < 0.25)) {
                  for (Entity var6 : var1.getEntities(null, sweep(var14))) {
                     // drone proxies (villager noise, target locks) sit right on the drone; bats and stands are no obstacle
                     if (var6 instanceof com.stxmods.airwar.content.drone.ProxyEntity || var6 instanceof net.minecraft.world.entity.ambient.AmbientCreature
                           || var6 instanceof net.minecraft.world.entity.decoration.ArmorStand) {
                        continue;
                     }
                     if (var6 instanceof LivingEntity var7 && var7.isAlive() && !var7.isSpectator()) {
                        UUID var8 = var14.operator();
                        if (var8 == null || !var8.equals(var6.getUUID()) && (!(var6 instanceof OperatorEntity var9) || !var8.equals(var9.owner()))) {
                           var14.detonate(var1, var14.position());
                           break;
                        }
                     }
                  }
               }
            }

            for (int var13 = 0; var13 < var11.size(); var13++) {
               for (int var15 = var13 + 1; var15 < var11.size(); var15++) {
                  DroneFlight var16 = (DroneFlight)var11.get(var13);
                  DroneFlight var17 = (DroneFlight)var11.get(var15);
                  if (active(var16) && active(var17)) {
                     UUID var18 = var16.leader();
                     UUID var19 = var17.leader();
                     if ((var18 == null || !var18.equals(var17.id()) && !var18.equals(var19)) && (var19 == null || !var19.equals(var16.id()))) {
                        double var20 = var16.velocity().length() + var17.velocity().length();
                        if (!(var20 < 0.25) && sweep(var16).intersects(sweep(var17))) {
                           hit(var1, var16);
                           hit(var1, var17);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void hit(ServerLevel var0, DroneFlight var1) {
      if (boom(var1)) {
         var1.detonate(var0, var1.position());
      } else {
         var1.failEngine(var0, null);
      }
   }
}
