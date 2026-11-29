/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class JamData extends SavedData {
   private static final String NAME = "airwar_jammers";
   public final Set<Long> positions = new HashSet<>();

   public static Factory<JamData> factory() {
      return new Factory<>(JamData::new, (var0, var1) -> load(var0), null);
   }

   public static JamData get(ServerLevel var0) {
      return (JamData)var0.getDataStorage().computeIfAbsent(factory(), "airwar_jammers");
   }

   private static JamData load(CompoundTag var0) {
      JamData var1 = new JamData();
      long[] var2 = var0.getLongArray("p");
      if (var2 != null) {
         for (long var6 : var2) {
            var1.positions.add(var6);
         }
      }

      return var1;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      long[] var3 = new long[this.positions.size()];
      int var4 = 0;

      for (Long var6 : this.positions) {
         var3[var4++] = var6;
      }

      var1.putLongArray("p", var3);
      return var1;
   }

   public void add(BlockPos var1) {
      if (this.positions.add(var1.asLong())) {
         this.setDirty();
      }
   }

   public void remove(BlockPos var1) {
      if (this.positions.remove(var1.asLong())) {
         this.setDirty();
      }
   }
}
