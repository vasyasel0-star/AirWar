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
 *  net.minecraft.core.BlockPos
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import net.minecraft.core.BlockPos;

public final class ClientTelemetry {
    private static int netId = -1;
    private static BlockPos target = BlockPos.ZERO;
    private static int fuel;
    private static int munitions;
    private static int hitsLeft;
    private static int followers;

    public static void accept(DroneTelemetryPayload droneTelemetryPayload) {
        netId = droneTelemetryPayload.netId();
      ClientDroneStore.OWN.add(netId);
        target = droneTelemetryPayload.target();
        fuel = droneTelemetryPayload.fuel();
        munitions = droneTelemetryPayload.munitions();
        hitsLeft = droneTelemetryPayload.hitsLeft();
        followers = droneTelemetryPayload.followers();
    }

    public static boolean isFor(int n) {
        return netId == n;
    }

    public static BlockPos target() {
        return target;
    }

    public static boolean hasTarget() {
        return !BlockPos.ZERO.equals((Object)target);
    }

    public static int fuel() {
        return fuel;
    }

    public static int munitions() {
        return munitions;
    }

    public static int hitsLeft() {
        return hitsLeft;
    }

    public static int followers() {
        return followers;
    }

    public static void clear() {
        netId = -1;
        target = BlockPos.ZERO;
        fuel = 0;
        munitions = 0;
        hitsLeft = 0;
        followers = 0;
    }

    private ClientTelemetry() {
    }
}

