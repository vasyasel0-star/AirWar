/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record RadarQueryPayload(BlockPos screen) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.screen);
    }

    public static RadarQueryPayload decode(FriendlyByteBuf buf) {
        return new RadarQueryPayload(buf.readBlockPos());
    }
}
