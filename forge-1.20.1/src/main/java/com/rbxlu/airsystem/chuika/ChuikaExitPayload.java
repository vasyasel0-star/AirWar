package com.rbxlu.airsystem.chuika;

import net.minecraft.network.FriendlyByteBuf;

public record ChuikaExitPayload() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static ChuikaExitPayload decode(FriendlyByteBuf buf) {
        return new ChuikaExitPayload();
    }
}
