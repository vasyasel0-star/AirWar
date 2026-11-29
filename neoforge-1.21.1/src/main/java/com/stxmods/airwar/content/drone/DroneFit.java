/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.content.drone.DroneKind;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rbxlu.airsystem.util.AirSystemConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DroneFit(boolean camera, boolean guidance, boolean warhead, int fuel) {
   public static final DroneFit EMPTY = new DroneFit(false, false, false, 0);
   public static final Codec<DroneFit> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
               Codec.BOOL.fieldOf("camera").forGetter(DroneFit::camera),
               Codec.BOOL.fieldOf("guidance").forGetter(DroneFit::guidance),
               Codec.BOOL.fieldOf("warhead").forGetter(DroneFit::warhead),
               Codec.INT.fieldOf("fuel").forGetter(DroneFit::fuel)
            )
            .apply(var0, DroneFit::new)
   );
   public static final StreamCodec<ByteBuf, DroneFit> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.BOOL,
      DroneFit::camera,
      ByteBufCodecs.BOOL,
      DroneFit::guidance,
      ByteBufCodecs.BOOL,
      DroneFit::warhead,
      ByteBufCodecs.VAR_INT,
      DroneFit::fuel,
      DroneFit::new
   );

   public static DroneFit complete(DroneKind var0) {
      return new DroneFit(true, true, var0.hasWarhead(), AirSystemConfig.droneFlightTicks());
   }

   public DroneFit withFuel(int var1) {
      return new DroneFit(this.camera, this.guidance, this.warhead, Math.max(0, var1));
   }

   public boolean hasFuel() {
      return this.fuel > 0;
   }

   public float fuelFraction() {
      return Math.min(1.0F, (float)this.fuel / (float)Math.max(1, AirSystemConfig.droneFlightTicks()));
   }
}
