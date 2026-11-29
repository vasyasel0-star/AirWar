/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public record DebrisPayload(int kind, double x, double y, double z, Vector3f velocity, boolean airburst) implements CustomPacketPayload {
   public static final Type<DebrisPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "debris"));
   public static final StreamCodec<ByteBuf, DebrisPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      DebrisPayload::kind,
      ByteBufCodecs.DOUBLE,
      DebrisPayload::x,
      ByteBufCodecs.DOUBLE,
      DebrisPayload::y,
      ByteBufCodecs.DOUBLE,
      DebrisPayload::z,
      ByteBufCodecs.VECTOR3F,
      DebrisPayload::velocity,
      ByteBufCodecs.BOOL,
      DebrisPayload::airburst,
      DebrisPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
