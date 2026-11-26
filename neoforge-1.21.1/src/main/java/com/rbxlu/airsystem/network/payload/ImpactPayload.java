/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ImpactPayload(double x, double y, double z, float power, boolean incendiary, boolean wreck) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ImpactPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"impact"));
    public static final StreamCodec<ByteBuf, ImpactPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.DOUBLE, ImpactPayload::x, (StreamCodec)ByteBufCodecs.DOUBLE, ImpactPayload::y, (StreamCodec)ByteBufCodecs.DOUBLE, ImpactPayload::z, (StreamCodec)ByteBufCodecs.FLOAT, ImpactPayload::power, (StreamCodec)ByteBufCodecs.BOOL, ImpactPayload::incendiary, (StreamCodec)ByteBufCodecs.BOOL, ImpactPayload::wreck, ImpactPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

