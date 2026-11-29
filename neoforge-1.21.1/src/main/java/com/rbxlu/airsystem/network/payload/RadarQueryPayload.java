/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record RadarQueryPayload(BlockPos screen) implements CustomPacketPayload {
   public static final Type<RadarQueryPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "radar_query"));
   public static final StreamCodec<ByteBuf, RadarQueryPayload> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC, RadarQueryPayload::screen, RadarQueryPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
