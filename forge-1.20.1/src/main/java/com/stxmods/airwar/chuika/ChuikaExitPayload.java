/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import net.minecraft.network.FriendlyByteBuf;

public record ChuikaExitPayload() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static ChuikaExitPayload decode(FriendlyByteBuf buf) {
        return new ChuikaExitPayload();
    }
}
