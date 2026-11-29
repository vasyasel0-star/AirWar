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

public record DroneCommandPayload(int entityId, int command) implements CustomPacketPayload {
   public static final int TOGGLE_MANUAL = 0;
   public static final int STRIKE_NOW = 1;
   public static final int CLOSE_FEED = 2;
   public static final int SELF_DESTRUCT = 3;
   public static final int LAND = 4;
   public static final int NEXT_IN_GROUP = 5;
   public static final int PREV_IN_GROUP = 6;
   public static final int LEAD_GROUP = 7;
   public static final Type<DroneCommandPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_command"));
   public static final StreamCodec<ByteBuf, DroneCommandPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, DroneCommandPayload::entityId, ByteBufCodecs.VAR_INT, DroneCommandPayload::command, DroneCommandPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
