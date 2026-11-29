/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.util;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class TaczCompat {
   public static boolean isGunProjectile(@Nullable Entity var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getClass().getName();
         if (var1.startsWith("com.tacz.guns")) {
            return true;
         } else {
            ResourceLocation var2 = BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType());
            String var3 = var2.getPath().toLowerCase(Locale.ROOT);
            return "tacz".equals(var2.getNamespace()) || var3.contains("bullet") || var3.contains("projectile");
         }
      }
   }

   private TaczCompat() {
   }
}
