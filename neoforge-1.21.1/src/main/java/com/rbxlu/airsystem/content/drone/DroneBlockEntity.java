/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import com.stxmods.airwar.content.drone.CargoStore;
import com.stxmods.airwar.content.drone.DroneFit;

import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentType;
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
import net.minecraft.world.phys.Vec3;

public class DroneBlockEntity extends BlockEntity {
   /** Client-side drone blocks, rendered by DroneFlightRenderer in the same pass as flying drones (keeps shader packs consistent). */
   public static final java.util.Set<DroneBlockEntity> CLIENT = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
   public boolean kindKnown;
   private DroneKind kind = DroneKind.SHAHED_136;
   private DroneFit fit = DroneFit.complete(DroneKind.SHAHED_136);
   private BlockPos target = BlockPos.ZERO;

   public DroneBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.DRONE.get(), var1, var2);
   }

   public DroneKind getKind() {
      return this.kind;
   }

   public void setKind(DroneKind var1) {
      this.kind = var1;
      this.kindKnown = true;
      this.setChanged();
      this.sync();
   }

   public DroneFit getFit() {
      return this.fit;
   }

   public void setFit(DroneFit var1) {
      this.fit = var1;
      this.setChanged();
      this.sync();
   }

   public boolean refuel(int var1) {
      if (var1 > 0 && this.fit.fuel() < var1) {
         this.setFit(this.fit.withFuel(var1));
         return true;
      } else {
         return false;
      }
   }

   public BlockPos getTarget() {
      return this.target;
   }

   public void setTarget(BlockPos var1) {
      this.target = var1;
      this.setChanged();
   }

   public boolean hasTarget() {
      return !BlockPos.ZERO.equals(this.target);
   }

   public ItemStack toItem() {
      ItemStack var1 = new ItemStack((ItemLike)ModItems.droneItem(this.kind).get());
      var1.set((DataComponentType)ModDataComponents.DRONE_FIT.get(), this.fit);
      return var1;
   }

   public Vec3 launchPosition() {
      return Vec3.atCenterOf(this.worldPosition).add(0.0, 0.6, 0.0);
   }

   public float launchYaw() {
      return ((Direction)this.getBlockState().getValue(DroneBlock.FACING)).toYRot();
   }

   public float launchYaw(BlockPos var1) {
      double var2 = (double)var1.getX() + 0.5 - ((double)this.worldPosition.getX() + 0.5);
      double var4 = (double)var1.getZ() + 0.5 - ((double)this.worldPosition.getZ() + 0.5);
      if (var2 == 0.0 && var4 == 0.0) {
         Direction var6 = (Direction)this.getBlockState().getValue(DroneBlock.FACING);
         return var6.toYRot();
      } else {
         return (float)(Mth.atan2(var4, var2) * (180.0 / Math.PI)) - 90.0F;
      }
   }

   private void sync() {
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      CargoStore.loadBE(this, var1, var2);
      super.loadAdditional(var1, var2);
      this.kind = DroneKind.byId(var1.getString("Kind"));
      this.kindKnown = true;
      this.fit = var1.contains("Fit")
         ? DroneFit.CODEC.parse(NbtOps.INSTANCE, var1.get("Fit")).result().orElseGet(() -> DroneFit.complete(this.kind))
         : DroneFit.complete(this.kind);
      this.target = new BlockPos(var1.getInt("TargetX"), var1.getInt("TargetY"), var1.getInt("TargetZ"));
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      CargoStore.saveBE(this, var1, var2);
      super.saveAdditional(var1, var2);
      var1.putString("Kind", this.kind.getId());
      DroneFit.CODEC.encodeStart(NbtOps.INSTANCE, this.fit).result().ifPresent(var1x -> var1.put("Fit", var1x));
      var1.putInt("TargetX", this.target.getX());
      var1.putInt("TargetY", this.target.getY());
      var1.putInt("TargetZ", this.target.getZ());
   }

   public CompoundTag getUpdateTag(Provider var1) {
      CompoundTag var2 = super.getUpdateTag(var1);
      this.saveAdditional(var2, var1);
      return var2;
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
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
