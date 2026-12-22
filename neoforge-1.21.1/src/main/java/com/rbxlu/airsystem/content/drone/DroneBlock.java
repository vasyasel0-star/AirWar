/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import com.stxmods.airwar.content.drone.CargoStore;

import com.mojang.serialization.MapCodec;
import com.stxmods.airwar.content.assembly.DroneFuel;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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

public class DroneBlock extends BaseEntityBlock {
   public static final MapCodec<DroneBlock> CODEC = simpleCodec(DroneBlock::new);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);

   public DroneBlock(Properties var1) {
      super(var1);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(new Property[]{FACING});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      return (BlockState)this.defaultBlockState().setValue(FACING, var1.getHorizontalDirection().getOpposite());
   }

   protected VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return SHAPE;
   }

   protected RenderShape getRenderShape(BlockState var1) {
      return RenderShape.INVISIBLE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new DroneBlockEntity(var1, var2);
   }

   protected boolean canSurvive(BlockState var1, LevelReader var2, BlockPos var3) {
      return var2.getBlockState(var3.below()).isSolid();
   }

   protected BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
      return var2 == Direction.DOWN && !this.canSurvive(var1, var4, var5)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(var1, var2, var3, var4, var5, var6);
   }

   protected ItemInteractionResult useItemOn(ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7) {
      if (var3.getBlockEntity(var4) instanceof DroneBlockEntity var8) {
         int var10 = DroneFuel.enduranceOf(var8.getKind(), var1);
         if (var10 <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         } else if (var3.isClientSide) {
            return ItemInteractionResult.SUCCESS;
         } else if (!var8.refuel(var10)) {
            return ItemInteractionResult.CONSUME;
         } else {
            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            var3.playSound(null, var4, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7F, 1.4F);
            var5.displayClientMessage(Component.translatable("message.airwar.drone.refuelled"), true);
            return ItemInteractionResult.CONSUME;
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (CargoStore.open(var2, var3, var4)) {
         return InteractionResult.sidedSuccess(var2.isClientSide());
      } else if (var2.isClientSide) {
      if (var4.getMainHandItem().getItem() instanceof com.rbxlu.airsystem.content.item.RemoteControlItem) {
         return InteractionResult.PASS;
      }
         return InteractionResult.SUCCESS;
      } else if (var4.isShiftKeyDown() && var2.getBlockEntity(var3) instanceof DroneBlockEntity var6) {
         ItemStack var8 = var6.toItem();
         if (!var4.addItem(var8)) {
            popResource(var2, var3, var8);
         }

         var2.removeBlock(var3, false);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }

   public BlockState playerWillDestroy(Level var1, BlockPos var2, BlockState var3, Player var4) {
      CargoStore.dropAt(var1, var2);
      if (!var1.isClientSide && !var4.isCreative() && var1.getBlockEntity(var2) instanceof DroneBlockEntity var5) {
         popResource(var1, var2, var5.toItem());
      }

      return super.playerWillDestroy(var1, var2, var3, var4);
   }

   public ItemStack getCloneItemStack(LevelReader var1, BlockPos var2, BlockState var3) {
      return var1.getBlockEntity(var2) instanceof DroneBlockEntity var4 ? var4.toItem() : ItemStack.EMPTY;
   }
}
