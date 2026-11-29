/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.ChunkPos
 *  net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent
 *  net.neoforged.neoforge.common.world.chunk.TicketController
 */
package com.rbxlu.airsystem.util;

import com.rbxlu.airsystem.util.AirSystemConfig;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ChunkForcing {
    private static final ResourceLocation ID = new ResourceLocation((String)"airwar", (String)"drone_flight");
    private static final Map<UUID, Held> FORCED = new HashMap<UUID, Held>();

    public static void register(IEventBus bus) {
        ForgeChunkManager.setForcedChunkLoadingCallback("airwar", (level, ticketHelper) -> {});
    }

    public static void follow(ServerLevel serverLevel, UUID uUID2, double d, double d2, double d3, double d4) {
        int n2 = AirSystemConfig.chunkLoadRadius();
        n2 = Math.min(n2, 1);
        long l = ChunkPos.asLong((int)(Mth.floor((double)d) >> 4), (int)(Mth.floor((double)d2) >> 4));
        Held held = FORCED.computeIfAbsent(uUID2, uUID -> new Held());
        if (held.center == l && held.radius == n2) {
            return;
        }
        held.center = l;
        held.radius = n2;
        int n = d3 > 0.05 ? 1 : (d3 < -0.05 ? -1 : 0);
        int n4 = d4 > 0.05 ? 1 : (d4 < -0.05 ? -1 : 0);
        int n5 = -1;
        int n6 = 2 * n2 + 1;
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet(n6 * n6);
        int n7 = ChunkPos.getX((long)l);
        int n8 = ChunkPos.getZ((long)l);
        for (int i = -n2; i <= n2; ++i) {
            if (n != 0 && i * n < n5) continue;
            for (int j = -n2; j <= n2; ++j) {
                if (n4 != 0 && j * n4 < n5) continue;
                longOpenHashSet.add(ChunkPos.asLong((int)(n7 + i), (int)(n8 + j)));
            }
        }
        LongIterator longIterator = longOpenHashSet.iterator();
        while (longIterator.hasNext()) {
            long l2 = longIterator.nextLong();
            if (!held.chunks.add(l2)) continue;
            ForgeChunkManager.forceChunk(serverLevel, "airwar", uUID2, ChunkPos.getX((long)l2), ChunkPos.getZ((long)l2), true, false);
        }
        longIterator = held.chunks.iterator();
        while (longIterator.hasNext()) {
            long l3 = longIterator.nextLong();
            if (longOpenHashSet.contains(l3)) continue;
            ForgeChunkManager.forceChunk(serverLevel, "airwar", uUID2, ChunkPos.getX((long)l3), ChunkPos.getZ((long)l3), false, false);
            longIterator.remove();
        }
    }

    public static void release(ServerLevel serverLevel, UUID uUID) {
        Held held = FORCED.remove(uUID);
        if (held == null) {
            return;
        }
        LongIterator longIterator = held.chunks.iterator();
        while (longIterator.hasNext()) {
            long l = longIterator.nextLong();
            ForgeChunkManager.forceChunk(serverLevel, "airwar", uUID, ChunkPos.getX((long)l), ChunkPos.getZ((long)l), false, false);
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

        private Held() {
        }
    }
}

