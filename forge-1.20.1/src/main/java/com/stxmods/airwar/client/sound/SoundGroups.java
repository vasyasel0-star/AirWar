/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.client.resources.sounds.TickableSoundInstance
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.client.event.sound.PlaySoundEvent
 */
package com.stxmods.airwar.client.sound;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.sound.RangedSound;
import com.stxmods.airwar.client.sound.ScaledSound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent;

public final class SoundGroups {
    private SoundGroups() {
    }

    public static float volume(Group group) {
        if (group == Group.ALARM) {
            return AirSystemClientConfig.alarmVolume();
        }
        if (group == Group.DRONE) {
            return AirSystemClientConfig.droneVolume();
        }
        return AirSystemClientConfig.callVolume();
    }

    public static void onPlaySound(PlaySoundEvent playSoundEvent) {
        SoundInstance soundInstance = playSoundEvent.getSound();
        if (soundInstance == null) {
            return;
        }
        ResourceLocation resourceLocation = soundInstance.getLocation();
        if (!"airwar".equals(resourceLocation.getNamespace())) {
            return;
        }
        if (soundInstance instanceof TickableSoundInstance) {
            return;
        }
        if (soundInstance instanceof ScaledSound || soundInstance instanceof RangedSound) {
            return;
        }
        Group group = SoundGroups.classify(resourceLocation.getPath());
        if (group == null) {
            return;
        }
        float f = SoundGroups.volume(group);
        if (f >= 1.0f) {
            return;
        }
        if (f <= 0.0f) {
            playSoundEvent.setSound(null);
            return;
        }
        if (soundInstance.isRelative() || soundInstance.getAttenuation() != SoundInstance.Attenuation.LINEAR) {
            playSoundEvent.setSound((SoundInstance)new ScaledSound(soundInstance, f));
        } else {
            playSoundEvent.setSound((SoundInstance)new RangedSound(soundInstance, f));
        }
    }

    private static Group classify(String string) {
        if (string.startsWith("siren_") || string.startsWith("alarm_")) {
            return Group.ALARM;
        }
        if (string.startsWith("drone_") || string.equals("engine_failure") || string.startsWith("launch_") || string.startsWith("land_") || string.startsWith("touchdown_")) {
            return Group.DRONE;
        }
        if (string.startsWith("remote_") || string.equals("radar_lock") || string.equals("map_mark")) {
            return Group.CALL;
        }
        return null;
    }

    public static enum Group {
        ALARM,
        DRONE,
        CALL;

    }
}

