package com.rbxlu.airsystem.chuika;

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
