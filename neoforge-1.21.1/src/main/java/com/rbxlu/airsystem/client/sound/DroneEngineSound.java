/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.sound;

import com.stxmods.airwar.client.sound.DroneCamSound;
import com.stxmods.airwar.client.sound.SoundGroups;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class DroneEngineSound extends AbstractTickableSoundInstance {
   private static final float SOUND_SPEED = 17.15F;
   private static final float DOPPLER_GAIN = 3.0F;
   private static final float MAX_SHIFT = 0.35F;
   private final ClientDroneStore.ClientDrone drone;
   private final float basePitch;
   private float rpm = 1.0F;

   private DroneEngineSound(ClientDroneStore.ClientDrone var1) {
      super(ModSounds.engine(var1.kind()), SoundSource.NEUTRAL, RandomSource.create());
      this.drone = var1;
      this.basePitch = ModSounds.camera(var1.kind()) != null ? ModSounds.pitch(var1.kind()) : basePitchFor(var1.kind());
      this.looping = true;
      this.delay = 0;
      this.volume = ModSounds.range(var1.kind());
      this.x = var1.position().x;
      this.y = var1.position().y;
      this.z = var1.position().z;
   }

   private static float basePitchFor(DroneKind var0) {
      return Mth.clamp((float)Math.pow((double)(4.2F / Math.max(0.8F, var0.getLength())), 0.35F), 0.75F, 1.5F);
   }

   public static void start(ClientDroneStore.ClientDrone var0) {
      Minecraft.getInstance().getSoundManager().play(new DroneEngineSound(var0));
      DroneCamSound.start(var0);
   }

   public void tick() {
      if (ClientDroneStore.byNetId(this.drone.netId()) == this.drone && this.drone.state().isAirborne()) {
         Vec3 var1 = this.drone.position();
         this.x = var1.x;
         this.y = var1.y;
         this.z = var1.z;
         // inside the camera only DroneCamSound plays
         if (DroneCamSound.viewing(this.drone) && ModSounds.camera(this.drone.kind()) != null) {
             this.volume = 0.0f;
             return;
         }
         if (this.drone.chute()) {
            this.volume = 0.0F;
         } else if (this.drone.engineDead()) {
            this.volume = 0.35F * group();
            this.pitch = this.basePitch * (0.7F + Mth.sin((float)this.drone.age() * 0.4F) * 0.15F);
         } else if (QuadSpec.of(this.drone.kind()) != null) {
            float var3 = Mth.clamp(this.drone.throttle(), 0.0F, 1.0F);
            this.rpm = this.rpm + (0.45F + 0.85F * Mth.sqrt(var3) - this.rpm) * 0.5F;
            this.volume = (0.35F + 0.65F * var3) * group();
            this.pitch = Mth.clamp(this.basePitch * this.rpm * this.doppler(var1), 0.4F, 2.0F);
         } else {
            float var2 = 0.82F + 0.28F * Mth.clamp(this.drone.throttle(), 0.0F, 1.2F);
            if (this.drone.state() == DroneState.DIVE) {
               var2 += 0.12F;
            }

            this.rpm = this.rpm + (var2 - this.rpm) * 0.15F;
            this.volume = (0.75F + 0.25F * Mth.clamp(this.drone.throttle(), 0.0F, 1.0F)) * group();
            this.pitch = Mth.clamp(this.basePitch * this.rpm * this.doppler(var1), 0.5F, 2.0F);
         }
      } else {
         this.stop();
      }
   }

   private static float group() {
      return SoundGroups.volume(SoundGroups.Group.DRONE);
   }

   private float doppler(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null) {
         return 1.0F;
      } else {
         Vec3 var3 = var2.player.getEyePosition().subtract(var1);
         double var4 = var3.length();
         if (var4 < 0.001) {
            return 1.0F;
         } else {
            double var6 = this.drone.velocity().dot(var3.scale(1.0 / var4));
            float var8 = (float)(var6 * 3.0 / 17.15F);
            return 1.0F + Mth.clamp(var8, -0.35F, 0.35F);
         }
      }
   }

   /** While the player watches through a drone that has an in-camera loop, the outside loop is muted. */
   @Override
   public float getVolume() {
      return ModSounds.camera(this.drone.kind()) != null && DroneCamSound.viewing(this.drone) ? 0.0F : super.getVolume();
   }

   public boolean canPlaySound() {
      return true;
   }

   public boolean canStartSilent() {
      return true;
   }
}
