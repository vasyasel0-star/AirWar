/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class AlarmHide {
   private static final double RADIUS = 64.0;

   private AlarmHide() {
   }

   public static void apply(Level var0, BlockPos var1, boolean var2) {
      try {
         if (var0 != null) {
            Objects.requireNonNull(var0);
            if (!var2) {
               long var3 = var0.getGameTime();

               for (Villager var6 : var0.getEntitiesOfClass(Villager.class, new AABB(var1).inflate(64.0))) {
                  var6.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, var3);
               }

               return;
            }
         }
      } catch (Throwable var7) {
         var7.printStackTrace();
      }
   }
}
