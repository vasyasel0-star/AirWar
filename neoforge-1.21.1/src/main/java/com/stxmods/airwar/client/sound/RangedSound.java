/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class RangedSound implements TickableSoundInstance {
   private final SoundInstance delegate;
   private final float factor;

   RangedSound(SoundInstance var1, float var2) {
      this.delegate = var1;
      this.factor = var2;
   }

   public float getVolume() {
      float var1;
      try {
         var1 = this.delegate.getVolume();
      } catch (Throwable var8) {
         var1 = 1.0F;
      }

      float var2 = Math.max(var1, 1.0F) * 16.0F;
      float var3 = 1.0F;

      try {
         Vec3 var4 = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
         if (var4 != null) {
            double var5 = var4.distanceTo(new Vec3(this.delegate.getX(), this.delegate.getY(), this.delegate.getZ()));
            var3 = (float)Math.max(0.0, 1.0 - var5 / (double)var2);
         }
      } catch (Throwable var7) {
         var3 = 1.0F;
      }

      return Math.min(var1, 1.0F) * this.factor * var3;
   }

   public Attenuation getAttenuation() {
      return Attenuation.NONE;
   }

   public boolean isStopped() {
      return false;
   }

   public void tick() {
   }

   public ResourceLocation getLocation() {
      return this.delegate.getLocation();
   }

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
