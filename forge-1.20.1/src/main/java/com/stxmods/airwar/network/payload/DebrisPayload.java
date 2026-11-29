/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.network.payload;

import net.minecraft.network.FriendlyByteBuf;
import org.joml.Vector3f;

public record DebrisPayload(int kind, double x, double y, double z, Vector3f velocity, boolean airburst) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.kind);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.velocity.x);
        buf.writeFloat(this.velocity.y);
        buf.writeFloat(this.velocity.z);
        buf.writeBoolean(this.airburst);
    }

    public static DebrisPayload decode(FriendlyByteBuf buf) {
        return new DebrisPayload(
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                new Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat()),
                buf.readBoolean()
        );
    }
}
