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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.InteractionHand
 */
package com.rbxlu.airsystem.client;

import com.stxmods.airwar.client.screen.DronePickScreen;
import com.stxmods.airwar.client.screen.TargetDesignatorScreen;
import com.rbxlu.airsystem.client.screen.RadarScreen;
import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

public final class ClientHooks {
    public static void openRemoteControl(InteractionHand interactionHand) {
        Minecraft.getInstance().setScreen((Screen)new DronePickScreen(interactionHand));
    }

    public static void openTargetDesignator(InteractionHand interactionHand, @javax.annotation.Nullable net.minecraft.core.BlockPos aimedPos) {
        Minecraft.getInstance().setScreen((Screen)new TargetDesignatorScreen(interactionHand, aimedPos));
    }

    public static void openWorldMap(InteractionHand interactionHand) {
        Minecraft.getInstance().setScreen((Screen)new WorldMapScreen(interactionHand));
    }

    public static void openRadarScreen(BlockPos blockPos) {
        Minecraft.getInstance().setScreen((Screen)new RadarScreen(blockPos));
    }

    private ClientHooks() {
    }
}

