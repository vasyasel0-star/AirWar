/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.stxmods.airwar.content.net.DroneNetRoofBlock;
import com.rbxlu.airsystem.content.net.NetMountBlock;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class NetZone {
   public static final int LEN = 3;
   public static final int HEI = 2;
   public static final IntegerProperty GX = IntegerProperty.create("gx", 0, 5);
   public static final IntegerProperty GY = IntegerProperty.create("gy", 0, 2);
   private static final Direction[] H = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   private static VoxelShape[] SH;

   private NetZone() {
   }

   private static BooleanProperty prop(int var0) {
      return var0 == 0 ? DroneNetBlock.NORTH : (var0 == 1 ? DroneNetBlock.EAST : (var0 == 2 ? DroneNetBlock.SOUTH : DroneNetBlock.WEST));
   }

   public static VoxelShape shape(BlockState var0) {
      if (SH == null) {
         VoxelShape[] var1 = new VoxelShape[]{
            Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 8.0),
            Block.box(8.0, 0.0, 7.0, 16.0, 16.0, 9.0),
            Block.box(7.0, 0.0, 8.0, 9.0, 16.0, 16.0),
            Block.box(0.0, 0.0, 7.0, 8.0, 16.0, 9.0)
         };
         VoxelShape[] var2 = new VoxelShape[16];

         for (int var3 = 0; var3 < 16; var3++) {
            VoxelShape var4 = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);

            for (int var5 = 0; var5 < 4; var5++) {
               if ((var3 >> var5 & 1) != 0) {
                  var4 = Shapes.or(var4, var1[var5]);
               }
            }

            var2[var3] = var4;
         }

         SH = var2;
      }

      int var6 = 0;

      for (int var7 = 0; var7 < 4; var7++) {
         if ((Boolean)var0.getValue(prop(var7))) {
            var6 |= 1 << var7;
         }
      }

      return SH[var6];
   }

   public static boolean connects(BlockGetter var0, BlockPos var1, Direction var2, Axis var3) {
      BlockPos var4 = var1.relative(var2);
      BlockState var5 = var0.getBlockState(var4);
      Block var6 = var5.getBlock();
      if (var6 instanceof DroneNetRoofBlock) {
         return false;
      } else if (var6 instanceof DroneNetBlock) {
         Axis var7 = (Axis)var5.getValue(DroneNetBlock.AXIS);
         return var2.getAxis() == var3 ? (var7 == var3 ? true : true) : var7 == var2.getAxis();
      } else {
         return var6 instanceof NetMountBlock ? true : var5.isFaceSturdy(var0, var4, var2.getOpposite());
      }
   }

   public static BlockState roofConn(BlockGetter var0, BlockPos var1, BlockState var2) {
      for (int var3 = 0; var3 < 4; var3++) {
         boolean var4 = var0.getBlockState(var1.relative(H[var3])).getBlock() instanceof DroneNetRoofBlock;
         var2 = (BlockState)var2.setValue(prop(var3), var4);
      }

      return var2;
   }

   public static void props(Builder<Block, BlockState> var0) {
      var0.add(new Property[]{GX, GY});
   }

   public static void heal(Level var0, BlockPos var1, BlockState var2) {
      try {
         Block var3 = var2.getBlock();
         BlockState var4 = var3 instanceof DroneNetRoofBlock ? roofConn(var0, var1, var2) : DroneNetBlock.connected(var0, var1, var2);
         if (var4 != var2) {
            var0.setBlock(var1, var4, 2);
         }
      } catch (Throwable var5) {
         var5.printStackTrace();
      }
   }

   public static boolean noDrop(Player var0) {
      return var0.isShiftKeyDown();
   }

   public static void placed(Level var0, BlockPos var1, BlockState var2, LivingEntity var3) {
      Objects.requireNonNull(var0);
      if (var3 == null || !var3.isShiftKeyDown()) {
         try {
            Block var4 = var2.getBlock();
            if (var4 instanceof DroneNetRoofBlock) {
               for (int var17 = -1; var17 <= 1; var17++) {
                  for (int var18 = -1; var18 <= 1; var18++) {
                     BlockState var19 = (BlockState)((BlockState)var2.setValue(GX, var17 + 1)).setValue(GY, var18 + 1);
                     if (var17 == 0 && var18 == 0) {
                        var0.setBlock(var1, roofConn(var0, var1, var19), 3);
                     } else {
                        BlockPos var20 = var1.offset(var17, 0, var18);
                        if (var0.getBlockState(var20).canBeReplaced()) {
                           var0.setBlock(var20, roofConn(var0, var20, var19), 3);
                        }
                     }
                  }
               }

               return;
            }

            Axis var5 = (Axis)var2.getValue(DroneNetBlock.AXIS);
            if (var5 == Axis.Y) {
               return;
            }

            Direction var6 = var3 != null ? var3.getDirection() : Direction.NORTH;
            Direction var7 = var6.getClockWise();
            int var8 = var7.getStepX() + var7.getStepZ() > 0 ? 1 : -1;

            for (int var9 = 0; var9 < 3; var9++) {
               for (int var10 = 0; var10 < 2; var10++) {
                  int var11 = -1 > 0 ? var9 : var9 - 1;
                  int var12 = var5 == Axis.X ? var11 : 0;
                  int var13 = var5 == Axis.X ? 0 : var11;
                  BlockPos var14 = var1.offset(var12, var10, var13);
                  BlockState var15 = (BlockState)((BlockState)var2.setValue(GX, var9)).setValue(GY, var10);
                  if (var11 == 0 && var10 == 0) {
                     var0.setBlock(var1, DroneNetBlock.connected(var0, var1, var15), 3);
                  } else if (var0.getBlockState(var14).canBeReplaced()) {
                     var0.setBlock(var14, DroneNetBlock.connected(var0, var14, var15), 3);
                  }
               }
            }
         } catch (Throwable var16) {
            var16.printStackTrace();
         }
      }
   }

   public static void will(Level var0, BlockPos var1, BlockState var2, Player var3) {
      Objects.requireNonNull(var0);
      if (!var3.isShiftKeyDown()) {
         try {
            Block var4 = var2.getBlock();
            if (!(var4 instanceof DroneNetBlock)) {
               return;
            }

            int var5 = (Integer)var2.getValue(GX);
            int var6 = (Integer)var2.getValue(GY);
            BlockState var7 = Blocks.AIR.defaultBlockState();
            if (var4 instanceof DroneNetRoofBlock) {
               BlockPos var16 = var1.offset(-var5, 0, -var6);

               for (int var17 = 0; var17 < 3; var17++) {
                  for (int var18 = 0; var18 < 3; var18++) {
                     BlockPos var19 = var16.offset(var17, 0, var18);
                     if (!var19.equals(var1)) {
                        BlockState var20 = var0.getBlockState(var19);
                        if (var20.getBlock() == var4 && (Integer)var20.getValue(GX) == var17 && (Integer)var20.getValue(GY) == var18) {
                           var0.setBlock(var19, var7, 3);
                        }
                     }
                  }
               }

               return;
            }

            Axis var8 = (Axis)var2.getValue(DroneNetBlock.AXIS);
            if (var8 == Axis.Y) {
               return;
            }

            boolean var9 = var8 == Axis.X;
            BlockPos var10 = var9 ? var1.offset(-var5, -var6, 0) : var1.offset(0, -var6, -var5);

            for (int var11 = 0; var11 < 3; var11++) {
               for (int var12 = 0; var12 < 2; var12++) {
                  BlockPos var13 = var9 ? var10.offset(var11, var12, 0) : var10.offset(0, var12, var11);
                  if (!var13.equals(var1)) {
                     BlockState var14 = var0.getBlockState(var13);
                     if (var14.getBlock() == var4
                        && var14.getValue(DroneNetBlock.AXIS) == var8
                        && (Integer)var14.getValue(GX) == var11
                        && (Integer)var14.getValue(GY) == var12) {
                        var0.setBlock(var13, var7, 3);
                     }
                  }
               }
            }
         } catch (Throwable var15) {
            var15.printStackTrace();
         }
      }
   }
}
