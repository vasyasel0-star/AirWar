/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.network.payload.TracerPayload;
import java.util.Optional;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.network.PacketDistributor;

public final class HornetGun {
   private static SoundEvent SHOT;

   public static boolean fire(ServerLevel var0, DroneFlight var1, ServerPlayer var2) {
      if (!var1.kind().name().equals("QUEEN_HORNET")) {
         return false;
      } else if (!var1.state().isAirborne()) {
         return true;
      } else if (!var1.spend()) {
         return false;
      } else {
         Vec3 var3 = var1.forward();
         double var4 = 0.012;
         var3 = new Vec3(var3.x + (Math.random() - 0.5) * var4, var3.y + (Math.random() - 0.5) * var4, var3.z + (Math.random() - 0.5) * var4).normalize();
         Vec3 var6 = var1.position().add(var3.scale(0.7)).add(0.0, 0.15, 0.0); // muzzle height of the rifle
         // up to 256 blocks, but never ray-trace into unloaded chunks
        double range = 16.0;
        while (range < 256.0 && var0.hasChunkAt(net.minecraft.core.BlockPos.containing(var6.add(var3.scale(range + 8.0))))) {
            range += 8.0;
        }
        Vec3 var7 = var6.add(var3.scale(range));
         Vec3 var8 = var6;
         Vec3 var9 = var7;

         for (int var10 = 0; var10 < 8; var10++) {
            BlockHitResult var11 = var0.clip(new ClipContext(var8, var7, Block.COLLIDER, Fluid.NONE, var2));
            if (var11.getType() == Type.MISS) {
               var9 = var7;
               break;
            }

            var9 = var11.getLocation();
            if (!HornetImpacts.onBlockHit(var0, var11, var2)) {
               break;
            }

            var8 = var9.add(var3.scale(0.05));
            var9 = var7;
         }

         double var21 = var6.distanceTo(var9);
         Entity var12 = null;
         Vec3 var13 = var9;
         AABB var14 = new AABB(var6, var9).inflate(1.0);

         for (Entity var16 : var0.getEntities(var2, var14, HornetGun::lambda$fire$0)) {
            Optional var17 = var16.getBoundingBox().inflate(0.1).clip(var6, var9);
            if (var17.isPresent()) {
               double var18 = var6.distanceTo((Vec3)var17.get());
               if (var18 < var21) {
                  var21 = var18;
                  var12 = var16;
                  var13 = (Vec3)var17.get();
               }
            }
         }

         // drones are not entities, so they are traced separately
         DroneFlight struck = null;
         for (DroneFlight other : com.rbxlu.airsystem.content.drone.DroneFlightManager.get(var0).inBox(var14)) {
             if (other == var1 || other.state().isFinished()) {
                 continue;
             }
             Optional<Vec3> point = other.box().inflate(0.35).clip(var6, var9);
             if (point.isPresent() && var6.distanceTo(point.get()) < var21) {
                 var21 = var6.distanceTo(point.get());
                 struck = other;
                 var13 = point.get();
             }
         }
         if (struck != null) {
             var12 = null;
             var9 = var13;
             struck.hit(var0, var13, true, var2);
         }
         if (var12 != null) {
            var9 = var13;
            var12.hurt(var2.damageSources().playerAttack(var2), 5.0F);
         }

         TracerPayload var22 = new TracerPayload(var6.x, var6.y, var6.z, var9.x, var9.y, var9.z);

         for (ServerPlayer var24 : var0.players()) {
            if (var24.position().distanceTo(var6) < 320.0) {
               PacketDistributor.sendToPlayer(var24, var22, new CustomPacketPayload[0]);
            }
         }

         if (SHOT == null) {
            SHOT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("airwar", "hornet_shot"));
         }

         var0.playSound(null, var6.x, var6.y, var6.z, SHOT, SoundSource.NEUTRAL, 6.0F, 0.95F + (float)Math.random() * 0.12F);
         return true;
      }
   }

   private static boolean lambda$fire$0(Entity var0) {
      return var0 instanceof LivingEntity && var0.isAlive();
   }
}
