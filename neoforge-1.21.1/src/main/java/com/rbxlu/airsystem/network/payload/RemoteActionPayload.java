/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RemoteActionPayload(int action, BlockPos target, String label) implements CustomPacketPayload
{
    public static final int SET_TARGET = 0;
    public static final int LAUNCH = 1;
    public static final int MARK_MAP = 2;
    public static final int SET_REQUIRE_TARGET = 3;
    public static final CustomPacketPayload.Type<RemoteActionPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"remote_action"));
    public static final StreamCodec<ByteBuf, RemoteActionPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.VAR_INT, RemoteActionPayload::action, (StreamCodec)BlockPos.STREAM_CODEC, RemoteActionPayload::target, (StreamCodec)ByteBufCodecs.stringUtf8((int)64), RemoteActionPayload::label, RemoteActionPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

