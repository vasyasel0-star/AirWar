/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.sound;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Close "in-camera" engine loop (Shahed / FPV). Silent until the player watches through this drone
 * (DroneFeedScreen is open on it); then it replaces the outside 3D loop (see DroneEngineSound).
 */
public class DroneCamSound extends AbstractTickableSoundInstance {
   private final ClientDroneStore.ClientDrone drone;
   private final boolean fpv;
   private float rpm = 1.0F;

   private DroneCamSound(ClientDroneStore.ClientDrone drone, SoundEvent event, boolean fpv) {
      super(event, SoundSource.NEUTRAL, RandomSource.create());
      this.drone = drone;
      this.fpv = fpv;
      this.looping = true;
      this.delay = 0;
      this.volume = 0.0F;
      this.relative = true;
      this.attenuation = SoundInstance.Attenuation.NONE;
   }

   public static void start(ClientDroneStore.ClientDrone drone) {
      SoundEvent event = ModSounds.camera(drone.kind());
      if (event != null) {
         Minecraft.getInstance().getSoundManager().play(new DroneCamSound(drone, event, event == ModSounds.FPV_CAM.get() || event == ModSounds.FPV_SHARP_CAM.get()));
      }
   }

   /** True while the player's screen is the feed of exactly this drone. */
   public static boolean viewing(ClientDroneStore.ClientDrone drone) {
      return Minecraft.getInstance().screen instanceof DroneFeedScreen feed && feed.drone() == drone;
   }

   public void tick() {
      if (ClientDroneStore.byNetId(this.drone.netId()) != this.drone || !this.drone.state().isAirborne()) {
         this.stop();
         return;
      }
      float group = SoundGroups.volume(SoundGroups.Group.DRONE);
      if (!viewing(this.drone) || this.drone.chute()) {
         this.volume = 0.0F;
         return;
      }
      if (this.drone.engineDead()) {
         this.volume = 0.3F * group;
         this.pitch = 0.7F + Mth.sin((float)this.drone.age() * 0.4F) * 0.15F;
         return;
      }
      float throttle = Mth.clamp(this.drone.throttle(), 0.0F, 1.2F);
      if (this.fpv) {
         float target = 0.8F + 0.5F * Mth.sqrt(Mth.clamp(throttle, 0.0F, 1.0F));
         this.rpm += (target - this.rpm) * 0.3F;
         this.volume = (0.6F + 0.4F * Mth.clamp(throttle, 0.0F, 1.0F)) * group;
      } else {
         float target = 0.92F + 0.16F * throttle;
         if (this.drone.state() == DroneState.DIVE) {
            target += 0.08F;
         }
         this.rpm += (target - this.rpm) * 0.15F;
         this.volume = group;
      }
      this.pitch = Mth.clamp(this.rpm * ModSounds.pitch(this.drone.kind()), 0.4F, 2.0F);
   }

   public boolean canPlaySound() {
      return true;
   }

   public boolean canStartSilent() {
      return true;
   }
}
