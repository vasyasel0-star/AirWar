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

public record DroneInputPayload(int entityId, int inputMask) implements CustomPacketPayload {
   public static final Type<DroneInputPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_input"));
   public static final StreamCodec<ByteBuf, DroneInputPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, DroneInputPayload::entityId, ByteBufCodecs.VAR_INT, DroneInputPayload::inputMask, DroneInputPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
