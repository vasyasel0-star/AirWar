/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.Locale;
import net.minecraft.network.FriendlyByteBuf;

public record RadarContact(int netId, float x, float y, float z, float heading, float speed, int kind, boolean friendly) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.netId);
        buf.writeFloat(this.x);
        buf.writeFloat(this.y);
        buf.writeFloat(this.z);
        buf.writeFloat(this.heading);
        buf.writeFloat(this.speed);
        buf.writeVarInt(this.kind);
        buf.writeBoolean(this.friendly);
    }

    public static RadarContact decode(FriendlyByteBuf buf) {
        return new RadarContact(
                buf.readVarInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readBoolean()
        );
    }

    public DroneKind droneKind() {
        DroneKind[] droneKindArray = DroneKind.values();
        return droneKindArray[Math.floorMod(this.kind, droneKindArray.length)];
    }

    public SizeClass sizeClass() {
        float f = this.droneKind().getWingspan();
        if (f < 2.0f) {
            return SizeClass.SMALL;
        }
        return f < 3.5f ? SizeClass.MEDIUM : SizeClass.LARGE;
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
