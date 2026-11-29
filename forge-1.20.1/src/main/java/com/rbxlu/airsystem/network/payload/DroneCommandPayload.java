/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record DroneCommandPayload(int entityId, int command) {
    public static final int TOGGLE_MANUAL = 0;
    public static final int STRIKE_NOW = 1;
    public static final int CLOSE_FEED = 2;
    public static final int SELF_DESTRUCT = 3;
    public static final int LAND = 4;
    public static final int NEXT_IN_GROUP = 5;
    public static final int PREV_IN_GROUP = 6;
    public static final int LEAD_GROUP = 7;

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeVarInt(this.command);
    }

    public static DroneCommandPayload decode(FriendlyByteBuf buf) {
        return new DroneCommandPayload(buf.readVarInt(), buf.readVarInt());
    }
}
