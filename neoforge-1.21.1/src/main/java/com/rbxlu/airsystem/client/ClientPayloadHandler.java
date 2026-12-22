/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.handler.AlarmHud;
import com.stxmods.airwar.client.handler.DebrisField;
import com.rbxlu.airsystem.client.handler.ImpactVisuals;
import com.rbxlu.airsystem.client.handler.PendingFeed;
import com.rbxlu.airsystem.client.handler.TracerRenderer;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.client.screen.RadarScreen;
import com.rbxlu.airsystem.network.payload.AlarmPayload;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.network.payload.DroneFeedPayload;
import com.rbxlu.airsystem.network.payload.DroneRemovePayload;
import com.rbxlu.airsystem.network.payload.DroneSyncPayload;
import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import com.rbxlu.airsystem.network.payload.ImpactPayload;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.TracerPayload;
import com.rbxlu.airsystem.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {
   public static void handleImpact(ImpactPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> ImpactVisuals.spawn(new Vec3(var0.x(), var0.y(), var0.z()), var0.power(), var0.incendiary(), var0.wreck()));
   }

   public static void handleLaunchFx(com.rbxlu.airsystem.network.payload.LaunchFxPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> com.stxmods.airwar.client.handler.BlastFx.launch(var0.netId(), new Vec3(var0.x(), var0.y(), var0.z()), var0.yaw(), var0.scale()));
   }

   public static void handleSync(DroneSyncPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> ClientDroneStore.accept(var0));
   }

   public static void handleRemove(DroneRemovePayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> ClientDroneStore.remove(var0.netIds()));
   }

   public static void handleTelemetry(DroneTelemetryPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> ClientTelemetry.accept(var0));
   }

   public static void handleFeed(DroneFeedPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         Minecraft var1x = Minecraft.getInstance();
         if (!var0.open()) {
            PendingFeed.cancel();
            ClientTelemetry.clear();
            // the server closes the feed by itself only when the flight is over (a manual disconnect closes the screen first)
            if (var1x.screen instanceof DroneFeedScreen feed) {
                var own = feed.drone();
                if (!feed.signalLost && (own == null || (own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDING
                        && own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED
                        && own.state() != com.rbxlu.airsystem.content.drone.DroneState.IDLE))) {
                    com.stxmods.airwar.client.ui.SignalLost.show();
                }
            }
            if (var1x.screen instanceof DroneFeedScreen) {
               var1x.setScreen(null);
            }
         } else {
            com.stxmods.airwar.client.ui.SignalLost.cancel();
            PendingFeed.request(var0.entityId());
         }
      });
   }

   public static void handleAlarm(AlarmPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var0.mode() == 2) {
            Minecraft.getInstance().getSoundManager().stop(((SoundEvent)ModSounds.SIREN_ALERT.get()).getLocation(), SoundSource.BLOCKS);
            AlarmHud.clear();
         } else {
            AlarmHud.trigger(var0.mode() == 0);
         }
      });
   }

   public static void handleDebris(DebrisPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> DebrisField.spawn(var0));
   }

   public static void handleTracer(TracerPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> TracerRenderer.add(new Vec3(var0.fromX(), var0.fromY(), var0.fromZ()), new Vec3(var0.toX(), var0.toY(), var0.toZ())));
   }

   public static void handleRadar(RadarContactsPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (Minecraft.getInstance().screen instanceof RadarScreen var1x) {
            var1x.accept(var0);
         }
      });
   }

   private ClientPayloadHandler() {
   }
}
