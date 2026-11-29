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
 */
package com.rbxlu.airsystem.client.handler;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class PendingFeed {
    private static final int TIMEOUT = 100;
    private static int netId = -1;
    private static int waitedTicks;

    public static void request(int n) {
        netId = n;
        waitedTicks = 0;
        PendingFeed.tryOpen();
    }

    public static void cancel() {
        netId = -1;
        waitedTicks = 0;
    }

    public static void tick() {
        if (netId < 0) {
            return;
        }
        if (++waitedTicks > 100) {
            PendingFeed.cancel();
            return;
        }
        PendingFeed.tryOpen();
    }

    private static void tryOpen() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || ClientDroneStore.byNetId(netId) == null) {
            return;
        }
        int n = netId;
        netId = -1;
        waitedTicks = 0;
        if (!(minecraft.screen instanceof DroneFeedScreen)) {
            minecraft.setScreen((Screen)new DroneFeedScreen(n));
        }
    }

    private PendingFeed() {
    }
}

