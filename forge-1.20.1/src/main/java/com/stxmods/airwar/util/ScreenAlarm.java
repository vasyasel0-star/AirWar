/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityTicker
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  com.stxmods.airwar.network.IPayloadContext
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.stxmods.airwar.util.RadarStation;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.stxmods.airwar.network.IPayloadContext;

public final class ScreenAlarm {
    private static final Map<Object, AirRaidSirenBlockEntity> OWN = new WeakHashMap<Object, AirRaidSirenBlockEntity>();

    public static BlockState sirenState() {
        return ((Block)ModBlocks.AIR_RAID_SIREN.get()).defaultBlockState();
    }

    private ScreenAlarm() {
    }

    public static BlockEntityTicker ticker(Level level2, BlockEntityType blockEntityType) {
        if (level2 == null) {
            return null;
        }
        Objects.requireNonNull(level2);
        if (blockEntityType != ModBlockEntities.RADAR_SCREEN.get()) {
            return null;
        }
        return (level, blockPos, blockState, radarScreenBlockEntity) -> ScreenAlarm.tick((RadarScreenBlockEntity)radarScreenBlockEntity);
    }

    private static void tick(RadarScreenBlockEntity radarScreenBlockEntity) {
        try {
            AirRaidSirenBlockEntity airRaidSirenBlockEntity = OWN.get((Object)radarScreenBlockEntity);
            if (airRaidSirenBlockEntity != null) {
                airRaidSirenBlockEntity.serverTick();
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    private static AirRaidSirenBlockEntity own(RadarScreenBlockEntity radarScreenBlockEntity, boolean bl) {
        AirRaidSirenBlockEntity airRaidSirenBlockEntity = OWN.get((Object)radarScreenBlockEntity);
        if (airRaidSirenBlockEntity == null && bl) {
            airRaidSirenBlockEntity = new AirRaidSirenBlockEntity(radarScreenBlockEntity.getBlockPos(), ScreenAlarm.sirenState());
            airRaidSirenBlockEntity.virtualFlag = true;
            airRaidSirenBlockEntity.setLevel(radarScreenBlockEntity.getLevel());
            OWN.put((Object)radarScreenBlockEntity, airRaidSirenBlockEntity);
        }
        return airRaidSirenBlockEntity;
    }

    public static boolean remote(IPayloadContext iPayloadContext, RemoteActionPayload remoteActionPayload) {
        try {
            double d;
            double d2;
            int n = remoteActionPayload.action();
            if (n != 100 && n != 101) {
                return false;
            }
            Player player = iPayloadContext.player();
            if (!(player instanceof ServerPlayer)) {
                return false;
            }
            ServerPlayer serverPlayer = (ServerPlayer)player;
            BlockPos blockPos = remoteActionPayload.target();
            Level level = serverPlayer.level();
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (!(blockEntity instanceof RadarScreenBlockEntity)) {
                return false;
            }
            double d3 = (double)blockPos.getX() - serverPlayer.getX();
            if (d3 * d3 + (d2 = (double)blockPos.getY() - serverPlayer.getY()) * d2 + (d = (double)blockPos.getZ() - serverPlayer.getZ()) * d > 9216.0) {
                return true;
            }
            RadarScreenBlockEntity radarScreenBlockEntity = (RadarScreenBlockEntity)blockEntity;
            boolean bl = n == 100;
            int n2 = 0;
            AirRaidSirenBlockEntity airRaidSirenBlockEntity = ScreenAlarm.own(radarScreenBlockEntity, bl);
            if (airRaidSirenBlockEntity != null) {
                if (bl && !airRaidSirenBlockEntity.isActive()) {
                    airRaidSirenBlockEntity.sound(true, null);
                    ++n2;
                } else if (!bl && airRaidSirenBlockEntity.isActive()) {
                    airRaidSirenBlockEntity.sound(false, null);
                    ++n2;
                }
            }
            for (BlockPos blockPos2 : radarScreenBlockEntity.stations()) {
                BlockEntity blockEntity2 = level.getBlockEntity(blockPos2);
                if (!(blockEntity2 instanceof RadarBlockEntity)) continue;
                RadarStation.ownSiren((RadarBlockEntity)blockEntity2, bl);
                ++n2;
            }
            for (BlockPos blockPos2 : new ArrayList<BlockPos>(AirRaidSirenBlockEntity.registered(level))) {
                BlockEntity blockEntity3;
                double d4;
                double d5;
                double d6 = blockPos2.getX() - blockPos.getX();
                if (d6 * d6 + (d5 = (double)(blockPos2.getY() - blockPos.getY())) * d5 + (d4 = (double)(blockPos2.getZ() - blockPos.getZ())) * d4 > 36864.0 || !((blockEntity3 = level.getBlockEntity(blockPos2)) instanceof AirRaidSirenBlockEntity)) continue;
                AirRaidSirenBlockEntity airRaidSirenBlockEntity2 = (AirRaidSirenBlockEntity)blockEntity3;
                if (bl && !airRaidSirenBlockEntity2.isActive()) {
                    airRaidSirenBlockEntity2.sound(true, null);
                    ++n2;
                    continue;
                }
                if (bl || !airRaidSirenBlockEntity2.isActive()) continue;
                airRaidSirenBlockEntity2.sound(false, null);
                ++n2;
            }
            serverPlayer.displayClientMessage((Component)Component.literal((String)((bl ? "\u0412\u041e\u0417\u0414\u0423\u0428\u041d\u0410\u042f \u0422\u0420\u0415\u0412\u041e\u0413\u0410" : "\u041e\u0442\u0431\u043e\u0439 \u0442\u0440\u0435\u0432\u043e\u0433\u0438") + " \u2014 \u0441\u0438\u0440\u0435\u043d: " + n2)), true);
            return true;
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
            return false;
        }
    }
}

