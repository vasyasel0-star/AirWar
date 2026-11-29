/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ChuikaMod {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("airwar", "chuika");
   private static final double R2 = 90000.0;
   private static final Map<UUID, Set<UUID>> SEEN = new HashMap<>();
   private static Item item;
   public static final Set<UUID> VIEWING = ConcurrentHashMap.newKeySet();
   public static volatile long ARMED_AT = 0L;

   public static double flat2(DroneFlight var0, ServerPlayer var1) {
      return JamMod.flat2(var0, var1);
   }

   public ChuikaMod(IEventBus var1) {
      var1.addListener(ChuikaMod::onRegister);
      var1.addListener(ChuikaMod::onTab);
      var1.addListener(ChuikaMod::onPayloads);
      NeoForge.EVENT_BUS.addListener(ChuikaMod::onTick);
      JamMod.init(var1);
   }

   private static void onRegister(RegisterEvent var0) {
      var0.register(Registries.ITEM, ID, () -> {
         item = new ChuikaItem(new Properties().stacksTo(1));
         return item;
      });
   }

   private static void onPayloads(RegisterPayloadHandlersEvent var0) {
      var0.registrar("airwar_chuika").versioned("1.0").playToServer(ChuikaExitPayload.TYPE, ChuikaExitPayload.CODEC, ChuikaMod::onExit);
   }

   private static void onExit(ChuikaExitPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var1x && VIEWING.remove(var1x.getUUID())) {
            DroneFeedSessions.close(var1x);
         }
      });
   }

   private static void onTab(BuildCreativeModeTabContentsEvent var0) {
      if (item != null && "airwar".equals(var0.getTabKey().location().getNamespace()) && "main_disabled".equals(var0.getTabKey().location().getPath())) {
         var0.accept(item);
      }
   }

   private static boolean carries(ServerPlayer var0) {
      Inventory var1 = var0.getInventory();

      for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
         if (var1.getItem(var2).getItem() instanceof ChuikaItem) {
            return true;
         }
      }

      return false;
   }

   private static void onTick(Post var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (var1.tickCount % 10 == 0) {
            if (!carries(var1)) {
               SEEN.remove(var1.getUUID());
            } else {
               Set var7 = SEEN.getOrDefault(var1.getUUID(), new HashSet<>());
               HashSet var3 = new HashSet();
               boolean var4 = false;

               for (DroneFlight var6 : DroneFlightManager.get(var1.serverLevel()).flights()) {
                  if (var6.state().isAirborne() && flat2(var6, var1) <= 40000.0) {
                     var3.add(var6.id());
                     if (!var7.contains(var6.id())) {
                        var4 = true;
                     }
                  }
               }

               SEEN.put(var1.getUUID(), var3);
               if (var4) {
                  SoundEvent var8 = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft", "block.note_block.bell"));
                  if (var8 != null) {
                     var1.playNotifySound(var8, SoundSource.PLAYERS, 1.0F, 1.5F);
                  }

                  var1.displayClientMessage(Component.translatable("item.airwar.chuika.alert"), true);
               }
            }
         }
      }
   }
}
