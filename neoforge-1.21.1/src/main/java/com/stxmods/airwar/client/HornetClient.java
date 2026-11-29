/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;

import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class HornetClient {
   private static int cd;

   public static void tick(ClientDroneStore.ClientDrone var0) {
      if (var0 != null && var0.kind().name().equals("QUEEN_HORNET")) {
         if (cd > 0) {
            cd--;
         } else {
            long var1 = Minecraft.getInstance().getWindow().getWindow();
            if (GLFW.glfwGetInputMode(var1, 208897) == 212995 && GLFW.glfwGetMouseButton(var1, 0) == 1) {
               PacketDistributor.sendToServer(new DroneCommandPayload(var0.netId(), 1), new CustomPacketPayload[0]);
               cd = 1;
            }
         }
      }
   }
}
