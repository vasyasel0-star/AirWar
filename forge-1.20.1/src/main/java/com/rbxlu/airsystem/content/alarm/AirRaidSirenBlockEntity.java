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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.rbxlu.airsystem.content.alarm;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlock;
import com.rbxlu.airsystem.network.payload.AlarmPayload;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.AlarmHide;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import com.rbxlu.airsystem.network.ModNetwork;

public class AirRaidSirenBlockEntity
extends BlockEntity {
    private static final int ALERT_PERIOD = 200;
    private static final int ALL_CLEAR_PERIOD = 140;
    private static final int ALL_CLEAR_DURATION = 420;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> REGISTRY = new HashMap<ResourceKey<Level>, Set<BlockPos>>();
    private boolean active;
    private boolean allClear;
    private int timer;
    private int remaining;
    public boolean virtualFlag;

    public AirRaidSirenBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.AIR_RAID_SIREN.get(), blockPos, blockState);
    }

    public static Set<BlockPos> registered(Level level) {
        return REGISTRY.getOrDefault(level.dimension(), Set.of());
    }

    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide) {
            REGISTRY.computeIfAbsent((ResourceKey<Level>)this.level.dimension(), resourceKey -> new HashSet()).add(this.worldPosition.immutable());
        }
    }

    public void setRemoved() {
        Set<BlockPos> set;
        if (this.level != null && !this.level.isClientSide && (set = REGISTRY.get(this.level.dimension())) != null) {
            set.remove(this.worldPosition);
        }
        super.setRemoved();
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean isAllClear() {
        return this.allClear;
    }

    public void toggle(@Nullable Player player) {
        if (this.active) {
            this.sound(false, player);
        } else {
            this.sound(true, player);
        }
    }

    public void sound(boolean bl, @Nullable Player player) {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.active = true;
        this.allClear = !bl;
        this.timer = 0;
        this.remaining = bl ? AirRaidSirenBlockEntity.wholeSignals(AirSystemConfig.alertDurationTicks(), 200) : 420;
        this.updateBlockState(true);
        this.broadcast(bl);
        this.playSignal();
        if (player != null) {
            player.displayClientMessage((Component)Component.translatable((String)(bl ? "message.airwar.alarm.on" : "message.airwar.alarm.off")), true);
        }
        this.setChanged();
    }

    public void silence() {
        this.stop(true);
    }

    private void stop(boolean bl) {
        if (this.level == null || this.level.isClientSide || !this.active) {
            return;
        }
        this.active = false;
        this.allClear = false;
        this.timer = 0;
        this.remaining = 0;
        this.updateBlockState(false);
        if (bl) {
            this.send(2);
        }
        this.setChanged();
    }

    private static int wholeSignals(int n, int n2) {
        return n <= 0 ? 0 : Math.max(1, Math.round((float)n / (float)n2)) * n2;
    }

    public void serverTick() {
        int n;
        if (!this.active || this.level == null) {
            return;
        }
        if (this.remaining > 0 && --this.remaining == 0) {
            this.stop(false);
            return;
        }
        ++this.timer;
        if (!this.allClear && this.timer == 100) {
            AlarmHide.apply(this.level, this.worldPosition, false); // держим жителей в домах всю тревогу
        }
        int n2 = n = this.allClear ? 140 : 200;
        if (this.timer >= n) {
            this.timer = 0;
            this.playSignal();
            this.broadcast(!this.allClear);
        }
    }

    private void playSignal() {
        AlarmHide.apply(this.level, this.worldPosition, this.allClear);
        if (this.level == null) {
            return;
        }
        SoundEvent soundEvent = this.allClear ? (SoundEvent)ModSounds.SIREN_ALL_CLEAR.get() : (SoundEvent)ModSounds.SIREN_ALERT.get();
        float f = (float)AirSystemConfig.sirenRadius() / 16.0f;
        this.level.playSound(null, (double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5, soundEvent, SoundSource.BLOCKS, f, 1.0f);
    }

    private void broadcast(boolean bl) {
        this.send(bl ? 0 : 1);
    }

    private void send(int n) {
        Object object = this.level;
        if (!(object instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)object;
        object = new AlarmPayload(n, this.worldPosition);
        double d = (double)AirSystemConfig.sirenRadius() * (double)AirSystemConfig.sirenRadius();
        for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (!(serverPlayer.blockPosition().distSqr((Vec3i)this.worldPosition) <= d)) continue;
            ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, object);
        }
    }

    private void updateBlockState(boolean bl) {
        if (this.virtualFlag) {
            return;
        }
        if (this.level == null) {
            return;
        }
        BlockState blockState = this.getBlockState();
        if (blockState.hasProperty((Property)AirRaidSirenBlock.ACTIVE) && (Boolean)blockState.getValue((Property)AirRaidSirenBlock.ACTIVE) != bl) {
            this.level.setBlock(this.worldPosition, (BlockState)blockState.setValue((Property)AirRaidSirenBlock.ACTIVE, (Comparable)Boolean.valueOf(bl)), 3);
        }
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.active = compoundTag.getBoolean("Active");
        this.allClear = compoundTag.getBoolean("AllClear");
        this.timer = compoundTag.getInt("Timer");
        this.remaining = compoundTag.contains("Remaining") ? compoundTag.getInt("Remaining") : AirSystemConfig.alertDurationTicks();
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putBoolean("Active", this.active);
        compoundTag.putBoolean("AllClear", this.allClear);
        compoundTag.putInt("Timer", this.timer);
        compoundTag.putInt("Remaining", this.remaining);
    }

    public CompoundTag getUpdateTag() {
        CompoundTag compoundTag = super.getUpdateTag();
        this.saveAdditional(compoundTag);
        return compoundTag;
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }
}


