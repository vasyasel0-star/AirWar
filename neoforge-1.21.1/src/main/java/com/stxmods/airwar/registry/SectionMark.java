/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.registry;

import com.rbxlu.airsystem.registry.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;

public final class SectionMark {
   public static final String KEY = "airwar_sec";

   public static ItemStack make(String var0, String var1, int var2) {
      ItemStack var3 = new ItemStack((ItemLike)ModItems.DRONE_FRAME.get());
      CompoundTag var4 = new CompoundTag();
      var4.putString("airwar_sec", var0);
      var4.putString("t", var1);
      var4.putString("i", String.valueOf(var2));
      var3.set(DataComponents.CUSTOM_DATA, CustomData.of(var4));
      return var3;
   }

   private static CompoundTag tag(ItemStack var0) {
      try {
         if (var0 == null) {
            return null;
         } else {
            CustomData var1 = (CustomData)var0.get(DataComponents.CUSTOM_DATA);
            if (var1 == null) {
               return null;
            } else {
               CompoundTag var2 = var1.copyTag();
               return var2.contains("airwar_sec") ? var2 : null;
            }
         }
      } catch (Throwable var3) {
         return null;
      }
   }

   public static String kind(ItemStack var0) {
      CompoundTag var1 = tag(var0);
      return var1 == null ? null : var1.getString("airwar_sec");
   }

   public static String title(ItemStack var0) {
      CompoundTag var1 = tag(var0);
      return var1 == null ? "" : var1.getString("t");
   }

   public static String idx(ItemStack var0) {
      CompoundTag var1 = tag(var0);
      return var1 == null ? "" : var1.getString("i");
   }

   private SectionMark() {
   }
}
