/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class HornetImpacts {
   private HornetImpacts() {
   }

   public static boolean onBlockHit(ServerLevel var0, BlockHitResult var1, ServerPlayer var2) {
      try {
         BlockPos var3 = var1.getBlockPos();
         BlockState var4 = var0.getBlockState(var3);
         Block var5 = var4.getBlock();
         ResourceLocation var6 = BuiltInRegistries.BLOCK.getKey(var5);
         String var7 = var6 == null ? "" : var6.getPath();
         if (var7.contains("glass")) {
            return var0.destroyBlock(var3, false, var2);
         }

         if (var5 instanceof BellBlock var8) {
            var8.onHit(var0, var4, var1, var2, true);
         } else {
            if (var5 instanceof ButtonBlock var9 && !var7.contains("stone")) {
               var9.press(var4, var0, var3, var2);
               return false;
            }

            if (var5 instanceof NoteBlock) {
               var4.attack(var0, var3, var2);
            }
         }
      } catch (Throwable var10) {
      }

      return false;
   }
}
