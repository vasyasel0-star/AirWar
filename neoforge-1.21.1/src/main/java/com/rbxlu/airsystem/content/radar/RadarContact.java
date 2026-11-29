/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.drone.DroneKind;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record RadarContact(int netId, float x, float y, float z, float heading, float speed, int kind, boolean friendly) {
   public static final StreamCodec<ByteBuf, RadarContact> STREAM_CODEC = StreamCodec.of(
      (var0, var1) -> {
         ByteBufCodecs.VAR_INT.encode(var0, var1.netId);
         var0.writeFloat(var1.x);
         var0.writeFloat(var1.y);
         var0.writeFloat(var1.z);
         var0.writeFloat(var1.heading);
         var0.writeFloat(var1.speed);
         ByteBufCodecs.VAR_INT.encode(var0, var1.kind);
         var0.writeBoolean(var1.friendly);
      },
      var0 -> new RadarContact(
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            var0.readBoolean()
         )
   );

   public DroneKind droneKind() {
      DroneKind[] var1 = DroneKind.values();
      return var1[Math.floorMod(this.kind, var1.length)];
   }

   public RadarContact.SizeClass sizeClass() {
      float var1 = this.droneKind().getWingspan();
      if (var1 < 2.0F) {
         return RadarContact.SizeClass.SMALL;
      } else {
         return var1 < 3.5F ? RadarContact.SizeClass.MEDIUM : RadarContact.SizeClass.LARGE;
      }
   }

   public static enum SizeClass {
      SMALL,
      MEDIUM,
      LARGE;

      public String key() {
         return "screen.airwar.radar.size." + this.name().toLowerCase(Locale.ROOT);
      }
   }
}
