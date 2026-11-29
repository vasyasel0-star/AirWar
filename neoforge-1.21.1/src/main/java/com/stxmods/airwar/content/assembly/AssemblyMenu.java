/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModItems;
import com.stxmods.airwar.registry.ModMenus;
import com.stxmods.airwar.util.Tweaks;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AssemblyMenu extends AbstractContainerMenu {
   public static final int BUTTON_TAKE = -1;
   private static final int BENCH_SLOTS = 6;
   private final Container bench;
   private final ContainerData data;

   public AssemblyMenu(int var1, Inventory var2, Container var3, ContainerData var4) {
      super((MenuType)ModMenus.ASSEMBLY.get(), var1);
      checkContainerSize(var3, 6);
      checkContainerDataCount(var4, 1);
      this.bench = var3;
      this.data = var4;
      this.addSlot(new AssemblyMenu.PartSlot(var3, 0, 146, 34, (Item)ModItems.DRONE_FRAME.get()));
      this.addSlot(new AssemblyMenu.PartSlot(var3, 1, 146, 60, (Item)ModItems.ENGINE_MODULE.get()));
      this.addSlot(new AssemblyMenu.PartSlot(var3, 2, 176, 34, (Item)ModItems.CAMERA_MODULE.get()));
      this.addSlot(new AssemblyMenu.PartSlot(var3, 3, 176, 60, (Item)ModItems.GUIDANCE_MODULE.get()));
      this.addSlot(new AssemblyMenu.PartSlot(var3, 4, 206, 34, (Item)ModItems.WARHEAD_MODULE.get()));
      this.addSlot(new AssemblyMenu.FuelSlot(var3, 5, 206, 60));

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new Slot(var2, var6 + var5 * 9 + 9, 47 + var6 * 18, 140 + var5 * 18));
         }
      }

      for (int var7 = 0; var7 < 9; var7++) {
         this.addSlot(new Slot(var2, var7, 47 + var7 * 18, 198));
      }

      this.addDataSlots(var4);
   }

   public AssemblyMenu(int var1, Inventory var2) {
      this(var1, var2, new SimpleContainer(6), new SimpleContainerData(1));
   }

   public DroneKind selected() {
      return DroneKind.values()[Math.floorMod(this.data.get(0), DroneKind.values().length)];
   }

   public Container bench() {
      return this.bench;
   }

   public ItemStack preview() {
      return AssemblyRecipes.preview(this.bench, this.selected());
   }

   public boolean clickMenuButton(Player var1, int var2) {
      if (this.bench instanceof AssemblyBenchBlockEntity var3) {
         if (var2 == -1) {
            ItemStack var5 = var3.take();
            if (var5.isEmpty()) {
               return false;
            } else {
               if (!var1.getInventory().add(var5)) {
                  var1.drop(var5, false);
               }

               return true;
            }
         } else if (var2 >= 0 && var2 < Tweaks.kinds().length) {
            var3.select(Tweaks.kinds()[var2]);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public ItemStack quickMoveStack(Player var1, int var2) {
      Slot var3 = (Slot)this.slots.get(var2);
      if (!var3.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var4 = var3.getItem();
         ItemStack var5 = var4.copy();
         if (var2 < 6) {
            if (!this.moveItemStackTo(var4, 6, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(var4, 0, 6, false)) {
            return ItemStack.EMPTY;
         }

         if (var4.isEmpty()) {
            var3.set(ItemStack.EMPTY);
         } else {
            var3.setChanged();
         }

         return var5;
      }
   }

   public boolean stillValid(Player var1) {
      return this.bench.stillValid(var1);
   }

   private class FuelSlot extends Slot {
      FuelSlot(Container var2, int var3, int var4, int var5) {
         super(var2, var3, var4, var5);
      }

      public boolean mayPlace(ItemStack var1) {
         return DroneFuel.accepts(AssemblyMenu.this.selected(), var1);
      }
   }

   private static class PartSlot extends Slot {
      private final Item accepted;

      PartSlot(Container var1, int var2, int var3, int var4, Item var5) {
         super(var1, var2, var3, var4);
         this.accepted = var5;
      }

      public boolean mayPlace(ItemStack var1) {
         return var1.is(this.accepted);
      }
   }
}
