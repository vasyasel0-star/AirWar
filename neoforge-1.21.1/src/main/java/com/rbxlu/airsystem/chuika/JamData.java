/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraft.world.level.saveddata.SavedData$Factory
 */
package com.rbxlu.airsystem.chuika;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class JamData
extends SavedData {
    private static final String NAME = "airwar_jammers";
    public final Set<Long> positions = new HashSet<Long>();

    public static SavedData.Factory<JamData> factory() {
        return new SavedData.Factory(JamData::new, (compoundTag, provider) -> JamData.load(compoundTag), null);
    }

    public static JamData get(ServerLevel serverLevel) {
        return (JamData)serverLevel.getDataStorage().computeIfAbsent(JamData.factory(), NAME);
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

    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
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

