package com.rbxlu.airsystem.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModItems;
import com.rbxlu.airsystem.util.AirSystemConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class DroneFuel {
   public static boolean isCombustion(DroneKind var0) {
      return var0.getEngineSound() != DroneKind.EngineSound.ELECTRIC;
   }

   public static boolean accepts(DroneKind var0, ItemStack var1) {
      return var1.is(isCombustion(var0) ? (Item)ModItems.DRONE_FUEL.get() : (Item)ModItems.BATTERY_PACK.get());
   }

   public static int enduranceOf(DroneKind var0, ItemStack var1) {
      return accepts(var0, var1) ? AirSystemConfig.droneFlightTicks() : 0;
   }

   private DroneFuel() {
   }
}
