/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.assembly;

import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModItems;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class AssemblyRecipes {
   public static ItemStack preview(Container var0, DroneKind var1) {
      return aircraft(var0, var1);
   }

   private static ItemStack aircraft(Container var0, DroneKind var1) {
      DroneParts var2 = DroneParts.of(var1);
      if (enough(var0, 0, (Item)ModItems.DRONE_FRAME.get(), var2.frames()) && enough(var0, 1, (Item)ModItems.ENGINE_MODULE.get(), var2.engines())) {
         ItemStack var3 = new ItemStack((ItemLike)ModItems.droneItem(var1).get());
         var3.set(
            (DataComponentType)ModDataComponents.DRONE_FIT.get(),
            new DroneFit(
               var0.getItem(2).is((Item)ModItems.CAMERA_MODULE.get()),
               var0.getItem(3).is((Item)ModItems.GUIDANCE_MODULE.get()),
               var1.hasWarhead() && var0.getItem(4).is((Item)ModItems.WARHEAD_MODULE.get()),
               DroneFuel.enduranceOf(var1, var0.getItem(5))
            )
         );
         return var3;
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static boolean enough(Container var0, int var1, Item var2, int var3) {
      ItemStack var4 = var0.getItem(var1);
      return var3 <= 0 || var4.is(var2) && var4.getCount() >= var3;
   }

   private AssemblyRecipes() {
   }
}
