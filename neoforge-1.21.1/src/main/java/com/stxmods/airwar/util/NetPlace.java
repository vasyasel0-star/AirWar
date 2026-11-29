/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.content.net.DroneNetRoofBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class NetPlace {
   private NetPlace() {
   }

   public static void placed(Level var0, BlockPos var1, BlockState var2, LivingEntity var3) {
      if (!(var2.getBlock() instanceof DroneNetRoofBlock)) {
         NetZone.placed(var0, var1, var2, var3);
      } else {
         try {
            if (var3 != null && var3.isShiftKeyDown()) {
               return;
            }

            Direction var4 = var3 != null ? var3.getDirection() : Direction.NORTH;
            if (var3 != null && (var3.getXRot() < -30.0F || var3.getEyeY() < (double)var1.getY())) {
               var4 = var4.getOpposite();
            }

            int var5 = var4.getStepX() == 0 ? -1 : (var4.getStepX() > 0 ? 0 : -2);
            int var6 = var4.getStepZ() == 0 ? -1 : (var4.getStepZ() > 0 ? 0 : -2);

            for (int var7 = 0; var7 < 3; var7++) {
               for (int var8 = 0; var8 < 3; var8++) {
                  int var9 = var5 + var7;
                  int var10 = var6 + var8;
                  BlockState var11 = (BlockState)((BlockState)var2.setValue(NetZone.GX, var7)).setValue(NetZone.GY, var8);
                  if (var9 == 0 && var10 == 0) {
                     var0.setBlock(var1, NetZone.roofConn(var0, var1, var11), 3);
                  } else {
                     BlockPos var12 = var1.offset(var9, 0, var10);
                     if (var0.getBlockState(var12).canBeReplaced()) {
                        var0.setBlock(var12, NetZone.roofConn(var0, var12, var11), 3);
                     }
                  }
               }
            }
         } catch (Throwable var13) {
            var13.printStackTrace();
         }
      }
   }
}
