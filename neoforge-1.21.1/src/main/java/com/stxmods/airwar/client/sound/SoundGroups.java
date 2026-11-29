/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.sound;

import com.stxmods.airwar.client.AirSystemClientConfig;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

public final class SoundGroups {
   private SoundGroups() {
   }

   public static float volume(SoundGroups.Group var0) {
      if (var0 == SoundGroups.Group.ALARM) {
         return AirSystemClientConfig.alarmVolume();
      } else {
         return var0 == SoundGroups.Group.DRONE ? AirSystemClientConfig.droneVolume() : AirSystemClientConfig.callVolume();
      }
   }

   public static void onPlaySound(PlaySoundEvent var0) {
      SoundInstance var1 = var0.getSound();
      if (var1 != null) {
         ResourceLocation var2 = var1.getLocation();
         if ("airwar".equals(var2.getNamespace())) {
            if (!(var1 instanceof TickableSoundInstance)) {
               if (!(var1 instanceof ScaledSound) && !(var1 instanceof RangedSound)) {
                  SoundGroups.Group var3 = classify(var2.getPath());
                  if (var3 != null) {
                     float var4 = volume(var3);
                     if (!(var4 >= 1.0F)) {
                        if (var4 <= 0.0F) {
                           var0.setSound(null);
                        } else {
                           if (!var1.isRelative() && var1.getAttenuation() == Attenuation.LINEAR) {
                              var0.setSound(new RangedSound(var1, var4));
                           } else {
                              var0.setSound(new ScaledSound(var1, var4));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static SoundGroups.Group classify(String var0) {
      if (var0.startsWith("siren_") || var0.startsWith("alarm_")) {
         return SoundGroups.Group.ALARM;
      } else if (var0.startsWith("drone_")
         || var0.equals("engine_failure")
         || var0.startsWith("launch_")
         || var0.startsWith("land_")
         || var0.startsWith("touchdown_")) {
         return SoundGroups.Group.DRONE;
      } else {
         return !var0.startsWith("remote_") && !var0.equals("radar_lock") && !var0.equals("map_mark") ? null : SoundGroups.Group.CALL;
      }
   }

   public static enum Group {
      ALARM,
      DRONE,
      CALL;
   }
}
