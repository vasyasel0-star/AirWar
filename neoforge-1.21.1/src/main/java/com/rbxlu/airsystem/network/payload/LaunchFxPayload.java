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

public record LaunchFxPayload(int netId, double x, double y, double z, float yaw, float scale) implements CustomPacketPayload {
   public static final Type<LaunchFxPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("airwar", "launch_fx"));
   public static final StreamCodec<ByteBuf, LaunchFxPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT,
      LaunchFxPayload::netId,
      ByteBufCodecs.DOUBLE,
      LaunchFxPayload::x,
      ByteBufCodecs.DOUBLE,
      LaunchFxPayload::y,
      ByteBufCodecs.DOUBLE,
      LaunchFxPayload::z,
      ByteBufCodecs.FLOAT,
      LaunchFxPayload::yaw,
      ByteBufCodecs.FLOAT,
      LaunchFxPayload::scale,
      LaunchFxPayload::new
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
