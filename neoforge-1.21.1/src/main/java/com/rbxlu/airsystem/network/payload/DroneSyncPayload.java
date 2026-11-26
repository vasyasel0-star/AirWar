/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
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
import net.minecraft.resources.ResourceLocation;

public record DroneSyncPayload(List<Snapshot> drones, List<MunitionSnapshot> munitions) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<DroneSyncPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"drone_sync"));
    public static final StreamCodec<ByteBuf, DroneSyncPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.collection(ArrayList::new, Snapshot.STREAM_CODEC, (int)256), DroneSyncPayload::drones, (StreamCodec)ByteBufCodecs.collection(ArrayList::new, MunitionSnapshot.STREAM_CODEC, (int)256), DroneSyncPayload::munitions, DroneSyncPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Snapshot(int netId, DroneKind kind, double x, double y, double z, float yaw, float pitch, float roll, DroneState state, boolean engineDead, boolean manual, float throttle, boolean chute) {
        public static final StreamCodec<ByteBuf, Snapshot> STREAM_CODEC = StreamCodec.of((byteBuf, snapshot) -> {
            byteBuf.writeInt(snapshot.netId());
            byteBuf.writeByte(snapshot.kind().ordinal());
            byteBuf.writeDouble(snapshot.x());
            byteBuf.writeDouble(snapshot.y());
            byteBuf.writeDouble(snapshot.z());
            byteBuf.writeFloat(snapshot.yaw());
            byteBuf.writeFloat(snapshot.pitch());
            byteBuf.writeFloat(snapshot.roll());
            byteBuf.writeByte(snapshot.state().ordinal());
            int n = (snapshot.engineDead() ? 1 : 0) | (snapshot.manual() ? 2 : 0) | (snapshot.chute() ? 4 : 0);
            byteBuf.writeByte(n);
            byteBuf.writeFloat(snapshot.throttle());
        }, byteBuf -> {
            int n = byteBuf.readInt();
            DroneKind droneKind = DroneKind.byOrdinal(byteBuf.readByte());
            double d = byteBuf.readDouble();
            double d2 = byteBuf.readDouble();
            double d3 = byteBuf.readDouble();
            float f = byteBuf.readFloat();
            float f2 = byteBuf.readFloat();
            float f3 = byteBuf.readFloat();
            DroneState droneState = DroneState.byOrdinal(byteBuf.readByte());
            byte by = byteBuf.readByte();
            float f4 = byteBuf.readFloat();
            return new Snapshot(n, droneKind, d, d2, d3, f, f2, f3, droneState, (by & 1) != 0, (by & 2) != 0, f4, (by & 4) != 0);
        });

        public static Snapshot of(DroneFlight droneFlight) {
            return new Snapshot(droneFlight.netId(), droneFlight.kind(), droneFlight.position().x, droneFlight.position().y, droneFlight.position().z, droneFlight.yaw(), droneFlight.pitch(), droneFlight.roll(), droneFlight.state(), droneFlight.engineDead(), droneFlight.manual(), droneFlight.throttle(), droneFlight.chute());
        }
    }

    public record MunitionSnapshot(int netId, double x, double y, double z, float yaw, float pitch) {
        public static final StreamCodec<ByteBuf, MunitionSnapshot> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.VAR_INT, MunitionSnapshot::netId, (StreamCodec)ByteBufCodecs.DOUBLE, MunitionSnapshot::x, (StreamCodec)ByteBufCodecs.DOUBLE, MunitionSnapshot::y, (StreamCodec)ByteBufCodecs.DOUBLE, MunitionSnapshot::z, (StreamCodec)ByteBufCodecs.FLOAT, MunitionSnapshot::yaw, (StreamCodec)ByteBufCodecs.FLOAT, MunitionSnapshot::pitch, MunitionSnapshot::new);

        public static MunitionSnapshot of(Munition munition) {
            return new MunitionSnapshot(munition.netId(), munition.position().x, munition.position().y, munition.position().z, munition.yaw(), munition.pitch());
        }
    }
}

