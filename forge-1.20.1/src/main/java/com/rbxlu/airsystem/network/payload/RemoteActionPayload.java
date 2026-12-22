/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record RemoteActionPayload(int action, BlockPos target, String label) {
    public static final int SET_TARGET = 0;
    public static final int LAUNCH = 1;
    public static final int MARK_MAP = 2;
    public static final int SET_REQUIRE_TARGET = 3;
    public static final int SET_ROUTE = 5;
    public static final int SET_AUTOPILOT_CFG = 6;
    public static final int FLIGHT_CMD = 7;

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.action);
        buf.writeBlockPos(this.target);
        buf.writeUtf(this.label != null ? this.label : "", 2048);
    }

    public static RemoteActionPayload decode(FriendlyByteBuf buf) {
        return new RemoteActionPayload(buf.readVarInt(), buf.readBlockPos(), buf.readUtf(2048));
    }
}
