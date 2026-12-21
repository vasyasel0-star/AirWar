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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record DroneSyncPayload(List<Snapshot> drones, List<MunitionSnapshot> munitions) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.drones.size());
        for (Snapshot s : this.drones) {
            s.encode(buf);
        }
        buf.writeVarInt(this.munitions.size());
        for (MunitionSnapshot m : this.munitions) {
            m.encode(buf);
        }
    }

    public static DroneSyncPayload decode(FriendlyByteBuf buf) {
        int dCount = Math.min(buf.readVarInt(), 256);
        List<Snapshot> drones = new ArrayList<>(dCount);
        for (int i = 0; i < dCount; i++) {
            drones.add(Snapshot.decode(buf));
        }
        int mCount = Math.min(buf.readVarInt(), 256);
        List<MunitionSnapshot> munitions = new ArrayList<>(mCount);
        for (int i = 0; i < mCount; i++) {
            munitions.add(MunitionSnapshot.decode(buf));
        }
        return new DroneSyncPayload(drones, munitions);
    }

    public record Snapshot(int netId, DroneKind kind, double x, double y, double z, float yaw, float pitch, float roll, DroneState state, boolean engineDead, boolean manual, float throttle, boolean chute, boolean half) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeInt(this.netId);
            buf.writeByte(this.kind.ordinal());
            buf.writeDouble(this.x);
            buf.writeDouble(this.y);
            buf.writeDouble(this.z);
            buf.writeFloat(this.yaw);
            buf.writeFloat(this.pitch);
            buf.writeFloat(this.roll);
            buf.writeByte(this.state.ordinal());
            int n = (this.engineDead ? 1 : 0) | (this.manual ? 2 : 0) | (this.chute ? 4 : 0) | (this.half ? 8 : 0);
            buf.writeByte(n);
            buf.writeFloat(this.throttle);
        }

        public static Snapshot decode(FriendlyByteBuf buf) {
            int n = buf.readInt();
            DroneKind droneKind = DroneKind.byOrdinal(buf.readByte());
            double d = buf.readDouble();
            double d2 = buf.readDouble();
            double d3 = buf.readDouble();
            float f = buf.readFloat();
            float f2 = buf.readFloat();
            float f3 = buf.readFloat();
            DroneState droneState = DroneState.byOrdinal(buf.readByte());
            byte by = buf.readByte();
            float f4 = buf.readFloat();
            return new Snapshot(n, droneKind, d, d2, d3, f, f2, f3, droneState, (by & 1) != 0, (by & 2) != 0, f4, (by & 4) != 0, (by & 8) != 0);
        }

        public Snapshot asHalf() {
            return new Snapshot(netId, kind, x, y, z, yaw, pitch, roll, state, engineDead, manual, throttle, chute, true);
        }

        public static Snapshot of(DroneFlight droneFlight) {
            return new Snapshot(droneFlight.netId(), droneFlight.kind(), droneFlight.position().x, droneFlight.position().y, droneFlight.position().z, droneFlight.yaw(), droneFlight.pitch(), droneFlight.roll(), droneFlight.state(), droneFlight.engineDead(), droneFlight.manual(), droneFlight.throttle(), droneFlight.chute(), false);
        }
    }

    public record MunitionSnapshot(int netId, double x, double y, double z, float yaw, float pitch) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(this.netId);
            buf.writeDouble(this.x);
            buf.writeDouble(this.y);
            buf.writeDouble(this.z);
            buf.writeFloat(this.yaw);
            buf.writeFloat(this.pitch);
        }

        public static MunitionSnapshot decode(FriendlyByteBuf buf) {
            return new MunitionSnapshot(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat());
        }

        public static MunitionSnapshot of(Munition munition) {
            return new MunitionSnapshot(munition.netId(), munition.position().x, munition.position().y, munition.position().z, munition.yaw(), munition.pitch());
        }
    }
}
