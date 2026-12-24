/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class ClientDroneStore {
   private static final int STALE_TICKS = 60;
   private static final int LERP_STEPS = 3;
   private static final double TRAIL_DISTANCE = 96.0;
   private static final Map<Integer, ClientDroneStore.ClientDrone> DRONES = new HashMap<>();
   private static final Map<Integer, ClientDroneStore.ClientMunition> MUNITIONS = new HashMap<>();

   public static Collection<ClientDroneStore.ClientDrone> drones() {
      return DRONES.values();
   }

   public static Collection<ClientDroneStore.ClientMunition> munitions() {
      return MUNITIONS.values();
   }

   @Nullable
   public static ClientDroneStore.ClientDrone byNetId(int var0) {
      return DRONES.get(var0);
   }

   public static void accept(DroneSyncPayload var0) {
      for (DroneSyncPayload.Snapshot var2 : var0.drones()) {
         ClientDroneStore.ClientDrone var3 = DRONES.computeIfAbsent(var2.netId(), var1 -> {
            ClientDroneStore.ClientDrone var2x = new ClientDroneStore.ClientDrone(var1, var2.kind(), new Vec3(var2.x(), var2.y(), var2.z()));
            DroneEngineSound.start(var2x);
            return var2x;
         });
         var3.accept(var2);
      }

      for (DroneSyncPayload.MunitionSnapshot var6 : var0.munitions()) {
         ClientDroneStore.ClientMunition var7 = MUNITIONS.computeIfAbsent(
            var6.netId(), var1 -> new ClientDroneStore.ClientMunition(var1, new Vec3(var6.x(), var6.y(), var6.z()))
         );
         var7.previous = var7.current;
         Vec3 var4 = new Vec3(var6.x(), var6.y(), var6.z());
         if (var4.distanceToSqr(var7.current) > 4096.0) {
            var7.previous = var4;
         }

         var7.current = var4;
         var7.yaw = var6.yaw();
         var7.pitch = var6.pitch();
         var7.silentTicks = 0;
      }
   }

   public static void remove(List<Integer> var0) {
      net.minecraft.client.Minecraft current = net.minecraft.client.Minecraft.getInstance();
      if (current.screen instanceof com.rbxlu.airsystem.client.screen.DroneFeedScreen feed && var0.contains(feed.netId())) {
         ClientDrone own = feed.drone();
         // a landed drone is removed too: only a destroyed one loses the signal
         if (own != null && own.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED) {
            feed.signalLost = true;
            com.stxmods.airwar.client.ui.SignalLost.show();
         }
      }
      boolean lost = false;
      for (Integer var2 : var0) {
         boolean mine = OWN.remove(var2);
         ClientDrone gone = DRONES.remove(var2);
         if (mine && gone != null && gone.state() != com.rbxlu.airsystem.content.drone.DroneState.LANDED) {
            lost = true;
         }
         MUNITIONS.remove(var2);
      }
      if (lost) {
         com.stxmods.airwar.client.RemoteLinkState.onSignalLost();
      }
   }

   public static void tick() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.level == null) {
         clear();
      } else {
         Iterator var1 = DRONES.values().iterator();
         ArrayList<ClientDroneStore.ClientDrone> var2 = new ArrayList<>();

         while (var1.hasNext()) {
            ClientDroneStore.ClientDrone var3 = (ClientDroneStore.ClientDrone)var1.next();
            var3.tick();
            if (var3.silentTicks > 60) {
               var1.remove();
            } else {
               var2.add(var3);
            }
         }

         Vec3 var6 = var0.gameRenderer.getMainCamera().getPosition();

         for (ClientDroneStore.ClientDrone var5 : var2) {
            if (var5.current.distanceToSqr(var6) <= 9216.0) {
               spawnTrail(var0, var5);
            }
         }

         MUNITIONS.values().removeIf(var1x -> {
            var1x.age++;
            var1x.silentTicks++;
            if (var1x.silentTicks > 60) {
               return true;
            } else {
               if (var1x.age % 2 == 0) {
                  var0.level.addParticle(ParticleTypes.SMOKE, var1x.current.x, var1x.current.y, var1x.current.z, 0.0, 0.0, 0.0);
               }

               return false;
            }
         });
      }
   }

   private static void spawnTrail(Minecraft var0, ClientDroneStore.ClientDrone var1) {
      if (var0.level != null && var1.state.isAirborne()) {
         float var2 = (float)Math.toRadians((double)var1.yaw);
         float var3 = (float)Math.toRadians((double)var1.pitch);
         double var4 = Math.cos((double)var3);
         Vec3 var6 = new Vec3(Math.sin((double)var2) * var4, Math.sin((double)var3), -Math.cos((double)var2) * var4).scale((double)var1.kind.getLength() * 0.5);
         double var7 = var1.current.x + var6.x;
         double var9 = var1.current.y + var6.y;
         double var11 = var1.current.z + var6.z;
         RandomSource var13 = var0.level.random;
         if (!var1.engineDead) {
            if (var1.kind.getEngineSound() == DroneKind.EngineSound.JET) {
               if (false && var13.nextBoolean()) {
                  var0.level.addParticle(ParticleTypes.SMOKE, var7, var9, var11, 0.0, 0.0, 0.0);
               }
            } else if (var1.kind.getEngineSound() == DroneKind.EngineSound.PISTON && var13.nextInt(6) == 0) {
               var0.level.addParticle(ParticleTypes.SMOKE, var7, var9, var11, 0.0, 0.0, 0.0);
            }
         } else {
            for (int var14 = 0; var14 < 3; var14++) {
               var0.level
                  .addParticle(
                     ParticleTypes.LARGE_SMOKE,
                     var7 + (var13.nextDouble() - 0.5),
                     var9 + (var13.nextDouble() - 0.5),
                     var11 + (var13.nextDouble() - 0.5),
                     0.0,
                     0.02,
                     0.0
                  );
            }

            if (var13.nextInt(3) == 0) {
               var0.level.addParticle(ParticleTypes.FLAME, var7, var9, var11, 0.0, 0.0, 0.0);
            }
         }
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
      private float throttle = 1.0F;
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

      private ClientDrone(int var1, DroneKind var2, Vec3 var3) {
         this.netId = var1;
         this.kind = var2;
         this.previous = var3;
         this.current = var3;
         this.target = var3;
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

      public Vec3 lerpPosition(float var1) {
         return PosSmooth.render(this, this.previous, this.current, var1);
      }

      public float lerpYaw(float var1) {
         return FreeLook.yaw(Mth.rotLerp(var1, this.previousYaw, this.yaw), this.netId);
      }

      public float lerpPitch(float var1) {
         return FreeLook.pitch(Mth.rotLerp(var1, this.previousPitch, this.pitch), this.netId);
      }

      public float lerpRoll(float var1) {
         return FreeLook.roll(Mth.rotLerp(var1, this.previousRoll, this.roll), this.netId);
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

      private void accept(DroneSyncPayload.Snapshot var1) {
         if (var1.half()) {
             // пакет раз в 2 тика: достраиваем середину, чтобы полёт оставался плавным
             PosSmooth.push(this, (this.target.x + var1.x()) * 0.5, (this.target.y + var1.y()) * 0.5, (this.target.z + var1.z()) * 0.5);
         }
         PosSmooth.push(this, var1.x(), var1.y(), var1.z());
         this.kind = var1.kind();
         this.state = var1.state();
         this.engineDead = var1.engineDead();
         this.manual = var1.manual();
         this.throttle = var1.throttle();
         this.chute = var1.chute();
         Vec3 var2 = new Vec3(var1.x(), var1.y(), var1.z());
         this.speed = var2.distanceTo(this.target) / (var1.half() ? 2.0 : 1.0);
         if (var2.distanceToSqr(this.current) > 4096.0) {
            this.previous = var2;
            this.current = var2;
            this.previousYaw = this.yaw = var1.yaw();
            this.previousPitch = this.pitch = var1.pitch();
            this.previousRoll = this.roll = var1.roll();
            this.lerpSteps = 0;
         } else {
            this.lerpSteps = 2;
         }

         this.target = var2;
         this.targetYaw = var1.yaw();
         this.targetPitch = var1.pitch();
         this.targetRoll = var1.roll();
         this.silentTicks = 0;
      }

      private void tick() {
         this.age++;
         this.silentTicks++;
         this.advance();
         if (this.kind == com.rbxlu.airsystem.content.drone.DroneKind.LIUTYI
                || this.kind == com.rbxlu.airsystem.content.drone.DroneKind.BOBER) {
             // pusher propeller: turns in flight and on the ground with throttle, windmills when the engine is dead
             boolean running = this.state.isAirborne() || this.throttle > 0.05f;
             this.spinStep = !running ? 0.0f : (this.engineDead ? 6.0f : 30.0f + 25.0f * this.throttle);
             this.propellerSpin = (this.propellerSpin + this.spinStep) % 360.0f;
             return;
         }
         if (this.state.isAirborne()) {
            float var1 = switch (this.kind.getEngineSound()) {
               case JET -> 3.6F;
               case PISTON -> 2.4F;
               case ELECTRIC -> 3.0F;
            };
            this.propellerSpin = (this.propellerSpin + var1 * 12.0F * (this.kind.getId().startsWith("fpv") ? 1.8F : 1.0F) * (this.engineDead ? 0.15F : this.throttle)) % 360.0F;
         }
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
         } else {
            double var1 = 1.0 / (double)this.lerpSteps;
            this.current = this.current.add(this.target.subtract(this.current).scale(var1));
            this.yaw = this.yaw + Mth.degreesDifference(this.yaw, this.targetYaw) * (float)var1;
            this.pitch = this.pitch + Mth.degreesDifference(this.pitch, this.targetPitch) * (float)var1;
            this.roll = this.roll + Mth.degreesDifference(this.roll, this.targetRoll) * (float)var1;
            this.lerpSteps--;
         }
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

      private ClientMunition(int var1, Vec3 var2) {
         this.netId = var1;
         this.previous = var2;
         this.current = var2;
      }

      public Vec3 lerpPosition(float var1) {
         return this.previous.lerp(this.current, (double)var1);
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
