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
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.IntegerProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.stxmods.airwar.content.net.DroneNetRoofBlock;
import com.rbxlu.airsystem.content.net.NetMountBlock;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class NetZone {
    public static final int LEN = 3;
    public static final int HEI = 2;
    public static final IntegerProperty GX = IntegerProperty.create((String)"gx", (int)0, (int)5);
    public static final IntegerProperty GY = IntegerProperty.create((String)"gy", (int)0, (int)2);
    private static final Direction[] H = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static VoxelShape[] SH;

    private NetZone() {
    }

    private static BooleanProperty prop(int n) {
        return n == 0 ? DroneNetBlock.NORTH : (n == 1 ? DroneNetBlock.EAST : (n == 2 ? DroneNetBlock.SOUTH : DroneNetBlock.WEST));
    }

    public static VoxelShape shape(BlockState blockState) {
        if (SH == null) {
            VoxelShape[] voxelShapeArray = new VoxelShape[]{Block.box((double)7.0, (double)0.0, (double)0.0, (double)9.0, (double)16.0, (double)8.0), Block.box((double)8.0, (double)0.0, (double)7.0, (double)16.0, (double)16.0, (double)9.0), Block.box((double)7.0, (double)0.0, (double)8.0, (double)9.0, (double)16.0, (double)16.0), Block.box((double)0.0, (double)0.0, (double)7.0, (double)8.0, (double)16.0, (double)9.0)};
            VoxelShape[] voxelShapeArray2 = new VoxelShape[16];
            for (int i = 0; i < 16; ++i) {
                VoxelShape voxelShape = Block.box((double)7.0, (double)0.0, (double)7.0, (double)9.0, (double)16.0, (double)9.0);
                for (int j = 0; j < 4; ++j) {
                    if ((i >> j & 1) == 0) continue;
                    voxelShape = Shapes.or((VoxelShape)voxelShape, (VoxelShape)voxelShapeArray[j]);
                }
                voxelShapeArray2[i] = voxelShape;
            }
            SH = voxelShapeArray2;
        }
        int n = 0;
        for (int i = 0; i < 4; ++i) {
            if (!((Boolean)blockState.getValue((Property)NetZone.prop(i))).booleanValue()) continue;
            n |= 1 << i;
        }
        return SH[n];
    }

    public static boolean connects(BlockGetter blockGetter, BlockPos blockPos, Direction direction, Direction.Axis axis) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        Block block = blockState.getBlock();
        if (block instanceof DroneNetRoofBlock) {
            return false;
        }
        if (block instanceof DroneNetBlock) {
            Direction.Axis axis2 = (Direction.Axis)blockState.getValue(DroneNetBlock.AXIS);
            return direction.getAxis() == axis ? (axis2 == axis ? true : true) : axis2 == direction.getAxis();
        }
        if (block instanceof NetMountBlock) {
            return true;
        }
        return blockState.isFaceSturdy(blockGetter, blockPos2, direction.getOpposite());
    }

    public static BlockState roofConn(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState) {
        for (int i = 0; i < 4; ++i) {
            boolean bl = blockGetter.getBlockState(blockPos.relative(H[i])).getBlock() instanceof DroneNetRoofBlock;
            blockState = (BlockState)blockState.setValue((Property)NetZone.prop(i), (Comparable)Boolean.valueOf(bl));
        }
        return blockState;
    }

    public static void props(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{GX, GY});
    }

    public static void heal(Level level, BlockPos blockPos, BlockState blockState) {
        try {
            BlockState blockState2;
            Block block = blockState.getBlock();
            BlockState blockState3 = blockState2 = block instanceof DroneNetRoofBlock ? NetZone.roofConn((BlockGetter)level, blockPos, blockState) : DroneNetBlock.connected((BlockGetter)level, blockPos, blockState);
            if (blockState2 != blockState) {
                level.setBlock(blockPos, blockState2, 2);
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public static boolean noDrop(Player player) {
        return player.isShiftKeyDown();
    }

    public static void placed(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity) {
        Objects.requireNonNull(level);
        if (livingEntity != null && livingEntity.isShiftKeyDown()) {
            return;
        }
        try {
            Block block = blockState.getBlock();
            if (block instanceof DroneNetRoofBlock) {
                for (int i = -1; i <= 1; ++i) {
                    for (int j = -1; j <= 1; ++j) {
                        BlockState blockState2 = (BlockState)((BlockState)blockState.setValue((Property)GX, (Comparable)Integer.valueOf(i + 1))).setValue((Property)GY, (Comparable)Integer.valueOf(j + 1));
                        if (i == 0 && j == 0) {
                            level.setBlock(blockPos, NetZone.roofConn((BlockGetter)level, blockPos, blockState2), 3);
                            continue;
                        }
                        BlockPos blockPos2 = blockPos.offset(i, 0, j);
                        if (!level.getBlockState(blockPos2).canBeReplaced()) continue;
                        level.setBlock(blockPos2, NetZone.roofConn((BlockGetter)level, blockPos2, blockState2), 3);
                    }
                }
                return;
            }
            Direction.Axis axis = (Direction.Axis)blockState.getValue(DroneNetBlock.AXIS);
            if (axis == Direction.Axis.Y) {
                return;
            }
            Direction direction = livingEntity != null ? livingEntity.getDirection() : Direction.NORTH;
            Direction direction2 = direction.getClockWise();
            int n = direction2.getStepX() + direction2.getStepZ() > 0 ? 1 : -1;
            for (int i = 0; i < 3; ++i) {
                for (int j = 0; j < 2; ++j) {
                    int n2 = -1 > 0 ? i : i - 1;
                    int n3 = axis == Direction.Axis.X ? n2 : 0;
                    int n4 = axis == Direction.Axis.X ? 0 : n2;
                    BlockPos blockPos3 = blockPos.offset(n3, j, n4);
                    BlockState blockState3 = (BlockState)((BlockState)blockState.setValue((Property)GX, (Comparable)Integer.valueOf(i))).setValue((Property)GY, (Comparable)Integer.valueOf(j));
                    if (n2 == 0 && j == 0) {
                        level.setBlock(blockPos, DroneNetBlock.connected((BlockGetter)level, blockPos, blockState3), 3);
                        continue;
                    }
                    if (!level.getBlockState(blockPos3).canBeReplaced()) continue;
                    level.setBlock(blockPos3, DroneNetBlock.connected((BlockGetter)level, blockPos3, blockState3), 3);
                }
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public static void will(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        Objects.requireNonNull(level);
        if (player.isShiftKeyDown()) {
            return;
        }
        try {
            Block block = blockState.getBlock();
            if (!(block instanceof DroneNetBlock)) {
                return;
            }
            int n = (Integer)blockState.getValue((Property)GX);
            int n2 = (Integer)blockState.getValue((Property)GY);
            BlockState blockState2 = Blocks.AIR.defaultBlockState();
            if (block instanceof DroneNetRoofBlock) {
                BlockPos blockPos2 = blockPos.offset(-n, 0, -n2);
                for (int i = 0; i < 3; ++i) {
                    for (int j = 0; j < 3; ++j) {
                        BlockState blockState3;
                        BlockPos blockPos3 = blockPos2.offset(i, 0, j);
                        if (blockPos3.equals(blockPos) || (blockState3 = level.getBlockState(blockPos3)).getBlock() != block || (Integer)blockState3.getValue((Property)GX) != i || (Integer)blockState3.getValue((Property)GY) != j) continue;
                        level.setBlock(blockPos3, blockState2, 3);
                    }
                }
                return;
            }
            Direction.Axis axis = (Direction.Axis)blockState.getValue(DroneNetBlock.AXIS);
            if (axis == Direction.Axis.Y) {
                return;
            }
            boolean bl = axis == Direction.Axis.X;
            BlockPos blockPos4 = bl ? blockPos.offset(-n, -n2, 0) : blockPos.offset(0, -n2, -n);
            for (int i = 0; i < 3; ++i) {
                for (int j = 0; j < 2; ++j) {
                    BlockState blockState4;
                    BlockPos blockPos5;
                    BlockPos blockPos6 = blockPos5 = bl ? blockPos4.offset(i, j, 0) : blockPos4.offset(0, j, i);
                    if (blockPos5.equals(blockPos) || (blockState4 = level.getBlockState(blockPos5)).getBlock() != block || blockState4.getValue(DroneNetBlock.AXIS) != axis || (Integer)blockState4.getValue((Property)GX) != i || (Integer)blockState4.getValue((Property)GY) != j) continue;
                    level.setBlock(blockPos5, blockState2, 3);
                }
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }
}

