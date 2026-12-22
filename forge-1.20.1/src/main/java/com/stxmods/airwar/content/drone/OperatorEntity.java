/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 */
package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.registry.ModEntities;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OperatorEntity
extends LivingEntity {
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(OperatorEntity.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_UUID);

    public OperatorEntity(EntityType<? extends OperatorEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.0);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_OWNER, Optional.empty());
    }

    public void setOwner(ServerPlayer serverPlayer) {
        this.entityData.set(DATA_OWNER, Optional.of(serverPlayer.getUUID()));
        this.setCustomName(serverPlayer.getName());
        this.setCustomNameVisible(true);
        this.setHealth(serverPlayer.getHealth());
    }

    @Nullable
    public UUID owner() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public boolean hurt(DamageSource damageSource, float f) {
      if (DroneFeedSessions.isCreative(this.owner()) && !damageSource.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }
        ServerPlayer serverPlayer;
        boolean bl = super.hurt(damageSource, f);
        if (bl && !this.level().isClientSide && (serverPlayer = this.operator()) != null && DroneFeedSessions.isBody(this.owner(), this.getUUID())) {
            serverPlayer.setHealth(this.getHealth());
            serverPlayer.hurtTime = this.hurtTime;
        }
        return bl;
    }

    public void die(DamageSource damageSource) {
        super.die(damageSource);
        ServerPlayer serverPlayer = this.operator();
        if (serverPlayer != null) {
            DroneFeedSessions.close(serverPlayer);
        }
    }

    @Nullable
    private ServerPlayer operator() {
        UUID uUID = this.owner();
        if (uUID == null || this.level().getServer() == null) {
            return null;
        }
        return this.level().getServer().getPlayerList().getPlayer(uUID);
    }

    public boolean isPushable() {
        return true;
    }

    public boolean isPickable() {
        return true;
    }

    protected boolean isAffectedByFluids() {
        return false;
    }

    public Iterable<ItemStack> getArmorSlots() {
        return List.of();
    }

    public ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
        return ItemStack.EMPTY;
    }

    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
    }

    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        UUID uUID = this.owner();
        if (uUID != null) {
            compoundTag.putUUID("Owner", uUID);
        }
    }

    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        if (compoundTag.hasUUID("Owner")) {
            this.entityData.set(DATA_OWNER, Optional.of(compoundTag.getUUID("Owner")));
        }
    }

    public static OperatorEntity spawn(ServerPlayer serverPlayer) {
        OperatorEntity operatorEntity = new OperatorEntity((EntityType<? extends OperatorEntity>)((EntityType)ModEntities.OPERATOR.get()), serverPlayer.level());
        operatorEntity.moveTo(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), 0.0f);
        operatorEntity.yBodyRot = serverPlayer.getYRot();
        operatorEntity.yHeadRot = serverPlayer.getYRot();
        operatorEntity.setOwner(serverPlayer);
        serverPlayer.level().addFreshEntity((Entity)operatorEntity);
        return operatorEntity;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !DroneFeedSessions.isBody(this.owner(), this.getUUID())) {
            this.discard();
        }
    }
}

