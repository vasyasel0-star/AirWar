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

public record JamPayload(int netId, float level) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<JamPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar_chuika", (String)"jam"));
    public static final StreamCodec<ByteBuf, JamPayload> CODEC = new StreamCodec<ByteBuf, JamPayload>(){

        public JamPayload decode(ByteBuf byteBuf) {
            return new JamPayload(byteBuf.readInt(), byteBuf.readFloat());
        }

        public void encode(ByteBuf byteBuf, JamPayload jamPayload) {
            byteBuf.writeInt(jamPayload.netId());
            byteBuf.writeFloat(jamPayload.level());
        }
    };

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

