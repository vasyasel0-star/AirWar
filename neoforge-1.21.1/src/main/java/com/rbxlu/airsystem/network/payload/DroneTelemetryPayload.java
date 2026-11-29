/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record DroneTelemetryPayload(int netId, BlockPos target, int fuel, int munitions, int hitsLeft, int followers) implements CustomPacketPayload {
   public static final Type<DroneTelemetryPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_telemetry"));
   public static final StreamCodec<ByteBuf, DroneTelemetryPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      DroneTelemetryPayload::netId,
      BlockPos.STREAM_CODEC,
      DroneTelemetryPayload::target,
      ByteBufCodecs.VAR_INT,
      DroneTelemetryPayload::fuel,
      ByteBufCodecs.VAR_INT,
      DroneTelemetryPayload::munitions,
      ByteBufCodecs.VAR_INT,
      DroneTelemetryPayload::hitsLeft,
      ByteBufCodecs.VAR_INT,
      DroneTelemetryPayload::followers,
      DroneTelemetryPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
