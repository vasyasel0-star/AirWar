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
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 */
package com.rbxlu.airsystem.content.alarm;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlock;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class AlarmButtonBlockEntity
extends BlockEntity {
    private static final int AUTO_LINK_RADIUS = 64;
    private final List<BlockPos> linkedSirens = new ArrayList<BlockPos>();
    private boolean triggered;

    public AlarmButtonBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.ALARM_BUTTON.get(), blockPos, blockState);
    }

    public List<BlockPos> getLinkedSirens() {
        return this.linkedSirens;
    }

    public boolean isTriggered() {
        return this.triggered;
    }

    public boolean toggleLink(BlockPos blockPos) {
        boolean bl;
        if (this.linkedSirens.contains(blockPos)) {
            this.linkedSirens.remove(blockPos);
            bl = false;
        } else {
            this.linkedSirens.add(blockPos);
            bl = true;
        }
        this.setChanged();
        return bl;
    }

    public void press(@Nullable Player player) {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        List<AirRaidSirenBlockEntity> list = this.resolveSirens();
        boolean bl = false;
        for (AirRaidSirenBlockEntity airRaidSirenBlockEntity : list) {
            if (!airRaidSirenBlockEntity.isActive() || airRaidSirenBlockEntity.isAllClear()) continue;
            bl = true;
            break;
        }
        this.triggered = !bl;
        this.level.playSound(null, this.worldPosition, (SoundEvent)ModSounds.ALARM_BUTTON_CLICK.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        if (list.isEmpty()) {
            this.triggered = false;
            if (player != null) {
                player.displayClientMessage((Component)Component.translatable((String)"message.airwar.alarm.no_sirens").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        for (AirRaidSirenBlockEntity airRaidSirenBlockEntity : list) {
            airRaidSirenBlockEntity.sound(this.triggered, null);
        }
        BlockState blockState = this.getBlockState();
        if (blockState.hasProperty((Property)AlarmButtonBlock.TRIGGERED)) {
            this.level.setBlock(this.worldPosition, (BlockState)blockState.setValue((Property)AlarmButtonBlock.TRIGGERED, (Comparable)Boolean.valueOf(this.triggered)), 3);
        }
        if (player != null) {
            player.displayClientMessage((Component)Component.translatable((String)(this.triggered ? "message.airwar.alarm.raised" : "message.airwar.alarm.cleared"), (Object[])new Object[]{list.size()}).withStyle(this.triggered ? ChatFormatting.RED : ChatFormatting.GREEN), true);
        }
        this.setChanged();
    }

    private List<AirRaidSirenBlockEntity> resolveSirens() {
        ArrayList<AirRaidSirenBlockEntity> arrayList = new ArrayList<AirRaidSirenBlockEntity>();
        if (this.level == null) {
            return arrayList;
        }
        if (!this.linkedSirens.isEmpty()) {
            this.linkedSirens.removeIf(blockPos -> !(this.level.getBlockEntity(blockPos) instanceof AirRaidSirenBlockEntity));
            for (BlockPos blockPos2 : this.linkedSirens) {
                BlockEntity blockEntity = this.level.getBlockEntity(blockPos2);
                if (!(blockEntity instanceof AirRaidSirenBlockEntity)) continue;
                AirRaidSirenBlockEntity airRaidSirenBlockEntity = (AirRaidSirenBlockEntity)blockEntity;
                arrayList.add(airRaidSirenBlockEntity);
            }
            return arrayList;
        }
        double d = 4096.0;
        for (BlockPos blockPos3 : AirRaidSirenBlockEntity.registered(this.level)) {
            BlockEntity blockEntity;
            if (blockPos3.distSqr((Vec3i)this.worldPosition) > d || !((blockEntity = this.level.getBlockEntity(blockPos3)) instanceof AirRaidSirenBlockEntity)) continue;
            AirRaidSirenBlockEntity airRaidSirenBlockEntity = (AirRaidSirenBlockEntity)blockEntity;
            arrayList.add(airRaidSirenBlockEntity);
        }
        return arrayList;
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.linkedSirens.clear();
        ListTag listTag = compoundTag.getList("Sirens", 10);
        for (int i = 0; i < listTag.size(); ++i) {
            this.linkedSirens.add(NbtUtils.readBlockPos(listTag.getCompound(i).getCompound("pos")));
        }
        this.triggered = compoundTag.getBoolean("Triggered");
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        ListTag listTag = new ListTag();
        for (BlockPos blockPos : this.linkedSirens) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("pos", NbtUtils.writeBlockPos((BlockPos)blockPos));
            listTag.add(compoundTag2);
        }
        compoundTag.put("Sirens", (Tag)listTag);
        compoundTag.putBoolean("Triggered", this.triggered);
    }
}


