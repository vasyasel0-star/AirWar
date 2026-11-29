/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record DroneFeedPayload(int entityId, boolean open) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeBoolean(this.open);
    }

    public static DroneFeedPayload decode(FriendlyByteBuf buf) {
        return new DroneFeedPayload(buf.readVarInt(), buf.readBoolean());
    }
}
