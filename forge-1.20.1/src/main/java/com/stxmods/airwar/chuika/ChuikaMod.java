/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.BuildCreativeModeTabContentsEvent
 *  net.minecraftforge.event.tick.PlayerTickEvent$Post
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  com.stxmods.airwar.network.IPayloadContext
 *  net.minecraftforge.registries.RegisterEvent
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.chuika.ChuikaExitPayload;
import com.stxmods.airwar.chuika.ChuikaItem;
import com.stxmods.airwar.chuika.JamMod;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.RegisterEvent;
import com.stxmods.airwar.network.IPayloadContext;

public class ChuikaMod {
    private static final ResourceLocation ID = new ResourceLocation((String)"airwar", (String)"chuika");
    private static final double R2 = 90000.0;
    private static final Map<UUID, Set<UUID>> SEEN = new HashMap<UUID, Set<UUID>>();
    private static Item item;
    public static final Set<UUID> VIEWING;
    public static volatile long ARMED_AT;

    public static double flat2(DroneFlight droneFlight, ServerPlayer serverPlayer) {
        return JamMod.flat2(droneFlight, serverPlayer);
    }

    public ChuikaMod(IEventBus iEventBus) {
        iEventBus.addListener(ChuikaMod::onRegister);
        iEventBus.addListener(ChuikaMod::onTab);
        MinecraftForge.EVENT_BUS.addListener(ChuikaMod::onTick);
        JamMod.init(iEventBus);
    }

    private static void onRegister(RegisterEvent registerEvent) {
        registerEvent.register(Registries.ITEM, ID, () -> {
            item = new ChuikaItem(new Item.Properties().stacksTo(1));
            return item;
        });
    }

    public static void onExit(ChuikaExitPayload chuikaExitPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            ServerPlayer serverPlayer;
            Player player = iPayloadContext.player();
            if (player instanceof ServerPlayer && VIEWING.remove((serverPlayer = (ServerPlayer)player).getUUID())) {
                DroneFeedSessions.close(serverPlayer);
            }
        });
    }

    private static void onTab(BuildCreativeModeTabContentsEvent buildCreativeModeTabContentsEvent) {
        if (item != null && "airwar".equals(buildCreativeModeTabContentsEvent.getTabKey().location().getNamespace()) && "main_disabled".equals(buildCreativeModeTabContentsEvent.getTabKey().location().getPath())) {
            buildCreativeModeTabContentsEvent.accept((ItemLike)item);
        }
    }

    private static boolean carries(ServerPlayer serverPlayer) {
        Inventory inventory = serverPlayer.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            if (!(inventory.getItem(i).getItem() instanceof ChuikaItem)) continue;
            return true;
        }
        return false;
    }

    private static void onTick(TickEvent.PlayerTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        Object object = post.player;
        if (!(object instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer)object;
        if (serverPlayer.tickCount % 10 != 0) {
            return;
        }
        if (!ChuikaMod.carries(serverPlayer)) {
            SEEN.remove(serverPlayer.getUUID());
            return;
        }
        Set<UUID> seenSet = SEEN.getOrDefault(serverPlayer.getUUID(), new HashSet<UUID>());
        HashSet<UUID> hashSet = new HashSet<UUID>();
        boolean bl = false;
        for (DroneFlight droneFlight : DroneFlightManager.get(serverPlayer.serverLevel()).flights()) {
            if (!droneFlight.state().isAirborne() || !(ChuikaMod.flat2(droneFlight, serverPlayer) <= 40000.0)) continue;
            hashSet.add(droneFlight.id());
            if (seenSet.contains(droneFlight.id())) continue;
            bl = true;
        }
        SEEN.put(serverPlayer.getUUID(), hashSet);
        if (bl) {
            SoundEvent soundEvent = (SoundEvent)net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft", "block.note_block.bell"));
            if (soundEvent != null) {
                serverPlayer.playNotifySound(soundEvent, SoundSource.PLAYERS, 1.0f, 1.5f);
            }
            serverPlayer.displayClientMessage((Component)Component.translatable((String)"item.airwar.chuika.alert"), true);
        }
    }

    static {
        VIEWING = ConcurrentHashMap.newKeySet();
        ARMED_AT = 0L;
    }
}

