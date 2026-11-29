/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  com.rbxlu.airsystem.network.ModNetwork
 *  org.lwjgl.glfw.GLFW
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import net.minecraft.client.Minecraft;
import com.rbxlu.airsystem.network.ModNetwork;
import org.lwjgl.glfw.GLFW;

public final class HornetClient {
    private static int cd;

    public static void tick(ClientDroneStore.ClientDrone clientDrone) {
        if (clientDrone == null || !clientDrone.kind().name().equals("QUEEN_HORNET")) {
            return;
        }
        if (cd > 0) {
            --cd;
            return;
        }
        long l = Minecraft.getInstance().getWindow().getWindow();
        if (GLFW.glfwGetInputMode((long)l, (int)208897) == 212995 && GLFW.glfwGetMouseButton((long)l, (int)0) == 1) {
            ModNetwork.sendToServer(new DroneCommandPayload(clientDrone.netId(), 1));
            cd = 1;
        }
    }
}

