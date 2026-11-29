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

public record AlarmPayload(int mode, BlockPos source) implements CustomPacketPayload {
   public static final int MODE_ALERT = 0;
   public static final int MODE_ALL_CLEAR = 1;
   public static final int MODE_SILENCE = 2;
   public static final Type<AlarmPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "alarm"));
   public static final StreamCodec<ByteBuf, AlarmPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, AlarmPayload::mode, BlockPos.STREAM_CODEC, AlarmPayload::source, AlarmPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
