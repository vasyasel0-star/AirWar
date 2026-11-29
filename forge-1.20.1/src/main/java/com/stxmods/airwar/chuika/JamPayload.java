/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import net.minecraft.network.FriendlyByteBuf;

public record JamPayload(int netId, float level) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.netId);
        buf.writeFloat(this.level);
    }

    public static JamPayload decode(FriendlyByteBuf buf) {
        return new JamPayload(buf.readInt(), buf.readFloat());
    }
}
