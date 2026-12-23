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
 *  com.mojang.serialization.MapCodec
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.world.Containers
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.ItemInteractionResult
 *  net.minecraft.world.MenuProvider
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.BaseEntityBlock
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.DirectionProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.stxmods.airwar.content.assembly;

import com.mojang.serialization.MapCodec;
import com.stxmods.airwar.content.assembly.AssemblyBenchBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AssemblyBenchBlock
extends BaseEntityBlock {
    
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** false = main half (block entity, model, drop), true = second half. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty EXTENSION =
          net.minecraft.world.level.block.state.properties.BooleanProperty.create("extension");

    public AssemblyBenchBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENSION, false));
    }

    

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EXTENSION);
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState state = this.defaultBlockState().setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite());
      BlockPos other = partner(state, blockPlaceContext.getClickedPos());
      Level level = blockPlaceContext.getLevel();
      boolean free = level.getBlockState(other).canBeReplaced(blockPlaceContext)
            && level.getWorldBorder().isWithinBounds(other)
            && level.isUnobstructed(state, other, CollisionContext.empty());
      return free ? state : null;
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        // outline of the whole table, whichever half is aimed at
      Direction side = toPartner(blockState);
      int x = side.getStepX() * 16;
      int z = side.getStepZ() * 16;
      return Block.box(Math.min(0, x), 0.0, Math.min(0, z), 16 + Math.max(0, x), 14.0, 16 + Math.max(0, z));
    }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);
   }

   private static Direction toPartner(BlockState state) {
      Direction side = state.getValue(FACING).getClockWise();
      return state.getValue(EXTENSION) ? side.getOpposite() : side;
   }

   private static BlockPos partner(BlockState state, BlockPos pos) {
      return pos.relative(toPartner(state));
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
      level.setBlock(partner(state, pos), state.setValue(EXTENSION, true), 3);
   }

    public RenderShape getRenderShape(BlockState blockState) {
        return blockState.getValue(EXTENSION) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return blockState.getValue(EXTENSION) ? null : new AssemblyBenchBlockEntity(blockPos, blockState);
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
      if (blockState.getValue(EXTENSION)) {
         blockPos = partner(blockState, blockPos);
      }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof AssemblyBenchBlockEntity && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            AssemblyBenchBlockEntity assemblyBenchBlockEntity = (AssemblyBenchBlockEntity)blockEntity;
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, (MenuProvider)assemblyBenchBlockEntity, blockPos);
        }
        return InteractionResult.CONSUME;
    }

    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        BlockEntity blockEntity;
        if (!blockState.is(blockState2.getBlock()) && (blockEntity = level.getBlockEntity(blockPos)) instanceof AssemblyBenchBlockEntity) {
            AssemblyBenchBlockEntity assemblyBenchBlockEntity = (AssemblyBenchBlockEntity)blockEntity;
            Containers.dropContents((Level)level, (BlockPos)blockPos, assemblyBenchBlockEntity.contents());
        }
      if (!blockState.is(blockState2.getBlock())) {
         BlockPos other = partner(blockState, blockPos);
         BlockState half = level.getBlockState(other);
         if (half.is(this) && half.getValue(EXTENSION) != blockState.getValue(EXTENSION) && half.getValue(FACING) == blockState.getValue(FACING)) {
            if (blockState.getValue(EXTENSION)) {
               level.destroyBlock(other, true); // the main half carries the drop and the contents
            } else {
               level.removeBlock(other, false);
            }
         }
      }

        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

   @Override
   public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      // creative: breaking the second half must not drop the table
      if (!level.isClientSide && player.isCreative() && state.getValue(EXTENSION)) {
         BlockPos main = partner(state, pos);
         if (level.getBlockState(main).is(this)) {
            level.destroyBlock(main, false, player);
         }
      }
      super.playerWillDestroy(level, pos, state, player);
   }
}
