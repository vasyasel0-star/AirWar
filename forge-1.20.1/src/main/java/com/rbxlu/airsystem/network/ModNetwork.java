/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network;

import com.stxmods.airwar.network.IPayloadContext;

import com.stxmods.airwar.chuika.ChuikaExitPayload;
import com.stxmods.airwar.chuika.ChuikaMod;
import com.stxmods.airwar.chuika.JamMod;
import com.stxmods.airwar.chuika.JamPayload;
import com.stxmods.airwar.chuika.SwitchPayload;
import com.rbxlu.airsystem.client.ClientPayloadHandler;
import com.rbxlu.airsystem.network.payload.AlarmPayload;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.network.payload.DroneFeedPayload;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.rbxlu.airsystem.network.payload.DroneRemovePayload;
import com.rbxlu.airsystem.network.payload.DroneSyncPayload;
import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import com.rbxlu.airsystem.network.payload.ImpactPayload;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.network.payload.TracerPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String VERSION = "1.0";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("airwar", "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals
    );
    private static int nextId = 0;

    public static void register() {
        CHANNEL.registerMessage(nextId++, DebrisPayload.class, DebrisPayload::encode, DebrisPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleDebris(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, ImpactPayload.class, ImpactPayload::encode, ImpactPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleImpact(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, DroneFeedPayload.class, DroneFeedPayload::encode, DroneFeedPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleFeed(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, AlarmPayload.class, AlarmPayload::encode, AlarmPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleAlarm(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, DroneSyncPayload.class, DroneSyncPayload::encode, DroneSyncPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleSync(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, DroneRemovePayload.class, DroneRemovePayload::encode, DroneRemovePayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleRemove(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, DroneTelemetryPayload.class, DroneTelemetryPayload::encode, DroneTelemetryPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleTelemetry(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, TracerPayload.class, TracerPayload::encode, TracerPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleTracer(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, RadarContactsPayload.class, RadarContactsPayload::encode, RadarContactsPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleRadar(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, RadarQueryPayload.class, RadarQueryPayload::encode, RadarQueryPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ServerPayloadHandler.handleRadarQuery(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, DroneInputPayload.class, DroneInputPayload::encode, DroneInputPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ServerPayloadHandler.handleDroneInput(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, DroneCommandPayload.class, DroneCommandPayload::encode, DroneCommandPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ServerPayloadHandler.handleDroneCommand(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, RemoteActionPayload.class, RemoteActionPayload::encode, RemoteActionPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ServerPayloadHandler.handleRemoteAction(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, ChuikaExitPayload.class, ChuikaExitPayload::encode, ChuikaExitPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ChuikaMod.onExit(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, JamPayload.class, JamPayload::encode, JamPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            JamMod.onJam(msg);
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, SwitchPayload.class, SwitchPayload::encode, SwitchPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sp = ctx.getSender();
                if (sp != null) {
                    JamMod.doSwitch(sp, msg.netId(), msg.dir());
                }
            });
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, com.rbxlu.airsystem.network.payload.LaunchFxPayload.class,
                com.rbxlu.airsystem.network.payload.LaunchFxPayload::encode, com.rbxlu.airsystem.network.payload.LaunchFxPayload::decode, (msg, sup) -> {
            var ctx = sup.get();
            ClientPayloadHandler.handleLaunchFx(msg, new IPayloadContext(ctx));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }

    public static void sendToPlayer(ServerPlayer player, Object msg, Object... extra) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
        if (extra != null) {
            for (Object e : extra) {
                if (e != null) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), e);
                }
            }
        }
    }

    public static void sendToAll(Object msg) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static void sendToAllAround(ServerLevel level, Vec3 pos, double radius, Object msg) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(pos.x, pos.y, pos.z, radius, level.dimension())), msg);
    }

    private ModNetwork() {
    }
}
