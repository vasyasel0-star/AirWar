/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record TracerPayload(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(this.fromX);
        buf.writeDouble(this.fromY);
        buf.writeDouble(this.fromZ);
        buf.writeDouble(this.toX);
        buf.writeDouble(this.toY);
        buf.writeDouble(this.toZ);
    }

    public static TracerPayload decode(FriendlyByteBuf buf) {
        return new TracerPayload(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
}
