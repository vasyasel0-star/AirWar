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

public record DroneCommandPayload(int entityId, int command) implements CustomPacketPayload
{
    public static final int TOGGLE_MANUAL = 0;
    public static final int STRIKE_NOW = 1;
    public static final int CLOSE_FEED = 2;
    public static final int SELF_DESTRUCT = 3;
    public static final int LAND = 4;
    public static final int NEXT_IN_GROUP = 5;
    public static final int PREV_IN_GROUP = 6;
    public static final int LEAD_GROUP = 7;
    public static final CustomPacketPayload.Type<DroneCommandPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"drone_command"));
    public static final StreamCodec<ByteBuf, DroneCommandPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.VAR_INT, DroneCommandPayload::entityId, (StreamCodec)ByteBufCodecs.VAR_INT, DroneCommandPayload::command, DroneCommandPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

