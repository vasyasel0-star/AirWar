/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 */
package com.rbxlu.airsystem.content.drone;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.util.AirSystemConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DroneFit(boolean camera, boolean guidance, boolean warhead, int fuel) {
    public static final DroneFit EMPTY = new DroneFit(false, false, false, 0);
    public static final Codec<DroneFit> CODEC = RecordCodecBuilder.create(instance -> instance.group((App)Codec.BOOL.fieldOf("camera").forGetter(DroneFit::camera), (App)Codec.BOOL.fieldOf("guidance").forGetter(DroneFit::guidance), (App)Codec.BOOL.fieldOf("warhead").forGetter(DroneFit::warhead), (App)Codec.INT.fieldOf("fuel").forGetter(DroneFit::fuel)).apply((Applicative)instance, DroneFit::new));
    public static final StreamCodec<ByteBuf, DroneFit> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.BOOL, DroneFit::camera, (StreamCodec)ByteBufCodecs.BOOL, DroneFit::guidance, (StreamCodec)ByteBufCodecs.BOOL, DroneFit::warhead, (StreamCodec)ByteBufCodecs.VAR_INT, DroneFit::fuel, DroneFit::new);

    public static DroneFit complete(DroneKind droneKind) {
        return new DroneFit(true, true, droneKind.hasWarhead(), AirSystemConfig.droneFlightTicks());
    }

    public DroneFit withFuel(int n) {
        return new DroneFit(this.camera, this.guidance, this.warhead, Math.max(0, n));
    }

    public boolean hasFuel() {
        return this.fuel > 0;
    }

    public float fuelFraction() {
        return Math.min(1.0f, (float)this.fuel / (float)Math.max(1, AirSystemConfig.droneFlightTicks()));
    }
}

