/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.network.registration.PayloadRegistrar
 */
package com.rbxlu.airsystem.network;

import com.rbxlu.airsystem.client.ClientPayloadHandler;
import com.rbxlu.airsystem.network.ServerPayloadHandler;
import com.rbxlu.airsystem.network.payload.AlarmPayload;
import com.rbxlu.airsystem.network.payload.DebrisPayload;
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
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private static final String VERSION = "1.0";

    public static void register(RegisterPayloadHandlersEvent registerPayloadHandlersEvent) {
        PayloadRegistrar payloadRegistrar = registerPayloadHandlersEvent.registrar("airwar").versioned(VERSION);
        payloadRegistrar.playToClient(DebrisPayload.TYPE, DebrisPayload.STREAM_CODEC, (debrisPayload, iPayloadContext) -> ClientPayloadHandler.handleDebris(debrisPayload, iPayloadContext));
        payloadRegistrar.playToClient(ImpactPayload.TYPE, ImpactPayload.STREAM_CODEC, (impactPayload, iPayloadContext) -> ClientPayloadHandler.handleImpact(impactPayload, iPayloadContext));
        payloadRegistrar.playToClient(DroneFeedPayload.TYPE, DroneFeedPayload.STREAM_CODEC, (droneFeedPayload, iPayloadContext) -> ClientPayloadHandler.handleFeed(droneFeedPayload, iPayloadContext));
        payloadRegistrar.playToClient(AlarmPayload.TYPE, AlarmPayload.STREAM_CODEC, (alarmPayload, iPayloadContext) -> ClientPayloadHandler.handleAlarm(alarmPayload, iPayloadContext));
        payloadRegistrar.playToClient(DroneSyncPayload.TYPE, DroneSyncPayload.STREAM_CODEC, (droneSyncPayload, iPayloadContext) -> ClientPayloadHandler.handleSync(droneSyncPayload, iPayloadContext));
        payloadRegistrar.playToClient(DroneRemovePayload.TYPE, DroneRemovePayload.STREAM_CODEC, (droneRemovePayload, iPayloadContext) -> ClientPayloadHandler.handleRemove(droneRemovePayload, iPayloadContext));
        payloadRegistrar.playToClient(DroneTelemetryPayload.TYPE, DroneTelemetryPayload.STREAM_CODEC, (droneTelemetryPayload, iPayloadContext) -> ClientPayloadHandler.handleTelemetry(droneTelemetryPayload, iPayloadContext));
        payloadRegistrar.playToClient(TracerPayload.TYPE, TracerPayload.STREAM_CODEC, (tracerPayload, iPayloadContext) -> ClientPayloadHandler.handleTracer(tracerPayload, iPayloadContext));
        payloadRegistrar.playToClient(RadarContactsPayload.TYPE, RadarContactsPayload.STREAM_CODEC, (radarContactsPayload, iPayloadContext) -> ClientPayloadHandler.handleRadar(radarContactsPayload, iPayloadContext));
        payloadRegistrar.playToServer(RadarQueryPayload.TYPE, RadarQueryPayload.STREAM_CODEC, ServerPayloadHandler::handleRadarQuery);
        payloadRegistrar.playToServer(DroneInputPayload.TYPE, DroneInputPayload.STREAM_CODEC, ServerPayloadHandler::handleDroneInput);
        payloadRegistrar.playToServer(DroneCommandPayload.TYPE, DroneCommandPayload.STREAM_CODEC, ServerPayloadHandler::handleDroneCommand);
        payloadRegistrar.playToServer(RemoteActionPayload.TYPE, RemoteActionPayload.STREAM_CODEC, ServerPayloadHandler::handleRemoteAction);
    }

    private ModNetwork() {
    }
}

