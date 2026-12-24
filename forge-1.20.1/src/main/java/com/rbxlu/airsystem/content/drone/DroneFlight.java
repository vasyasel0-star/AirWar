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
 *  com.mojang.serialization.DynamicOps
 *  java.lang.MatchException
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.NbtOps
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  com.rbxlu.airsystem.network.ModNetwork
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.rbxlu.airsystem.content.drone;

import com.mojang.serialization.DynamicOps;
import com.stxmods.airwar.client.Spin;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.content.drone.HitZone;
import com.rbxlu.airsystem.content.drone.Munition;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.util.AcroQuat;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.AutoPilot;
import com.stxmods.airwar.util.FlightAssist;
import com.rbxlu.airsystem.util.ImpactEffects;
import com.stxmods.airwar.util.KeyboardAcro;
import com.stxmods.airwar.util.AcroNet;
import com.stxmods.airwar.util.Lift;
import com.stxmods.airwar.util.FallTune;
import com.stxmods.airwar.util.Tweaks;
import com.stxmods.airwar.util.WAssist;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import com.rbxlu.airsystem.network.ModNetwork;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DroneFlight {
    public static final int INPUT_FORWARD = 1;
    public static final int INPUT_LEFT = 2;
    public static final int INPUT_BACK = 4;
    public static final int INPUT_RIGHT = 8;
    public static final int INPUT_BOOST = 16;
    public static final int INPUT_BRAKE = 32;
    public static final int INPUT_YAW_LEFT = 64;
    public static final int INPUT_YAW_RIGHT = 128;
    public static final int INPUT_ANGLE = 256;
    private static final double GRAVITY = 0.024525;
    private static final double SOFT_CONTACT = 0.3;
    private final UUID id;
    private final DroneKind kind;
    private final int netId;
    public Vec3 position;
    public Vec3 velocity = Vec3.ZERO;
    public float yaw;
    public float pitch;
    public float roll;
    private static final int BOOST_TICKS = 42;
    private static final int ROLL_TICKS = 40;
    private static final float NET_STOPS_SPAN = 2.4f;
    private static final float STALL_THROTTLE = 0.45f;
    private DroneState state = DroneState.LAUNCH;
    private BlockPos target = BlockPos.ZERO;
    private int cruiseAltitude;
    private int fuel;
    private int coreHits;
    private int wingHits;
    private boolean engineDead;
    private boolean manual;
    public int input;
    public float throttle = 1.0f;
    private int munitions;
    private DroneFit fit;
    private int fallTicks;
    private int age;
    private BlockPos home = BlockPos.ZERO;
    @Nullable
    private BlockPos landingPad;
    private boolean landingRequested;
    private boolean chute;
    @Nullable
    private UUID operator;
    @Nullable
    private UUID leader;
    private int slot;
    private final java.util.List<BlockPos> waypoints = new java.util.ArrayList<>();
    private int waypointIndex;
    private int routeMode;
   private int task;
   private int droppedIndex = -1;
   private BlockPos trackedPoint;
   private double closest;
   private int nearTicks;
   private int avoidTicks;
   private int avoidStreak;
   private int lastAvoid;
   private float avoidYaw;
   private boolean avoidUp;
    private int failsafeMode;
    private int customCruiseAlt;
    private float speedMult = 1.0f;
    private float orbitRadius = 26.0f;
    private int rthAlt;
    public float pitchRate;
    public float rollRate;
    public float yawRate;
    public float thrust;
    private double glideDecay;
    private double glideK;

    public DroneFlight(UUID uUID, int n, DroneKind droneKind, Vec3 vec3, float f) {
        this.id = uUID;
        this.netId = n;
        this.kind = droneKind;
        this.position = vec3;
        this.yaw = f;
        this.fuel = AirSystemConfig.droneFlightTicks();
        this.munitions = droneKind.getMunitions();
        this.fit = DroneFit.complete(droneKind);
        CargoStore.onFlightCreated(this);
    }

    public DroneFit fit() {
        return this.fit;
    }

    public void setFit(DroneFit droneFit) {
        this.fit = droneFit;
        this.fuel = droneFit.fuel();
        if (!droneFit.guidance()) {
            this.setManual(true);
        }
    }

    public UUID id() {
        return this.id;
    }

    public int netId() {
        return this.netId;
    }

    public DroneKind kind() {
        return this.kind;
    }

    public Vec3 position() {
        return this.position;
    }

    public Vec3 velocity() {
        return this.velocity;
    }

    public float yaw() {
        return this.yaw;
    }

    public float pitch() {
        return this.pitch;
    }

    public float roll() {
        return this.roll;
    }

    public DroneState state() {
        return this.state;
    }

    public BlockPos target() {
        return this.target;
    }

    public boolean hasTarget() {
        return !BlockPos.ZERO.equals((Object)this.target);
    }

    public int fuel() {
        return this.fuel;
    }

    public int coreHits() {
        return this.coreHits;
    }

    public boolean engineDead() {
        return this.engineDead;
    }

    public boolean manual() {
        return this.manual;
    }

    public boolean chute() {
        return this.chute;
    }

    public int munitions() {
        return this.munitions;
    }

    public float throttle() {
        return this.throttle;
    }

    @Nullable
    public UUID operator() {
        return this.operator;
    }

    public void setOperator(@Nullable UUID uUID) {
        this.operator = uUID;
    }

    public void setManual(boolean bl) {
        QuadSpec quadSpec = QuadSpec.of(this.kind);
        if (bl && !this.manual && quadSpec != null) {
            float f;
            this.throttle = f = this.state == DroneState.LAUNCH && this.age < 2 ? 0.0f : quadSpec.hoverThrottle();
            this.thrust = f;
            this.pitchRate = 0.0f;
            this.rollRate = 0.0f;
            this.yawRate = 0.0f;
        }
        this.manual = bl;
        this.input = 0;
    }

    @Nullable
    public UUID leader() {
        return this.leader;
    }

    public void follow(@Nullable UUID uUID, int n) {
        this.leader = uUID;
        this.slot = n;
        if (uUID != null) {
            this.manual = false;
            this.input = 0;
            if (this.state == DroneState.ORBIT || this.state == DroneState.DIVE) {
                this.state = DroneState.CRUISE;
            }
        }
    }

    public void setInput(int n) {
        AcroQuat.queue(this, n);
        this.input = n;
    }

    public void setTarget(BlockPos blockPos) {
        this.target = blockPos;
        this.cruiseAltitude = 0;
    }

    public void setState(DroneState droneState) {
        this.state = droneState;
    }

    public BlockPos home() {
        return this.home;
    }

    public void setHome(BlockPos blockPos) {
        this.home = blockPos;
    }

    public boolean hasHome() {
        return !BlockPos.ZERO.equals((Object)this.home);
    }

    public boolean recovering() {
        return this.state.isRecovering();
    }

    public boolean canLand() {
        return this.kind.canRecover() && !this.engineDead && AutoPilot.homeOk(this) && this.state.isControllable();
    }

    public boolean isAlive() {
        return !this.state.isFinished();
    }

    public AABB box() {
        double d = (double)Math.max(this.kind.getLength(), this.kind.getWingspan()) * 0.36;
        double d2 = Math.max(0.4, (double)this.kind.getLength() * 0.14);
        return new AABB(this.position.x - d, this.position.y - d2, this.position.z - d, this.position.x + d, this.position.y + d2, this.position.z + d);
    }

    public Vec3 forward() {
        float f = (float)Math.toRadians(this.yaw);
        float f2 = (float)Math.toRadians(this.pitch);
        double d = Math.cos(f2);
        return new Vec3(-Math.sin(f) * d, -Math.sin(f2), Math.cos(f) * d);
    }

    public boolean tick(ServerLevel serverLevel, DroneFlightManager droneFlightManager) {
        DroneFlight droneFlight;
        ++this.age;
        if (this.leader != null && (!this.state.isControllable() || this.state.isRecovering())) {
            this.leader = null;
        }
        DroneFlight droneFlight2 = droneFlight = this.leader != null ? droneFlightManager.byId(this.leader) : null;
        if (!(this.leader == null || droneFlight != null && droneFlight.isAlive() && droneFlight.state.isAirborne() && droneFlight.state != DroneState.FALLING && !droneFlight.state.isRecovering())) {
            this.loseLeader(serverLevel);
        }
        if (this.leader != null && droneFlight != null) {
            this.tickFollow(serverLevel, droneFlight);
        } else if (this.flownLikeAQuad()) {
            this.tickQuad(serverLevel);
        } else {
            switch (this.state) {
                case LAUNCH: {
                    this.tickLaunch(serverLevel);
                    break;
                }
                case CRUISE: {
                    this.tickCruise(serverLevel);
                    break;
                }
                case ORBIT: {
                    this.tickOrbit(serverLevel);
                    break;
                }
                case DIVE: {
                    this.tickDive(serverLevel);
                    break;
                }
                case RTB: {
                    this.tickReturn(serverLevel);
                    break;
                }
                case LANDING: {
                    this.tickLanding(serverLevel);
                    break;
                }
                case FALLING: {
                    this.tickFalling(serverLevel);
                    break;
                }
            }
        }
        this.checkSignal(serverLevel);

        if (this.state.isControllable()) {
            if (paceOf(this.kind) == 1.0 || this.age % 4 != 0) {
               --this.fuel;
            }
            if (this.fuel <= 0 && !this.state.isRecovering()) {
                if (this.canLand()) {
               this.beginReturn(serverLevel);
            } else {
               this.failEngine(serverLevel, null);
            }
            } else if (this.fuel > 0 && !this.state.isRecovering() && (this.landingRequested || this.needsReturn())) {
                this.beginReturn(serverLevel);
            }
        }
        if (this.age % 40 == 0 && this.state.isAirborne()) {
            this.emitEngineSound(serverLevel);
        }
        return this.state.isFinished();
    }

    public static boolean supportsRouteDrop(DroneKind k) {
      return k == DroneKind.ORION || k == DroneKind.SHAHED_129 || k == DroneKind.BAYRAKTAR_TB2
         || k == DroneKind.VAMPIRE || k == DroneKind.BABA_YAGA || k == DroneKind.S_70;
   }

   /** 0 = strike at the last waypoint, 1 = one drop per waypoint. */
   public void setTask(int value) {
      this.task = value == 1 && supportsRouteDrop(this.kind) ? 1 : 0;
   }
   private boolean solidAhead(ServerLevel level, float heading, double distance) {
      double rad = Math.toRadians(heading);
      for (double step = 1.5; step <= distance; step += 1.0) {
         for (int dy = 0; dy >= -1; dy--) {
            BlockPos at = BlockPos.containing(this.position.x - Math.sin(rad) * step, this.position.y + dy, this.position.z + Math.cos(rad) * step);
            if (!level.hasChunkAt(at)) {
               return false;
            }
            net.minecraft.world.level.block.state.BlockState block = level.getBlockState(at);
            // Anti-drone nets are meant to catch drones, so they are not avoided.
            if (!(block.getBlock() instanceof com.rbxlu.airsystem.content.net.DroneNetBlock) && !block.getCollisionShape(level, at).isEmpty()) {
               return true;
            }
         }
      }
      return false;
   }

   /** Flies round or over an obstacle. Returns true when it has moved the drone this tick. */
   private boolean avoidObstacle(ServerLevel level, float speed, double toTarget) {
      double look = Math.min(Math.max(10.0, speed * 16.0), toTarget - 3.0);
      if (this.avoidTicks <= 0) {
         if (look < 3.0 || !this.solidAhead(level, this.yaw, look)) {
            return false;
         }
         this.avoidStreak = this.age - this.lastAvoid < 30 ? this.avoidStreak + 1 : 0;
         this.avoidUp = true;
         if (this.avoidStreak < 2) {
            for (float turn : new float[]{45.0F, -45.0F, 90.0F, -90.0F}) {
               if (!this.solidAhead(level, this.yaw + turn, look + 4.0)) {
                  this.avoidYaw = this.yaw + turn;
                  this.avoidUp = false;
                  break;
               }
            }
         }
         this.avoidTicks = this.avoidUp ? 10 : 16;
      }
      this.avoidTicks--;
      this.lastAvoid = this.age;
      if (this.avoidUp) {
         if (this.kind.isMultirotor()) {
            this.pitch = approach(this.pitch, 0.0F, 6.0F);
            this.velocity = new Vec3(0.0, 0.35, 0.0);
            this.move(level, this.velocity);
         } else {
            this.pitch = approach(this.pitch, -40.0F, 6.0F);
            this.advance(level, speed * 0.7F);
         }
      } else {
         this.steer(this.avoidYaw, this.turnRate() * 3.0F);
         this.pitch = approach(this.pitch, 0.0F, 3.0F);
         this.advance(level, speed * (this.solidAhead(level, this.yaw, 4.0) ? 0.2F : 0.8F));
      }
      return true;
   }


   private boolean lastWaypoint() {
      return this.waypoints.isEmpty() || this.waypointIndex >= this.waypoints.size() - 1;
   }

   private void dropAtWaypoint(ServerLevel level) {
      if (this.droppedIndex >= this.waypointIndex) {
         return;
      }
      this.droppedIndex = this.waypointIndex;
      DroneFlightManager manager = DroneFlightManager.get(level);
      Munition munition = this.releaseMunition(manager.nextNetId());
      if (munition != null) {
         manager.addMunition(munition);
         level.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.DRONE_LAUNCH.get(), SoundSource.NEUTRAL, 3.0F, 1.4F);
      } else if (this.kind == DroneKind.BABA_YAGA) {
         com.stxmods.airwar.content.drone.CargoStore.dropOne(this, level);
      }
   }

   private void checkSignal(ServerLevel level) {
      if (this.operator == null || this.age % 20 != 0 || !this.state.isControllable() || this.state.isRecovering()
         || level.getServer().getPlayerList().getPlayer(this.operator) != null || (!this.manual && !this.waypoints.isEmpty())) {
         return;
      }
      if (this.manual) {
         this.manual = false;
         this.input = 0;
      } else if (this.state != DroneState.CRUISE || this.kind.getRole() == DroneKind.Role.KAMIKAZE) {
         return;
      }
      if (this.failsafeMode == 2 && this.kind.isMultirotor()) {
         this.landingPad = BlockPos.containing(this.position.x, terrainUnder(level, this.position), this.position.z);
         this.landingRequested = true;
         this.state = DroneState.LANDING;
      } else if (this.failsafeMode == 1 || !this.beginReturn(level)) {
         this.commandOrbitHere();
      }
   }

   public void setRoute(java.util.List<BlockPos> pts, int mode) {
      int done = this.waypointIndex;
      if (pts != null && !this.waypoints.isEmpty() && pts.size() > done
         && pts.subList(0, done + 1).equals(this.waypoints.subList(0, Math.min(done + 1, this.waypoints.size())))) {
         // The flown part is unchanged: keep progress so that no point is served twice.
         this.waypoints.clear();
         this.waypoints.addAll(pts);
         this.routeMode = Math.max(0, Math.min(2, mode));
         this.target = this.waypoints.get(done);
         this.cruiseAltitude = 0;
         if (this.state == DroneState.ORBIT) {
            this.state = DroneState.CRUISE;
         }
         return;
      }
      this.droppedIndex = -1;
      this.waypoints.clear();
        if (pts != null) {
            this.waypoints.addAll(pts);
        }
        this.routeMode = Math.max(0, Math.min(2, mode));
        this.waypointIndex = 0;
        if (!this.waypoints.isEmpty()) {
            if (this.state == DroneState.ORBIT || this.state == DroneState.RTB) {
                this.state = DroneState.CRUISE;
            }
            this.target = this.waypoints.get(0);
            this.cruiseAltitude = 0;
        }
    }

    public void setAutopilotCfg(int alt, int spdPct, int orbitR, int mode, int fs, int rth, @Nullable BlockPos homePos) {
        this.customCruiseAlt = Math.max(40, Math.min(220, alt));
        this.speedMult = Math.max(0.5f, Math.min(1.3f, spdPct / 100.0f));
        this.orbitRadius = Math.max(16.0f, Math.min(80.0f, (float)orbitR));
        this.routeMode = Math.max(0, Math.min(2, mode));
        this.failsafeMode = Math.max(0, Math.min(2, fs));
        this.rthAlt = Math.max(40, Math.min(220, rth));
        if (homePos != null && !BlockPos.ZERO.equals(homePos)) {
            this.home = homePos;
        }
        this.cruiseAltitude = 0;
    }

    public boolean advanceWaypoint(ServerLevel serverLevel) {
        if (this.waypoints.isEmpty()) {
            return false;
        }
        if (this.waypointIndex + 1 < this.waypoints.size()) {
            this.waypointIndex++;
            this.target = this.waypoints.get(this.waypointIndex);
            this.cruiseAltitude = 0;
            this.state = DroneState.CRUISE;
            return true;
        }
        if (this.routeMode == 1 && this.waypoints.size() > 1) {
            this.waypointIndex = 0;
            this.target = this.waypoints.get(0);
            this.cruiseAltitude = 0;
            this.state = DroneState.CRUISE;
            return true;
        }
        if (this.routeMode == 2 && this.canLand()) {
            this.beginReturn(serverLevel);
            return true;
        }
        return false;
    }

    public void commandOrbitHere() {
        this.manual = false;
        this.target = BlockPos.containing(this.position.x, this.position.y, this.position.z);
        this.state = DroneState.ORBIT;
    }

    private boolean needsReturn() {
        if (this.failsafeMode == 1) {
            return false;
        }
        if (!this.kind.canRecover() || !this.hasHome() || this.engineDead) {
            return false;
        }
        double d = Math.sqrt(this.home.distToCenterSqr((Position)this.position));
        int n = (int)(d / Math.max(0.2, (double)(this.kind.getCruiseSpeed() * this.speedMult))) + 220;
        return this.fuel <= n;
    }

    private void tickLaunch(ServerLevel serverLevel) {
        switch (this.kind.getLaunch()) {
            case VERTICAL: {
                this.pitch = DroneFlight.approach(this.pitch, 0.0f, 3.0f);
                this.roll = Mth.lerp((float)0.3f, (float)this.roll, (float)0.0f);
                this.velocity = new Vec3(0.0, Math.min(0.3, 0.04 + (double)this.age * 0.01), 0.0);
                if (!this.move(serverLevel, this.velocity)) break;
                return;
            }
            case RUNWAY: {
                if (this.age <= 40 && Math.abs(terrainUnder(serverLevel, this.position) + 0.45 - this.position.y) <= 1.0 && !this.runwayBlocked(serverLevel)) {
                    this.pitch = DroneFlight.approach(this.pitch, 0.0f, 2.0f);
                    this.position = new Vec3(this.position.x, DroneFlight.terrainUnder(serverLevel, this.position) + 0.45, this.position.z);
                    float f = this.kind.getCruiseSpeed() * 0.7f * (float)this.age / 40.0f;
                    double d = Math.toRadians(this.yaw);
                    this.velocity = new Vec3(-Math.sin(d) * (double)f, 0.0, Math.cos(d) * (double)f);
                    this.move(serverLevel, this.velocity);
                    return;
                }
                this.pitch = DroneFlight.approach(this.pitch, -12.0f, 1.5f);
                this.advance(serverLevel, this.kind.getCruiseSpeed() * 0.8f * this.throttle);
                break;
            }
            case ROCKET: {
                boolean bl = this.age < 42;
                this.pitch = DroneFlight.approach(this.pitch, bl ? -28.0f : -12.0f, 3.0f);
                this.advance(serverLevel, this.kind.getCruiseSpeed() * (bl ? 1.5f : 0.9f) * this.throttle);
                break;
            }
            case CATAPULT: {
                this.pitch = DroneFlight.approach(this.pitch, -16.0f, 2.0f);
                this.advance(serverLevel, this.kind.getCruiseSpeed() * 0.85f * this.throttle);
            }
        }
        if (!this.manual && this.hasTarget()) {
            boolean canSteer = this.kind.getLaunch() == DroneKind.Launch.CATAPULT && this.age >= 8
                    || this.kind.getLaunch() == DroneKind.Launch.ROCKET && this.age >= 12
                    || this.kind.getLaunch() == DroneKind.Launch.RUNWAY && this.age > 40;
            if (canSteer) {
                double dx = (double)this.target.getX() + 0.5 - this.position.x;
                double dz = (double)this.target.getZ() + 0.5 - this.position.z;
                double d3 = Math.sqrt(dx * dx + dz * dz);
                float targetYaw = (float)(Mth.atan2(dz, dx) * 57.29577951308232) - 90.0f;
                float yawErr = Math.abs(Mth.degreesDifference(this.yaw, targetYaw));
                this.steer(targetYaw, this.turnRate() * (d3 < 90.0 ? 2.0f : 1.3f));
                double d5 = this.position.y - (double)this.target.getY();
                if (this.kind.getRole() == DroneKind.Role.KAMIKAZE && this.task == 0 && this.lastWaypoint() && this.age >= 16 && d5 >= 8.0 && d3 < d5 * 1.8 + 14.0 && yawErr < 55.0f) {
                    this.state = DroneState.DIVE;
                    serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.DRONE_DIVE.get(), SoundSource.NEUTRAL, 6.0f, 1.0f);
                    return;
                }
            }
        }
        // on a route the rest of the climb is done on the way, not in circles around the first point
        if (!this.manual && this.hasTarget() && !this.lastWaypoint() && this.hasHome() && this.age >= 50 && this.position.y >= this.home.getY() + 12) {
           this.state = DroneState.CRUISE;
           return;
        }
        if (!this.manual && this.hasTarget() && this.kind.isMultirotor() && this.hasHome() && this.position.y >= (double)(this.home.getY() + 10)
         || this.position.y >= (double)(this.cruiseAltitude(serverLevel) - 2) && (this.kind.getLaunch() != DroneKind.Launch.RUNWAY || this.age >= 60) || this.manual && this.age >= 50) {
            this.state = DroneState.CRUISE;
        }
    }

    private void tickCruise(ServerLevel serverLevel) {
        boolean bl;
        if (this.manual) {
            this.applyManualInput();
            if (!this.kind.isMultirotor() && this.throttle <= 0.45009997f) {
                this.position = this.position.subtract(0.0, 0.12, 0.0);
            }
            this.advance(serverLevel, this.kind.getCruiseSpeed() * this.throttle);
            return;
        }
        if (!this.hasTarget()) {
            this.pitch = DroneFlight.approach(this.pitch, 0.0f, 1.0f);
            this.advance(serverLevel, this.kind.getCruiseSpeed() * this.throttle);
            return;
        }
        double d = (double)this.target.getX() + 0.5 - this.position.x;
        double d2 = (double)this.target.getZ() + 0.5 - this.position.z;
        double d3 = Math.sqrt(d * d + d2 * d2);
        float targetYaw = (float)(Mth.atan2((double)d2, (double)d) * 57.29577951308232) - 90.0f;
        float yawErr = Math.abs(Mth.degreesDifference(this.yaw, targetYaw));
        float turnBoost = (d3 < 90.0 && yawErr > 30.0f) ? 2.2f : 1.0f;
        float speedScale = (d3 < 90.0 && yawErr > 45.0f) ? 0.72f : 1.0f;
        this.steer(targetYaw, this.turnRate() * turnBoost);
        double d4 = (double)this.cruiseAltitude(serverLevel) - this.position.y;
        this.pitch = DroneFlight.approach(this.pitch, (float)Mth.clamp((double)(-d4 * 1.4), (double)-25.0, (double)20.0), 1.5f);
        float speed = this.kind.getCruiseSpeed() * this.throttle * this.speedMult;
      // a route point is passed by flying near it, also while climbing or going around an obstacle
      if (!this.lastWaypoint() && this.task != 1
            && d3 < Math.max(Math.max(24.0, this.orbitRadius * 0.9), speed / Math.max(0.01, Math.toRadians(this.turnRate())) * 1.5)) {
         this.advanceWaypoint(serverLevel);
         this.advance(serverLevel, speed);
         return;
      }
      if (this.avoidObstacle(serverLevel, speed, d3)) {
         return;
      }
      double turnRadius = speed / Math.max(0.01, Math.toRadians(this.turnRate()));
      if (d3 < Math.max(20.0, turnRadius * 2.0) && yawErr > 45.0f) {
         speedScale = 0.45f;
      }
      this.advance(serverLevel, speed * speedScale);
        double d5 = this.position.y - (double)this.target.getY();
         boolean isLastWp = this.lastWaypoint();
         double wpReach = Math.max(22.0, (double)this.orbitRadius * 0.9);
         if (!this.target.equals(this.trackedPoint)) {
            this.trackedPoint = this.target;
            this.closest = d3;
            this.nearTicks = 0;
         }
         this.closest = Math.min(this.closest, d3);
         if (d3 < turnRadius * 2.0 + 30.0) {
            this.nearTicks++;
         }
         boolean circling = this.nearTicks > (int)((turnRadius * 2.0 + 30.0) / Math.max(0.1f, speed * (float)paceOf(this.kind)) + 180.0f / Math.max(0.5f, this.turnRate())) + 20;
         boolean passed = circling || this.closest < Math.max(wpReach, turnRadius * 2.0 + 10.0) && d3 > this.closest + 6.0;
         if (!this.waypoints.isEmpty() && this.task == 1) {
            // Drop run: get close to the point (or just past it), release once, move on; go home after the last one.
            if (d3 < 10.0 || circling || this.closest < 30.0 && d3 > this.closest + 3.0) {
               this.dropAtWaypoint(serverLevel);
               if (!isLastWp) {
                  this.advanceWaypoint(serverLevel);
               } else if (!this.beginReturn(serverLevel)) {
                  this.commandOrbitHere();
               }
            }
            return;
         }
         if (!isLastWp) {
            if (d3 < wpReach || passed) {
               this.advanceWaypoint(serverLevel);
            }
            return;
         }
         if (!this.waypoints.isEmpty() && this.routeMode != 0 && d3 < wpReach && this.kind.getRole() != DroneKind.Role.KAMIKAZE) {
            this.advanceWaypoint(serverLevel);
            return;
         }
        boolean bl2 = bl = this.kind.getRole() == DroneKind.Role.KAMIKAZE && this.hasTarget();
        if (bl && (circling || d3 < d5 * 1.8 + 12.0 && (yawErr < 65.0f || d3 < 10.0))) {
            this.state = DroneState.DIVE;
            serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.DRONE_DIVE.get(), SoundSource.NEUTRAL, 6.0f, 1.0f);
        } else if (!bl && this.hasTarget() && d3 < Math.max(30.0, (double)this.orbitRadius + 4.0)) {
            this.state = DroneState.ORBIT;
        }
    }

    private void tickFollow(ServerLevel serverLevel, DroneFlight droneFlight) {
        Vec3 vec3 = droneFlight.velocity.add(this.station(droneFlight).subtract(this.position).scale(0.08));
        double d = Mth.clamp((double)vec3.length(), (double)((double)this.kind.getCruiseSpeed() * 0.4), (double)((double)this.kind.getCruiseSpeed() * 1.7));
        double d2 = Math.sqrt(vec3.x * vec3.x + vec3.z * vec3.z);
        if (vec3.lengthSqr() > 1.0E-4) {
            this.steer((float)Math.toDegrees(Math.atan2(-vec3.x, vec3.z)), this.turnRate() * 2.0f);
            this.pitch = DroneFlight.approach(this.pitch, (float)Mth.clamp((double)(-Math.toDegrees(Math.atan2(vec3.y, d2))), (double)-60.0, (double)75.0), 4.0f);
        }
        this.throttle = droneFlight.throttle;
        if (this.state == DroneState.LAUNCH) {
            this.state = DroneState.CRUISE;
        }
        this.advance(serverLevel, (float)d);
    }

    private boolean flownLikeAQuad() {
        return this.manual && !this.engineDead && QuadSpec.of(this.kind) != null && (this.state == DroneState.LAUNCH || this.state == DroneState.CRUISE || this.state == DroneState.ORBIT || this.state == DroneState.DIVE);
    }

    private void tickQuad(ServerLevel serverLevel) {
        float f;
        float f2;
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        if (CargoStore.groundCheck(this, serverLevel)) {
            return;
        }
        com.stxmods.airwar.util.SoftLand.observe(this, serverLevel);
        AcroQuat.pop(this);
        QuadSpec quadSpec = QuadSpec.of(this.kind);
        this.state = DroneState.CRUISE;
        if ((this.input & 1) != 0) {
            n3 = 1;
        } else if ((this.input & 4) != 0) {
            n3 = -1;
        }
        if ((this.input & 8) != 0) {
            n2 = 1;
        } else if ((this.input & 2) != 0) {
            n2 = -1;
        }
        if ((this.input & 0x80) != 0) {
            n = 1;
        } else if ((this.input & 0x40) != 0) {
            n = -1;
        }
        if ((this.input & 0x100) != 0) {
            f2 = Mth.clamp((float)(Mth.degreesDifference((float)this.pitch, (float)((float)n3 * 35.0f)) * 0.3f), (float)(-quadSpec.rate()), (float)quadSpec.rate());
            f = Mth.clamp((float)(Mth.degreesDifference((float)this.roll, (float)((float)n2 * 35.0f)) * 0.3f), (float)(-quadSpec.rate()), (float)quadSpec.rate());
        } else {
            f2 = (float)n3 * quadSpec.rate() * KeyboardAcro.k(this);
            f = (float)n2 * quadSpec.rate() * KeyboardAcro.k(this);
        }
        int n7 = this.input;
        if ((n7 & ~(n7 >>> 1) & 0x40000000) != 0) {
            f2 = (float)((this.input >> 10 & 0xFF) - 128) / 127.0f * quadSpec.rate();
        }
        float f3 = (float)n * KeyboardAcro.k(this);
        int n8 = this.input;
        if ((n8 & ~(n8 >>> 1) & 0x40000000) != 0) {
            f = (float)((this.input >> 18 & 0xFF) - 128) / 127.0f * quadSpec.rate();
            f3 *= (float)(this.input >> 26 & 0xF) / 15.0f;
        }
        this.pitchRate += (f2 - this.pitchRate) * 1.0f;
        this.rollRate += (f - this.rollRate) * 1.0f;
        this.yawRate += (f3 * quadSpec.yawRate() - this.yawRate) * 1.0f;
        Quaternionf quaternionf = AcroQuat.step(this);
        Vector3f vector3f = new Vector3f();
        if ((this.input & 0x10) != 0) {
            this.throttle += 0.22f;
        }
        if ((this.input & 0x20) != 0) {
            this.throttle -= 0.06f;
        }
        this.throttle = Mth.clamp((float)this.throttle, (float)0.0f, (float)1.0f);
        boolean acroUp = AcroNet.up(this);
        boolean spaceHeld = (this.input & 0x10) != 0 || acroUp;
        int liftInput = spaceHeld ? this.input | 0x10 : this.input;
         double spaceScale = Lift.spaceScale(serverLevel, this.position);
        this.thrust += (this.throttle - this.thrust) * (spaceHeld ? 0.6f : 0.3f);
        Vector3f vector3f2 = quaternionf.transform(new Vector3f(0.0f, 1.0f, 0.0f));
        double d = (double)(this.thrust * quadSpec.thrustToWeight()) * 0.024525;
        if (spaceHeld && !quadSpec.selfLevel()) {
            // SPACE thrust: x1.5 in normal flight, full AcroNet.BOOST near the ground
            d *= 1.5 + (AcroNet.BOOST - 1.5) * spaceScale;
        }
        double d2 = (double)this.kind.getCruiseSpeed() * 1.3;
        double d3 = (double)quadSpec.thrustToWeight() * 0.024525 / (d2 * d2) * Lift.dragScale();
        this.velocity = this.velocity.add((double)vector3f2.x * (d *= Lift.thrustScale()), (double)vector3f2.y * d + Lift.extra(d, vector3f2.y, liftInput) * spaceScale - 0.024525 * Lift.gravityScale(), (double)vector3f2.z * d).subtract(this.velocity.scale(d3 * this.velocity.length()));
        double d4 = this.velocity.y;
        WAssist.assist(this, quaternionf, quadSpec.thrustToWeight());
        this.velocity = Lift.fixVy(this.velocity, d4, liftInput, spaceScale);
        AcroQuat.vehicleHit(this, serverLevel);
        FlightAssist.apply(this, serverLevel);
        if (this.velocity.length() >= 0.625) {
            this.move(serverLevel, this.velocity);
            return;
        }
        Vec3 vec3 = this.position.add(this.velocity.scale(paceOf(this.kind)));
        BlockHitResult blockHitResult = serverLevel.clip(new ClipContext(this.position, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null));
        if (blockHitResult.getType() == HitResult.Type.MISS) {
            this.position = vec3;
            return;
        }
        this.position = blockHitResult.getLocation().add(Vec3.atLowerCornerOf((Vec3i)blockHitResult.getDirection().getNormal()).scale(0.05));
        Vec3 impact = this.velocity;
        this.velocity = Vec3.ZERO;
        if (blockHitResult.getDirection() == Direction.UP) {
            if (com.stxmods.airwar.util.SoftLand.tryLand(this, serverLevel, impact)) {
                return;
            }
            this.pitch = DroneFlight.approach(this.pitch, 0.0f, 6.0f);
            this.roll = DroneFlight.approach(this.roll, 0.0f, 6.0f);
        }
    }

    public Vec3 station(DroneFlight droneFlight) {
        int n = (this.slot + 1) / 2;
        int n2 = this.slot % 2 == 1 ? 1 : -1;
        double d = Math.max(7.0, (double)Math.max(droneFlight.kind.getWingspan(), this.kind.getWingspan()) * 2.6);
        double d2 = Math.toRadians(droneFlight.yaw);
        Vec3 vec3 = new Vec3(-Math.cos(d2), 0.0, -Math.sin(d2));
        return droneFlight.position.add(vec3.scale((double)(n2 * n) * d)).subtract(droneFlight.forward().scale((double)n * d * 0.85));
    }

    private void loseLeader(ServerLevel serverLevel) {
        this.leader = null;
        if (!this.kind.hasWarhead() || this.pitch < 20.0f) {
            return;
        }
        BlockHitResult blockHitResult = serverLevel.clip(new ClipContext(this.position, this.position.add(this.forward().scale(200.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null));
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            this.setTarget(blockHitResult.getBlockPos());
            this.state = DroneState.DIVE;
        }
    }

    private void tickOrbit(ServerLevel serverLevel) {
        // circling a route point that is not the last one: fly on
        if (!this.manual && this.waypointIndex + 1 < this.waypoints.size() && this.target.equals(this.waypoints.get(this.waypointIndex))) {
            this.advanceWaypoint(serverLevel);
            return;
        }
        if (CargoStore.autoLand(this, serverLevel)) {
            return;
        }
        if (this.manual) {
            this.applyManualInput();
            this.advance(serverLevel, this.kind.getCruiseSpeed() * this.throttle);
            return;
        }
        double d = this.position.x - ((double)this.target.getX() + 0.5);
        double d2 = this.position.z - ((double)this.target.getZ() + 0.5);
        double d3 = Math.sqrt(d * d + d2 * d2);
        double d4 = Mth.atan2((double)d2, (double)d) + 1.5707963267948966 - (d3 - (double)this.orbitRadius) * 0.02;
        this.steer((float)(d4 * 57.29577951308232) - 90.0f, this.turnRate());
        double d5 = (double)this.cruiseAltitude(serverLevel) - this.position.y;
        this.pitch = DroneFlight.approach(this.pitch, (float)Mth.clamp((double)(-d5 * 1.4), (double)-20.0, (double)20.0), 1.5f);
        this.advance(serverLevel, this.kind.getCruiseSpeed() * 0.8f * this.throttle * this.speedMult);
    }

    private void tickDive(ServerLevel serverLevel) {
        Vec3 vec3 = Vec3.atCenterOf((Vec3i)this.target);
        Vec3 vec32 = vec3.subtract(this.position);
        if (this.manual) {
            this.applyManualInput();
        } else {
            double d = Math.sqrt(vec32.x * vec32.x + vec32.z * vec32.z);
            float diveTurn = d < 40.0 ? 9.0f : 6.0f;
            float divePitch = d < 40.0 ? 7.0f : 5.0f;
            this.steer((float)(Mth.atan2((double)vec32.z, (double)vec32.x) * 57.29577951308232) - 90.0f, diveTurn);
            this.pitch = DroneFlight.approach(this.pitch, (float)(-Mth.atan2((double)vec32.y, (double)d) * 57.29577951308232), divePitch);
        }
        if (this.advance(serverLevel, this.kind.getCruiseSpeed() * (!this.manual && !this.waypoints.isEmpty() ? 1.6f : 1.45f * this.throttle))) {
            return;
        }
        if (vec32.lengthSqr() < 2.25) {
            this.detonate(serverLevel, this.position);
        }
    }

    private void tickReturn(ServerLevel serverLevel) {
        BlockPos blockPos = this.landingPad != null ? this.landingPad : this.home;
        double d = (double)blockPos.getX() + 0.5 - this.position.x;
        double d2 = (double)blockPos.getZ() + 0.5 - this.position.z;
        double d3 = Math.sqrt(d * d + d2 * d2);
        this.steer((float)(Mth.atan2((double)d2, (double)d) * 57.29577951308232) - 90.0f, this.turnRate());
        double cruiseHome = Math.min((double)this.kind.getCeiling(), (double)blockPos.getY() + Math.max(24, this.rthAlt));
      double d4 = d3 > Math.max(60, this.rthAlt * 3) ? cruiseHome : (double)blockPos.getY() + 24.0;
        double d5 = d4 - this.position.y;
        this.pitch = DroneFlight.approach(this.pitch, (float)Mth.clamp((double)(-d5 * 1.2), (double)-22.0, (double)18.0), 1.5f);
        if (!this.avoidObstacle(serverLevel, this.kind.getCruiseSpeed() * 0.85f * this.throttle * this.speedMult, d3)) {
         this.advance(serverLevel, this.kind.getCruiseSpeed() * 0.85f * this.throttle * this.speedMult);
      }
        if (d3 < AutoPilot.captureRadius(this) && Math.abs(d5) < AutoPilot.captureAlt(this)) {
            this.landingPad = this.findLandingPad(serverLevel);
            this.state = DroneState.LANDING;
            serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.NEUTRAL, 2.0f, 0.8f);
        }
    }

    private void tickLanding(ServerLevel serverLevel) {
        boolean bl;
        BlockPos blockPos = this.landingPad != null ? this.landingPad : this.home;
        double d = (double)blockPos.getX() + 0.5 - this.position.x;
        double d2 = (double)blockPos.getZ() + 0.5 - this.position.z;
        double d3 = Math.sqrt(d * d + d2 * d2);
        double d4 = this.position.y - ((double)blockPos.getY() + 0.6);
        boolean bl2 = bl = this.kind.getRecovery() == DroneKind.Recovery.PARACHUTE;
        if (bl && (this.chute || d3 < 8.0)) {
            this.descendUnderCanopy(serverLevel, blockPos, d, d2, d4);
            return;
        }
        if (d3 > AutoPilot.landRadius(this)) {
            this.steer((float)(Mth.atan2((double)d2, (double)d) * 57.29577951308232) - 90.0f, this.turnRate() * 1.4f);
            float f = bl ? 0.0f : (float)Mth.clamp((double)Math.toDegrees(Math.atan2(d4, Math.max(2.5, d3))), (double)0.0, (double)26.0);
            double d5 = this.position.y - DroneFlight.terrainUnder(serverLevel, this.position) - 4.0;
            if (d5 < 0.0 && d3 > 8.0) {
                f = Math.min(f, -6.0f);
            }
            this.pitch = DroneFlight.approach(this.pitch, f, 3.0f);
            this.roll = Mth.lerp((float)0.25f, (float)this.roll, (float)0.0f);
            this.advance(serverLevel, this.kind.getApproachSpeed());
            return;
        }
        if (this.kind.isMultirotor()) {
            Vec3 vec3;
            this.pitch = DroneFlight.approach(this.pitch, 0.0f, 4.0f);
            this.roll = Mth.lerp((float)0.3f, (float)this.roll, (float)0.0f);
            this.velocity = vec3 = new Vec3(d * 0.18, -Math.min(0.28, Math.max(0.08, d4 * 0.35)), d2 * 0.18);
            if (this.move(serverLevel, vec3)) {
                return;
            }
            if (this.position.y - ((double)blockPos.getY() + 0.6) <= 0.35) {
                this.touchDown(serverLevel, blockPos);
            }
            return;
        }
        if (d4 <= 0.6) {
            this.touchDown(serverLevel, blockPos);
            return;
        }
        this.pitch = DroneFlight.approach(this.pitch, d4 > 1.5 ? 6.0f : -1.0f, 4.0f);
        this.roll = Mth.lerp((float)0.3f, (float)this.roll, (float)0.0f);
        double d6 = Math.min(0.22, Math.max(0.07, d4 * 0.3));
        Vec3 vec3 = this.forward().scale((double)(this.kind.getApproachSpeed() * 0.55f)).add(0.0, 0.0, 0.0);
        this.velocity = vec3 = new Vec3(vec3.x, -d6, vec3.z);
        this.move(serverLevel, vec3);
    }

    private boolean meetNet(ServerLevel serverLevel, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        if (this.kind.isMultirotor() || this.kind.getWingspan() <= 2.4f) {
            this.position = vec3;
            this.state = DroneState.DESTROYED;
            ImpactEffects.hitSparks(serverLevel, vec3);
            serverLevel.playSound(null, blockPos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.2f, 0.7f);
            return true;
        }
        serverLevel.destroyBlock(blockPos, false);
        serverLevel.playSound(null, blockPos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.6f, 0.5f);
        this.position = vec32;
        return false;
    }

    private boolean runwayBlocked(ServerLevel serverLevel) {
        double d = Math.toRadians(this.yaw);
        Vec3 vec3 = this.position.add(-Math.sin(d) * 4.0, 0.6, Math.cos(d) * 4.0);
        return serverLevel.clip(new ClipContext(this.position.add(0.0, 0.6, 0.0), vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null)).getType() != HitResult.Type.MISS || Math.abs(DroneFlight.terrainUnder(serverLevel, vec3) - DroneFlight.terrainUnder(serverLevel, this.position)) > 1.0;
    }

    private static double terrainUnder(ServerLevel serverLevel, Vec3 vec3) {
        return serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor((double)vec3.x), Mth.floor((double)vec3.z));
    }

    private BlockPos findLandingPad(ServerLevel serverLevel) {
        if (DroneFlight.isPadFree(serverLevel, this.home)) {
            return this.home;
        }
        for (int i = 1; i <= 3; ++i) {
            for (int j = -i; j <= i; ++j) {
                for (int k = -i; k <= i; ++k) {
                    BlockPos blockPos;
                    if (Math.max(Math.abs(j), Math.abs(k)) != i || !DroneFlight.isPadFree(serverLevel, blockPos = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.home.offset(j, 0, k)))) continue;
                    return blockPos;
                }
            }
        }
        return this.home;
    }

    private static boolean isPadFree(ServerLevel serverLevel, BlockPos blockPos) {
        return serverLevel.getBlockState(blockPos).canBeReplaced() && serverLevel.getBlockState(blockPos.below()).isSolid();
    }

    private void descendUnderCanopy(ServerLevel serverLevel, BlockPos blockPos, double d, double d2, double d3) {
        Vec3 vec3;
        if (!this.chute) {
            this.chute = true;
            this.throttle = 0.0f;
            serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.LAND_PARACHUTE.get(), SoundSource.NEUTRAL, 3.0f, 1.0f);
        }
        this.pitch = DroneFlight.approach(this.pitch, 14.0f, 2.0f);
        this.roll = Mth.lerp((float)0.2f, (float)this.roll, (float)0.0f);
        if (d3 <= 0.35) {
            this.touchDown(serverLevel, blockPos);
            return;
        }
        this.velocity = vec3 = new Vec3(Mth.clamp((double)(d * 0.05), (double)-0.1, (double)0.1), -Math.min(0.22, 0.06 + d3 * 0.05), Mth.clamp((double)(d2 * 0.05), (double)-0.1, (double)0.1));
        this.move(serverLevel, vec3);
    }

    public void touchDown(ServerLevel serverLevel, BlockPos blockPos) {
        BlockPos blockPos2;
        if (this.state.isFinished()) {
            return;
        }
        BlockPos blockPos3 = blockPos2 = DroneFlight.isPadFree(serverLevel, blockPos) ? blockPos : serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos);
        if (!DroneFlight.isPadFree(serverLevel, blockPos2)) {
            this.state = DroneState.DESTROYED;
            ImpactEffects.crashWreck(serverLevel, this.position, null);
            return;
        }
        this.state = DroneState.LANDED;
        this.position = Vec3.atBottomCenterOf((Vec3i)blockPos2);
        Direction direction = Direction.fromYRot((double)this.yaw);
        serverLevel.setBlock(blockPos2, (BlockState)((DroneBlock)((Object)ModBlocks.DRONE.get())).defaultBlockState().setValue((Property)DroneBlock.FACING, (Comparable)direction), 3);
        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos2);
        if (blockEntity instanceof DroneBlockEntity) {
            DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
            droneBlockEntity.setKind(this.kind);
            CargoStore.onLanded(this, droneBlockEntity);
            droneBlockEntity.setTarget(this.target);
        }
        if (QuadSpec.of(this.kind) == null) {
            serverLevel.playSound(null, blockPos2, ModSounds.touchdown(this.kind), SoundSource.NEUTRAL, 3.0f, 1.0f);
        }
        if (QuadSpec.of(this.kind) != null) {
            serverLevel.playSound(null, blockPos2, ModSounds.LAND_FPV_OFF.get(), SoundSource.NEUTRAL, 4.0f, 1.0f);
        }
    }

    public boolean beginReturn(ServerLevel serverLevel) {
        AutoPilot.ensureHome(this, serverLevel);
        if (!this.canLand()) {
            return false;
        }
        this.landingRequested = true;
        this.manual = false;
        this.input = 0;
        this.landingPad = null;
        this.state = DroneState.RTB;
        serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.NEUTRAL, 2.0f, 1.2f);
        return true;
    }

    private void tickFalling(ServerLevel serverLevel) {
        double d = Tweaks.decay(this.glideDecay);
        ++this.fallTicks;
        if (this.kind.isHeavy()) {
            // heavy UAV: slow lazy spiral and a gradual nose-down instead of a fast tumble
            this.yaw += 0.2f + Math.min((float)this.fallTicks * 0.004f, 0.3f);
            this.roll = (this.roll + FallTune.heavyRoll(this.fallTicks)) % 360.0f;
            this.pitch = DroneFlight.approach(this.pitch, 50.0f, 0.3f);
        } else {
            this.yaw += 3.0f + Math.min((float)this.fallTicks * 0.12f, 5.0f);
            this.roll = (this.roll + (FallTune.isLight(this.kind) ? FallTune.LIGHT_ROLL : Spin.step(this))) % 360.0f;
            this.pitch = DroneFlight.approach(this.pitch, 60.0f, 1.8f);
        }
        this.velocity = this.velocity.multiply(d, 0.0, d).add(0.0, Tweaks.sinkAt(this.glideK, this.fallTicks), 0.0);
        this.move(serverLevel, this.velocity);
    }

    private float turnRate() {
        return KeyboardAcro.turn(this.kind.getTurnRate());
    }

    private boolean advance(ServerLevel serverLevel, float f) {
        f = AcroQuat.smooth(this, f);
        this.velocity = this.forward().scale((double)f);
        return this.move(serverLevel, this.velocity);
    }

    /** Real flight pace: drones cover 0.75 of the distance, so fast ones do not outrun chunk loading. */
    public static final double PACE = 0.75;

    /** Small multirotors and the P1-Sun keep their original pace; every other drone uses PACE. */
    public static double paceOf(DroneKind kind) {
       return switch (kind) {
          case FPV_7, FPV_10, FPV_SCOUT, BABA_YAGA, VAMPIRE, QUEEN_HORNET, CARGO, STRIZH -> 1.0;
          default -> PACE;
       };
    }

    private boolean move(ServerLevel serverLevel, Vec3 vec3) {
        Vec3 vec32 = this.position.add(vec3.scale(paceOf(this.kind)));
        BlockHitResult blockHitResult = serverLevel.clip(new ClipContext(this.position, vec32, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null));
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            if (serverLevel.getBlockState(blockHitResult.getBlockPos()).getBlock() instanceof DroneNetBlock) {
                return this.meetNet(serverLevel, blockHitResult.getBlockPos(), blockHitResult.getLocation(), vec32);
            }
            this.position = blockHitResult.getLocation();
            if (this.state == DroneState.LANDING && vec3.y > -0.35 && this.canLand()) {
                this.touchDown(serverLevel, this.landingPad != null ? this.landingPad : this.home);
                return true;
            }
            if (AutoPilot.softTouch(this, serverLevel)) {
                return true;
            }
            if (this.state == DroneState.FALLING) {
                this.shatter(serverLevel, false);
            }
            this.detonate(serverLevel, this.position);
            return true;
        }
        this.position = vec32;
        if (this.position.y < (double)(serverLevel.getMinBuildHeight() - 8) || this.position.y > (double)(serverLevel.getMaxBuildHeight() + 256)) {
            this.detonate(serverLevel, this.position);
            return true;
        }
        return false;
    }

    private void applyManualInput() {
        float f = this.turnRate();
        if ((this.input & 2) != 0) {
            this.yaw -= f;
        }
        if ((this.input & 8) != 0) {
            this.yaw += f;
        }
        if ((this.input & 1) != 0) {
            this.pitch = Mth.clamp((float)KeyboardAcro.pitchUp(this), (float)-60.0f, (float)75.0f);
        }
        if ((this.input & 4) != 0) {
            this.pitch = Mth.clamp((float)KeyboardAcro.pitchDown(this), (float)-60.0f, (float)75.0f);
        }
        if ((this.input & 0x10) != 0) {
            this.throttle += 0.05f;
        }
        if ((this.input & 0x20) != 0) {
            this.throttle -= 0.05f;
        }
        this.throttle = Mth.clamp((float)this.throttle, (float)(this.kind.isMultirotor() ? 0.0f : 0.45f), (float)1.6f);
        if ((this.input & 5) == 0) {
            this.pitch = DroneFlight.approach(this.pitch, 0.0f, 0.8f);
        }
        this.roll = Mth.lerp((float)0.25f, (float)this.roll, (float)((this.input & 2) != 0 ? -28.0f : ((this.input & 8) != 0 ? 28.0f : 0.0f)));
    }

    private void steer(float f, float f2) {
        float f3 = Mth.degreesDifference((float)this.yaw, (float)f);
        float f4 = Mth.clamp((float)f3, (float)(-f2), (float)f2);
        this.yaw += f4;
        this.roll = Mth.lerp((float)0.2f, (float)this.roll, (float)Mth.clamp((float)(-f4 * 4.0f), (float)-45.0f, (float)45.0f));
    }

    private static float approach(float f, float f2, float f3) {
        float f4 = Mth.degreesDifference((float)f, (float)f2);
        return f + Mth.clamp((float)f4, (float)(-f3), (float)f3);
    }

    private int cruiseAltitude(ServerLevel serverLevel) {
        if (this.cruiseAltitude == 0) {
            if (this.customCruiseAlt > 0) {
                int base = this.hasTarget() ? this.target.getY() : (int)this.position.y;
                int add = this.state == DroneState.RTB && this.rthAlt > 0 ? this.rthAlt : this.customCruiseAlt;
                this.cruiseAltitude = Math.min(this.kind.getCeiling(), base + add);
                return this.cruiseAltitude;
            }
            int n = this.hasTarget() ? this.target.getY() : (int)this.position.y;
            int add = AirSystemConfig.cruiseAltitude();
            if (!this.manual && this.hasTarget()) {
                double dx = (double)this.target.getX() + 0.5 - this.position.x;
                double dz = (double)this.target.getZ() + 0.5 - this.position.z;
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist < 140.0) {
                    add = (int)Math.max(12.0, Math.min((double)add, dist * 0.35));
                }
            }
            this.cruiseAltitude = Math.min(this.kind.getCeiling(), n + add);
        }
        return this.cruiseAltitude;
    }

    public void setCruiseAltitude(int n) {
        this.cruiseAltitude = n;
    }

    private void emitEngineSound(ServerLevel serverLevel) {
        if (ModSounds.camera(this.kind) != null) {
            return;
        }
        if (this.age % 200 != 0) {
            return;
        }
        if (this.chute) {
            return;
        }
        serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, ModSounds.engine(this.kind), SoundSource.NEUTRAL, 3.0f, 1.0f);
    }

    public HitZone classifyHit(Vec3 vec3) {
        Vec3 vec32 = vec3.subtract(this.position);
        float f = (float)Math.toRadians(-this.yaw);
        double d = Math.cos(f);
        double d2 = Math.sin(f);
        double d3 = vec32.x * d - vec32.z * d2;
        double d4 = vec32.x * d2 + vec32.z * d;
        double d5 = (double)this.kind.getLength() * 0.5;
        double d6 = (double)this.kind.getWingspan() * 0.5;
        if (Math.abs(d4) > d5 * 1.35 || Math.abs(d3) > d6 * 1.35) {
            return HitZone.GRAZE;
        }
        if (d4 < -d5 * 0.35) {
            return HitZone.ENGINE;
        }
        if (Math.abs(d3) > d6 * 0.35) {
            return HitZone.WING;
        }
        return HitZone.CORE;
    }

    public boolean hit(ServerLevel serverLevel, Vec3 vec3, boolean bl, @Nullable Entity entity) {
        float f;
        block16: {
            block17: {
                block18: {
                    if (this.state.isFinished()) {
                        return false;
                    }
                    HitZone hitZone = this.classifyHit(vec3);
                    if (hitZone == HitZone.GRAZE && !bl) {
                        return false;
                    }
                    ImpactEffects.hitSparks(serverLevel, vec3);
                    switch (hitZone) {
                        default: {
                            throw new IllegalStateException();
                        }
                        case CORE: {
                            float f2 = AirSystemConfig.engineFailureChance();
                            break;
                        }
                        case ENGINE: {
                            float f2 = AirSystemConfig.engineFailureChance() * 2.0f;
                            break;
                        }
                        case WING: {
                            float f2 = AirSystemConfig.engineFailureChance() * 0.4f;
                            break;
                        }
                        case GRAZE: {
                            float f2 = 0.0f;
                        }
                    }
                    f = 0.0f;
                    switch (hitZone) {
                        default: 
                    }
                    if (++this.coreHits < this.kind.getCoreHits()) break block16;
                    if (this.kind.isMultirotor()) break block17;
                    if (this.engineDead) break block18;
                    if (!this.state.isAirborne()) break block17;
                    this.failEngine(serverLevel, entity);
                }
                return true;
            }
            this.shatter(serverLevel, true);
            this.detonate(serverLevel, this.position);
            return true;
        }
        if (!this.engineDead && this.state.isAirborne() && serverLevel.random.nextFloat() < f) {
            this.failEngine(serverLevel, entity);
        } else if (this.wingHits >= 4 && this.state.isAirborne() && serverLevel.random.nextFloat() < 0.5f) {
            this.failEngine(serverLevel, entity);
        }
        return true;
    }

    public void failEngine(ServerLevel serverLevel, @Nullable Entity entity) {
        if (this.engineDead) {
            return;
        }
        this.engineDead = true;
        this.manual = false;
        this.state = DroneState.FALLING;
        this.fallTicks = 0;
        this.glideDecay = Tweaks.glideDecay(this.velocity.x, this.velocity.z);
        this.glideK = FallTune.sinkMul(this.kind) * Tweaks.sinkK(this.position.y - DroneFlight.terrainUnder(serverLevel, new Vec3(this.position.x + Tweaks.aheadX(this.velocity.x, this.velocity.z), this.position.y, this.position.z + Tweaks.aheadZ(this.velocity.x, this.velocity.z))), this.velocity.x, this.velocity.z);
        serverLevel.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.ENGINE_FAILURE.get(), SoundSource.NEUTRAL, 5.0f, 1.0f);
    }

    private void shatter(ServerLevel serverLevel, boolean bl) {
        DebrisPayload debrisPayload = new DebrisPayload(this.kind.ordinal(), this.position.x, this.position.y, this.position.z, new Vector3f((float)this.velocity.x, (float)this.velocity.y, (float)this.velocity.z), bl);
        double d = AirSystemConfig.syncRange() * AirSystemConfig.syncRange();
        for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (!(serverPlayer.position().distanceToSqr(this.position) <= d)) continue;
            ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, debrisPayload);
        }
    }

    public void detonate(ServerLevel serverLevel, Vec3 vec3) {
        if (this.state.isFinished()) {
            return;
        }
        this.state = DroneState.DESTROYED;
        if (this.kind.hasWarhead() && this.fit.warhead()) {
            ImpactEffects.detonateWarhead(serverLevel, vec3, this.kind.getWarheadPower(), this.kind.isIncendiary(), this.kind.getWindowBreakRadius(), null);
        } else {
            ImpactEffects.crashWreck(serverLevel, vec3, null);
        }
    }

    @Nullable
    public Munition releaseMunition(int n) {
        if (!(this.kind.getRole() == DroneKind.Role.STRIKE || this.kind == DroneKind.BABA_YAGA) || this.munitions <= 0 || !this.state.isAirborne()) {
            return null;
        }
        --this.munitions;
        Vec3 vec3 = this.hasTarget() ? Vec3.atCenterOf((Vec3i)this.target) : null;
        return new Munition(n, this.position.subtract(0.0, 0.6, 0.0), this.velocity.scale(0.9), this.yaw, this.pitch, vec3);
    }

    public boolean isOperator(ServerPlayer serverPlayer) {
        return this.operator == null || this.operator.equals(serverPlayer.getUUID()) || serverPlayer.hasPermissions(2);
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putUUID("Id", this.id);
        compoundTag.putString("Kind", this.kind.getId());
        compoundTag.putDouble("X", this.position.x);
        compoundTag.putDouble("Y", this.position.y);
        compoundTag.putDouble("Z", this.position.z);
        compoundTag.putDouble("VX", this.velocity.x);
        compoundTag.putDouble("VY", this.velocity.y);
        compoundTag.putDouble("VZ", this.velocity.z);
        compoundTag.putFloat("Yaw", this.yaw);
        compoundTag.putFloat("Pitch", this.pitch);
        compoundTag.putFloat("Roll", this.roll);
        compoundTag.putInt("State", this.state.ordinal());
        compoundTag.putInt("TargetX", this.target.getX());
        compoundTag.putInt("TargetY", this.target.getY());
        compoundTag.putInt("TargetZ", this.target.getZ());
        compoundTag.putInt("CruiseAltitude", this.cruiseAltitude);
        compoundTag.putInt("Fuel", this.fuel);
        compoundTag.putInt("CoreHits", this.coreHits);
        compoundTag.putInt("WingHits", this.wingHits);
        compoundTag.putBoolean("EngineDead", this.engineDead);
        compoundTag.putBoolean("Manual", this.manual);
        compoundTag.putFloat("Throttle", this.throttle);
        compoundTag.putInt("Munitions", this.munitions);
        compoundTag.put("Fit", this.fit.toTag());
        compoundTag.putInt("HomeX", this.home.getX());
        compoundTag.putInt("HomeY", this.home.getY());
        compoundTag.putInt("HomeZ", this.home.getZ());
        compoundTag.putBoolean("LandingRequested", this.landingRequested);
        compoundTag.putBoolean("Chute", this.chute);
        if (this.landingPad != null) {
            compoundTag.putInt("PadX", this.landingPad.getX());
            compoundTag.putInt("PadY", this.landingPad.getY());
            compoundTag.putInt("PadZ", this.landingPad.getZ());
        }
        if (this.operator != null) {
            compoundTag.putUUID("Operator", this.operator);
        }
        if (this.leader != null) {
            compoundTag.putUUID("Leader", this.leader);
            compoundTag.putInt("Slot", this.slot);
        }
        compoundTag.putInt("WpIdx", this.waypointIndex);
        compoundTag.putInt("Task", this.task);
        compoundTag.putInt("DropIdx", this.droppedIndex);
        compoundTag.putInt("RouteMode", this.routeMode);
        compoundTag.putInt("FsMode", this.failsafeMode);
        compoundTag.putInt("CustomAlt", this.customCruiseAlt);
        compoundTag.putFloat("SpdMult", this.speedMult);
        compoundTag.putFloat("OrbitR", this.orbitRadius);
        compoundTag.putInt("RthAlt", this.rthAlt);
        if (!this.waypoints.isEmpty()) {
            net.minecraft.nbt.ListTag wpList = new net.minecraft.nbt.ListTag();
            for (BlockPos wp : this.waypoints) {
                CompoundTag wt = new CompoundTag();
                wt.putInt("x", wp.getX());
                wt.putInt("y", wp.getY());
                wt.putInt("z", wp.getZ());
                wpList.add(wt);
            }
            compoundTag.put("Waypoints", wpList);
        }
        return compoundTag;
    }

    public static DroneFlight load(CompoundTag compoundTag, int n) {
        DroneFlight droneFlight = new DroneFlight(compoundTag.hasUUID("Id") ? compoundTag.getUUID("Id") : UUID.randomUUID(), n, DroneKind.byId(compoundTag.getString("Kind")), new Vec3(compoundTag.getDouble("X"), compoundTag.getDouble("Y"), compoundTag.getDouble("Z")), compoundTag.getFloat("Yaw"));
        droneFlight.velocity = new Vec3(compoundTag.getDouble("VX"), compoundTag.getDouble("VY"), compoundTag.getDouble("VZ"));
        droneFlight.pitch = compoundTag.getFloat("Pitch");
        droneFlight.roll = compoundTag.getFloat("Roll");
        droneFlight.state = DroneState.byOrdinal(compoundTag.getInt("State"));
        droneFlight.target = new BlockPos(compoundTag.getInt("TargetX"), compoundTag.getInt("TargetY"), compoundTag.getInt("TargetZ"));
        droneFlight.cruiseAltitude = compoundTag.getInt("CruiseAltitude");
        droneFlight.fuel = compoundTag.getInt("Fuel");
        droneFlight.coreHits = compoundTag.getInt("CoreHits");
        droneFlight.wingHits = compoundTag.getInt("WingHits");
        droneFlight.engineDead = compoundTag.getBoolean("EngineDead");
        droneFlight.manual = compoundTag.getBoolean("Manual");
        droneFlight.throttle = compoundTag.contains("Throttle") ? compoundTag.getFloat("Throttle") : 1.0f;
        droneFlight.munitions = compoundTag.contains("Munitions") ? compoundTag.getInt("Munitions") : droneFlight.kind.getMunitions();
        droneFlight.fit = compoundTag.contains("Fit") ? DroneFit.fromTag(compoundTag.getCompound("Fit")) : DroneFit.complete(droneFlight.kind);
        droneFlight.home = new BlockPos(compoundTag.getInt("HomeX"), compoundTag.getInt("HomeY"), compoundTag.getInt("HomeZ"));
        droneFlight.landingRequested = compoundTag.getBoolean("LandingRequested");
        droneFlight.chute = compoundTag.getBoolean("Chute");
        if (compoundTag.contains("PadX")) {
            droneFlight.landingPad = new BlockPos(compoundTag.getInt("PadX"), compoundTag.getInt("PadY"), compoundTag.getInt("PadZ"));
        }
        if (compoundTag.hasUUID("Operator")) {
            droneFlight.operator = compoundTag.getUUID("Operator");
        }
        if (compoundTag.hasUUID("Leader")) {
            droneFlight.leader = compoundTag.getUUID("Leader");
            droneFlight.slot = compoundTag.getInt("Slot");
        }
        droneFlight.waypointIndex = compoundTag.getInt("WpIdx");
        droneFlight.task = compoundTag.getInt("Task");
        droneFlight.droppedIndex = compoundTag.contains("DropIdx") ? compoundTag.getInt("DropIdx") : -1;
        droneFlight.routeMode = compoundTag.getInt("RouteMode");
        droneFlight.failsafeMode = compoundTag.getInt("FsMode");
        droneFlight.customCruiseAlt = compoundTag.getInt("CustomAlt");
        if (compoundTag.contains("SpdMult")) droneFlight.speedMult = compoundTag.getFloat("SpdMult");
        if (compoundTag.contains("OrbitR")) droneFlight.orbitRadius = compoundTag.getFloat("OrbitR");
        droneFlight.rthAlt = compoundTag.getInt("RthAlt");
        if (compoundTag.contains("Waypoints", net.minecraft.nbt.Tag.TAG_LIST)) {
            net.minecraft.nbt.ListTag wpList = compoundTag.getList("Waypoints", net.minecraft.nbt.Tag.TAG_COMPOUND);
            for (int i = 0; i < wpList.size(); i++) {
                CompoundTag wt = wpList.getCompound(i);
                droneFlight.waypoints.add(new BlockPos(wt.getInt("x"), wt.getInt("y"), wt.getInt("z")));
            }
        }
        return droneFlight;
    }

    public void blowUpRaw(ServerLevel serverLevel) {
        this.shatter(serverLevel, true);
        this.detonate(serverLevel, this.position);
    }

    public boolean spend() {
        if (this.munitions > 0) {
            --this.munitions;
            return true;
        }
        return false;
    }
}

