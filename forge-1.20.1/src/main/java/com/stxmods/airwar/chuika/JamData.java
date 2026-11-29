/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class JamData extends SavedData {
    private static final String NAME = "airwar_jammers";
    public final Set<Long> positions = new HashSet<>();

    public static JamData get(ServerLevel serverLevel) {
        return serverLevel.getDataStorage().computeIfAbsent(JamData::load, JamData::new, NAME);
    }

    private static JamData load(CompoundTag compoundTag) {
        JamData jamData = new JamData();
        long[] lArray = compoundTag.getLongArray("p");
        if (lArray != null) {
            for (long l : lArray) {
                jamData.positions.add(l);
            }
        }
        return jamData;
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag) {
        long[] lArray = new long[this.positions.size()];
        int n = 0;
        for (Long l : this.positions) {
            lArray[n++] = l;
        }
        compoundTag.putLongArray("p", lArray);
        return compoundTag;
    }

    public void add(BlockPos blockPos) {
        if (this.positions.add(blockPos.asLong())) {
            this.setDirty();
        }
    }

    public void remove(BlockPos blockPos) {
        if (this.positions.remove(blockPos.asLong())) {
            this.setDirty();
        }
    }
}
