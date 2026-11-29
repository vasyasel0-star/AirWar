/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.RadarStation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class RadarBlockEntity extends BlockEntity {
   private List<RadarContact> contacts = List.of();
   private int sweepCooldown;

   public RadarBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.RADAR.get(), var1, var2);
   }

   public List<RadarContact> contacts() {
      return Collections.unmodifiableList(this.contacts);
   }

   private Vec3 antenna() {
      return Vec3.atCenterOf(this.worldPosition).add(0.0, 2.0, 0.0);
   }

   public void serverTick() {
      RadarStation.tick(this);
      if (--this.sweepCooldown <= 0) {
         this.sweepCooldown = AirSystemConfig.radarSweepTicks();
         ServerLevel var1 = (ServerLevel)this.level;
         DroneFlightManager var2 = DroneFlightManager.get(var1);
         double var3 = (double)AirSystemConfig.radarRange();
         double var5 = AirSystemConfig.friendlyRadius();
         Vec3 var7 = this.antenna();
         ArrayList var8 = new ArrayList();

         for (DroneFlight var10 : var2.flights()) {
            if (var10.state().isAirborne()) {
               Vec3 var11 = var10.position();
               if (!(var11.distanceToSqr(var7) > var3 * var3) && visible(var1, var7, var11)) {
                  var8.add(
                     new RadarContact(
                        var10.netId(),
                        (float)var11.x,
                        (float)var11.y,
                        (float)var11.z,
                        var10.yaw(),
                        (float)var10.velocity().length(),
                        var10.kind().ordinal(),
                        DroneFlightManager.isFriendly(var10, var7, var5)
                     )
                  );
               }
            }
         }

         this.contacts = var8;
         RadarStation.afterSweep(this);
      }
   }

   private static boolean visible(ServerLevel var0, Vec3 var1, Vec3 var2) {
      return true;
   }
}
