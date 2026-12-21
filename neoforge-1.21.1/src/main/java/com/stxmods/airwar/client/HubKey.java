/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/** Key that opens the AirWar menu (default H, rebindable in the vanilla controls screen). */
public final class HubKey {
   public static final KeyMapping KEY = new KeyMapping("key.airwar.menu", 72, "key.categories.airwar");

   public static String name() {
      return KEY.getTranslatedKeyMessage().getString();
   }

   @EventBusSubscriber(modid = "airwar", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
   public static final class Register {
      @SubscribeEvent
      public static void keys(RegisterKeyMappingsEvent e) {
         e.register(KEY);
      }
   }

   @EventBusSubscriber(modid = "airwar", value = Dist.CLIENT)
   public static final class Tick {
      @SubscribeEvent
      public static void tick(ClientTickEvent.Post e) {
         Minecraft mc = Minecraft.getInstance();
         while (KEY.consumeClick()) {
            if (mc.screen == null) {
               mc.setScreen(new AirWarHub((Screen)null));
            }
         }
      }
   }
}
