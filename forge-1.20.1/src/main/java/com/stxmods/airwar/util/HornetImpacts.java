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
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.BellBlock
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.ButtonBlock
 *  net.minecraft.world.level.block.NoteBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 */
package com.stxmods.airwar.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class HornetImpacts {
    private HornetImpacts() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean onBlockHit(ServerLevel serverLevel, BlockHitResult blockHitResult, ServerPlayer serverPlayer) {
        try {
            String string;
            BlockPos blockPos = blockHitResult.getBlockPos();
            BlockState blockState = serverLevel.getBlockState(blockPos);
            Block block = blockState.getBlock();
            ResourceLocation resourceLocation = BuiltInRegistries.BLOCK.getKey(block);
            String string2 = string = resourceLocation == null ? "" : resourceLocation.getPath();
            if (string.contains("glass")) {
                return serverLevel.destroyBlock(blockPos, false, (Entity)serverPlayer);
            }
            if (block instanceof BellBlock) {
                BellBlock bellBlock = (BellBlock)block;
                bellBlock.onHit((Level)serverLevel, blockState, blockHitResult, (Player)serverPlayer, true);
                return false;
            }
            if (block instanceof ButtonBlock) {
                ButtonBlock buttonBlock = (ButtonBlock)block;
                if (!string.contains("stone")) {
                    buttonBlock.press(blockState, (Level)serverLevel, blockPos);
                    return false;
                }
            }
            if (!(block instanceof NoteBlock)) return false;
            blockState.attack((Level)serverLevel, blockPos, (Player)serverPlayer);
            return false;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return false;
    }
}

