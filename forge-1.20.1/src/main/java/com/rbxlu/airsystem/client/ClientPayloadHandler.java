/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.phys.Vec3
 *  com.stxmods.airwar.network.IPayloadContext
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import com.stxmods.airwar.network.IPayloadContext;

public final class ClientPayloadHandler {
    public static void handleImpact(ImpactPayload impactPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> ImpactVisuals.spawn(new Vec3(impactPayload.x(), impactPayload.y(), impactPayload.z()), impactPayload.power(), impactPayload.incendiary(), impactPayload.wreck()));
    }

    public static void handleLaunchFx(com.rbxlu.airsystem.network.payload.LaunchFxPayload p, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> com.stxmods.airwar.client.handler.BlastFx.launch(p.netId(), new Vec3(p.x(), p.y(), p.z()), p.yaw(), p.scale()));
    }

    public static void handleSync(DroneSyncPayload droneSyncPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> ClientDroneStore.accept(droneSyncPayload));
    }

    public static void handleRemove(DroneRemovePayload droneRemovePayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> ClientDroneStore.remove(droneRemovePayload.netIds()));
    }

    public static void handleTelemetry(DroneTelemetryPayload droneTelemetryPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> ClientTelemetry.accept(droneTelemetryPayload));
    }

    public static void handleFeed(DroneFeedPayload droneFeedPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (!droneFeedPayload.open()) {
                PendingFeed.cancel();
                ClientTelemetry.clear();
                // the server closes the feed by itself only when the flight is over (a manual disconnect closes the screen first)
                if (minecraft.screen instanceof DroneFeedScreen feed) {
                    var own = feed.drone();
                    if (!feed.signalLost && (own == null || (own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDING
                            && own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED
                            && own.state() != com.rbxlu.airsystem.content.drone.DroneState.IDLE))) {
                        com.stxmods.airwar.client.ui.SignalLost.show();
                    }
                }
                if (minecraft.screen instanceof DroneFeedScreen) {
                    minecraft.setScreen(null);
                }
                return;
            }
            com.stxmods.airwar.client.ui.SignalLost.cancel();
            PendingFeed.request(droneFeedPayload.entityId());
        });
    }

    public static void handleAlarm(AlarmPayload alarmPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            if (alarmPayload.mode() == 2) {
                Minecraft.getInstance().getSoundManager().stop(((SoundEvent)ModSounds.SIREN_ALERT.get()).getLocation(), SoundSource.BLOCKS);
                AlarmHud.clear();
                return;
            }
            AlarmHud.trigger(alarmPayload.mode() == 0);
        });
    }

    public static void handleDebris(DebrisPayload debrisPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> DebrisField.spawn(debrisPayload));
    }

    public static void handleTracer(TracerPayload tracerPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> TracerRenderer.add(new Vec3(tracerPayload.fromX(), tracerPayload.fromY(), tracerPayload.fromZ()), new Vec3(tracerPayload.toX(), tracerPayload.toY(), tracerPayload.toZ())));
    }

    public static void handleRadar(RadarContactsPayload radarContactsPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            Screen screen = Minecraft.getInstance().screen;
            if (screen instanceof RadarScreen) {
                RadarScreen radarScreen = (RadarScreen)screen;
                radarScreen.accept(radarContactsPayload);
            }
        });
    }

    private ClientPayloadHandler() {
    }
}

