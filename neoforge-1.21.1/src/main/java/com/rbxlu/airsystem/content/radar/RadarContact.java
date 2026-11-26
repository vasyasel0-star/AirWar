/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.content.drone.DroneKind;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record RadarContact(int netId, float x, float y, float z, float heading, float speed, int kind, boolean friendly) {
    public static final StreamCodec<ByteBuf, RadarContact> STREAM_CODEC = StreamCodec.of((byteBuf, radarContact) -> {
        ByteBufCodecs.VAR_INT.encode(byteBuf, (Object)radarContact.netId);
        byteBuf.writeFloat(radarContact.x);
        byteBuf.writeFloat(radarContact.y);
        byteBuf.writeFloat(radarContact.z);
        byteBuf.writeFloat(radarContact.heading);
        byteBuf.writeFloat(radarContact.speed);
        ByteBufCodecs.VAR_INT.encode(byteBuf, (Object)radarContact.kind);
        byteBuf.writeBoolean(radarContact.friendly);
    }, byteBuf -> new RadarContact((Integer)ByteBufCodecs.VAR_INT.decode(byteBuf), byteBuf.readFloat(), byteBuf.readFloat(), byteBuf.readFloat(), byteBuf.readFloat(), byteBuf.readFloat(), (Integer)ByteBufCodecs.VAR_INT.decode(byteBuf), byteBuf.readBoolean()));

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

