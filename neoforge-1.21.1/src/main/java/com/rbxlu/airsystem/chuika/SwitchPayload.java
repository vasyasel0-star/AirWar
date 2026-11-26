/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.chuika;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SwitchPayload(int netId, int dir) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<SwitchPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar_chuika", (String)"switch"));
    public static final StreamCodec<ByteBuf, SwitchPayload> CODEC = new StreamCodec<ByteBuf, SwitchPayload>(){

        public SwitchPayload decode(ByteBuf byteBuf) {
            return new SwitchPayload(byteBuf.readInt(), byteBuf.readInt());
        }

        public void encode(ByteBuf byteBuf, SwitchPayload switchPayload) {
            byteBuf.writeInt(switchPayload.netId());
            byteBuf.writeInt(switchPayload.dir());
        }
    };

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

