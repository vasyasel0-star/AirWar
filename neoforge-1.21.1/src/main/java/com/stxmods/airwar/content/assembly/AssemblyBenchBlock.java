/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.assembly;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AssemblyBenchBlock extends BaseEntityBlock {
   public static final MapCodec<AssemblyBenchBlock> CODEC = simpleCodec(AssemblyBenchBlock::new);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   /** false = main half (block entity, model, drop), true = second half. */
   public static final net.minecraft.world.level.block.state.properties.BooleanProperty EXTENSION =
         net.minecraft.world.level.block.state.properties.BooleanProperty.create("extension");

   public AssemblyBenchBlock(Properties var1) {
      super(var1);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENSION, false));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(FACING, EXTENSION);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      BlockState state = this.defaultBlockState().setValue(FACING, var1.getHorizontalDirection().getOpposite());
      BlockPos other = partner(state, var1.getClickedPos());
      Level level = var1.getLevel();
      boolean free = level.getBlockState(other).canBeReplaced(var1)
            && level.getWorldBorder().isWithinBounds(other)
            && level.isUnobstructed(state, other, CollisionContext.empty());
      return free ? state : null;
   }

   protected VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      // outline of the whole table, whichever half is aimed at
      Direction side = toPartner(var1);
      int x = side.getStepX() * 16;
      int z = side.getStepZ() * 16;
      return Block.box(Math.min(0, x), 0.0, Math.min(0, z), 16 + Math.max(0, x), 14.0, 16 + Math.max(0, z));
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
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

   protected RenderShape getRenderShape(BlockState var1) {
      return var1.getValue(EXTENSION) ? RenderShape.INVISIBLE : RenderShape.MODEL;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return var2.getValue(EXTENSION) ? null : new AssemblyBenchBlockEntity(var1, var2);
   }

   protected ItemInteractionResult useItemOn(ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7) {
      if (var2.getValue(EXTENSION)) {
         var4 = partner(var2, var4);
      }

      if (var3.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      } else {
         if (var3.getBlockEntity(var4) instanceof AssemblyBenchBlockEntity var8) {
            var5.openMenu(var8, var4);
         }

         return ItemInteractionResult.CONSUME;
      }
   }

   protected void onRemove(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (!var1.is(var4.getBlock()) && var2.getBlockEntity(var3) instanceof AssemblyBenchBlockEntity var6) {
         Containers.dropContents(var2, var3, var6.contents());
      }

      if (!var1.is(var4.getBlock())) {
         BlockPos other = partner(var1, var3);
         BlockState half = var2.getBlockState(other);
         if (half.is(this) && half.getValue(EXTENSION) != var1.getValue(EXTENSION) && half.getValue(FACING) == var1.getValue(FACING)) {
            if (var1.getValue(EXTENSION)) {
               var2.destroyBlock(other, true); // the main half carries the drop and the contents
            } else {
               var2.removeBlock(other, false);
            }
         }
      }

      super.onRemove(var1, var2, var3, var4, var5);
   }

   @Override
   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      // creative: breaking the second half must not drop the table
      if (!level.isClientSide && player.isCreative() && state.getValue(EXTENSION)) {
         BlockPos main = partner(state, pos);
         if (level.getBlockState(main).is(this)) {
            level.destroyBlock(main, false, player);
         }
      }
      return super.playerWillDestroy(level, pos, state, player);
   }
}
