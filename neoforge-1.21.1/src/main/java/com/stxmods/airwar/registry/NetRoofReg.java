/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.registry;

import com.stxmods.airwar.content.net.DroneNetRoofBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NetRoofReg {
   public static DeferredHolder<Block, DroneNetRoofBlock> BLOCK;
   public static DeferredHolder<Item, BlockItem> ITEM;

   private NetRoofReg() {
   }

   public static void blocks(DeferredRegister<Block> var0) {
      BLOCK = var0.register(
         "drone_net_roof",
         () -> new DroneNetRoofBlock(
               Properties.of()
                  .mapColor(MapColor.TERRACOTTA_GRAY)
                  .strength(1.0F, 2.0F)
                  .sound(SoundType.WOOL)
                  .noOcclusion()
                  .isViewBlocking((var0x, var1, var2) -> false)
                  .isSuffocating((var0x, var1, var2) -> false)
            )
      );
   }

   public static void items(DeferredRegister<Item> var0) {
      ITEM = var0.register("drone_net_roof", () -> new BlockItem((Block)BLOCK.get(), new net.minecraft.world.item.Item.Properties()));
   }

   public static void tab(Output var0) {
      var0.accept((ItemLike)ITEM.get());
   }
}
