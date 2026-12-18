/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record LaunchFxPayload(int netId, double x, double y, double z, float yaw, float scale) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.netId);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.yaw);
        buf.writeFloat(this.scale);
    }

    public static LaunchFxPayload decode(FriendlyByteBuf buf) {
        return new LaunchFxPayload(buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat());
    }
}
