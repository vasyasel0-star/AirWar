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
 *  javax.annotation.Nullable
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.ChunkPos
 */
package com.stxmods.airwar.worldgen;

import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;

public record Settlement(ChunkPos centre, Kind kind, int plots, float ruin, long seed) {
    private static final int CELL = 24;
    private static final float SETTLED_CHANCE = 0.45f;

    public static RandomSource cellRandom(long l, int n, int n2) {
        return RandomSource.create((long)(l ^ (long)n * 341873128712L ^ (long)n2 * 132897987541L ^ 0x5EED4A17L));
    }

    @Nullable
    public static Settlement covering(long l, ChunkPos chunkPos) {
        int n;
        int n2 = Math.floorDiv(chunkPos.x, 24);
        RandomSource randomSource = Settlement.cellRandom(l, n2, n = Math.floorDiv(chunkPos.z, 24));
        if (randomSource.nextFloat() >= 0.45f) {
            return null;
        }
        Kind kind = Settlement.pickKind(randomSource);
        int n3 = kind.roll(randomSource);
        int n4 = Mth.ceil((double)Math.sqrt(n3));
        int n5 = n4 / 2 + 1;
        ChunkPos chunkPos2 = new ChunkPos(n2 * 24 + n5 + randomSource.nextInt(Math.max(1, 24 - n5 * 2)), n * 24 + n5 + randomSource.nextInt(Math.max(1, 24 - n5 * 2)));
        if (Math.abs(chunkPos.x - chunkPos2.x) > n4 / 2 || Math.abs(chunkPos.z - chunkPos2.z) > n4 / 2) {
            return null;
        }
        float f = switch (randomSource.nextInt(5)) {
            case 0, 1 -> 0.0f;
            case 2, 3 -> 0.25f + randomSource.nextFloat() * 0.45f;
            default -> 0.85f + randomSource.nextFloat() * 0.15f;
        };
        return new Settlement(chunkPos2, kind, n3, f, randomSource.nextLong());
    }

    private static Kind pickKind(RandomSource randomSource) {
        int n = randomSource.nextInt(100);
        if (n < 55) {
            return Kind.HAMLET;
        }
        return n < 87 ? Kind.TOWN : Kind.CITY;
    }

    public boolean isCentre(ChunkPos chunkPos) {
        return chunkPos.equals((Object)this.centre);
    }

    public boolean intact() {
        return this.ruin <= 0.01f;
    }

    public RandomSource plotRandom(ChunkPos chunkPos) {
        return RandomSource.create((long)(this.seed ^ (long)chunkPos.x * 7919L ^ (long)chunkPos.z * 104729L));
    }

    public static enum Kind {
        HAMLET(3, 6),
        TOWN(8, 15),
        CITY(18, 30);

        private final int least;
        private final int most;

        private Kind(int n2, int n3) {
            this.least = n2;
            this.most = n3;
        }

        public int roll(RandomSource randomSource) {
            return this.least + randomSource.nextInt(this.most - this.least + 1);
        }
    }
}

