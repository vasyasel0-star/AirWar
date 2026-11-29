/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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

public final class SettlementBuilder {
   private static final int PLACE = 20;
   private static final Block[] WALLS = new Block[]{Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.BRICKS, Blocks.DEEPSLATE_BRICKS};
   private static final Block[] COVERS = new Block[]{Blocks.DEEPSLATE_TILES, Blocks.BRICKS, Blocks.STONE_BRICKS};
   private static final Block[] SPOILED = new Block[]{Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE};

   public static void house(ServerLevel var0, BlockPos var1, int var2, int var3, int var4, float var5, RandomSource var6) {
      Block var7 = WALLS[var6.nextInt(WALLS.length)];
      floor(var0, var1, var2, var3, var5, var6);

      for (int var8 = 0; var8 < var4; var8++) {
         int var9 = var1.getY() + 1 + var8 * 4;
         walls(var0, var1.atY(var9), var2, var3, var7, var5, var6, var8 == 0);
         if (var8 + 1 < var4) {
            slab(var0, var1.atY(var9 + 3), var2, var3, var5, var6);
         }
      }

      roof(var0, var1.atY(var1.getY() + var4 * 4 - 1), var2, var3, var7, COVERS[var6.nextInt(COVERS.length)], var5, var6);
      if (var5 > 0.05F) {
         rubble(var0, var1, var2, var3, var5, var6);
      }
   }

   private static void floor(ServerLevel var0, BlockPos var1, int var2, int var3, float var4, RandomSource var5) {
      for (int var6 = 0; var6 < var2; var6++) {
         for (int var7 = 0; var7 < var3; var7++) {
            BlockPos var8 = var1.offset(var6, 0, var7);
            BlockState var9 = var5.nextFloat() < var4 * 0.4F ? Blocks.GRAVEL.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
            var0.setBlock(var8, var9, 20);
            clear(var0, var8.above(), 5);
         }
      }
   }

   private static void walls(ServerLevel var0, BlockPos var1, int var2, int var3, Block var4, float var5, RandomSource var6, boolean var7) {
      int var8 = 1 + var6.nextInt(Math.max(1, var2 - 2));

      for (int var9 = 0; var9 < 3; var9++) {
         for (int var10 = 0; var10 < var2; var10++) {
            for (int var11 = 0; var11 < var3; var11++) {
               boolean var12 = var10 == 0 || var11 == 0 || var10 == var2 - 1 || var11 == var3 - 1;
               if (var12) {
                  BlockPos var13 = var1.offset(var10, var9, var11);
                  if (var6.nextFloat() < var5 * (0.35F + 0.25F * (float)var9)) {
                     var0.setBlock(var13, Blocks.AIR.defaultBlockState(), 20);
                  } else if (var7 && var11 == 0 && var10 == var8 && var9 < 2) {
                     door(var0, var1.offset(var10, 0, var11), var5, var6);
                  } else if (var9 == 1 && var10 % 3 == 1 && var11 % 3 == 1) {
                     var0.setBlock(var13, var5 > 0.05F && var6.nextFloat() < var5 ? Blocks.AIR.defaultBlockState() : Blocks.GLASS_PANE.defaultBlockState(), 20);
                  } else {
                     var0.setBlock(var13, weathered(var4, var5, var6), 20);
                  }
               }
            }
         }
      }
   }

   private static void door(ServerLevel var0, BlockPos var1, float var2, RandomSource var3) {
      if (var3.nextFloat() < var2) {
         var0.setBlock(var1, Blocks.AIR.defaultBlockState(), 20);
         var0.setBlock(var1.above(), Blocks.AIR.defaultBlockState(), 20);
      } else {
         BlockState var4 = (BlockState)((BlockState)Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH))
            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
         var0.setBlock(var1, var4, 20);
         var0.setBlock(var1.above(), (BlockState)var4.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 20);
      }
   }

   private static void slab(ServerLevel var0, BlockPos var1, int var2, int var3, float var4, RandomSource var5) {
      for (int var6 = 0; var6 < var2; var6++) {
         for (int var7 = 0; var7 < var3; var7++) {
            if (!(var5.nextFloat() < var4 * 0.7F)) {
               var0.setBlock(var1.offset(var6, 0, var7), Blocks.OAK_PLANKS.defaultBlockState(), 20);
            }
         }
      }
   }

   private static void roof(ServerLevel var0, BlockPos var1, int var2, int var3, Block var4, Block var5, float var6, RandomSource var7) {
      boolean var8 = var2 >= var3;
      int var9 = var8 ? var3 : var2;
      int var10 = var8 ? var2 : var3;
      int var11 = Math.max(2, Math.min(3, (var9 - 1) / 2));

      for (int var12 = 0; var12 <= var11; var12++) {
         int var13 = var1.getY() + 1 + var12;
         int var14 = var12 - 1;
         int var15 = var9 - var12;
         if (var14 > var15) {
            break;
         }

         for (int var16 = -1; var16 <= var10; var16++) {
            put(var0, var1, var8, var16, var13, var14, slope(var5, var8, false), var6, var7);
            put(var0, var1, var8, var16, var13, var15, slope(var5, var8, true), var6, var7);
            if (var12 == var11) {
               for (int var17 = var14 + 1; var17 < var15; var17++) {
                  put(var0, var1, var8, var16, var13, var17, var5.defaultBlockState(), var6, var7);
               }
            }
         }

         for (int var19 = 0; var19 < 2; var19++) {
            int var20 = var19 == 0 ? 0 : var10 - 1;

            for (int var18 = var14 + 1; var18 < var15; var18++) {
               put(var0, var1, var8, var20, var13, var18, weathered(var4, var6, var7), var6, var7);
            }
         }
      }
   }

   private static BlockState slope(Block var0, boolean var1, boolean var2) {
      Direction var3 = var1 ? (var2 ? Direction.SOUTH : Direction.NORTH) : (var2 ? Direction.EAST : Direction.WEST);
      return (BlockState)((BlockState)stairsOf(var0).defaultBlockState().setValue(StairBlock.FACING, var3)).setValue(BlockStateProperties.HALF, Half.BOTTOM);
   }

   private static Block stairsOf(Block var0) {
      if (var0 == Blocks.BRICKS) {
         return Blocks.BRICK_STAIRS;
      } else {
         return var0 == Blocks.STONE_BRICKS ? Blocks.STONE_BRICK_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
      }
   }

   private static void put(ServerLevel var0, BlockPos var1, boolean var2, int var3, int var4, int var5, BlockState var6, float var7, RandomSource var8) {
      if (!(var8.nextFloat() < var7 * 0.8F)) {
         int var9 = var2 ? var3 : var5;
         int var10 = var2 ? var5 : var3;
         var0.setBlock(new BlockPos(var1.getX() + var9, var4, var1.getZ() + var10), var6, 20);
      }
   }

   private static void rubble(ServerLevel var0, BlockPos var1, int var2, int var3, float var4, RandomSource var5) {
      int var6 = (int)((float)(var2 * var3) * var4 * 0.5F);

      for (int var7 = 0; var7 < var6; var7++) {
         BlockPos var8 = var1.offset(var5.nextInt(var2 + 4) - 2, 1, var5.nextInt(var3 + 4) - 2);
         if (var0.getBlockState(var8).isAir()) {
            var0.setBlock(var8, switch (var5.nextInt(6)) {
               case 0, 1 -> Blocks.COBBLESTONE.defaultBlockState();
               case 2 -> Blocks.MOSS_BLOCK.defaultBlockState();
               case 3 -> Blocks.MOSS_CARPET.defaultBlockState();
               case 4 -> Blocks.COBWEB.defaultBlockState();
               default -> Blocks.GRAVEL.defaultBlockState();
            }, 20);
         }
      }
   }

   private static BlockState weathered(Block var0, float var1, RandomSource var2) {
      return var2.nextFloat() < var1 * 0.6F ? SPOILED[var2.nextInt(SPOILED.length)].defaultBlockState() : var0.defaultBlockState();
   }

   private static void clear(ServerLevel var0, BlockPos var1, int var2) {
      for (int var3 = 0; var3 < var2; var3++) {
         BlockPos var4 = var1.above(var3);
         if (!var0.getBlockState(var4).isAir()) {
            var0.setBlock(var4, Blocks.AIR.defaultBlockState(), 20);
         }
      }
   }

   private SettlementBuilder() {
   }
}
