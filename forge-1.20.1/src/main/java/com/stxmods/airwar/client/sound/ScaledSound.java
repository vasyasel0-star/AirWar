/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.resources.sounds.Sound
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.client.sounds.WeighedSoundEvents
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundSource
 */
package com.stxmods.airwar.client.sound;

import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

record ScaledSound(SoundInstance delegate, float factor) implements SoundInstance
{
    public ResourceLocation getLocation() {
        return this.delegate.getLocation();
    }

    @Nullable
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

    public float getVolume() {
        return this.delegate.getVolume() * this.factor;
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

    public SoundInstance.Attenuation getAttenuation() {
        return this.delegate.getAttenuation();
    }

    public boolean canPlaySound() {
        return this.delegate.canPlaySound();
    }

    public boolean canStartSilent() {
        return this.delegate.canStartSilent();
    }
}

