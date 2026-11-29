/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import net.minecraft.network.FriendlyByteBuf;

public record SwitchPayload(int netId, int dir) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.netId);
        buf.writeInt(this.dir);
    }

    public static SwitchPayload decode(FriendlyByteBuf buf) {
        return new SwitchPayload(buf.readInt(), buf.readInt());
    }
}
