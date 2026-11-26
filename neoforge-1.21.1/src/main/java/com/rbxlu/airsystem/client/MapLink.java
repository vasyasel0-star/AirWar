/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MapLink {
    private MapLink() {
    }

    public static void afterMark(WorldMapScreen worldMapScreen) {
        worldMapScreen.copyMarker();
        try {
            InteractionHand interactionHand;
            BlockPos blockPos = worldMapScreen.marker;
            LocalPlayer localPlayer = Minecraft.getInstance().player;
            if (blockPos == null || localPlayer == null) {
                return;
            }
            InteractionHand interactionHand2 = interactionHand = worldMapScreen.hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (localPlayer.getItemInHand(interactionHand).getItem() instanceof RemoteControlItem) {
                PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(0, blockPos, interactionHand.name()), (CustomPacketPayload[])new CustomPacketPayload[0]);
                localPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.map.target_sent", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}), true);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

