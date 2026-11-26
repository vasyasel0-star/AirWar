package com.rbxlu.airsystem.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record RadarQueryPayload(BlockPos screen) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.screen);
    }

    public static RadarQueryPayload decode(FriendlyByteBuf buf) {
        return new RadarQueryPayload(buf.readBlockPos());
    }
}
