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

public record SwitchPayload(int netId, int dir) implements CustomPacketPayload {
   public static final Type<SwitchPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar_chuika", "switch"));
   public static final StreamCodec<ByteBuf, SwitchPayload> CODEC = new StreamCodec<ByteBuf, SwitchPayload>() {
      public SwitchPayload decode(ByteBuf var1) {
         return new SwitchPayload(var1.readInt(), var1.readInt());
      }

      public void encode(ByteBuf var1, SwitchPayload var2) {
         var1.writeInt(var2.netId());
         var1.writeInt(var2.dir());
      }
   };

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
