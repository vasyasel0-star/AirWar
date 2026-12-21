/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Key that opens the AirWar menu (default H, rebindable in the vanilla controls screen). */
public final class HubKey {
   public static final KeyMapping KEY = new KeyMapping("key.airwar.menu", 72, "key.categories.airwar");

   public static String name() {
      return KEY.getTranslatedKeyMessage().getString();
   }

   @Mod.EventBusSubscriber(modid = "airwar", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
   public static final class Register {
      @SubscribeEvent
      public static void keys(RegisterKeyMappingsEvent e) {
         e.register(KEY);
      }
   }

   @Mod.EventBusSubscriber(modid = "airwar", value = Dist.CLIENT)
   public static final class Tick {
      @SubscribeEvent
      public static void tick(TickEvent.ClientTickEvent e) {
      if (e.phase != TickEvent.Phase.END) {
         return;
      }
         Minecraft mc = Minecraft.getInstance();
         while (KEY.consumeClick()) {
            if (mc.screen == null) {
               mc.setScreen(new AirWarHub((Screen)null));
            }
         }
      }
   }
}
