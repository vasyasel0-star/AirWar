/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.client.sound;

import com.stxmods.airwar.client.sound.DroneCamSound;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.sound.SoundGroups;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class DroneEngineSound
extends AbstractTickableSoundInstance {
    private static final float SOUND_SPEED = 17.15f;
    private static final float DOPPLER_GAIN = 3.0f;
    private static final float MAX_SHIFT = 0.35f;
    private final ClientDroneStore.ClientDrone drone;
    private final float basePitch;
    private float rpm = 1.0f;

    private DroneEngineSound(ClientDroneStore.ClientDrone clientDrone) {
        super(ModSounds.engine(clientDrone.kind()), SoundSource.NEUTRAL, RandomSource.create());
        this.drone = clientDrone;
        this.basePitch = ModSounds.camera(clientDrone.kind()) != null ? ModSounds.pitch(clientDrone.kind()) : DroneEngineSound.basePitchFor(clientDrone.kind());
        this.looping = true;
        this.delay = 0;
        this.volume = ModSounds.range(clientDrone.kind());
        this.x = clientDrone.position().x;
        this.y = clientDrone.position().y;
        this.z = clientDrone.position().z;
    }

    private static float basePitchFor(DroneKind droneKind) {
        return Mth.clamp((float)((float)Math.pow(4.2f / Math.max(0.8f, droneKind.getLength()), 0.35f)), (float)0.75f, (float)1.5f);
    }

    public static void start(ClientDroneStore.ClientDrone clientDrone) {
        Minecraft.getInstance().getSoundManager().play((SoundInstance)new DroneEngineSound(clientDrone));
        DroneCamSound.start(clientDrone);
    }

    public void tick() {
        if (ClientDroneStore.byNetId(this.drone.netId()) != this.drone || !this.drone.state().isAirborne()) {
            this.stop();
            return;
        }
        Vec3 vec3 = this.drone.position();
        this.x = vec3.x;
        this.y = vec3.y;
        this.z = vec3.z;
        // inside the camera only DroneCamSound plays
        if (DroneCamSound.viewing(this.drone) && ModSounds.camera(this.drone.kind()) != null) {
            this.volume = 0.0f;
            return;
        }
        if (this.drone.chute()) {
            this.volume = 0.0f;
            return;
        }
        if (this.drone.engineDead()) {
            this.volume = 0.35f * DroneEngineSound.group();
            this.pitch = this.basePitch * (0.7f + Mth.sin((float)((float)this.drone.age() * 0.4f)) * 0.15f);
            return;
        }
        if (QuadSpec.of(this.drone.kind()) != null) {
            float f = Mth.clamp((float)this.drone.throttle(), (float)0.0f, (float)1.0f);
            this.rpm += (0.45f + 0.85f * Mth.sqrt((float)f) - this.rpm) * 0.5f;
            this.volume = (0.35f + 0.65f * f) * DroneEngineSound.group();
            this.pitch = Mth.clamp((float)(this.basePitch * this.rpm * this.doppler(vec3)), (float)0.4f, (float)2.0f);
            return;
        }
        float f = 0.82f + 0.28f * Mth.clamp((float)this.drone.throttle(), (float)0.0f, (float)1.2f);
        if (this.drone.state() == DroneState.DIVE) {
            f += 0.12f;
        }
        this.rpm += (f - this.rpm) * 0.15f;
        this.volume = (0.75f + 0.25f * Mth.clamp((float)this.drone.throttle(), (float)0.0f, (float)1.0f)) * DroneEngineSound.group();
        this.pitch = Mth.clamp((float)(this.basePitch * this.rpm * this.doppler(vec3)), (float)0.5f, (float)2.0f);
    }

    private static float group() {
        return SoundGroups.volume(SoundGroups.Group.DRONE);
    }

    private float doppler(Vec3 vec3) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return 1.0f;
        }
        Vec3 vec32 = minecraft.player.getEyePosition().subtract(vec3);
        double d = vec32.length();
        if (d < 0.001) {
            return 1.0f;
        }
        double d2 = this.drone.velocity().dot(vec32.scale(1.0 / d));
        float f = (float)(d2 * 3.0 / (double)17.15f);
        return 1.0f + Mth.clamp((float)f, (float)-0.35f, (float)0.35f);
    }

    /** While the player watches through a drone that has an in-camera loop, the outside loop is muted. */
    @Override
    public float getVolume() {
        return ModSounds.camera(this.drone.kind()) != null && DroneCamSound.viewing(this.drone) ? 0.0f : super.getVolume();
    }

    public boolean canPlaySound() {
        return true;
    }

    public boolean canStartSilent() {
        return true;
    }
}

