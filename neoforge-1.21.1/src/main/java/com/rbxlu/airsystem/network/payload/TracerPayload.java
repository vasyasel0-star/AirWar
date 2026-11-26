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

public record TracerPayload(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<TracerPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"tracer"));
    public static final StreamCodec<ByteBuf, TracerPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::fromX, (StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::fromY, (StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::fromZ, (StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::toX, (StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::toY, (StreamCodec)ByteBufCodecs.DOUBLE, TracerPayload::toZ, TracerPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

