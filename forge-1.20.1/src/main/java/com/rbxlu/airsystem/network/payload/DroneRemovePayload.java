/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record DroneRemovePayload(List<Integer> netIds) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.netIds.size());
        for (int id : this.netIds) {
            buf.writeVarInt(id);
        }
    }

    public static DroneRemovePayload decode(FriendlyByteBuf buf) {
        int n = Math.min(buf.readVarInt(), 256);
        List<Integer> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(buf.readVarInt());
        }
        return new DroneRemovePayload(list);
    }
}
