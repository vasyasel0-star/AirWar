/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.sound;

import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

record ScaledSound(SoundInstance delegate, float factor) implements SoundInstance {
   public ResourceLocation getLocation() {
      return this.delegate.getLocation();
   }

   @Nullable
   public WeighedSoundEvents resolve(SoundManager var1) {
      return this.delegate.resolve(var1);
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

   public Attenuation getAttenuation() {
      return this.delegate.getAttenuation();
   }

   public boolean canPlaySound() {
      return this.delegate.canPlaySound();
   }

   public boolean canStartSilent() {
      return this.delegate.canStartSilent();
   }
}
