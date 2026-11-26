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

import com.rbxlu.airsystem.content.radar.RadarContact;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RadarContactsPayload(BlockPos origin, int range, int stations, List<RadarContact> contacts) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<RadarContactsPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"radar_contacts"));
    public static final StreamCodec<ByteBuf, RadarContactsPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)BlockPos.STREAM_CODEC, RadarContactsPayload::origin, (StreamCodec)ByteBufCodecs.VAR_INT, RadarContactsPayload::range, (StreamCodec)ByteBufCodecs.VAR_INT, RadarContactsPayload::stations, (StreamCodec)RadarContact.STREAM_CODEC.apply(ByteBufCodecs.list()), RadarContactsPayload::contacts, RadarContactsPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

