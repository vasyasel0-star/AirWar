/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record AlarmPayload(int mode, BlockPos source) {
    public static final int MODE_ALERT = 0;
    public static final int MODE_ALL_CLEAR = 1;
    public static final int MODE_SILENCE = 2;

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.mode);
        buf.writeBlockPos(this.source);
    }

    public static AlarmPayload decode(FriendlyByteBuf buf) {
        return new AlarmPayload(buf.readVarInt(), buf.readBlockPos());
    }
}
