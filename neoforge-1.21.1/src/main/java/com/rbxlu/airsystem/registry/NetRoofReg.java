/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.CreativeModeTab$Output
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.material.MapColor
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.net.DroneNetRoofBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NetRoofReg {
    public static DeferredHolder<Block, DroneNetRoofBlock> BLOCK;
    public static DeferredHolder<Item, BlockItem> ITEM;

    private NetRoofReg() {
    }

    public static void blocks(DeferredRegister<Block> deferredRegister) {
        BLOCK = deferredRegister.register("drone_net_roof", () -> new DroneNetRoofBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.0f, 2.0f).sound(SoundType.WOOL).noOcclusion().isViewBlocking((blockState, blockGetter, blockPos) -> false).isSuffocating((blockState, blockGetter, blockPos) -> false)));
    }

    public static void items(DeferredRegister<Item> deferredRegister) {
        ITEM = deferredRegister.register("drone_net_roof", () -> new BlockItem((Block)BLOCK.get(), new Item.Properties()));
    }

    public static void tab(CreativeModeTab.Output output) {
        output.accept((ItemLike)ITEM.get());
    }
}

