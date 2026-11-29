/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AssemblyBenchBlockEntity extends BlockEntity implements Container, MenuProvider {
   public static final int SLOT_FRAME = 0;
   public static final int SLOT_ENGINE = 1;
   public static final int SLOT_CAMERA = 2;
   public static final int SLOT_GUIDANCE = 3;
   public static final int SLOT_WARHEAD = 4;
   public static final int SLOT_FUEL = 5;
   public static final int SLOTS = 6;
   private final NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);
   private DroneKind selected = DroneKind.SHAHED_136;
   private final ContainerData data = new ContainerData() {
      public int get(int var1) {
         return AssemblyBenchBlockEntity.this.selected.ordinal();
      }

      public void set(int var1, int var2) {
         AssemblyBenchBlockEntity.this.selected = DroneKind.values()[Math.floorMod(var2, DroneKind.values().length)];
      }

      public int getCount() {
         return 1;
      }
   };

   public AssemblyBenchBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.ASSEMBLY_BENCH.get(), var1, var2);
   }

   public ContainerData data() {
      return this.data;
   }

   public DroneKind selected() {
      return this.selected;
   }

   public void select(DroneKind var1) {
      this.selected = var1;
      this.setChanged();
   }

   public ItemStack preview() {
      return AssemblyRecipes.preview(this, this.selected);
   }

   public ItemStack take() {
      ItemStack var1 = this.preview();
      if (var1.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         DroneParts var2 = DroneParts.of(this.selected);
         ((ItemStack)this.items.get(0)).shrink(var2.frames());
         ((ItemStack)this.items.get(1)).shrink(var2.engines());

         for (int var6 : new int[]{2, 3, 4, 5}) {
            if (!((ItemStack)this.items.get(var6)).isEmpty()) {
               ((ItemStack)this.items.get(var6)).shrink(1);
            }
         }

         this.setChanged();
         return var1;
      }
   }

   public Component getDisplayName() {
      return Component.translatable("block.airwar.assembly_bench");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int var1, Inventory var2, Player var3) {
      return new AssemblyMenu(var1, var2, this, this.data);
   }

   public int getContainerSize() {
      return 6;
   }

   public boolean isEmpty() {
      return this.items.stream().allMatch(ItemStack::isEmpty);
   }

   public ItemStack getItem(int var1) {
      return (ItemStack)this.items.get(var1);
   }

   public ItemStack removeItem(int var1, int var2) {
      ItemStack var3 = ContainerHelper.removeItem(this.items, var1, var2);
      this.setChanged();
      return var3;
   }

   public ItemStack removeItemNoUpdate(int var1) {
      return ContainerHelper.takeItem(this.items, var1);
   }

   public void setItem(int var1, ItemStack var2) {
      this.items.set(var1, var2);
      this.setChanged();
   }

   public boolean stillValid(Player var1) {
      return this.level != null && this.level.getBlockEntity(this.worldPosition) == this && var1.distanceToSqr(this.worldPosition.getCenter()) <= 64.0;
   }

   public void clearContent() {
      this.items.clear();
   }

   public NonNullList<ItemStack> contents() {
      return this.items;
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      this.items.clear();
      ContainerHelper.loadAllItems(var1, this.items, var2);
      this.selected = DroneKind.byId(var1.getString("Selected"));
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      ContainerHelper.saveAllItems(var1, this.items, var2);
      var1.putString("Selected", this.selected.getId());
   }
}
