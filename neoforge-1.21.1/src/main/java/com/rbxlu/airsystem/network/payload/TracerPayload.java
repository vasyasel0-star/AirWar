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

public record TracerPayload(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) implements CustomPacketPayload {
   public static final Type<TracerPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "tracer"));
   public static final StreamCodec<ByteBuf, TracerPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.DOUBLE,
      TracerPayload::fromX,
      ByteBufCodecs.DOUBLE,
      TracerPayload::fromY,
      ByteBufCodecs.DOUBLE,
      TracerPayload::fromZ,
      ByteBufCodecs.DOUBLE,
      TracerPayload::toX,
      ByteBufCodecs.DOUBLE,
      TracerPayload::toY,
      ByteBufCodecs.DOUBLE,
      TracerPayload::toZ,
      TracerPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
