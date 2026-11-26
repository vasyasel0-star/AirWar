package com.airsbw;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class AirLockMod {
   public AirLockMod(IEventBus var1) {
      if (ModList.get().isLoaded("airwar")) {
         AirLock.register();
      }
   }
}
