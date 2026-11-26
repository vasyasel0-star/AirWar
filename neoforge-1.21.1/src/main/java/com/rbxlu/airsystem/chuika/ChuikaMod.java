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
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
 *  net.neoforged.neoforge.event.tick.PlayerTickEvent$Post
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 *  net.neoforged.neoforge.registries.RegisterEvent
 */
package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.chuika.ChuikaExitPayload;
import com.rbxlu.airsystem.chuika.ChuikaItem;
import com.rbxlu.airsystem.chuika.JamMod;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ChuikaMod {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"chuika");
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
        iEventBus.addListener(ChuikaMod::onPayloads);
        NeoForge.EVENT_BUS.addListener(ChuikaMod::onTick);
        JamMod.init(iEventBus);
    }

    private static void onRegister(RegisterEvent registerEvent) {
        registerEvent.register(Registries.ITEM, ID, () -> {
            item = new ChuikaItem(new Item.Properties().stacksTo(1));
            return item;
        });
    }

    private static void onPayloads(RegisterPayloadHandlersEvent registerPayloadHandlersEvent) {
        registerPayloadHandlersEvent.registrar("airwar_chuika").versioned("1.0").playToServer(ChuikaExitPayload.TYPE, ChuikaExitPayload.CODEC, ChuikaMod::onExit);
    }

    private static void onExit(ChuikaExitPayload chuikaExitPayload, IPayloadContext iPayloadContext) {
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

    private static void onTick(PlayerTickEvent.Post post) {
        Object object = post.getEntity();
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
        object = SEEN.getOrDefault(serverPlayer.getUUID(), new HashSet());
        HashSet<UUID> hashSet = new HashSet<UUID>();
        boolean bl = false;
        for (DroneFlight droneFlight : DroneFlightManager.get(serverPlayer.serverLevel()).flights()) {
            if (!droneFlight.state().isAirborne() || !(ChuikaMod.flat2(droneFlight, serverPlayer) <= 40000.0)) continue;
            hashSet.add(droneFlight.id());
            if (object.contains(droneFlight.id())) continue;
            bl = true;
        }
        SEEN.put(serverPlayer.getUUID(), hashSet);
        if (bl) {
            SoundEvent soundEvent = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath((String)"minecraft", (String)"block.note_block.bell"));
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

