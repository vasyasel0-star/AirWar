/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.util;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;

public final class ChunkForcing {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("airwar", "drone_flight");
   public static final TicketController CONTROLLER = new TicketController(ID);
   private static final Map<UUID, ChunkForcing.Held> FORCED = new HashMap<>();

   public static void register(RegisterTicketControllersEvent var0) {
      var0.register(CONTROLLER);
   }

   public static void follow(ServerLevel var0, UUID var1, double var2, double var4, double var6, double var8) {
      int var10 = AirSystemConfig.chunkLoadRadius();
      var10 = Math.min(var10, 1);
      long var11 = ChunkPos.asLong(Mth.floor(var2) >> 4, Mth.floor(var4) >> 4);
      ChunkForcing.Held var13 = FORCED.computeIfAbsent(var1, var0x -> new ChunkForcing.Held());
      if (var13.center != var11 || var13.radius != var10) {
         var13.center = var11;
         var13.radius = var10;
         int var14 = var6 > 0.05 ? 1 : (var6 < -0.05 ? -1 : 0);
         int var15 = var8 > 0.05 ? 1 : (var8 < -0.05 ? -1 : 0);
         byte var16 = -1;
         int var17 = 2 * var10 + 1;
         LongOpenHashSet var18 = new LongOpenHashSet(var17 * var17);
         int var19 = ChunkPos.getX(var11);
         int var20 = ChunkPos.getZ(var11);

         for (int var21 = -var10; var21 <= var10; var21++) {
            if (var14 == 0 || var21 * var14 >= var16) {
               for (int var22 = -var10; var22 <= var10; var22++) {
                  if (var15 == 0 || var22 * var15 >= var16) {
                     var18.add(ChunkPos.asLong(var19 + var21, var20 + var22));
                  }
               }
            }
         }

         LongIterator var25 = var18.iterator();

         while (var25.hasNext()) {
            long var27 = var25.nextLong();
            if (var13.chunks.add(var27)) {
               CONTROLLER.forceChunk(var0, var1, ChunkPos.getX(var27), ChunkPos.getZ(var27), true, false);
            }
         }

         var25 = var13.chunks.iterator();

         while (var25.hasNext()) {
            long var28 = var25.nextLong();
            if (!var18.contains(var28)) {
               CONTROLLER.forceChunk(var0, var1, ChunkPos.getX(var28), ChunkPos.getZ(var28), false, false);
               var25.remove();
            }
         }
      }
   }

   public static void release(ServerLevel var0, UUID var1) {
      ChunkForcing.Held var2 = FORCED.remove(var1);
      if (var2 != null) {
         LongIterator var3 = var2.chunks.iterator();

         while (var3.hasNext()) {
            long var4 = var3.nextLong();
            CONTROLLER.forceChunk(var0, var1, ChunkPos.getX(var4), ChunkPos.getZ(var4), false, false);
         }
      }
   }

   public static void clear() {
      FORCED.clear();
   }

   private ChunkForcing() {
   }

   private static final class Held {
      private final LongOpenHashSet chunks = new LongOpenHashSet();
      private long center = Long.MIN_VALUE;
      private int radius = -1;
   }
}
