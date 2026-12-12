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
 *  com.mojang.serialization.DynamicOps
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Vec3i
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.NbtOps
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.content.drone;

import com.mojang.serialization.DynamicOps;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

public class DroneBlockEntity
extends BlockEntity {
   /** Client-side drone blocks, rendered by DroneFlightRenderer in the same pass as flying drones (keeps shader packs consistent). */
   public static final java.util.Set<DroneBlockEntity> CLIENT = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
    public boolean kindKnown;
    private DroneKind kind = DroneKind.SHAHED_136;
    private DroneFit fit = DroneFit.complete(DroneKind.SHAHED_136);
    private BlockPos target = BlockPos.ZERO;

    public DroneBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.DRONE.get(), blockPos, blockState);
    }

    public DroneKind getKind() {
        return this.kind;
    }

    public void setKind(DroneKind droneKind) {
        this.kind = droneKind;
        this.kindKnown = true;
        this.setChanged();
        this.sync();
    }

    public DroneFit getFit() {
        return this.fit;
    }

    public void setFit(DroneFit droneFit) {
        this.fit = droneFit;
        this.setChanged();
        this.sync();
    }

    public boolean refuel(int n) {
        if (n <= 0 || this.fit.fuel() >= n) {
            return false;
        }
        this.setFit(this.fit.withFuel(n));
        return true;
    }

    public BlockPos getTarget() {
        return this.target;
    }

    public void setTarget(BlockPos blockPos) {
        this.target = blockPos;
        this.setChanged();
    }

    public boolean hasTarget() {
        return !BlockPos.ZERO.equals((Object)this.target);
    }

    public ItemStack toItem() {
        ItemStack itemStack = new ItemStack((ItemLike)ModItems.droneItem(this.kind).get());
        com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.DRONE_FIT.get(), (Object)this.fit);
        return itemStack;
    }

    public Vec3 launchPosition() {
        return Vec3.atCenterOf((Vec3i)this.worldPosition).add(0.0, 0.6, 0.0);
    }

    public float launchYaw() {
        return ((Direction)this.getBlockState().getValue((Property)DroneBlock.FACING)).toYRot();
    }

    public float launchYaw(BlockPos blockPos) {
        double d = (double)blockPos.getX() + 0.5 - ((double)this.worldPosition.getX() + 0.5);
        double d2 = (double)blockPos.getZ() + 0.5 - ((double)this.worldPosition.getZ() + 0.5);
        if (d == 0.0 && d2 == 0.0) {
            Direction direction = (Direction)this.getBlockState().getValue((Property)DroneBlock.FACING);
            return direction.toYRot();
        }
        return (float)(Mth.atan2((double)d2, (double)d) * 57.29577951308232) - 90.0f;
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void load(CompoundTag compoundTag) {
        CargoStore.loadBE(this, compoundTag);
        super.load(compoundTag);
        this.kind = DroneKind.byId(compoundTag.getString("Kind"));
        this.kindKnown = true;
        this.fit = compoundTag.contains("Fit") ? DroneFit.fromTag(compoundTag.getCompound("Fit")) : DroneFit.complete(this.kind);
        this.target = new BlockPos(compoundTag.getInt("TargetX"), compoundTag.getInt("TargetY"), compoundTag.getInt("TargetZ"));
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        CargoStore.saveBE(this, compoundTag);
        super.saveAdditional(compoundTag);
        compoundTag.putString("Kind", this.kind.getId());
        compoundTag.put("Fit", this.fit.toTag());
        compoundTag.putInt("TargetX", this.target.getX());
        compoundTag.putInt("TargetY", this.target.getY());
        compoundTag.putInt("TargetZ", this.target.getZ());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag compoundTag = super.getUpdateTag();
        this.saveAdditional(compoundTag);
        return compoundTag;
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }

    public void onLoad() {
      super.onLoad();
      if (this.level != null && this.level.isClientSide) {
         CLIENT.add(this);
      }
   }

   public void clearRemoved() {
      super.clearRemoved();
      if (this.level != null && this.level.isClientSide) {
         CLIENT.add(this);
      }
   }

   public void setRemoved() {
      CLIENT.remove(this);
        CargoStore.onRemoved(this);
        super.setRemoved();
    }
}

