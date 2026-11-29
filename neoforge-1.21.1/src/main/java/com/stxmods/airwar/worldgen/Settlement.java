/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.worldgen;

import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;

public record Settlement(ChunkPos centre, Settlement.Kind kind, int plots, float ruin, long seed) {
   private static final int CELL = 24;
   private static final float SETTLED_CHANCE = 0.45F;

   public static RandomSource cellRandom(long var0, int var2, int var3) {
      return RandomSource.create(var0 ^ (long)var2 * 341873128712L ^ (long)var3 * 132897987541L ^ 1592609303L);
   }

   @Nullable
   public static Settlement covering(long var0, ChunkPos var2) {
      int var3 = Math.floorDiv(var2.x, 24);
      int var4 = Math.floorDiv(var2.z, 24);
      RandomSource var5 = cellRandom(var0, var3, var4);
      if (var5.nextFloat() >= 0.45F) {
         return null;
      } else {
         Settlement.Kind var6 = pickKind(var5);
         int var7 = var6.roll(var5);
         int var8 = Mth.ceil(Math.sqrt((double)var7));
         int var9 = var8 / 2 + 1;
         ChunkPos var10 = new ChunkPos(var3 * 24 + var9 + var5.nextInt(Math.max(1, 24 - var9 * 2)), var4 * 24 + var9 + var5.nextInt(Math.max(1, 24 - var9 * 2)));
         if (Math.abs(var2.x - var10.x) <= var8 / 2 && Math.abs(var2.z - var10.z) <= var8 / 2) {
            float var11 = switch (var5.nextInt(5)) {
               case 0, 1 -> 0.0F;
               case 2, 3 -> 0.25F + var5.nextFloat() * 0.45F;
               default -> 0.85F + var5.nextFloat() * 0.15F;
            };
            return new Settlement(var10, var6, var7, var11, var5.nextLong());
         } else {
            return null;
         }
      }
   }

   private static Settlement.Kind pickKind(RandomSource var0) {
      int var1 = var0.nextInt(100);
      if (var1 < 55) {
         return Settlement.Kind.HAMLET;
      } else {
         return var1 < 87 ? Settlement.Kind.TOWN : Settlement.Kind.CITY;
      }
   }

   public boolean isCentre(ChunkPos var1) {
      return var1.equals(this.centre);
   }

   public boolean intact() {
      return this.ruin <= 0.01F;
   }

   public RandomSource plotRandom(ChunkPos var1) {
      return RandomSource.create(this.seed ^ (long)var1.x * 7919L ^ (long)var1.z * 104729L);
   }

   public static enum Kind {
      HAMLET(3, 6),
      TOWN(8, 15),
      CITY(18, 30);

      private final int least;
      private final int most;

      private Kind(int var3, int var4) {
         this.least = var3;
         this.most = var4;
      }

      public int roll(RandomSource var1) {
         return this.least + var1.nextInt(this.most - this.least + 1);
      }
   }
}
