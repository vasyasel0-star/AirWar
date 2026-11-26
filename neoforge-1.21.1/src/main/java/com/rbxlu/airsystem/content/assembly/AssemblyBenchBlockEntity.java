/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.NonNullList
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.Container
 *  net.minecraft.world.ContainerHelper
 *  net.minecraft.world.MenuProvider
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.inventory.AbstractContainerMenu
 *  net.minecraft.world.inventory.ContainerData
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.rbxlu.airsystem.content.assembly;

import com.rbxlu.airsystem.content.assembly.AssemblyMenu;
import com.rbxlu.airsystem.content.assembly.AssemblyRecipes;
import com.rbxlu.airsystem.content.assembly.DroneParts;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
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

public class AssemblyBenchBlockEntity
extends BlockEntity
implements Container,
MenuProvider {
    public static final int SLOT_FRAME = 0;
    public static final int SLOT_ENGINE = 1;
    public static final int SLOT_CAMERA = 2;
    public static final int SLOT_GUIDANCE = 3;
    public static final int SLOT_WARHEAD = 4;
    public static final int SLOT_FUEL = 5;
    public static final int SLOTS = 6;
    private final NonNullList<ItemStack> items = NonNullList.withSize((int)6, (Object)ItemStack.EMPTY);
    private DroneKind selected = DroneKind.SHAHED_136;
    private final ContainerData data = new ContainerData(){

        public int get(int n) {
            return AssemblyBenchBlockEntity.this.selected.ordinal();
        }

        public void set(int n, int n2) {
            AssemblyBenchBlockEntity.this.selected = DroneKind.values()[Math.floorMod(n2, DroneKind.values().length)];
        }

        public int getCount() {
            return 1;
        }
    };

    public AssemblyBenchBlockEntity(BlockPos blockPos, BlockState blockState) {
        super((BlockEntityType)ModBlockEntities.ASSEMBLY_BENCH.get(), blockPos, blockState);
    }

    public ContainerData data() {
        return this.data;
    }

    public DroneKind selected() {
        return this.selected;
    }

    public void select(DroneKind droneKind) {
        this.selected = droneKind;
        this.setChanged();
    }

    public ItemStack preview() {
        return AssemblyRecipes.preview(this, this.selected);
    }

    public ItemStack take() {
        ItemStack itemStack = this.preview();
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        DroneParts droneParts = DroneParts.of(this.selected);
        ((ItemStack)this.items.get(0)).shrink(droneParts.frames());
        ((ItemStack)this.items.get(1)).shrink(droneParts.engines());
        for (int n : new int[]{2, 3, 4, 5}) {
            if (((ItemStack)this.items.get(n)).isEmpty()) continue;
            ((ItemStack)this.items.get(n)).shrink(1);
        }
        this.setChanged();
        return itemStack;
    }

    public Component getDisplayName() {
        return Component.translatable((String)"block.airwar.assembly_bench");
    }

    @Nullable
    public AbstractContainerMenu createMenu(int n, Inventory inventory, Player player) {
        return new AssemblyMenu(n, inventory, this, this.data);
    }

    public int getContainerSize() {
        return 6;
    }

    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    public ItemStack getItem(int n) {
        return (ItemStack)this.items.get(n);
    }

    public ItemStack removeItem(int n, int n2) {
        ItemStack itemStack = ContainerHelper.removeItem(this.items, (int)n, (int)n2);
        this.setChanged();
        return itemStack;
    }

    public ItemStack removeItemNoUpdate(int n) {
        return ContainerHelper.takeItem(this.items, (int)n);
    }

    public void setItem(int n, ItemStack itemStack) {
        this.items.set(n, (Object)itemStack);
        this.setChanged();
    }

    public boolean stillValid(Player player) {
        return this.level != null && this.level.getBlockEntity(this.worldPosition) == this && player.distanceToSqr(this.worldPosition.getCenter()) <= 64.0;
    }

    public void clearContent() {
        this.items.clear();
    }

    public NonNullList<ItemStack> contents() {
        return this.items;
    }

    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        this.items.clear();
        ContainerHelper.loadAllItems((CompoundTag)compoundTag, this.items, (HolderLookup.Provider)provider);
        this.selected = DroneKind.byId(compoundTag.getString("Selected"));
    }

    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        ContainerHelper.saveAllItems((CompoundTag)compoundTag, this.items, (HolderLookup.Provider)provider);
        compoundTag.putString("Selected", this.selected.getId());
    }
}

