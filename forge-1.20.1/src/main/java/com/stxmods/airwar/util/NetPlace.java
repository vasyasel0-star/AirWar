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
 *  net.minecraft.core.Direction
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.content.net.DroneNetRoofBlock;
import com.stxmods.airwar.util.NetZone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class NetPlace {
    private NetPlace() {
    }

    public static void placed(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity) {
        if (!(blockState.getBlock() instanceof DroneNetRoofBlock)) {
            NetZone.placed(level, blockPos, blockState, livingEntity);
            return;
        }
        try {
            Direction direction;
            if (livingEntity != null && livingEntity.isShiftKeyDown()) {
                return;
            }
            Direction direction2 = direction = livingEntity != null ? livingEntity.getDirection() : Direction.NORTH;
            if (livingEntity != null && (livingEntity.getXRot() < -30.0f || livingEntity.getEyeY() < (double)blockPos.getY())) {
                direction = direction.getOpposite();
            }
            int n = direction.getStepX() == 0 ? -1 : (direction.getStepX() > 0 ? 0 : -2);
            int n3 = direction.getStepZ() == 0 ? -1 : (direction.getStepZ() > 0 ? 0 : -2);
            for (int i = 0; i < 3; ++i) {
                for (int j = 0; j < 3; ++j) {
                    int n4 = n + i;
                    int n5 = n3 + j;
                    BlockState blockState2 = (BlockState)((BlockState)blockState.setValue((Property)NetZone.GX, (Comparable)Integer.valueOf(i))).setValue((Property)NetZone.GY, (Comparable)Integer.valueOf(j));
                    if (n4 == 0 && n5 == 0) {
                        level.setBlock(blockPos, NetZone.roofConn((BlockGetter)level, blockPos, blockState2), 3);
                        continue;
                    }
                    BlockPos blockPos2 = blockPos.offset(n4, 0, n5);
                    if (!level.getBlockState(blockPos2).canBeReplaced()) continue;
                    level.setBlock(blockPos2, NetZone.roofConn((BlockGetter)level, blockPos2, blockState2), 3);
                }
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }
}

