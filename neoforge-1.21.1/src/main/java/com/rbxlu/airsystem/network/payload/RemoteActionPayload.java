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

public record RemoteActionPayload(int action, BlockPos target, String label) implements CustomPacketPayload {
   public static final int SET_TARGET = 0;
   public static final int LAUNCH = 1;
   public static final int MARK_MAP = 2;
   public static final int SET_REQUIRE_TARGET = 3;
   public static final int SET_ROUTE = 5;
   public static final int SET_AUTOPILOT_CFG = 6;
   public static final int FLIGHT_CMD = 7;
   public static final Type<RemoteActionPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "remote_action"));
   public static final StreamCodec<ByteBuf, RemoteActionPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      RemoteActionPayload::action,
      BlockPos.STREAM_CODEC,
      RemoteActionPayload::target,
      ByteBufCodecs.stringUtf8(2048),
      RemoteActionPayload::label,
      RemoteActionPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
