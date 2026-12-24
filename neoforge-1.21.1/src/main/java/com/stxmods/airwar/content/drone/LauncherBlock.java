/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneKind;

import com.mojang.serialization.MapCodec;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.ImpactEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Launch rail for rocket-assisted drones (Shahed / Geran / Garpiya / Gerbera).
 * The drone block is placed on top of it. A rocket-launched drone started from
 * anywhere else misfires and explodes.
 */
public class LauncherBlock
extends Block {
    public static final MapCodec<LauncherBlock> CODEC = LauncherBlock.simpleCodec(LauncherBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box((double)0.0, (double)0.0, (double)0.0, (double)16.0, (double)16.0, (double)16.0);

    public LauncherBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)FACING, (Comparable)Direction.NORTH));
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING});
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        Direction facing = blockPlaceContext.getHorizontalDirection();
        if (!LauncherPartBlock.fits(blockPlaceContext, facing, this instanceof HeavyLauncherBlock)) {
            return null;
        }
        return (BlockState)this.defaultBlockState().setValue(FACING, facing);
    }

    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        LauncherPartBlock.heal(level, pos, state.getValue(FACING), this instanceof HeavyLauncherBlock);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        LauncherPartBlock.place(level, pos, state.getValue(FACING), this instanceof HeavyLauncherBlock);
    }

    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    /** Collision follows the big model. Vanilla only supports shapes reaching one block beyond their own cell. */
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        Direction facing = (Direction)state.getValue((Property)FACING);
        boolean heavy = this instanceof HeavyLauncherBlock;
        double x1 = heavy ? -9 : -6;
        double x2 = heavy ? 25 : 22;
        double z1 = heavy ? -16 : -6.5;
        double z2 = heavy ? 32 : 22.5;
        double top = context instanceof net.minecraft.world.phys.shapes.EntityCollisionContext e
                && e.getEntity() instanceof net.minecraft.world.entity.LivingEntity ? 24 : heavy ? 20 : 18;
        return switch (facing) {
            case EAST -> Block.box(16 - z2, 0, x1, 16 - z1, top, x2);
            case SOUTH -> Block.box(16 - x2, 0, 16 - z2, 16 - x1, top, 16 - z1);
            case WEST -> Block.box(z1, 0, 16 - x2, z2, top, 16 - x1);
            default -> Block.box(x1, 0, z1, x2, top, z2);
        };
    }

    protected void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!level.isClientSide && !blockState.is(blockState2.getBlock())) {
            LauncherPartBlock.clear(level, blockPos, blockState.getValue(FACING), this instanceof HeavyLauncherBlock);
            BlockPos above = blockPos.above();
            BlockEntity blockEntity = level.getBlockEntity(above);
            if (blockEntity instanceof DroneBlockEntity) {
                DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
                CargoStore.dropAt(level, above);
                Block.popResource((Level)level, (BlockPos)above, droneBlockEntity.toItem());
                level.removeBlock(above, false);
            }
        }
        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

    /** Missile-like drones: only the heavy launcher can start them. */
    public static boolean needsHeavy(DroneKind kind) {
        return kind == DroneKind.TU_141 || kind == DroneKind.PALIANYTSIA || kind == DroneKind.GERAN_5 || kind == DroneKind.FP_5;
    }

    /** Drones that need a launch rail. */
    public static boolean requiresLauncher(DroneKind droneKind) {
        return droneKind.getLaunch() == DroneKind.Launch.ROCKET;
    }

    /** Drones that cannot be connected to / launched from the bare ground (launcher-only, Shahed 101/107 included). */
    public static boolean groundBlocked(DroneKind kind) {
        return requiresLauncher(kind) || needsHeavy(kind) || kind == DroneKind.SHAHED_101 || kind == DroneKind.SHAHED_107;
    }

    /** True when the drone block at dronePos stands on a launcher. */
    public static boolean isOnLauncher(BlockGetter blockGetter, BlockPos dronePos) {
        Block below = blockGetter.getBlockState(dronePos.below()).getBlock();
        if (blockGetter.getBlockEntity(dronePos) instanceof DroneBlockEntity drone && needsHeavy(drone.getKind())) {
            return below instanceof HeavyLauncherBlock;
        }
        return below instanceof LauncherBlock;
    }

    /** Rocket fired on the ground: the drone blows up where it stands. */
    public static void misfire(ServerLevel serverLevel, BlockPos blockPos, DroneBlockEntity droneBlockEntity) {
        // no explosion: the player just gets an error (message is sent by the caller)
        serverLevel.playSound(null, blockPos, ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
    }
}
