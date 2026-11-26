package com.rbxlu.airsystem.chuika;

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
