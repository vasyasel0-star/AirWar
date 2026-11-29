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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RadarScreenBlockEntity
extends BlockEntity {
    private final List<BlockPos> stations = new ArrayList<BlockPos>();

    public RadarScreenBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.RADAR_SCREEN.get(), blockPos, blockState);
    }

    public List<BlockPos> stations() {
        return this.stations;
    }

    public boolean toggleStation(BlockPos blockPos) {
        if (this.stations.remove(blockPos)) {
            this.setChanged();
            return false;
        }
        this.stations.add(blockPos);
        this.setChanged();
        return true;
    }

    public List<RadarContact> contacts() {
        if (this.level == null) {
            return List.of();
        }
        this.stations.removeIf(blockPos -> !(this.level.getBlockEntity(blockPos) instanceof RadarBlockEntity));
        LinkedHashMap<Integer, RadarContact> linkedHashMap = new LinkedHashMap<Integer, RadarContact>();
        for (BlockPos blockPos2 : this.stations) {
            BlockEntity blockEntity = this.level.getBlockEntity(blockPos2);
            if (!(blockEntity instanceof RadarBlockEntity)) continue;
            RadarBlockEntity radarBlockEntity = (RadarBlockEntity)blockEntity;
            for (RadarContact radarContact : radarBlockEntity.contacts()) {
                linkedHashMap.putIfAbsent(radarContact.netId(), radarContact);
            }
        }
        return List.copyOf(linkedHashMap.values());
    }

    public BlockPos origin() {
        return this.stations.isEmpty() ? this.worldPosition : this.stations.get(0);
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.stations.clear();
        ListTag listTag = compoundTag.getList("Stations", 10);
        for (int i = 0; i < listTag.size(); ++i) {
            this.stations.add(NbtUtils.readBlockPos(listTag.getCompound(i).getCompound("pos")));
        }
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        ListTag listTag = new ListTag();
        for (BlockPos blockPos : this.stations) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("pos", NbtUtils.writeBlockPos((BlockPos)blockPos));
            listTag.add(compoundTag2);
        }
        compoundTag.put("Stations", (Tag)listTag);
    }
}


