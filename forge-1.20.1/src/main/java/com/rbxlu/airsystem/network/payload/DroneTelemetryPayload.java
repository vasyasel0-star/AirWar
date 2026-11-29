/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record DroneTelemetryPayload(int netId, BlockPos target, int fuel, int munitions, int hitsLeft, int followers) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.netId);
        buf.writeBlockPos(this.target);
        buf.writeVarInt(this.fuel);
        buf.writeVarInt(this.munitions);
        buf.writeVarInt(this.hitsLeft);
        buf.writeVarInt(this.followers);
    }

    public static DroneTelemetryPayload decode(FriendlyByteBuf buf) {
        return new DroneTelemetryPayload(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }
}
