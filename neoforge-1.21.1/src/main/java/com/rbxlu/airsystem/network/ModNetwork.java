/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network;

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
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
   private static final String VERSION = "1.0";

   public static void register(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("airwar").versioned("1.0");
      var1.playToClient(DebrisPayload.TYPE, DebrisPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleDebris(var0x, var1x));
      var1.playToClient(com.rbxlu.airsystem.network.payload.LaunchFxPayload.TYPE, com.rbxlu.airsystem.network.payload.LaunchFxPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleLaunchFx(var0x, var1x));
      var1.playToClient(ImpactPayload.TYPE, ImpactPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleImpact(var0x, var1x));
      var1.playToClient(DroneFeedPayload.TYPE, DroneFeedPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleFeed(var0x, var1x));
      var1.playToClient(AlarmPayload.TYPE, AlarmPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleAlarm(var0x, var1x));
      var1.playToClient(DroneSyncPayload.TYPE, DroneSyncPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleSync(var0x, var1x));
      var1.playToClient(DroneRemovePayload.TYPE, DroneRemovePayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleRemove(var0x, var1x));
      var1.playToClient(DroneTelemetryPayload.TYPE, DroneTelemetryPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleTelemetry(var0x, var1x));
      var1.playToClient(TracerPayload.TYPE, TracerPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleTracer(var0x, var1x));
      var1.playToClient(RadarContactsPayload.TYPE, RadarContactsPayload.STREAM_CODEC, (var0x, var1x) -> ClientPayloadHandler.handleRadar(var0x, var1x));
      var1.playToServer(RadarQueryPayload.TYPE, RadarQueryPayload.STREAM_CODEC, ServerPayloadHandler::handleRadarQuery);
      var1.playToServer(DroneInputPayload.TYPE, DroneInputPayload.STREAM_CODEC, ServerPayloadHandler::handleDroneInput);
      var1.playToServer(DroneCommandPayload.TYPE, DroneCommandPayload.STREAM_CODEC, ServerPayloadHandler::handleDroneCommand);
      var1.playToServer(RemoteActionPayload.TYPE, RemoteActionPayload.STREAM_CODEC, ServerPayloadHandler::handleRemoteAction);
   }

   private ModNetwork() {
   }
}
