/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ModTags {
   private ModTags() {
   }

   public static final class Blocks {
      public static final TagKey<Block> SHOCKWAVE_FRAGILE = create("shockwave_fragile");

      private static TagKey<Block> create(String var0) {
         return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("airwar", var0));
      }

      private Blocks() {
      }
   }
}
