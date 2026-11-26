package com.rbxlu.airsystem.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record DroneInputPayload(int entityId, int inputMask) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeVarInt(this.inputMask);
    }

    public static DroneInputPayload decode(FriendlyByteBuf buf) {
        return new DroneInputPayload(buf.readVarInt(), buf.readVarInt());
    }
}
