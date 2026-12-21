/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.content.drone.Munition;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record DroneSyncPayload(List<DroneSyncPayload.Snapshot> drones, List<DroneSyncPayload.MunitionSnapshot> munitions) implements CustomPacketPayload {
   public static final Type<DroneSyncPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("airwar", "drone_sync"));
   public static final StreamCodec<ByteBuf, DroneSyncPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.collection(ArrayList::new, DroneSyncPayload.Snapshot.STREAM_CODEC, 256),
      DroneSyncPayload::drones,
      ByteBufCodecs.collection(ArrayList::new, DroneSyncPayload.MunitionSnapshot.STREAM_CODEC, 256),
      DroneSyncPayload::munitions,
      DroneSyncPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static record MunitionSnapshot(int netId, double x, double y, double z, float yaw, float pitch) {
      public static final StreamCodec<ByteBuf, DroneSyncPayload.MunitionSnapshot> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT,
         DroneSyncPayload.MunitionSnapshot::netId,
         ByteBufCodecs.DOUBLE,
         DroneSyncPayload.MunitionSnapshot::x,
         ByteBufCodecs.DOUBLE,
         DroneSyncPayload.MunitionSnapshot::y,
         ByteBufCodecs.DOUBLE,
         DroneSyncPayload.MunitionSnapshot::z,
         ByteBufCodecs.FLOAT,
         DroneSyncPayload.MunitionSnapshot::yaw,
         ByteBufCodecs.FLOAT,
         DroneSyncPayload.MunitionSnapshot::pitch,
         DroneSyncPayload.MunitionSnapshot::new
      );

      public static DroneSyncPayload.MunitionSnapshot of(Munition var0) {
         return new DroneSyncPayload.MunitionSnapshot(var0.netId(), var0.position().x, var0.position().y, var0.position().z, var0.yaw(), var0.pitch());
      }
   }

   public static record Snapshot(
      int netId,
      DroneKind kind,
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      float roll,
      DroneState state,
      boolean engineDead,
      boolean manual,
      float throttle,
      boolean chute, boolean half
   ) {
      public static final StreamCodec<ByteBuf, DroneSyncPayload.Snapshot> STREAM_CODEC = StreamCodec.of(
         (var0, var1) -> {
            var0.writeInt(var1.netId());
            var0.writeByte(var1.kind().ordinal());
            var0.writeDouble(var1.x());
            var0.writeDouble(var1.y());
            var0.writeDouble(var1.z());
            var0.writeFloat(var1.yaw());
            var0.writeFloat(var1.pitch());
            var0.writeFloat(var1.roll());
            var0.writeByte(var1.state().ordinal());
            int var2 = (var1.engineDead() ? 1 : 0) | (var1.manual() ? 2 : 0) | (var1.chute() ? 4 : 0) | (var1.half() ? 8 : 0);
            var0.writeByte(var2);
            var0.writeFloat(var1.throttle());
         },
         var0 -> {
            int var1 = var0.readInt();
            DroneKind var2 = DroneKind.byOrdinal(var0.readByte());
            double var3 = var0.readDouble();
            double var5 = var0.readDouble();
            double var7 = var0.readDouble();
            float var9 = var0.readFloat();
            float var10 = var0.readFloat();
            float var11 = var0.readFloat();
            DroneState var12 = DroneState.byOrdinal(var0.readByte());
            byte var13 = var0.readByte();
            float var14 = var0.readFloat();
            return new DroneSyncPayload.Snapshot(
               var1, var2, var3, var5, var7, var9, var10, var11, var12, (var13 & 1) != 0, (var13 & 2) != 0, var14, (var13 & 4) != 0, (var13 & 8) != 0
            );
         }
      );

      public Snapshot asHalf() {
            return new Snapshot(netId, kind, x, y, z, yaw, pitch, roll, state, engineDead, manual, throttle, chute, true);
        }

        public static DroneSyncPayload.Snapshot of(DroneFlight var0) {
         return new DroneSyncPayload.Snapshot(
            var0.netId(),
            var0.kind(),
            var0.position().x,
            var0.position().y,
            var0.position().z,
            var0.yaw(),
            var0.pitch(),
            var0.roll(),
            var0.state(),
            var0.engineDead(),
            var0.manual(),
            var0.throttle(),
            var0.chute(), false
         );
      }
   }
}
