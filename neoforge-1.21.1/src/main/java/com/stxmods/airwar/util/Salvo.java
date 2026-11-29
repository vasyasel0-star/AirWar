/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class Salvo {
   public static double spreadFor(double var0) {
      return Math.min(AirSystemConfig.groupScatter(), Math.max(4.0, var0 * 0.02));
   }

   public static BlockPos scatter(RandomSource var0, BlockPos var1, double var2) {
      double var4 = spreadFor(var2);
      return var1.offset(offset(var0, var4), 0, offset(var0, var4));
   }

   private static int offset(RandomSource var0, double var1) {
      return (int)Math.round(Mth.clamp(var0.nextGaussian() * var1 * 0.5, -var1, var1));
   }

   private Salvo() {
   }
}
