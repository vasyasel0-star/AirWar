/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Remembers the colours of every chunk the client has seen, so the remote map keeps them after they unload. */
@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class MapMemory {
    private static final int PER_TICK = 6;
    private static final Map<Long, int[]> CHUNKS = new HashMap<>();
    private static ClientLevel level;
    private static int cursor;

    private MapMemory() {
    }

    /** 0 = never seen. */
    public static int color(int x, int z) {
        int[] c = CHUNKS.get(ChunkPos.asLong(x >> 4, z >> 4));
        return c == null || level != Minecraft.getInstance().level ? 0 : c[(z & 15) * 16 + (x & 15)];
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            scan();
        }
    }

    private static void scan() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            level = mc.level;
            CHUNKS.clear();
        }
        if (level == null || mc.getCameraEntity() == null) {
            return;
        }
        int radius = mc.options.getEffectiveRenderDistance();
        int side = radius * 2 + 1;
        BlockPos center = mc.getCameraEntity().blockPosition();
        for (int n = 0; n < PER_TICK; n++) {
            cursor = (cursor + 1) % (side * side);
            int cx = (center.getX() >> 4) + cursor % side - radius;
            int cz = (center.getZ() >> 4) + cursor / side - radius;
            if (level.getChunkSource().hasChunk(cx, cz)) {
                read(cx, cz);
            }
        }
    }

    private static void read(int cx, int cz) {
        int[] colors = new int[256];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dz = 0; dz < 16; dz++) {
            for (int dx = 0; dx < 16; dx++) {
                int x = (cx << 4) + dx;
                int z = (cz << 4) + dz;
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                if (h <= level.getMinBuildHeight() + 1) {
                    continue;
                }
                pos.set(x, h - 1, z);
                MapColor mapColor = level.getBlockState(pos).getMapColor(level, pos);
                if (mapColor == MapColor.NONE) {
                    continue;
                }
                int north = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z - 1);
                colors[dz * 16 + dx] = mapColor.calculateRGBColor(h > north ? MapColor.Brightness.HIGH : h < north ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL);
            }
        }
        CHUNKS.put(ChunkPos.asLong(cx, cz), colors);
    }
}
