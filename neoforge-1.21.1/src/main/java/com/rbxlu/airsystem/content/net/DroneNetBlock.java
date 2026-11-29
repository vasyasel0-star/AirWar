/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.net;

import com.mojang.serialization.MapCodec;
import com.stxmods.airwar.util.NetPlace;
import com.stxmods.airwar.util.NetZone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DroneNetBlock extends Block {
   public static final MapCodec<DroneNetBlock> CODEC = simpleCodec(DroneNetBlock::new);
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
   public static final BooleanProperty EAST = BlockStateProperties.EAST;
   public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
   public static final BooleanProperty WEST = BlockStateProperties.WEST;
   static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   static final BooleanProperty[] PROPS = new BooleanProperty[]{NORTH, EAST, SOUTH, WEST};
   private static final VoxelShape X_SHAPE = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
   private static final VoxelShape Z_SHAPE = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
   private static final VoxelShape[] ARMS = new VoxelShape[]{
      Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 6.0),
      Block.box(10.0, 0.0, 6.0, 16.0, 16.0, 10.0),
      Block.box(6.0, 0.0, 10.0, 10.0, 16.0, 16.0),
      Block.box(0.0, 0.0, 6.0, 6.0, 16.0, 10.0)
   };
   private static final VoxelShape[][] SHAPES = new VoxelShape[2][16];

   public DroneNetBlock(Properties var1) {
      super(var1);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(AXIS, Axis.X))
                     .setValue(NORTH, Boolean.FALSE))
                  .setValue(EAST, Boolean.FALSE))
               .setValue(SOUTH, Boolean.FALSE))
            .setValue(WEST, Boolean.FALSE)
      );
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      NetZone.props(var1);
      var1.add(new Property[]{AXIS, NORTH, EAST, SOUTH, WEST});
   }

   public static BlockState connected(BlockGetter var0, BlockPos var1, BlockState var2) {
      Axis var3 = (Axis)var2.getValue(AXIS);
      BlockState var4 = var2;

      for (int var5 = 0; var5 < 4; var5++) {
         boolean var6 = connects(var0, var1, HORIZONTALS[var5], var3);
         var4 = (BlockState)var4.setValue(PROPS[var5], var6);
      }

      return var4;
   }

   static boolean connects(BlockGetter var0, BlockPos var1, Direction var2, Axis var3) {
      return NetZone.connects(var0, var1, var2, var3);
   }

   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      Axis var2 = var1.getHorizontalDirection().getClockWise().getAxis();
      BlockState var3 = (BlockState)this.defaultBlockState().setValue(AXIS, var2);
      return connected(var1.getLevel(), var1.getClickedPos(), var3);
   }

   protected VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return NetZone.shape(var1);
   }

   protected BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
      if (!this.canSurvive(var1, var4, var5)) {
         return Blocks.AIR.defaultBlockState();
      } else {
         return var2.getAxis() != Axis.Y ? connected(var4, var5, var1) : var1;
      }
   }

   protected boolean canSurvive(BlockState var1, LevelReader var2, BlockPos var3) {
      return true;
   }

   public void setPlacedBy(Level var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
      super.setPlacedBy(var1, var2, var3, var4, var5);
      NetPlace.placed(var1, var2, var3, var4);
   }

   static {
      for (int var0 = 0; var0 < 2; var0++) {
         for (int var1 = 0; var1 < 16; var1++) {
            VoxelShape var2 = var0 == 0 ? Z_SHAPE : X_SHAPE;

            for (int var3 = 0; var3 < 4; var3++) {
               if ((var1 & 1 << var3) != 0) {
                  var2 = Shapes.or(var2, ARMS[var3]);
               }
            }

            SHAPES[var0][var1] = var2;
         }
      }
   }

   public BlockState playerWillDestroy(Level var1, BlockPos var2, BlockState var3, Player var4) {
      NetZone.will(var1, var2, var3, var4);
      return super.playerWillDestroy(var1, var2, var3, var4);
   }

   public void playerDestroy(Level var1, Player var2, BlockPos var3, BlockState var4, BlockEntity var5, ItemStack var6) {
      if (!NetZone.noDrop(var2)) {
         super.playerDestroy(var1, var2, var3, var4, var5, var6);
      }
   }

   protected boolean isRandomlyTicking(BlockState var1) {
      return true;
   }

   protected void randomTick(BlockState var1, ServerLevel var2, BlockPos var3, RandomSource var4) {
      NetZone.heal(var2, var3, var1);
   }
}
