/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.Sound
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.client.resources.sounds.TickableSoundInstance
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.client.sounds.WeighedSoundEvents
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class RangedSound
implements TickableSoundInstance {
    private final SoundInstance delegate;
    private final float factor;

    RangedSound(SoundInstance soundInstance, float f) {
        this.delegate = soundInstance;
        this.factor = f;
    }

    public float getVolume() {
        float f;
        try {
            f = this.delegate.getVolume();
        }
        catch (Throwable throwable) {
            f = 1.0f;
        }
        float f2 = Math.max(f, 1.0f) * 16.0f;
        float f3 = 1.0f;
        try {
            Vec3 vec3 = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            if (vec3 != null) {
                double d = vec3.distanceTo(new Vec3(this.delegate.getX(), this.delegate.getY(), this.delegate.getZ()));
                f3 = (float)Math.max(0.0, 1.0 - d / (double)f2);
            }
        }
        catch (Throwable throwable) {
            f3 = 1.0f;
        }
        return Math.min(f, 1.0f) * this.factor * f3;
    }

    public SoundInstance.Attenuation getAttenuation() {
        return SoundInstance.Attenuation.NONE;
    }

    public boolean isStopped() {
        return false;
    }

    public void tick() {
    }

    public ResourceLocation getLocation() {
        return this.delegate.getLocation();
    }

    public WeighedSoundEvents resolve(SoundManager soundManager) {
        return this.delegate.resolve(soundManager);
    }

    public Sound getSound() {
        return this.delegate.getSound();
    }

    public SoundSource getSource() {
        return this.delegate.getSource();
    }

    public boolean isLooping() {
        return this.delegate.isLooping();
    }

    public boolean isRelative() {
        return this.delegate.isRelative();
    }

    public int getDelay() {
        return this.delegate.getDelay();
    }

    public float getPitch() {
        return this.delegate.getPitch();
    }

    public double getX() {
        return this.delegate.getX();
    }

    public double getY() {
        return this.delegate.getY();
    }

    public double getZ() {
        return this.delegate.getZ();
    }

    public boolean canPlaySound() {
        return this.delegate.canPlaySound();
    }

    public boolean canStartSilent() {
        return this.delegate.canStartSilent();
    }
}

