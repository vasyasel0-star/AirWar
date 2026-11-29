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
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.RadarStation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class RadarBlockEntity
extends BlockEntity {
    private List<RadarContact> contacts = List.of();
    private int sweepCooldown;

    public RadarBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.RADAR.get(), blockPos, blockState);
    }

    public List<RadarContact> contacts() {
        return Collections.unmodifiableList(this.contacts);
    }

    private Vec3 antenna() {
        return Vec3.atCenterOf((Vec3i)this.worldPosition).add(0.0, 2.0, 0.0);
    }

    public void serverTick() {
        RadarStation.tick(this);
        if (--this.sweepCooldown > 0) {
            return;
        }
        this.sweepCooldown = AirSystemConfig.radarSweepTicks();
        ServerLevel serverLevel = (ServerLevel)this.level;
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        double d = AirSystemConfig.radarRange();
        double d2 = AirSystemConfig.friendlyRadius();
        Vec3 vec3 = this.antenna();
        ArrayList<RadarContact> arrayList = new ArrayList<RadarContact>();
        for (DroneFlight droneFlight : droneFlightManager.flights()) {
            Vec3 vec32;
            if (!droneFlight.state().isAirborne() || (vec32 = droneFlight.position()).distanceToSqr(vec3) > d * d || !RadarBlockEntity.visible(serverLevel, vec3, vec32)) continue;
            arrayList.add(new RadarContact(droneFlight.netId(), (float)vec32.x, (float)vec32.y, (float)vec32.z, droneFlight.yaw(), (float)droneFlight.velocity().length(), droneFlight.kind().ordinal(), DroneFlightManager.isFriendly(droneFlight, vec3, d2)));
        }
        this.contacts = arrayList;
        RadarStation.afterSweep(this);
    }

    private static boolean visible(ServerLevel serverLevel, Vec3 vec3, Vec3 vec32) {
        return true;
    }
}

