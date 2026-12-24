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
 *  java.lang.MatchException
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.client;

import com.stxmods.airwar.client.FreeLook;
import com.stxmods.airwar.client.PosSmooth;
import com.rbxlu.airsystem.client.sound.DroneEngineSound;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.network.payload.DroneSyncPayload;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class ClientDroneStore {
    private static final int STALE_TICKS = 60;
    private static final int LERP_STEPS = 3;
    private static final double TRAIL_DISTANCE = 96.0;
    private static final Map<Integer, ClientDrone> DRONES = new HashMap<Integer, ClientDrone>();
    private static final Map<Integer, ClientMunition> MUNITIONS = new HashMap<Integer, ClientMunition>();

    public static Collection<ClientDrone> drones() {
        return DRONES.values();
    }

    public static Collection<ClientMunition> munitions() {
        return MUNITIONS.values();
    }

    @Nullable
    public static ClientDrone byNetId(int n) {
        return DRONES.get(n);
    }

    public static void accept(DroneSyncPayload droneSyncPayload) {
        Object object;
        for (DroneSyncPayload.Snapshot record : droneSyncPayload.drones()) {
            object = DRONES.computeIfAbsent(record.netId(), n -> {
                ClientDrone clientDrone = new ClientDrone((int)n, record.kind(), new Vec3(record.x(), record.y(), record.z()));
                DroneEngineSound.start(clientDrone);
                return clientDrone;
            });
            ((ClientDrone)object).accept(record);
        }
        for (DroneSyncPayload.MunitionSnapshot munitionSnapshot : droneSyncPayload.munitions()) {
            object = MUNITIONS.computeIfAbsent(munitionSnapshot.netId(), n -> new ClientMunition((int)n, new Vec3(munitionSnapshot.x(), munitionSnapshot.y(), munitionSnapshot.z())));
            ((ClientMunition)object).previous = ((ClientMunition)object).current;
            Vec3 vec3 = new Vec3(munitionSnapshot.x(), munitionSnapshot.y(), munitionSnapshot.z());
            if (vec3.distanceToSqr(((ClientMunition)object).current) > 4096.0) {
                ((ClientMunition)object).previous = vec3;
            }
            ((ClientMunition)object).current = vec3;
            ((ClientMunition)object).yaw = munitionSnapshot.yaw();
            ((ClientMunition)object).pitch = munitionSnapshot.pitch();
            ((ClientMunition)object).silentTicks = 0;
        }
    }

    public static void remove(List<Integer> list) {
      net.minecraft.client.Minecraft current = net.minecraft.client.Minecraft.getInstance();
      if (current.screen instanceof com.rbxlu.airsystem.client.screen.DroneFeedScreen feed && list.contains(feed.netId())) {
         ClientDrone own = feed.drone();
         // a landed drone is removed too: only a destroyed one loses the signal
         if (own != null && own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED) {
            feed.signalLost = true;
            com.stxmods.airwar.client.ui.SignalLost.show();
         }
      }
        boolean lost = false;
        for (Integer n : list) {
            boolean mine = OWN.remove(n);
         ClientDrone gone = DRONES.remove(n);
         if (mine && gone != null && gone.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED) {
                lost = true;
            }
            MUNITIONS.remove(n);
        }
        if (lost) {
            com.stxmods.airwar.client.RemoteLinkState.onSignalLost();
        }
    }

    public static void tick() {
        ClientDrone clientDrone;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            ClientDroneStore.clear();
            return;
        }
        Iterator<ClientDrone> iterator = DRONES.values().iterator();
        ArrayList<ClientDrone> arrayList = new ArrayList<ClientDrone>();
        while (iterator.hasNext()) {
            clientDrone = iterator.next();
            clientDrone.tick();
            if (clientDrone.silentTicks > 60) {
                iterator.remove();
                continue;
            }
            arrayList.add(clientDrone);
        }
        Vec3 camPos = minecraft.gameRenderer.getMainCamera().getPosition();
        for (ClientDrone clientDrone2 : arrayList) {
            if (!(clientDrone2.current.distanceToSqr(camPos) <= 9216.0)) continue;
            ClientDroneStore.spawnTrail(minecraft, clientDrone2);
        }
        MUNITIONS.values().removeIf(clientMunition -> {
            ++clientMunition.age;
            ++clientMunition.silentTicks;
            if (clientMunition.silentTicks > 60) {
                return true;
            }
            if (clientMunition.age % 2 == 0) {
                minecraft.level.addParticle((ParticleOptions)ParticleTypes.SMOKE, clientMunition.current.x, clientMunition.current.y, clientMunition.current.z, 0.0, 0.0, 0.0);
            }
            return false;
        });
    }

    private static void spawnTrail(Minecraft minecraft, ClientDrone clientDrone) {
        if (minecraft.level == null || !clientDrone.state.isAirborne()) {
            return;
        }
        float f = (float)Math.toRadians(clientDrone.yaw);
        float f2 = (float)Math.toRadians(clientDrone.pitch);
        double d = Math.cos(f2);
        Vec3 vec3 = new Vec3(Math.sin(f) * d, Math.sin(f2), -Math.cos(f) * d).scale((double)clientDrone.kind.getLength() * 0.5);
        double d2 = clientDrone.current.x + vec3.x;
        double d3 = clientDrone.current.y + vec3.y;
        double d4 = clientDrone.current.z + vec3.z;
        RandomSource randomSource = minecraft.level.random;
        if (clientDrone.engineDead) {
            for (int i = 0; i < 3; ++i) {
                minecraft.level.addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, d2 + (randomSource.nextDouble() - 0.5), d3 + (randomSource.nextDouble() - 0.5), d4 + (randomSource.nextDouble() - 0.5), 0.0, 0.02, 0.0);
            }
            if (randomSource.nextInt(3) == 0) {
                minecraft.level.addParticle((ParticleOptions)ParticleTypes.FLAME, d2, d3, d4, 0.0, 0.0, 0.0);
            }
            return;
        }
        if (clientDrone.kind.getEngineSound() == DroneKind.EngineSound.JET) {
            if (false && randomSource.nextBoolean()) {
                minecraft.level.addParticle((ParticleOptions)ParticleTypes.SMOKE, d2, d3, d4, 0.0, 0.0, 0.0);
            }
        } else if (clientDrone.kind.getEngineSound() == DroneKind.EngineSound.PISTON && randomSource.nextInt(6) == 0) {
            minecraft.level.addParticle((ParticleOptions)ParticleTypes.SMOKE, d2, d3, d4, 0.0, 0.0, 0.0);
        }
    }

    /** Net ids of this player's own drones, learned from telemetry (only the operator receives it). */
    public static final java.util.Set<Integer> OWN = new java.util.HashSet<>();

    public static void clear() {
       OWN.clear();
        DRONES.clear();
        MUNITIONS.clear();
    }

    private ClientDroneStore() {
    }

    public static final class ClientDrone {
        private final int netId;
        private DroneKind kind;
        private DroneState state = DroneState.CRUISE;
        private boolean engineDead;
        private boolean manual;
        private float throttle = 1.0f;
        private boolean chute;
        private Vec3 previous;
        private Vec3 current;
        private float previousYaw;
        private float yaw;
        private float previousPitch;
        private float pitch;
        private float previousRoll;
        private float roll;
        private Vec3 target;
        private float targetYaw;
        private float targetPitch;
        private float targetRoll;
        private int lerpSteps;
        private float propellerSpin;
        private float spinStep;
        private double speed;
        private int age;
        private int silentTicks;

        private ClientDrone(int n, DroneKind droneKind, Vec3 vec3) {
            this.netId = n;
            this.kind = droneKind;
            this.previous = vec3;
            this.current = vec3;
            this.target = vec3;
        }

        public int netId() {
            return this.netId;
        }

        public DroneKind kind() {
            return this.kind;
        }

        public DroneState state() {
            return this.state;
        }

        public boolean engineDead() {
            return this.engineDead;
        }

        public boolean manual() {
            return this.manual;
        }

        /** Angle between ticks, so a fast propeller turns smoothly. spinStep stays 0 for other drones. */
        public float propellerSpin(float partial) {
            return this.propellerSpin - this.spinStep * (1.0f - partial);
        }

        public float propellerSpin() {
            return this.propellerSpin;
        }

        public int age() {
            return this.age;
        }

        public Vec3 position() {
            return this.current;
        }

        public Vec3 lerpPosition(float f) {
            return PosSmooth.render(this, this.previous, this.current, f);
        }

        public float lerpYaw(float f) {
            return FreeLook.yaw(Mth.rotLerp((float)f, (float)this.previousYaw, (float)this.yaw), this.netId);
        }

        public float lerpPitch(float f) {
            return FreeLook.pitch(Mth.rotLerp((float)f, (float)this.previousPitch, (float)this.pitch), this.netId);
        }

        public float lerpRoll(float f) {
            return FreeLook.roll(Mth.rotLerp((float)f, (float)this.previousRoll, (float)this.roll), this.netId);
        }

        public double speed() {
            return this.speed;
        }

        public float throttle() {
            return this.throttle;
        }

        public boolean chute() {
            return this.chute;
        }

        public Vec3 velocity() {
            return this.current.subtract(this.previous);
        }

        private void accept(DroneSyncPayload.Snapshot snapshot) {
            if (snapshot.half()) {
                // пакет раз в 2 тика: достраиваем середину, чтобы полёт оставался плавным
                PosSmooth.push(this, (this.target.x + snapshot.x()) * 0.5, (this.target.y + snapshot.y()) * 0.5, (this.target.z + snapshot.z()) * 0.5);
            }
            PosSmooth.push(this, snapshot.x(), snapshot.y(), snapshot.z());
            this.kind = snapshot.kind();
            this.state = snapshot.state();
            this.engineDead = snapshot.engineDead();
            this.manual = snapshot.manual();
            this.throttle = snapshot.throttle();
            this.chute = snapshot.chute();
            Vec3 vec3 = new Vec3(snapshot.x(), snapshot.y(), snapshot.z());
            this.speed = vec3.distanceTo(this.target) / (snapshot.half() ? 2.0 : 1.0);
            if (vec3.distanceToSqr(this.current) > 4096.0) {
                this.previous = vec3;
                this.current = vec3;
                this.previousYaw = this.yaw = snapshot.yaw();
                this.previousPitch = this.pitch = snapshot.pitch();
                this.previousRoll = this.roll = snapshot.roll();
                this.lerpSteps = 0;
            } else {
                this.lerpSteps = 2;
            }
            this.target = vec3;
            this.targetYaw = snapshot.yaw();
            this.targetPitch = snapshot.pitch();
            this.targetRoll = snapshot.roll();
            this.silentTicks = 0;
        }

        private void tick() {
            ++this.age;
            ++this.silentTicks;
            this.advance();
            if (this.kind == com.rbxlu.airsystem.content.drone.DroneKind.LIUTYI
                || this.kind == com.rbxlu.airsystem.content.drone.DroneKind.BOBER) {
                // pusher propeller: turns in flight and on the ground with throttle, windmills when the engine is dead
                boolean running = this.state.isAirborne() || this.throttle > 0.05f;
                this.spinStep = !running ? 0.0f : (this.engineDead ? 6.0f : 30.0f + 25.0f * this.throttle);
                this.propellerSpin = (this.propellerSpin + this.spinStep) % 360.0f;
                return;
            }
            if (!this.state.isAirborne()) {
                return;
            }
            float f = switch (this.kind.getEngineSound()) {
                default -> throw new IllegalStateException();
                case JET -> 3.6f;
                case PISTON -> 2.4f;
                case ELECTRIC -> 3.0f;
            };
            this.propellerSpin = (this.propellerSpin + f * 6.0f * (this.kind.getId().startsWith("fpv") ? 3.5f : 1.0f) * (this.engineDead ? 0.15f : this.throttle)) % 360.0f;
        }

        private void advance() {
            this.previous = this.current;
            this.previousYaw = this.yaw;
            this.previousPitch = this.pitch;
            this.previousRoll = this.roll;
            if (this.lerpSteps <= 0) {
                this.current = this.target;
                this.yaw = this.targetYaw;
                this.pitch = this.targetPitch;
                this.roll = this.targetRoll;
                return;
            }
            double d = 1.0 / (double)this.lerpSteps;
            this.current = this.current.add(this.target.subtract(this.current).scale(d));
            this.yaw += Mth.degreesDifference((float)this.yaw, (float)this.targetYaw) * (float)d;
            this.pitch += Mth.degreesDifference((float)this.pitch, (float)this.targetPitch) * (float)d;
            this.roll += Mth.degreesDifference((float)this.roll, (float)this.targetRoll) * (float)d;
            --this.lerpSteps;
        }
    }

    public static final class ClientMunition {
        private final int netId;
        private Vec3 previous;
        private Vec3 current;
        private float yaw;
        private float pitch;
        private int age;
        private int silentTicks;

        private ClientMunition(int n, Vec3 vec3) {
            this.netId = n;
            this.previous = vec3;
            this.current = vec3;
        }

        public Vec3 lerpPosition(float f) {
            return this.previous.lerp(this.current, (double)f);
        }

        public float yaw() {
            return this.yaw;
        }

        public float pitch() {
            return this.pitch;
        }

        public int age() {
            return this.age;
        }

        public Vec3 position() {
            return this.current;
        }
    }
}

