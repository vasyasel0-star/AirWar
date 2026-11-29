/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record DroneFeedPayload(int entityId, boolean open) implements CustomPacketPayload {
   public static final Type<DroneFeedPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_feed"));
   public static final StreamCodec<ByteBuf, DroneFeedPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, DroneFeedPayload::entityId, ByteBufCodecs.BOOL, DroneFeedPayload::open, DroneFeedPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
