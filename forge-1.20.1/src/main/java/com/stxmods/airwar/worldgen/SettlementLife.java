/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.worldgen;

import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.Salvo;
import com.stxmods.airwar.worldgen.RuinedWorld;
import com.stxmods.airwar.worldgen.Settlement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class SettlementLife {
    private static final int RAID_INTERVAL = 1200;
    private static final double INBOUND = 700.0;
    private static final DroneKind[] RAIDERS = new DroneKind[]{DroneKind.SHAHED_136, DroneKind.SHAHED_136, DroneKind.GERAN_2, DroneKind.GERAN_2, DroneKind.SHAHED_131, DroneKind.GARPIYA_A1, DroneKind.GERBERA, DroneKind.GERBERA};
    private static int timer;

    public static void tick(MinecraftServer minecraftServer) {
        boolean bl;
        boolean bl2 = bl = ++timer % 1200 == 0;
        if (!bl) {
            return;
        }
        for (ServerLevel serverLevel : minecraftServer.getAllLevels()) {
            if (!RuinedWorld.isRuined((Level)serverLevel) || serverLevel.players().isEmpty()) continue;
            for (ServerPlayer serverPlayer : serverLevel.players()) {
                if (!bl) continue;
                SettlementLife.considerRaid(serverLevel, serverPlayer);
            }
        }
    }

    private static void considerRaid(ServerLevel serverLevel, ServerPlayer serverPlayer) {
        Settlement settlement = Settlement.covering(serverLevel.getSeed(), serverPlayer.chunkPosition());
        if (settlement == null || !settlement.intact() || (settlement.seed() & 3L) != 0L) {
            return;
        }
        RandomSource randomSource = serverLevel.getRandom();
        if (randomSource.nextFloat() > 0.35f) {
            return;
        }
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        BlockPos blockPos = settlement.centre().getMiddleBlockPosition(serverLevel.getHeight(Heightmap.Types.WORLD_SURFACE, settlement.centre().getMiddleBlockX(), settlement.centre().getMiddleBlockZ()));
        double d = randomSource.nextDouble() * Math.PI * 2.0;
        int n = 1 + randomSource.nextInt(settlement.kind() == Settlement.Kind.CITY ? 3 : 2);
        for (int i = 0; i < n; ++i) {
            if (droneFlightManager.flights().size() >= AirSystemConfig.maxFlights()) {
                return;
            }
            double d2 = d + ((double)i - (double)n / 2.0) * 0.05;
            Vec3 vec3 = new Vec3((double)blockPos.getX() + Math.cos(d2) * 700.0, (double)(blockPos.getY() + AirSystemConfig.cruiseAltitude()), (double)blockPos.getZ() + Math.sin(d2) * 700.0);
            BlockPos blockPos2 = Salvo.scatter(randomSource, blockPos, 700.0);
            DroneKind droneKind = RAIDERS[randomSource.nextInt(RAIDERS.length)];
            float f = (float)Math.toDegrees(Math.atan2((double)blockPos2.getZ() - vec3.z, (double)blockPos2.getX() - vec3.x)) - 90.0f;
            DroneFlight droneFlight = droneFlightManager.launch(serverLevel, droneKind, vec3, f, blockPos2, BlockPos.containing((Position)vec3), null);
            droneFlight.setFit(DroneFit.complete(droneKind));
        }
    }

    private SettlementLife() {
    }
}

