/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record DroneRemovePayload(List<Integer> netIds) implements CustomPacketPayload {
   public static final Type<DroneRemovePayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_remove"));
   public static final StreamCodec<ByteBuf, DroneRemovePayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.VAR_INT, 256), DroneRemovePayload::netIds, DroneRemovePayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
