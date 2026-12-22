/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OperatorEntity extends LivingEntity {
   private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(OperatorEntity.class, EntityDataSerializers.OPTIONAL_UUID);

   public OperatorEntity(EntityType<? extends OperatorEntity> var1, Level var2) {
      super(var1, var2);
   }

   public static Builder attributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.0);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder var1) {
      super.defineSynchedData(var1);
      var1.define(DATA_OWNER, Optional.empty());
   }

   public void setOwner(ServerPlayer var1) {
      this.entityData.set(DATA_OWNER, Optional.of(var1.getUUID()));
      this.setCustomName(var1.getName());
      this.setCustomNameVisible(true);
      this.setHealth(var1.getHealth());
   }

   @Nullable
   public UUID owner() {
      return (UUID)((Optional)this.entityData.get(DATA_OWNER)).orElse(null);
   }

   public boolean hurt(DamageSource var1, float var2) {
      if (DroneFeedSessions.isCreative(this.owner()) && !var1.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }
      boolean var3 = super.hurt(var1, var2);
      if (var3 && !this.level().isClientSide) {
         ServerPlayer var4 = this.operator();
         if (var4 != null && DroneFeedSessions.isBody(this.owner(), this.getUUID())) {
            var4.setHealth(this.getHealth());
            var4.hurtTime = this.hurtTime;
         }
      }

      return var3;
   }

   public void die(DamageSource var1) {
      super.die(var1);
      ServerPlayer var2 = this.operator();
      if (var2 != null) {
         DroneFeedSessions.close(var2);
      }
   }

   @Nullable
   private ServerPlayer operator() {
      UUID var1 = this.owner();
      return var1 != null && this.level().getServer() != null ? this.level().getServer().getPlayerList().getPlayer(var1) : null;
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

   public ItemStack getItemBySlot(EquipmentSlot var1) {
      return ItemStack.EMPTY;
   }

   public void setItemSlot(EquipmentSlot var1, ItemStack var2) {
   }

   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      UUID var2 = this.owner();
      if (var2 != null) {
         var1.putUUID("Owner", var2);
      }
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      if (var1.hasUUID("Owner")) {
         this.entityData.set(DATA_OWNER, Optional.of(var1.getUUID("Owner")));
      }
   }

   public static OperatorEntity spawn(ServerPlayer var0) {
      OperatorEntity var1 = new OperatorEntity((EntityType<? extends OperatorEntity>)ModEntities.OPERATOR.get(), var0.level());
      var1.moveTo(var0.getX(), var0.getY(), var0.getZ(), var0.getYRot(), 0.0F);
      var1.yBodyRot = var0.getYRot();
      var1.yHeadRot = var0.getYRot();
      var1.setOwner(var0);
      var0.level().addFreshEntity(var1);
      return var1;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !DroneFeedSessions.isBody(this.owner(), this.getUUID())) {
         this.discard();
      }
   }
}
