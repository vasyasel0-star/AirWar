/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.worldgen;

import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.Salvo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class SettlementLife {
   private static final int RAID_INTERVAL = 1200;
   private static final double INBOUND = 700.0;
   private static final DroneKind[] RAIDERS = new DroneKind[]{
      DroneKind.SHAHED_136,
      DroneKind.SHAHED_136,
      DroneKind.GERAN_2,
      DroneKind.GERAN_2,
      DroneKind.SHAHED_131,
      DroneKind.GARPIYA_A1,
      DroneKind.GERBERA,
      DroneKind.GERBERA
   };
   private static int timer;

   public static void tick(MinecraftServer var0) {
      timer++;
      boolean var2 = timer % 1200 == 0;
      if (var2) {
         for (ServerLevel var4 : var0.getAllLevels()) {
            if (RuinedWorld.isRuined(var4) && !var4.players().isEmpty()) {
               for (ServerPlayer var6 : var4.players()) {
                  if (var2) {
                     considerRaid(var4, var6);
                  }
               }
            }
         }
      }
   }

   private static void considerRaid(ServerLevel var0, ServerPlayer var1) {
      Settlement var2 = Settlement.covering(var0.getSeed(), var1.chunkPosition());
      if (var2 != null && var2.intact() && (var2.seed() & 3L) == 0L) {
         RandomSource var3 = var0.getRandom();
         if (!(var3.nextFloat() > 0.35F)) {
            DroneFlightManager var4 = DroneFlightManager.get(var0);
            BlockPos var5 = var2.centre()
               .getMiddleBlockPosition(var0.getHeight(Types.WORLD_SURFACE, var2.centre().getMiddleBlockX(), var2.centre().getMiddleBlockZ()));
            double var6 = var3.nextDouble() * Math.PI * 2.0;
            int var8 = 1 + var3.nextInt(var2.kind() == Settlement.Kind.CITY ? 3 : 2);

            for (int var9 = 0; var9 < var8; var9++) {
               if (var4.flights().size() >= AirSystemConfig.maxFlights()) {
                  return;
               }

               double var10 = var6 + ((double)var9 - (double)var8 / 2.0) * 0.05;
               Vec3 var12 = new Vec3(
                  (double)var5.getX() + Math.cos(var10) * 700.0,
                  (double)(var5.getY() + AirSystemConfig.cruiseAltitude()),
                  (double)var5.getZ() + Math.sin(var10) * 700.0
               );
               BlockPos var13 = Salvo.scatter(var3, var5, 700.0);
               DroneKind var14 = RAIDERS[var3.nextInt(RAIDERS.length)];
               float var15 = (float)Math.toDegrees(Math.atan2((double)var13.getZ() - var12.z, (double)var13.getX() - var12.x)) - 90.0F;
               DroneFlight var16 = var4.launch(var0, var14, var12, var15, var13, BlockPos.containing(var12), null);
               var16.setFit(DroneFit.complete(var14));
            }
         }
      }
   }

   private SettlementLife() {
   }
}
