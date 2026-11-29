/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.worldgen;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;

public final class RuinedWorld {
   private static final ResourceKey<DimensionType> RUINED_OVERWORLD = ResourceKey.create(
      Registries.DIMENSION_TYPE, ResourceLocation.fromNamespaceAndPath("airwar", "ruined_overworld")
   );

   public static boolean isRuined(Level var0) {
      return var0.dimensionTypeRegistration().is(RUINED_OVERWORLD);
   }

   public static void onChunkLoad(Load var0) {
      if (var0.isNewChunk() && var0.getLevel() instanceof ServerLevel var1 && isRuined(var1)) {
         ChunkAccess var4 = var0.getChunk();
         Settlement var3 = Settlement.covering(var1.getSeed(), var4.getPos());
         if (var3 != null) {
            raise(var1, var3, var4.getPos());
         }
      }
   }

   private static void raise(ServerLevel var0, Settlement var1, ChunkPos var2) {
      RandomSource var3 = var1.plotRandom(var2);
      if (!(var3.nextFloat() < 0.22F) || var1.isCentre(var2)) {
         int var4 = 7 + var3.nextInt(5);
         int var5 = 7 + var3.nextInt(5);
         int var6 = var1.kind() == Settlement.Kind.CITY ? 1 + var3.nextInt(3) : 1 + var3.nextInt(2);
         BlockPos var7 = var2.getWorldPosition().offset(2 + var3.nextInt(Math.max(1, 13 - var4)), 0, 2 + var3.nextInt(Math.max(1, 13 - var5)));
         int var8 = var0.getHeight(Types.WORLD_SURFACE, var7.getX() + var4 / 2, var7.getZ() + var5 / 2);
         SettlementBuilder.house(var0, var7.atY(var8 - 1), var4, var5, var6, var1.ruin(), var3);
         if (var1.intact()) {
            populate(var0, var7.offset(var4 / 2, 0, var5 / 2), var3);
         }
      }
   }

   private static void populate(ServerLevel var0, BlockPos var1, RandomSource var2) {
      int var3 = 1 + var2.nextInt(2);

      for (int var4 = 0; var4 < var3; var4++) {
         BlockPos var5 = surface(var0, var1.offset(var2.nextInt(7) - 3, 0, var2.nextInt(7) - 3));
         Villager var6 = (Villager)EntityType.VILLAGER.create(var0);
         if (var6 == null) {
            return;
         }

         var6.moveTo((double)var5.getX() + 0.5, (double)var5.getY(), (double)var5.getZ() + 0.5, var2.nextFloat() * 360.0F, 0.0F);
         var6.setPersistenceRequired();
         var0.addFreshEntity(var6);
      }
   }

   private static BlockPos surface(ServerLevel var0, BlockPos var1) {
      return new BlockPos(var1.getX(), var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1.getX(), var1.getZ()), var1.getZ());
   }

   @Nullable
   public static Settlement settlementAt(ServerLevel var0, BlockPos var1) {
      return isRuined(var0) ? Settlement.covering(var0.getSeed(), new ChunkPos(var1)) : null;
   }

   private RuinedWorld() {
   }
}
