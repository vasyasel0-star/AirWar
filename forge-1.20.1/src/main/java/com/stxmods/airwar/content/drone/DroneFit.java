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
import net.minecraft.nbt.CompoundTag;

public record DroneFit(boolean camera, boolean guidance, boolean warhead, int fuel) {
    public static final DroneFit EMPTY = new DroneFit(false, false, false, 0);
    public static final Codec<DroneFit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("camera").forGetter(DroneFit::camera),
            Codec.BOOL.fieldOf("guidance").forGetter(DroneFit::guidance),
            Codec.BOOL.fieldOf("warhead").forGetter(DroneFit::warhead),
            Codec.INT.fieldOf("fuel").forGetter(DroneFit::fuel)
    ).apply(instance, DroneFit::new));

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("camera", this.camera);
        tag.putBoolean("guidance", this.guidance);
        tag.putBoolean("warhead", this.warhead);
        tag.putInt("fuel", this.fuel);
        return tag;
    }

    public static DroneFit fromTag(CompoundTag tag) {
        return new DroneFit(
                tag.getBoolean("camera"),
                tag.getBoolean("guidance"),
                tag.getBoolean("warhead"),
                tag.getInt("fuel")
        );
    }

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
