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
 *  org.joml.Vector3f
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public record DebrisPayload(int kind, double x, double y, double z, Vector3f velocity, boolean airburst) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<DebrisPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"debris"));
    public static final StreamCodec<ByteBuf, DebrisPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.VAR_INT, DebrisPayload::kind, (StreamCodec)ByteBufCodecs.DOUBLE, DebrisPayload::x, (StreamCodec)ByteBufCodecs.DOUBLE, DebrisPayload::y, (StreamCodec)ByteBufCodecs.DOUBLE, DebrisPayload::z, (StreamCodec)ByteBufCodecs.VECTOR3F, DebrisPayload::velocity, (StreamCodec)ByteBufCodecs.BOOL, DebrisPayload::airburst, DebrisPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

