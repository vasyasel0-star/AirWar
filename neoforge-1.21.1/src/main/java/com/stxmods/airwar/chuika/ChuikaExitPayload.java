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

public record ChuikaExitPayload() implements CustomPacketPayload {
   public static final Type<ChuikaExitPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar_chuika", "exit"));
   public static final StreamCodec<ByteBuf, ChuikaExitPayload> CODEC = StreamCodec.unit(new ChuikaExitPayload());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
