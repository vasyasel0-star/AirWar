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
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.DoorBlock
 *  net.minecraft.world.level.block.StairBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.DoubleBlockHalf
 *  net.minecraft.world.level.block.state.properties.Half
 *  net.minecraft.world.level.block.state.properties.Property
 */
package com.stxmods.airwar.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;

public final class SettlementBuilder {
    private static final int PLACE = 20;
    private static final Block[] WALLS = new Block[]{Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.BRICKS, Blocks.DEEPSLATE_BRICKS};
    private static final Block[] COVERS = new Block[]{Blocks.DEEPSLATE_TILES, Blocks.BRICKS, Blocks.STONE_BRICKS};
    private static final Block[] SPOILED = new Block[]{Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE};

    public static void house(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, int n3, float f, RandomSource randomSource) {
        Block block = WALLS[randomSource.nextInt(WALLS.length)];
        SettlementBuilder.floor(serverLevel, blockPos, n, n2, f, randomSource);
        for (int i = 0; i < n3; ++i) {
            int n4 = blockPos.getY() + 1 + i * 4;
            SettlementBuilder.walls(serverLevel, blockPos.atY(n4), n, n2, block, f, randomSource, i == 0);
            if (i + 1 >= n3) continue;
            SettlementBuilder.slab(serverLevel, blockPos.atY(n4 + 3), n, n2, f, randomSource);
        }
        SettlementBuilder.roof(serverLevel, blockPos.atY(blockPos.getY() + n3 * 4 - 1), n, n2, block, COVERS[randomSource.nextInt(COVERS.length)], f, randomSource);
        if (f > 0.05f) {
            SettlementBuilder.rubble(serverLevel, blockPos, n, n2, f, randomSource);
        }
    }

    private static void floor(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, float f, RandomSource randomSource) {
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < n2; ++j) {
                BlockPos blockPos2 = blockPos.offset(i, 0, j);
                BlockState blockState = randomSource.nextFloat() < f * 0.4f ? Blocks.GRAVEL.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
                serverLevel.setBlock(blockPos2, blockState, 20);
                SettlementBuilder.clear(serverLevel, blockPos2.above(), 5);
            }
        }
    }

    private static void walls(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, Block block, float f, RandomSource randomSource, boolean bl) {
        int n3 = 1 + randomSource.nextInt(Math.max(1, n - 2));
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < n; ++j) {
                for (int k = 0; k < n2; ++k) {
                    boolean bl2;
                    boolean bl3 = bl2 = j == 0 || k == 0 || j == n - 1 || k == n2 - 1;
                    if (!bl2) continue;
                    BlockPos blockPos2 = blockPos.offset(j, i, k);
                    if (randomSource.nextFloat() < f * (0.35f + 0.25f * (float)i)) {
                        serverLevel.setBlock(blockPos2, Blocks.AIR.defaultBlockState(), 20);
                        continue;
                    }
                    if (bl && k == 0 && j == n3 && i < 2) {
                        SettlementBuilder.door(serverLevel, blockPos.offset(j, 0, k), f, randomSource);
                        continue;
                    }
                    if (i == 1 && j % 3 == 1 && k % 3 == 1) {
                        serverLevel.setBlock(blockPos2, f > 0.05f && randomSource.nextFloat() < f ? Blocks.AIR.defaultBlockState() : Blocks.GLASS_PANE.defaultBlockState(), 20);
                        continue;
                    }
                    serverLevel.setBlock(blockPos2, SettlementBuilder.weathered(block, f, randomSource), 20);
                }
            }
        }
    }

    private static void door(ServerLevel serverLevel, BlockPos blockPos, float f, RandomSource randomSource) {
        if (randomSource.nextFloat() < f) {
            serverLevel.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 20);
            serverLevel.setBlock(blockPos.above(), Blocks.AIR.defaultBlockState(), 20);
            return;
        }
        BlockState blockState = (BlockState)((BlockState)Blocks.OAK_DOOR.defaultBlockState().setValue((Property)DoorBlock.FACING, (Comparable)Direction.NORTH)).setValue((Property)DoorBlock.HALF, (Comparable)DoubleBlockHalf.LOWER);
        serverLevel.setBlock(blockPos, blockState, 20);
        serverLevel.setBlock(blockPos.above(), (BlockState)blockState.setValue((Property)DoorBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 20);
    }

    private static void slab(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, float f, RandomSource randomSource) {
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < n2; ++j) {
                if (randomSource.nextFloat() < f * 0.7f) continue;
                serverLevel.setBlock(blockPos.offset(i, 0, j), Blocks.OAK_PLANKS.defaultBlockState(), 20);
            }
        }
    }

    private static void roof(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, Block block, Block block2, float f, RandomSource randomSource) {
        boolean bl = n >= n2;
        int n3 = bl ? n2 : n;
        int n4 = bl ? n : n2;
        int n5 = Math.max(2, Math.min(3, (n3 - 1) / 2));
        for (int i = 0; i <= n5; ++i) {
            int n6;
            int n7;
            int n8 = blockPos.getY() + 1 + i;
            int n9 = i - 1;
            int n10 = n3 - i;
            if (n9 > n10) break;
            for (n7 = -1; n7 <= n4; ++n7) {
                SettlementBuilder.put(serverLevel, blockPos, bl, n7, n8, n9, SettlementBuilder.slope(block2, bl, false), f, randomSource);
                SettlementBuilder.put(serverLevel, blockPos, bl, n7, n8, n10, SettlementBuilder.slope(block2, bl, true), f, randomSource);
                if (i != n5) continue;
                for (n6 = n9 + 1; n6 < n10; ++n6) {
                    SettlementBuilder.put(serverLevel, blockPos, bl, n7, n8, n6, block2.defaultBlockState(), f, randomSource);
                }
            }
            for (n7 = 0; n7 < 2; ++n7) {
                n6 = n7 == 0 ? 0 : n4 - 1;
                for (int j = n9 + 1; j < n10; ++j) {
                    SettlementBuilder.put(serverLevel, blockPos, bl, n6, n8, j, SettlementBuilder.weathered(block, f, randomSource), f, randomSource);
                }
            }
        }
    }

    private static BlockState slope(Block block, boolean bl, boolean bl2) {
        Direction direction = bl ? (bl2 ? Direction.SOUTH : Direction.NORTH) : (bl2 ? Direction.EAST : Direction.WEST);
        return (BlockState)((BlockState)SettlementBuilder.stairsOf(block).defaultBlockState().setValue((Property)StairBlock.FACING, (Comparable)direction)).setValue((Property)BlockStateProperties.HALF, (Comparable)Half.BOTTOM);
    }

    private static Block stairsOf(Block block) {
        if (block == Blocks.BRICKS) {
            return Blocks.BRICK_STAIRS;
        }
        if (block == Blocks.STONE_BRICKS) {
            return Blocks.STONE_BRICK_STAIRS;
        }
        return Blocks.DEEPSLATE_TILE_STAIRS;
    }

    private static void put(ServerLevel serverLevel, BlockPos blockPos, boolean bl, int n, int n2, int n3, BlockState blockState, float f, RandomSource randomSource) {
        if (randomSource.nextFloat() < f * 0.8f) {
            return;
        }
        int n4 = bl ? n : n3;
        int n5 = bl ? n3 : n;
        serverLevel.setBlock(new BlockPos(blockPos.getX() + n4, n2, blockPos.getZ() + n5), blockState, 20);
    }

    private static void rubble(ServerLevel serverLevel, BlockPos blockPos, int n, int n2, float f, RandomSource randomSource) {
        int n3 = (int)((float)(n * n2) * f * 0.5f);
        for (int i = 0; i < n3; ++i) {
            BlockPos blockPos2 = blockPos.offset(randomSource.nextInt(n + 4) - 2, 1, randomSource.nextInt(n2 + 4) - 2);
            if (!serverLevel.getBlockState(blockPos2).isAir()) continue;
            serverLevel.setBlock(blockPos2, switch (randomSource.nextInt(6)) {
                case 0, 1 -> Blocks.COBBLESTONE.defaultBlockState();
                case 2 -> Blocks.MOSS_BLOCK.defaultBlockState();
                case 3 -> Blocks.MOSS_CARPET.defaultBlockState();
                case 4 -> Blocks.COBWEB.defaultBlockState();
                default -> Blocks.GRAVEL.defaultBlockState();
            }, 20);
        }
    }

    private static BlockState weathered(Block block, float f, RandomSource randomSource) {
        if (randomSource.nextFloat() < f * 0.6f) {
            return SPOILED[randomSource.nextInt(SPOILED.length)].defaultBlockState();
        }
        return block.defaultBlockState();
    }

    private static void clear(ServerLevel serverLevel, BlockPos blockPos, int n) {
        for (int i = 0; i < n; ++i) {
            BlockPos blockPos2 = blockPos.above(i);
            if (serverLevel.getBlockState(blockPos2).isAir()) continue;
            serverLevel.setBlock(blockPos2, Blocks.AIR.defaultBlockState(), 20);
        }
    }

    private SettlementBuilder() {
    }
}

