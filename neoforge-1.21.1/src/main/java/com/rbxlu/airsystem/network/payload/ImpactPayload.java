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

public record ImpactPayload(double x, double y, double z, float power, boolean incendiary, boolean wreck) implements CustomPacketPayload {
   public static final Type<ImpactPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "impact"));
   public static final StreamCodec<ByteBuf, ImpactPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.DOUBLE,
      ImpactPayload::x,
      ByteBufCodecs.DOUBLE,
      ImpactPayload::y,
      ByteBufCodecs.DOUBLE,
      ImpactPayload::z,
      ByteBufCodecs.FLOAT,
      ImpactPayload::power,
      ByteBufCodecs.BOOL,
      ImpactPayload::incendiary,
      ByteBufCodecs.BOOL,
      ImpactPayload::wreck,
      ImpactPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
