/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record JamPayload(int netId, float level) implements CustomPacketPayload {
   public static final Type<JamPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar_chuika", "jam"));
   public static final StreamCodec<ByteBuf, JamPayload> CODEC = new StreamCodec<ByteBuf, JamPayload>() {
      public JamPayload decode(ByteBuf var1) {
         return new JamPayload(var1.readInt(), var1.readFloat());
      }

      public void encode(ByteBuf var1, JamPayload var2) {
         var1.writeInt(var2.netId());
         var1.writeFloat(var2.level());
      }
   };

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
