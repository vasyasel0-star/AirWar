/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Invisible stand-in target attached behind a drone (replaces the old vanilla Bee proxy). Never saved. */
public class ProxyEntity extends LivingEntity {
   public ProxyEntity(EntityType<? extends ProxyEntity> var1, Level var2) {
      super(var1, var2);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setSilent(true);
   }

   public static Builder attributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   public boolean isInvisible() {
      return true;
   }

   public boolean shouldBeSaved() {
      return false;
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   protected boolean isAffectedByFluids() {
      return false;
   }

   public boolean isNoGravity() {
      return true;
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
   }

   public void readAdditionalSaveData(CompoundTag var1) {
   }
}
