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
 *  net.minecraft.world.Container
 *  net.minecraft.world.SimpleContainer
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.inventory.AbstractContainerMenu
 *  net.minecraft.world.inventory.ContainerData
 *  net.minecraft.world.inventory.MenuType
 *  net.minecraft.world.inventory.SimpleContainerData
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package com.stxmods.airwar.content.assembly;

import com.stxmods.airwar.content.assembly.AssemblyBenchBlockEntity;
import com.stxmods.airwar.content.assembly.AssemblyRecipes;
import com.stxmods.airwar.content.assembly.DroneFuel;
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

public class AssemblyMenu
extends AbstractContainerMenu {
    public static final int BUTTON_TAKE = -1;
    private static final int BENCH_SLOTS = 6;
    private final Container bench;
    private final ContainerData data;

    public AssemblyMenu(int n, Inventory inventory, Container container, ContainerData containerData) {
        super((MenuType)ModMenus.ASSEMBLY.get(), n);
        int n2;
        AssemblyMenu.checkContainerSize((Container)container, (int)6);
        AssemblyMenu.checkContainerDataCount((ContainerData)containerData, (int)1);
        this.bench = container;
        this.data = containerData;
        this.addSlot(new PartSlot(container, 0, 146, 34, (Item)ModItems.DRONE_FRAME.get()));
        this.addSlot(new PartSlot(container, 1, 146, 60, (Item)ModItems.ENGINE_MODULE.get()));
        this.addSlot(new PartSlot(container, 2, 176, 34, (Item)ModItems.CAMERA_MODULE.get()));
        this.addSlot(new PartSlot(container, 3, 176, 60, (Item)ModItems.GUIDANCE_MODULE.get()));
        this.addSlot(new PartSlot(container, 4, 206, 34, (Item)ModItems.WARHEAD_MODULE.get()));
        this.addSlot(new FuelSlot(container, 5, 206, 60));
        for (n2 = 0; n2 < 3; ++n2) {
            for (int i = 0; i < 9; ++i) {
                this.addSlot(new Slot((Container)inventory, i + n2 * 9 + 9, 47 + i * 18, 140 + n2 * 18));
            }
        }
        for (n2 = 0; n2 < 9; ++n2) {
            this.addSlot(new Slot((Container)inventory, n2, 47 + n2 * 18, 198));
        }
        this.addDataSlots(containerData);
    }

    public AssemblyMenu(int n, Inventory inventory) {
        this(n, inventory, (Container)new SimpleContainer(6), (ContainerData)new SimpleContainerData(1));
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

    public boolean clickMenuButton(Player player, int n) {
        Container container = this.bench;
        if (!(container instanceof AssemblyBenchBlockEntity)) {
            return false;
        }
        AssemblyBenchBlockEntity assemblyBenchBlockEntity = (AssemblyBenchBlockEntity)container;
        if (n == -1) {
            ItemStack item = assemblyBenchBlockEntity.take();
            if (item.isEmpty()) {
                return false;
            }
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
            return true;
        }
        if (n < 0 || n >= Tweaks.kinds().length) {
            return false;
        }
        assemblyBenchBlockEntity.select(Tweaks.kinds()[n]);
        return true;
    }

    public ItemStack quickMoveStack(Player player, int n) {
        Slot slot = (Slot)this.slots.get(n);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack itemStack = slot.getItem();
        ItemStack itemStack2 = itemStack.copy();
        if (n < 6 ? !this.moveItemStackTo(itemStack, 6, this.slots.size(), true) : !this.moveItemStackTo(itemStack, 0, 6, false)) {
            return ItemStack.EMPTY;
        }
        if (itemStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return itemStack2;
    }

    public boolean stillValid(Player player) {
        return this.bench.stillValid(player);
    }

    private static class PartSlot
    extends Slot {
        private final Item accepted;

        PartSlot(Container container, int n, int n2, int n3, Item item) {
            super(container, n, n2, n3);
            this.accepted = item;
        }

        public boolean mayPlace(ItemStack itemStack) {
            return itemStack.is(this.accepted);
        }
    }

    private class FuelSlot
    extends Slot {
        FuelSlot(Container container, int n, int n2, int n3) {
            super(container, n, n2, n3);
        }

        public boolean mayPlace(ItemStack itemStack) {
            return DroneFuel.accepts(AssemblyMenu.this.selected(), itemStack);
        }
    }
}

