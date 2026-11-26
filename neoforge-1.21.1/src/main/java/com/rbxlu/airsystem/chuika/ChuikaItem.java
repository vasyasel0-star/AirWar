/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 */
package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.chuika.ChuikaMod;
import com.rbxlu.airsystem.chuika.JamOrigin;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChuikaItem
extends Item {
    public static final double RANGE = 200.0;

    public ChuikaItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        JamOrigin.use(player);
        ItemStack itemStack = player.getItemInHand(interactionHand);
        Objects.requireNonNull(level);
        if (!(player instanceof ServerPlayer)) {
            return InteractionResultHolder.success((Object)itemStack);
        }
        ServerPlayer serverPlayer = (ServerPlayer)player;
        DroneFlight droneFlight = null;
        double d = 40000.0;
        for (DroneFlight droneFlight2 : DroneFlightManager.get(serverPlayer.serverLevel()).flights()) {
            double d2;
            if (!droneFlight2.state().isAirborne() || !((d2 = ChuikaMod.flat2(droneFlight2, serverPlayer)) <= d)) continue;
            d = d2;
            droneFlight = droneFlight2;
        }
        if (droneFlight == null) {
            serverPlayer.displayClientMessage((Component)Component.translatable((String)"item.airwar.chuika.none"), true);
            return InteractionResultHolder.fail((Object)itemStack);
        }
        DroneFeedSessions.open(serverPlayer, droneFlight);
        ChuikaMod.VIEWING.add(serverPlayer.getUUID());
        return InteractionResultHolder.success((Object)itemStack);
    }
}

