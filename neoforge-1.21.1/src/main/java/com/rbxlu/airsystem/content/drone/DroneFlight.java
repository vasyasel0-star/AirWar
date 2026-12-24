/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import com.stxmods.airwar.content.drone.CargoStore;
import com.stxmods.airwar.content.drone.DroneFit;
import com.stxmods.airwar.content.drone.QuadSpec;

import com.stxmods.airwar.client.Spin;
import com.rbxlu.airsystem.content.net.DroneNetBlock;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.util.AcroQuat;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.AutoPilot;
import com.stxmods.airwar.util.AcroNet;
import com.stxmods.airwar.util.FlightAssist;
import com.rbxlu.airsystem.util.ImpactEffects;
import com.stxmods.airwar.util.KeyboardAcro;
import com.stxmods.airwar.util.Lift;
import com.stxmods.airwar.util.FallTune;
import com.stxmods.airwar.util.Tweaks;
import com.stxmods.airwar.util.WAssist;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;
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
   private static final float NET_STOPS_SPAN = 2.4F;
   private static final float STALL_THROTTLE = 0.45F;
   private DroneState state = DroneState.LAUNCH;
   private BlockPos target = BlockPos.ZERO;
   private int cruiseAltitude;
   private int fuel;
   private int coreHits;
   private int wingHits;
   private boolean engineDead;
   private boolean manual;
   public int input;
   public float throttle = 1.0F;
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
   private float speedMult = 1.0F;
   private float orbitRadius = 26.0F;
   private int rthAlt;
   public float pitchRate;
   public float rollRate;
   public float yawRate;
   public float thrust;
   private double glideDecay;
   private double glideK;

   public DroneFlight(UUID var1, int var2, DroneKind var3, Vec3 var4, float var5) {
      this.id = var1;
      this.netId = var2;
      this.kind = var3;
      this.position = var4;
      this.yaw = var5;
      this.fuel = AirSystemConfig.droneFlightTicks();
      this.munitions = var3.getMunitions();
      this.fit = DroneFit.complete(var3);
      CargoStore.onFlightCreated(this);
   }

   public DroneFit fit() {
      return this.fit;
   }

   public void setFit(DroneFit var1) {
      this.fit = var1;
      this.fuel = var1.fuel();
      if (!var1.guidance()) {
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
      return !BlockPos.ZERO.equals(this.target);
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

   public void setOperator(@Nullable UUID var1) {
      this.operator = var1;
   }

   public void setManual(boolean var1) {
      QuadSpec var2 = QuadSpec.of(this.kind);
      if (var1 && !this.manual && var2 != null) {
         float var3 = this.state == DroneState.LAUNCH && this.age < 2 ? 0.0F : var2.hoverThrottle();
         this.throttle = var3;
         this.thrust = var3;
         this.pitchRate = 0.0F;
         this.rollRate = 0.0F;
         this.yawRate = 0.0F;
      }

      this.manual = var1;
      this.input = 0;
   }

   @Nullable
   public UUID leader() {
      return this.leader;
   }

   public void follow(@Nullable UUID var1, int var2) {
      this.leader = var1;
      this.slot = var2;
      if (var1 != null) {
         this.manual = false;
         this.input = 0;
         if (this.state == DroneState.ORBIT || this.state == DroneState.DIVE) {
            this.state = DroneState.CRUISE;
         }
      }
   }

   public void setInput(int var1) {
      AcroQuat.queue(this, var1);
      this.input = var1;
   }

   public void setTarget(BlockPos var1) {
      this.target = var1;
      this.cruiseAltitude = 0;
   }

   public void setState(DroneState var1) {
      this.state = var1;
   }

   public BlockPos home() {
      return this.home;
   }

   public void setHome(BlockPos var1) {
      this.home = var1;
   }

   public boolean hasHome() {
      return !BlockPos.ZERO.equals(this.home);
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
      double var1 = (double)Math.max(this.kind.getLength(), this.kind.getWingspan()) * 0.36;
      double var3 = Math.max(0.4, (double)this.kind.getLength() * 0.14);
      return new AABB(
         this.position.x - var1, this.position.y - var3, this.position.z - var1, this.position.x + var1, this.position.y + var3, this.position.z + var1
      );
   }

   public Vec3 forward() {
      float var1 = (float)Math.toRadians((double)this.yaw);
      float var2 = (float)Math.toRadians((double)this.pitch);
      double var3 = Math.cos((double)var2);
      return new Vec3(-Math.sin((double)var1) * var3, -Math.sin((double)var2), Math.cos((double)var1) * var3);
   }

   public boolean tick(ServerLevel var1, DroneFlightManager var2) {
      this.age++;
      if (this.leader != null && (!this.state.isControllable() || this.state.isRecovering())) {
         this.leader = null;
      }

      DroneFlight var3 = this.leader != null ? var2.byId(this.leader) : null;
      if (this.leader != null && (var3 == null || !var3.isAlive() || !var3.state.isAirborne() || var3.state == DroneState.FALLING || var3.state.isRecovering())
         )
       {
         this.loseLeader(var1);
      }

      if (this.leader != null && var3 != null) {
         this.tickFollow(var1, var3);
      } else if (this.flownLikeAQuad()) {
         this.tickQuad(var1);
      } else {
         switch (this.state) {
            case LAUNCH:
               this.tickLaunch(var1);
               break;
            case CRUISE:
               this.tickCruise(var1);
               break;
            case ORBIT:
               this.tickOrbit(var1);
               break;
            case DIVE:
               this.tickDive(var1);
               break;
            case RTB:
               this.tickReturn(var1);
               break;
            case LANDING:
               this.tickLanding(var1);
               break;
            case FALLING:
               this.tickFalling(var1);
         }
      }

      this.checkSignal(var1);


      if (this.state.isControllable()) {
         if (paceOf(this.kind) == 1.0 || this.age % 4 != 0) {
            this.fuel--;
         }
         if (this.fuel <= 0 && !this.state.isRecovering()) {
            if (this.canLand()) {
               this.beginReturn(var1);
            } else {
               this.failEngine(var1, null);
            }
         } else if (this.fuel > 0 && !this.state.isRecovering() && (this.landingRequested || this.needsReturn())) {
            this.beginReturn(var1);
         }
      }

      if (this.age % 40 == 0 && this.state.isAirborne()) {
         this.emitEngineSound(var1);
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
      this.speedMult = Math.max(0.5F, Math.min(1.3F, spdPct / 100.0F));
      this.orbitRadius = Math.max(16.0F, Math.min(80.0F, (float)orbitR));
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
      if (this.kind.canRecover() && this.hasHome() && !this.engineDead) {
         double var1 = Math.sqrt(this.home.distToCenterSqr(this.position));
         int var3 = (int)(var1 / Math.max(0.2, (double)(this.kind.getCruiseSpeed() * this.speedMult))) + 220;
         return this.fuel <= var3;
      } else {
         return false;
      }
   }

   private void tickLaunch(ServerLevel var1) {
      switch (this.kind.getLaunch()) {
         case VERTICAL:
            this.pitch = approach(this.pitch, 0.0F, 3.0F);
            this.roll = Mth.lerp(0.3F, this.roll, 0.0F);
            this.velocity = new Vec3(0.0, Math.min(0.3, 0.04 + (double)this.age * 0.01), 0.0);
            if (this.move(var1, this.velocity)) {
               return;
            }
            break;
         case RUNWAY:
            if (this.age <= 40 && Math.abs(terrainUnder(var1, this.position) + 0.45 - this.position.y) <= 1.0 && !this.runwayBlocked(var1)) {
               this.pitch = approach(this.pitch, 0.0F, 2.0F);
               this.position = new Vec3(this.position.x, terrainUnder(var1, this.position) + 0.45, this.position.z);
               float var5 = this.kind.getCruiseSpeed() * 0.7F * (float)this.age / 40.0F;
               double var3 = Math.toRadians((double)this.yaw);
               this.velocity = new Vec3(-Math.sin(var3) * (double)var5, 0.0, Math.cos(var3) * (double)var5);
               this.move(var1, this.velocity);
               return;
            }

            this.pitch = approach(this.pitch, -12.0F, 1.5F);
            this.advance(var1, this.kind.getCruiseSpeed() * 0.8F * this.throttle);
            break;
         case ROCKET:
            boolean var2 = this.age < 42;
            this.pitch = approach(this.pitch, var2 ? -28.0F : -12.0F, 3.0F);
            this.advance(var1, this.kind.getCruiseSpeed() * (var2 ? 1.5F : 0.9F) * this.throttle);
            break;
         case CATAPULT:
            this.pitch = approach(this.pitch, -16.0F, 2.0F);
            this.advance(var1, this.kind.getCruiseSpeed() * 0.85F * this.throttle);
      }

      if (!this.manual && this.hasTarget()) {
         boolean canSteer = this.kind.getLaunch() == DroneKind.Launch.CATAPULT && this.age >= 8
                 || this.kind.getLaunch() == DroneKind.Launch.ROCKET && this.age >= 12
                 || this.kind.getLaunch() == DroneKind.Launch.RUNWAY && this.age > 40;
         if (canSteer) {
            double dx = (double)this.target.getX() + 0.5 - this.position.x;
            double dz = (double)this.target.getZ() + 0.5 - this.position.z;
            double d3 = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float yawErr = Math.abs(Mth.degreesDifference(this.yaw, targetYaw));
            this.steer(targetYaw, this.turnRate() * (d3 < 90.0 ? 2.0F : 1.3F));
            double d5 = this.position.y - (double)this.target.getY();
            if (this.kind.getRole() == DroneKind.Role.KAMIKAZE && this.task == 0 && this.lastWaypoint() && this.age >= 16 && d5 >= 8.0 && d3 < d5 * 1.8 + 14.0 && yawErr < 55.0F) {
               this.state = DroneState.DIVE;
               var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.DRONE_DIVE.get(), SoundSource.NEUTRAL, 6.0F, 1.0F);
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
         || this.position.y >= (double)(this.cruiseAltitude(var1) - 2) && (this.kind.getLaunch() != DroneKind.Launch.RUNWAY || this.age >= 60) || this.manual && this.age >= 50) {
         this.state = DroneState.CRUISE;
      }
   }

   private void tickCruise(ServerLevel var1) {
      if (this.manual) {
         this.applyManualInput();
         if (!this.kind.isMultirotor() && this.throttle <= 0.45009997F) {
            this.position = this.position.subtract(0.0, 0.12, 0.0);
         }

         this.advance(var1, this.kind.getCruiseSpeed() * this.throttle);
      } else if (!this.hasTarget()) {
         this.pitch = approach(this.pitch, 0.0F, 1.0F);
         this.advance(var1, this.kind.getCruiseSpeed() * this.throttle);
      } else {
         double var2 = (double)this.target.getX() + 0.5 - this.position.x;
         double var4 = (double)this.target.getZ() + 0.5 - this.position.z;
         double var6 = Math.sqrt(var2 * var2 + var4 * var4);
         float targetYaw = (float)(Mth.atan2(var4, var2) * (180.0 / Math.PI)) - 90.0F;
         float yawErr = Math.abs(Mth.degreesDifference(this.yaw, targetYaw));
         float turnBoost = (var6 < 90.0 && yawErr > 30.0F) ? 2.2F : 1.0F;
         float speedScale = (var6 < 90.0 && yawErr > 45.0F) ? 0.72F : 1.0F;
         this.steer(targetYaw, this.turnRate() * turnBoost);
         double var8 = (double)this.cruiseAltitude(var1) - this.position.y;
         this.pitch = approach(this.pitch, (float)Mth.clamp(-var8 * 1.4, -25.0, 20.0), 1.5F);
         float speed = this.kind.getCruiseSpeed() * this.throttle * this.speedMult;
      // a route point is passed by flying near it, also while climbing or going around an obstacle
      if (!this.lastWaypoint() && this.task != 1
            && var6 < Math.max(Math.max(24.0, this.orbitRadius * 0.9), speed / Math.max(0.01, Math.toRadians(this.turnRate())) * 1.5)) {
         this.advanceWaypoint(var1);
         this.advance(var1, speed);
         return;
      }
      if (this.avoidObstacle(var1, speed, var6)) {
         return;
      }
      double turnRadius = speed / Math.max(0.01, Math.toRadians(this.turnRate()));
      if (var6 < Math.max(20.0, turnRadius * 2.0) && yawErr > 45.0F) {
         speedScale = 0.45F;
      }
      this.advance(var1, speed * speedScale);
         double var10 = this.position.y - (double)this.target.getY();
         boolean isLastWp = this.lastWaypoint();
         double wpReach = Math.max(22.0, (double)this.orbitRadius * 0.9);
         if (!this.target.equals(this.trackedPoint)) {
            this.trackedPoint = this.target;
            this.closest = var6;
            this.nearTicks = 0;
         }
         this.closest = Math.min(this.closest, var6);
         if (var6 < turnRadius * 2.0 + 30.0) {
            this.nearTicks++;
         }
         boolean circling = this.nearTicks > (int)((turnRadius * 2.0 + 30.0) / Math.max(0.1F, speed * (float)paceOf(this.kind)) + 180.0F / Math.max(0.5F, this.turnRate())) + 20;
         boolean passed = circling || this.closest < Math.max(wpReach, turnRadius * 2.0 + 10.0) && var6 > this.closest + 6.0;
         if (!this.waypoints.isEmpty() && this.task == 1) {
            // Drop run: get close to the point (or just past it), release once, move on; go home after the last one.
            if (var6 < 10.0 || circling || this.closest < 30.0 && var6 > this.closest + 3.0) {
               this.dropAtWaypoint(var1);
               if (!isLastWp) {
                  this.advanceWaypoint(var1);
               } else if (!this.beginReturn(var1)) {
                  this.commandOrbitHere();
               }
            }
            return;
         }
         if (!isLastWp) {
            if (var6 < wpReach || passed) {
               this.advanceWaypoint(var1);
            }
            return;
         }
         if (!this.waypoints.isEmpty() && this.routeMode != 0 && var6 < wpReach && this.kind.getRole() != DroneKind.Role.KAMIKAZE) {
            this.advanceWaypoint(var1);
            return;
         }
         boolean var12 = this.kind.getRole() == DroneKind.Role.KAMIKAZE && this.hasTarget();
         if (var12 && (circling || var6 < var10 * 1.8 + 12.0 && (yawErr < 65.0F || var6 < 10.0))) {
            this.state = DroneState.DIVE;
            var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.DRONE_DIVE.get(), SoundSource.NEUTRAL, 6.0F, 1.0F);
         } else if (!var12 && this.hasTarget() && var6 < Math.max(30.0, (double)this.orbitRadius + 4.0)) {
            this.state = DroneState.ORBIT;
         }
      }
   }

   private void tickFollow(ServerLevel var1, DroneFlight var2) {
      Vec3 var3 = var2.velocity.add(this.station(var2).subtract(this.position).scale(0.08));
      double var4 = Mth.clamp(var3.length(), (double)this.kind.getCruiseSpeed() * 0.4, (double)this.kind.getCruiseSpeed() * 1.7);
      double var6 = Math.sqrt(var3.x * var3.x + var3.z * var3.z);
      if (var3.lengthSqr() > 1.0E-4) {
         this.steer((float)Math.toDegrees(Math.atan2(-var3.x, var3.z)), this.turnRate() * 2.0F);
         this.pitch = approach(this.pitch, (float)Mth.clamp(-Math.toDegrees(Math.atan2(var3.y, var6)), -60.0, 75.0), 4.0F);
      }

      this.throttle = var2.throttle;
      if (this.state == DroneState.LAUNCH) {
         this.state = DroneState.CRUISE;
      }

      this.advance(var1, (float)var4);
   }

   private boolean flownLikeAQuad() {
      return this.manual
         && !this.engineDead
         && QuadSpec.of(this.kind) != null
         && (this.state == DroneState.LAUNCH || this.state == DroneState.CRUISE || this.state == DroneState.ORBIT || this.state == DroneState.DIVE);
   }

   private void tickQuad(ServerLevel var1) {
      if (!CargoStore.groundCheck(this, var1)) {
         com.stxmods.airwar.util.SoftLand.observe(this, var1);
        AcroQuat.pop(this);
        QuadSpec var2 = QuadSpec.of(this.kind);
         this.state = DroneState.CRUISE;
         int var3 = (this.input & 1) != 0 ? 1 : ((this.input & 4) != 0 ? -1 : 0);
         int var4 = (this.input & 8) != 0 ? 1 : ((this.input & 2) != 0 ? -1 : 0);
         int var5 = (this.input & 128) != 0 ? 1 : ((this.input & 64) != 0 ? -1 : 0);
         float var6;
         float var7;
         if ((this.input & 256) != 0) {
            var6 = Mth.clamp(Mth.degreesDifference(this.pitch, (float)var3 * 35.0F) * 0.3F, -var2.rate(), var2.rate());
            var7 = Mth.clamp(Mth.degreesDifference(this.roll, (float)var4 * 35.0F) * 0.3F, -var2.rate(), var2.rate());
         } else {
            var6 = (float)var3 * var2.rate() * KeyboardAcro.k(this);
            var7 = (float)var4 * var2.rate() * KeyboardAcro.k(this);
         }

         if ((this.input & ~(this.input >>> 1) & 1073741824) != 0) {
            var6 = (float)((this.input >> 10 & 0xFF) - 128) / 127.0F * var2.rate();
         }

         float var40 = (float)var5 * KeyboardAcro.k(this);
         if ((this.input & ~(this.input >>> 1) & 1073741824) != 0) {
            var7 = (float)((this.input >> 18 & 0xFF) - 128) / 127.0F * var2.rate();
            var40 *= (float)(this.input >> 26 & 15) / 15.0F;
         }

         this.pitchRate = this.pitchRate + (var6 - this.pitchRate) * 1.0F;
         this.rollRate = this.rollRate + (var7 - this.rollRate) * 1.0F;
         this.yawRate = this.yawRate + (var40 * var2.yawRate() - this.yawRate) * 1.0F;
         Quaternionf var8 = AcroQuat.step(this);
         new Vector3f();
         if ((this.input & 16) != 0) {
            this.throttle += 0.22F;
         }

         if ((this.input & 32) != 0) {
            this.throttle -= 0.06F;
         }

         this.throttle = Mth.clamp(this.throttle, 0.0F, 1.0F);
         boolean acroUp = AcroNet.up(this);
         boolean spaceHeld = (this.input & 0x10) != 0 || acroUp;
         int liftInput = spaceHeld ? this.input | 16 : this.input;
         double spaceScale = Lift.spaceScale(var1, this.position);
         this.thrust += (this.throttle - this.thrust) * (spaceHeld ? 0.6f : 0.3f);
         Vector3f var10 = var8.transform(new Vector3f(0.0F, 1.0F, 0.0F));
         double var11 = (double)(this.thrust * var2.thrustToWeight()) * 0.024525;
         if (spaceHeld && !var2.selfLevel()) {
            // SPACE thrust: x1.5 in normal flight, full AcroNet.BOOST near the ground
            var11 *= 1.5 + (AcroNet.BOOST - 1.5) * spaceScale;
         }
         var11 *= Lift.thrustScale();
         double var13 = (double)this.kind.getCruiseSpeed() * 1.3;
         double var15 = (double)var2.thrustToWeight() * 0.024525 / (var13 * var13) * Lift.dragScale();
         this.velocity = this.velocity
            .add(
               (double)var10.x * var11,
               (double)var10.y * var11 + Lift.extra(var11, var10.y, liftInput) * spaceScale - 0.024525 * Lift.gravityScale(),
               (double)var10.z * var11
            )
            .subtract(this.velocity.scale(var15 * this.velocity.length()));
         double var45 = this.velocity.y;
         WAssist.assist(this, var8, var2.thrustToWeight());
         this.velocity = Lift.fixVy(this.velocity, var45, liftInput, spaceScale);
         AcroQuat.vehicleHit(this, var1);
         FlightAssist.apply(this, var1);
         if (this.velocity.length() >= 0.625) {
            this.move(var1, this.velocity);
         } else {
            Vec3 var17 = this.position.add(this.velocity.scale(paceOf(this.kind)));
            BlockHitResult var18 = var1.clip(new ClipContext(this.position, var17, Block.COLLIDER, Fluid.NONE, CollisionContext.empty()));
            if (var18.getType() == Type.MISS) {
               this.position = var17;
            } else {
               this.position = var18.getLocation().add(Vec3.atLowerCornerOf(var18.getDirection().getNormal()).scale(0.05));
               Vec3 impact = this.velocity;
               this.velocity = Vec3.ZERO;
               if (var18.getDirection() == Direction.UP) {
                  if (com.stxmods.airwar.util.SoftLand.tryLand(this, var1, impact)) {
                     return;
                  }
                  this.pitch = approach(this.pitch, 0.0F, 6.0F);
                  this.roll = approach(this.roll, 0.0F, 6.0F);
               }
            }
         }
      }
   }

   public Vec3 station(DroneFlight var1) {
      int var2 = (this.slot + 1) / 2;
      int var3 = this.slot % 2 == 1 ? 1 : -1;
      double var4 = Math.max(7.0, (double)Math.max(var1.kind.getWingspan(), this.kind.getWingspan()) * 2.6);
      double var6 = Math.toRadians((double)var1.yaw);
      Vec3 var8 = new Vec3(-Math.cos(var6), 0.0, -Math.sin(var6));
      return var1.position.add(var8.scale((double)(var3 * var2) * var4)).subtract(var1.forward().scale((double)var2 * var4 * 0.85));
   }

   private void loseLeader(ServerLevel var1) {
      this.leader = null;
      if (this.kind.hasWarhead() && !(this.pitch < 20.0F)) {
         BlockHitResult var2 = var1.clip(
            new ClipContext(this.position, this.position.add(this.forward().scale(200.0)), Block.COLLIDER, Fluid.NONE, CollisionContext.empty())
         );
         if (var2.getType() != Type.MISS) {
            this.setTarget(var2.getBlockPos());
            this.state = DroneState.DIVE;
         }
      }
   }

   private void tickOrbit(ServerLevel var1) {
        // circling a route point that is not the last one: fly on
        if (!this.manual && this.waypointIndex + 1 < this.waypoints.size() && this.target.equals(this.waypoints.get(this.waypointIndex))) {
            this.advanceWaypoint(var1);
            return;
        }
      if (!CargoStore.autoLand(this, var1)) {
         if (this.manual) {
            this.applyManualInput();
            this.advance(var1, this.kind.getCruiseSpeed() * this.throttle);
         } else {
            double var2 = this.position.x - ((double)this.target.getX() + 0.5);
            double var4 = this.position.z - ((double)this.target.getZ() + 0.5);
            double var6 = Math.sqrt(var2 * var2 + var4 * var4);
            double var8 = Mth.atan2(var4, var2) + (Math.PI / 2) - (var6 - (double)this.orbitRadius) * 0.02;
            this.steer((float)(var8 * (180.0 / Math.PI)) - 90.0F, this.turnRate());
            double var10 = (double)this.cruiseAltitude(var1) - this.position.y;
            this.pitch = approach(this.pitch, (float)Mth.clamp(-var10 * 1.4, -20.0, 20.0), 1.5F);
            this.advance(var1, this.kind.getCruiseSpeed() * 0.8F * this.throttle * this.speedMult);
         }
      }
   }

   private void tickDive(ServerLevel var1) {
      Vec3 var2 = Vec3.atCenterOf(this.target);
      Vec3 var3 = var2.subtract(this.position);
      if (this.manual) {
         this.applyManualInput();
      } else {
         double var4 = Math.sqrt(var3.x * var3.x + var3.z * var3.z);
         float diveTurn = var4 < 40.0 ? 9.0F : 6.0F;
         float divePitch = var4 < 40.0 ? 7.0F : 5.0F;
         this.steer((float)(Mth.atan2(var3.z, var3.x) * (180.0 / Math.PI)) - 90.0F, diveTurn);
         this.pitch = approach(this.pitch, (float)(-Mth.atan2(var3.y, var4) * (180.0 / Math.PI)), divePitch);
      }

      if (!this.advance(var1, this.kind.getCruiseSpeed() * (!this.manual && !this.waypoints.isEmpty() ? 1.6F : 1.45F * this.throttle))) {
         if (var3.lengthSqr() < 2.25) {
            this.detonate(var1, this.position);
         }
      }
   }

   private void tickReturn(ServerLevel var1) {
      BlockPos var2 = this.landingPad != null ? this.landingPad : this.home;
      double var3 = (double)var2.getX() + 0.5 - this.position.x;
      double var5 = (double)var2.getZ() + 0.5 - this.position.z;
      double var7 = Math.sqrt(var3 * var3 + var5 * var5);
      this.steer((float)(Mth.atan2(var5, var3) * (180.0 / Math.PI)) - 90.0F, this.turnRate());
      double cruiseHome = Math.min((double)this.kind.getCeiling(), (double)var2.getY() + Math.max(24, this.rthAlt));
      double var9 = var7 > Math.max(60, this.rthAlt * 3) ? cruiseHome : (double)var2.getY() + 24.0;
      double var11 = var9 - this.position.y;
      this.pitch = approach(this.pitch, (float)Mth.clamp(-var11 * 1.2, -22.0, 18.0), 1.5F);
      if (!this.avoidObstacle(var1, this.kind.getCruiseSpeed() * 0.85F * this.throttle * this.speedMult, var7)) {
         this.advance(var1, this.kind.getCruiseSpeed() * 0.85F * this.throttle * this.speedMult);
      }
      if (var7 < AutoPilot.captureRadius(this) && Math.abs(var11) < AutoPilot.captureAlt(this)) {
         this.landingPad = this.findLandingPad(var1);
         this.state = DroneState.LANDING;
         var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.NEUTRAL, 2.0F, 0.8F);
      }
   }

   private void tickLanding(ServerLevel var1) {
      BlockPos var2 = this.landingPad != null ? this.landingPad : this.home;
      double var3 = (double)var2.getX() + 0.5 - this.position.x;
      double var5 = (double)var2.getZ() + 0.5 - this.position.z;
      double var7 = Math.sqrt(var3 * var3 + var5 * var5);
      double var9 = this.position.y - ((double)var2.getY() + 0.6);
      boolean var11 = this.kind.getRecovery() == DroneKind.Recovery.PARACHUTE;
      if (!var11 || !this.chute && !(var7 < 8.0)) {
         if (var7 > AutoPilot.landRadius(this)) {
            this.steer((float)(Mth.atan2(var5, var3) * (180.0 / Math.PI)) - 90.0F, this.turnRate() * 1.4F);
            float var16 = var11 ? 0.0F : (float)Mth.clamp(Math.toDegrees(Math.atan2(var9, Math.max(2.5, var7))), 0.0, 26.0);
            double var13 = this.position.y - terrainUnder(var1, this.position) - 4.0;
            if (var13 < 0.0 && var7 > 8.0) {
               var16 = Math.min(var16, -6.0F);
            }

            this.pitch = approach(this.pitch, var16, 3.0F);
            this.roll = Mth.lerp(0.25F, this.roll, 0.0F);
            this.advance(var1, this.kind.getApproachSpeed());
         } else if (this.kind.isMultirotor()) {
            this.pitch = approach(this.pitch, 0.0F, 4.0F);
            this.roll = Mth.lerp(0.3F, this.roll, 0.0F);
            Vec3 var15 = new Vec3(var3 * 0.18, -Math.min(0.28, Math.max(0.08, var9 * 0.35)), var5 * 0.18);
            this.velocity = var15;
            if (!this.move(var1, var15)) {
               if (this.position.y - ((double)var2.getY() + 0.6) <= 0.35) {
                  this.touchDown(var1, var2);
               }
            }
         } else if (var9 <= 0.6) {
            this.touchDown(var1, var2);
         } else {
            this.pitch = approach(this.pitch, var9 > 1.5 ? 6.0F : -1.0F, 4.0F);
            this.roll = Mth.lerp(0.3F, this.roll, 0.0F);
            double var12 = Math.min(0.22, Math.max(0.07, var9 * 0.3));
            Vec3 var14 = this.forward().scale((double)(this.kind.getApproachSpeed() * 0.55F)).add(0.0, 0.0, 0.0);
            var14 = new Vec3(var14.x, -var12, var14.z);
            this.velocity = var14;
            this.move(var1, var14);
         }
      } else {
         this.descendUnderCanopy(var1, var2, var3, var5, var9);
      }
   }

   private boolean meetNet(ServerLevel var1, BlockPos var2, Vec3 var3, Vec3 var4) {
      if (!this.kind.isMultirotor() && !(this.kind.getWingspan() <= 2.4F)) {
         var1.destroyBlock(var2, false);
         var1.playSound(null, var2, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.6F, 0.5F);
         this.position = var4;
         return false;
      } else {
         this.position = var3;
         this.state = DroneState.DESTROYED;
         ImpactEffects.hitSparks(var1, var3);
         var1.playSound(null, var2, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.2F, 0.7F);
         return true;
      }
   }

   private boolean runwayBlocked(ServerLevel var1) {
      double var2 = Math.toRadians((double)this.yaw);
      Vec3 var4 = this.position.add(-Math.sin(var2) * 4.0, 0.6, Math.cos(var2) * 4.0);
      return var1.clip(new ClipContext(this.position.add(0.0, 0.6, 0.0), var4, Block.COLLIDER, Fluid.NONE, CollisionContext.empty())).getType() != Type.MISS
         || Math.abs(terrainUnder(var1, var4) - terrainUnder(var1, this.position)) > 1.0;
   }

   private static double terrainUnder(ServerLevel var0, Vec3 var1) {
      return (double)var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(var1.x), Mth.floor(var1.z));
   }

   private BlockPos findLandingPad(ServerLevel var1) {
      if (isPadFree(var1, this.home)) {
         return this.home;
      } else {
         for (int var2 = 1; var2 <= 3; var2++) {
            for (int var3 = -var2; var3 <= var2; var3++) {
               for (int var4 = -var2; var4 <= var2; var4++) {
                  if (Math.max(Math.abs(var3), Math.abs(var4)) == var2) {
                     BlockPos var5 = var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, this.home.offset(var3, 0, var4));
                     if (isPadFree(var1, var5)) {
                        return var5;
                     }
                  }
               }
            }
         }

         return this.home;
      }
   }

   private static boolean isPadFree(ServerLevel var0, BlockPos var1) {
      return var0.getBlockState(var1).canBeReplaced() && var0.getBlockState(var1.below()).isSolid();
   }

   private void descendUnderCanopy(ServerLevel var1, BlockPos var2, double var3, double var5, double var7) {
      if (!this.chute) {
         this.chute = true;
         this.throttle = 0.0F;
         var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.LAND_PARACHUTE.get(), SoundSource.NEUTRAL, 3.0F, 1.0F);
      }

      this.pitch = approach(this.pitch, 14.0F, 2.0F);
      this.roll = Mth.lerp(0.2F, this.roll, 0.0F);
      if (var7 <= 0.35) {
         this.touchDown(var1, var2);
      } else {
         Vec3 var9 = new Vec3(Mth.clamp(var3 * 0.05, -0.1, 0.1), -Math.min(0.22, 0.06 + var7 * 0.05), Mth.clamp(var5 * 0.05, -0.1, 0.1));
         this.velocity = var9;
         this.move(var1, var9);
      }
   }

   public void touchDown(ServerLevel var1, BlockPos var2) {
      if (!this.state.isFinished()) {
         BlockPos var3 = isPadFree(var1, var2) ? var2 : var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, var2);
         if (!isPadFree(var1, var3)) {
            this.state = DroneState.DESTROYED;
            ImpactEffects.crashWreck(var1, this.position, null);
         } else {
            this.state = DroneState.LANDED;
            this.position = Vec3.atBottomCenterOf(var3);
            Direction var4 = Direction.fromYRot((double)this.yaw);
            var1.setBlock(var3, (BlockState)((DroneBlock)ModBlocks.DRONE.get()).defaultBlockState().setValue(DroneBlock.FACING, var4), 3);
            if (var1.getBlockEntity(var3) instanceof DroneBlockEntity var5) {
               var5.setKind(this.kind);
               CargoStore.onLanded(this, var5);
               var5.setTarget(this.target);
            }

            if (QuadSpec.of(this.kind) == null) {
                var1.playSound(null, var3, ModSounds.touchdown(this.kind), SoundSource.NEUTRAL, 3.0F, 1.0F);
            }
            if (QuadSpec.of(this.kind) != null) {
                var1.playSound(null, var3, ModSounds.LAND_FPV_OFF.get(), SoundSource.NEUTRAL, 4.0f, 1.0f);
            }
         }
      }
   }

   public boolean beginReturn(ServerLevel var1) {
      AutoPilot.ensureHome(this, var1);
      if (!this.canLand()) {
         return false;
      } else {
         this.landingRequested = true;
         this.manual = false;
         this.input = 0;
         this.landingPad = null;
         this.state = DroneState.RTB;
         var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.NEUTRAL, 2.0F, 1.2F);
         return true;
      }
   }

   private void tickFalling(ServerLevel var1) {
      double var2 = Tweaks.decay(this.glideDecay);
      this.fallTicks++;
      if (this.kind.isHeavy()) {
         // heavy UAV: slow lazy spiral and a gradual nose-down instead of a fast tumble
         this.yaw = this.yaw + 0.2F + Math.min((float)this.fallTicks * 0.004F, 0.3F);
         this.roll = (this.roll + FallTune.heavyRoll(this.fallTicks)) % 360.0F;
         this.pitch = approach(this.pitch, 50.0F, 0.3F);
      } else {
         this.yaw = this.yaw + 3.0F + Math.min((float)this.fallTicks * 0.12F, 5.0F);
         this.roll = (this.roll + (FallTune.isLight(this.kind) ? FallTune.LIGHT_ROLL : Spin.step(this))) % 360.0F;
         this.pitch = approach(this.pitch, 60.0F, 1.8F);
      }
      this.velocity = this.velocity.multiply(var2, 0.0, var2).add(0.0, Tweaks.sinkAt(this.glideK, this.fallTicks), 0.0);
      this.move(var1, this.velocity);
   }

   private float turnRate() {
      return KeyboardAcro.turn(this.kind.getTurnRate());
   }

   private boolean advance(ServerLevel var1, float var2) {
      var2 = AcroQuat.smooth(this, var2);
      this.velocity = this.forward().scale((double)var2);
      return this.move(var1, this.velocity);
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

   private boolean move(ServerLevel var1, Vec3 var2) {
      Vec3 var3 = this.position.add(var2.scale(paceOf(this.kind)));
      BlockHitResult var4 = var1.clip(new ClipContext(this.position, var3, Block.COLLIDER, Fluid.NONE, CollisionContext.empty()));
      if (var4.getType() != Type.MISS) {
         if (var1.getBlockState(var4.getBlockPos()).getBlock() instanceof DroneNetBlock) {
            return this.meetNet(var1, var4.getBlockPos(), var4.getLocation(), var3);
         } else {
            this.position = var4.getLocation();
            if (this.state == DroneState.LANDING && var2.y > -0.35 && this.canLand()) {
               this.touchDown(var1, this.landingPad != null ? this.landingPad : this.home);
               return true;
            } else if (AutoPilot.softTouch(this, var1)) {
               return true;
            } else {
               if (this.state == DroneState.FALLING) {
                  this.shatter(var1, false);
               }

               this.detonate(var1, this.position);
               return true;
            }
         }
      } else {
         this.position = var3;
         if (!(this.position.y < (double)(var1.getMinBuildHeight() - 8)) && !(this.position.y > (double)(var1.getMaxBuildHeight() + 256))) {
            return false;
         } else {
            this.detonate(var1, this.position);
            return true;
         }
      }
   }

   private void applyManualInput() {
      float var1 = this.turnRate();
      if ((this.input & 2) != 0) {
         this.yaw -= var1;
      }

      if ((this.input & 8) != 0) {
         this.yaw += var1;
      }

      if ((this.input & 1) != 0) {
         this.pitch = Mth.clamp(KeyboardAcro.pitchUp(this), -60.0F, 75.0F);
      }

      if ((this.input & 4) != 0) {
         this.pitch = Mth.clamp(KeyboardAcro.pitchDown(this), -60.0F, 75.0F);
      }

      if ((this.input & 16) != 0) {
         this.throttle += 0.05F;
      }

      if ((this.input & 32) != 0) {
         this.throttle -= 0.05F;
      }

      this.throttle = Mth.clamp(this.throttle, this.kind.isMultirotor() ? 0.0F : 0.45F, 1.6F);
      if ((this.input & 5) == 0) {
         this.pitch = approach(this.pitch, 0.0F, 0.8F);
      }

      this.roll = Mth.lerp(0.25F, this.roll, (this.input & 2) != 0 ? -28.0F : ((this.input & 8) != 0 ? 28.0F : 0.0F));
   }

   private void steer(float var1, float var2) {
      float var3 = Mth.degreesDifference(this.yaw, var1);
      float var4 = Mth.clamp(var3, -var2, var2);
      this.yaw += var4;
      this.roll = Mth.lerp(0.2F, this.roll, Mth.clamp(-var4 * 4.0F, -45.0F, 45.0F));
   }

   private static float approach(float var0, float var1, float var2) {
      float var3 = Mth.degreesDifference(var0, var1);
      return var0 + Mth.clamp(var3, -var2, var2);
   }

   private int cruiseAltitude(ServerLevel var1) {
      if (this.cruiseAltitude == 0) {
         if (this.customCruiseAlt > 0) {
            int base = this.hasTarget() ? this.target.getY() : (int)this.position.y;
            int add = this.state == DroneState.RTB && this.rthAlt > 0 ? this.rthAlt : this.customCruiseAlt;
            this.cruiseAltitude = Math.min(this.kind.getCeiling(), base + add);
            return this.cruiseAltitude;
         }
         int var2 = this.hasTarget() ? this.target.getY() : (int)this.position.y;
         int add = AirSystemConfig.cruiseAltitude();
         if (!this.manual && this.hasTarget()) {
            double dx = (double)this.target.getX() + 0.5 - this.position.x;
            double dz = (double)this.target.getZ() + 0.5 - this.position.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 140.0) {
               add = (int)Math.max(12.0, Math.min((double)add, dist * 0.35));
            }
         }
         this.cruiseAltitude = Math.min(this.kind.getCeiling(), var2 + add);
      }

      return this.cruiseAltitude;
   }

   public void setCruiseAltitude(int var1) {
      this.cruiseAltitude = var1;
   }

   private void emitEngineSound(ServerLevel var1) {
      if (ModSounds.camera(this.kind) != null) {
         return;
      }
      if (this.age % 200 == 0) {
         if (!this.chute) {
            var1.playSound(null, this.position.x, this.position.y, this.position.z, ModSounds.engine(this.kind), SoundSource.NEUTRAL, 3.0F, 1.0F);
         }
      }
   }

   public HitZone classifyHit(Vec3 var1) {
      Vec3 var2 = var1.subtract(this.position);
      float var3 = (float)Math.toRadians((double)(-this.yaw));
      double var4 = Math.cos((double)var3);
      double var6 = Math.sin((double)var3);
      double var8 = var2.x * var4 - var2.z * var6;
      double var10 = var2.x * var6 + var2.z * var4;
      double var12 = (double)this.kind.getLength() * 0.5;
      double var14 = (double)this.kind.getWingspan() * 0.5;
      if (Math.abs(var10) > var12 * 1.35 || Math.abs(var8) > var14 * 1.35) {
         return HitZone.GRAZE;
      } else if (var10 < -var12 * 0.35) {
         return HitZone.ENGINE;
      } else {
         return Math.abs(var8) > var14 * 0.35 ? HitZone.WING : HitZone.CORE;
      }
   }

   public boolean hit(ServerLevel var1, Vec3 var2, boolean var3, @Nullable Entity var4) {
      if (this.state.isFinished()) {
         return false;
      } else {
         HitZone var5 = this.classifyHit(var2);
         if (var5 == HitZone.GRAZE && !var3) {
            return false;
         } else {
            ImpactEffects.hitSparks(var1, var2);
            switch (var5) {
               case CORE:
                  AirSystemConfig.engineFailureChance();
                  break;
               case ENGINE:
                  float var8 = AirSystemConfig.engineFailureChance() * 2.0F;
                  break;
               case WING:
                  float var7 = AirSystemConfig.engineFailureChance() * 0.4F;
                  break;
               case GRAZE:
                  float var10000 = 0.0F;
                  break;
               default:
                  throw new MatchException(null, null);
            }

            float var6 = 0.0F;
            switch (var5) {
               case CORE:
               case WING:
               default:
                  if (++this.coreHits >= this.kind.getCoreHits()) {
                     if (!this.kind.isMultirotor()) {
                        if (this.engineDead) {
                           return true;
                        }

                        if (this.state.isAirborne()) {
                           this.failEngine(var1, var4);
                           return true;
                        }
                     }

                     this.shatter(var1, true);
                     this.detonate(var1, this.position);
                     return true;
                  } else {
                     if (!this.engineDead && this.state.isAirborne() && var1.random.nextFloat() < var6) {
                        this.failEngine(var1, var4);
                     } else if (this.wingHits >= 4 && this.state.isAirborne() && var1.random.nextFloat() < 0.5F) {
                        this.failEngine(var1, var4);
                     }

                     return true;
                  }
            }
         }
      }
   }

   public void failEngine(ServerLevel var1, @Nullable Entity var2) {
      if (!this.engineDead) {
         this.engineDead = true;
         this.manual = false;
         this.state = DroneState.FALLING;
         this.fallTicks = 0;
         this.glideDecay = Tweaks.glideDecay(this.velocity.x, this.velocity.z);
         this.glideK = FallTune.sinkMul(this.kind) * Tweaks.sinkK(
            this.position.y
               - terrainUnder(
                  var1,
                  new Vec3(
                     this.position.x + Tweaks.aheadX(this.velocity.x, this.velocity.z),
                     this.position.y,
                     this.position.z + Tweaks.aheadZ(this.velocity.x, this.velocity.z)
                  )
               ),
            this.velocity.x,
            this.velocity.z
         );
         var1.playSound(null, this.position.x, this.position.y, this.position.z, (SoundEvent)ModSounds.ENGINE_FAILURE.get(), SoundSource.NEUTRAL, 5.0F, 1.0F);
      }
   }

   private void shatter(ServerLevel var1, boolean var2) {
      DebrisPayload var3 = new DebrisPayload(
         this.kind.ordinal(),
         this.position.x,
         this.position.y,
         this.position.z,
         new Vector3f((float)this.velocity.x, (float)this.velocity.y, (float)this.velocity.z),
         var2
      );
      double var4 = AirSystemConfig.syncRange() * AirSystemConfig.syncRange();

      for (ServerPlayer var7 : var1.players()) {
         if (var7.position().distanceToSqr(this.position) <= var4) {
            PacketDistributor.sendToPlayer(var7, var3, new CustomPacketPayload[0]);
         }
      }
   }

   public void detonate(ServerLevel var1, Vec3 var2) {
      if (!this.state.isFinished()) {
         this.state = DroneState.DESTROYED;
         if (this.kind.hasWarhead() && this.fit.warhead()) {
            ImpactEffects.detonateWarhead(var1, var2, this.kind.getWarheadPower(), this.kind.isIncendiary(), this.kind.getWindowBreakRadius(), null);
         } else {
            ImpactEffects.crashWreck(var1, var2, null);
         }
      }
   }

   @Nullable
   public Munition releaseMunition(int var1) {
      if ((this.kind.getRole() == DroneKind.Role.STRIKE || this.kind == DroneKind.BABA_YAGA) && this.munitions > 0 && this.state.isAirborne()) {
         this.munitions--;
         Vec3 var2 = this.hasTarget() ? Vec3.atCenterOf(this.target) : null;
         return new Munition(var1, this.position.subtract(0.0, 0.6, 0.0), this.velocity.scale(0.9), this.yaw, this.pitch, var2);
      } else {
         return null;
      }
   }

   public boolean isOperator(ServerPlayer var1) {
      return this.operator == null || this.operator.equals(var1.getUUID()) || var1.hasPermissions(2);
   }

   public CompoundTag save() {
      CompoundTag var1 = new CompoundTag();
      var1.putUUID("Id", this.id);
      var1.putString("Kind", this.kind.getId());
      var1.putDouble("X", this.position.x);
      var1.putDouble("Y", this.position.y);
      var1.putDouble("Z", this.position.z);
      var1.putDouble("VX", this.velocity.x);
      var1.putDouble("VY", this.velocity.y);
      var1.putDouble("VZ", this.velocity.z);
      var1.putFloat("Yaw", this.yaw);
      var1.putFloat("Pitch", this.pitch);
      var1.putFloat("Roll", this.roll);
      var1.putInt("State", this.state.ordinal());
      var1.putInt("TargetX", this.target.getX());
      var1.putInt("TargetY", this.target.getY());
      var1.putInt("TargetZ", this.target.getZ());
      var1.putInt("CruiseAltitude", this.cruiseAltitude);
      var1.putInt("Fuel", this.fuel);
      var1.putInt("CoreHits", this.coreHits);
      var1.putInt("WingHits", this.wingHits);
      var1.putBoolean("EngineDead", this.engineDead);
      var1.putBoolean("Manual", this.manual);
      var1.putFloat("Throttle", this.throttle);
      var1.putInt("Munitions", this.munitions);
      DroneFit.CODEC.encodeStart(NbtOps.INSTANCE, this.fit).result().ifPresent(var1x -> var1.put("Fit", var1x));
      var1.putInt("HomeX", this.home.getX());
      var1.putInt("HomeY", this.home.getY());
      var1.putInt("HomeZ", this.home.getZ());
      var1.putBoolean("LandingRequested", this.landingRequested);
      var1.putBoolean("Chute", this.chute);
      if (this.landingPad != null) {
         var1.putInt("PadX", this.landingPad.getX());
         var1.putInt("PadY", this.landingPad.getY());
         var1.putInt("PadZ", this.landingPad.getZ());
      }

      if (this.operator != null) {
         var1.putUUID("Operator", this.operator);
      }

      if (this.leader != null) {
         var1.putUUID("Leader", this.leader);
         var1.putInt("Slot", this.slot);
      }

      var1.putInt("WpIdx", this.waypointIndex);

      var1.putInt("Task", this.task);

      var1.putInt("DropIdx", this.droppedIndex);
      var1.putInt("RouteMode", this.routeMode);
      var1.putInt("FsMode", this.failsafeMode);
      var1.putInt("CustomAlt", this.customCruiseAlt);
      var1.putFloat("SpdMult", this.speedMult);
      var1.putFloat("OrbitR", this.orbitRadius);
      var1.putInt("RthAlt", this.rthAlt);
      if (!this.waypoints.isEmpty()) {
         net.minecraft.nbt.ListTag wpList = new net.minecraft.nbt.ListTag();
         for (BlockPos wp : this.waypoints) {
            CompoundTag wt = new CompoundTag();
            wt.putInt("x", wp.getX());
            wt.putInt("y", wp.getY());
            wt.putInt("z", wp.getZ());
            wpList.add(wt);
         }
         var1.put("Waypoints", wpList);
      }

      return var1;
   }

   public static DroneFlight load(CompoundTag var0, int var1) {
      DroneFlight var2 = new DroneFlight(
         var0.hasUUID("Id") ? var0.getUUID("Id") : UUID.randomUUID(),
         var1,
         DroneKind.byId(var0.getString("Kind")),
         new Vec3(var0.getDouble("X"), var0.getDouble("Y"), var0.getDouble("Z")),
         var0.getFloat("Yaw")
      );
      var2.velocity = new Vec3(var0.getDouble("VX"), var0.getDouble("VY"), var0.getDouble("VZ"));
      var2.pitch = var0.getFloat("Pitch");
      var2.roll = var0.getFloat("Roll");
      var2.state = DroneState.byOrdinal(var0.getInt("State"));
      var2.target = new BlockPos(var0.getInt("TargetX"), var0.getInt("TargetY"), var0.getInt("TargetZ"));
      var2.cruiseAltitude = var0.getInt("CruiseAltitude");
      var2.fuel = var0.getInt("Fuel");
      var2.coreHits = var0.getInt("CoreHits");
      var2.wingHits = var0.getInt("WingHits");
      var2.engineDead = var0.getBoolean("EngineDead");
      var2.manual = var0.getBoolean("Manual");
      var2.throttle = var0.contains("Throttle") ? var0.getFloat("Throttle") : 1.0F;
      var2.munitions = var0.contains("Munitions") ? var0.getInt("Munitions") : var2.kind.getMunitions();
      var2.fit = var0.contains("Fit")
         ? DroneFit.CODEC.parse(NbtOps.INSTANCE, var0.get("Fit")).result().orElseGet(() -> DroneFit.complete(var2.kind))
         : DroneFit.complete(var2.kind);
      var2.home = new BlockPos(var0.getInt("HomeX"), var0.getInt("HomeY"), var0.getInt("HomeZ"));
      var2.landingRequested = var0.getBoolean("LandingRequested");
      var2.chute = var0.getBoolean("Chute");
      if (var0.contains("PadX")) {
         var2.landingPad = new BlockPos(var0.getInt("PadX"), var0.getInt("PadY"), var0.getInt("PadZ"));
      }

      if (var0.hasUUID("Operator")) {
         var2.operator = var0.getUUID("Operator");
      }

      var2.waypointIndex = var0.getInt("WpIdx");

      var2.task = var0.getInt("Task");

      var2.droppedIndex = var0.contains("DropIdx") ? var0.getInt("DropIdx") : -1;
      var2.routeMode = var0.getInt("RouteMode");
      var2.failsafeMode = var0.getInt("FsMode");
      var2.customCruiseAlt = var0.getInt("CustomAlt");
      if (var0.contains("SpdMult")) var2.speedMult = var0.getFloat("SpdMult");
      if (var0.contains("OrbitR")) var2.orbitRadius = var0.getFloat("OrbitR");
      var2.rthAlt = var0.getInt("RthAlt");
      if (var0.contains("Waypoints", net.minecraft.nbt.Tag.TAG_LIST)) {
         net.minecraft.nbt.ListTag wpList = var0.getList("Waypoints", net.minecraft.nbt.Tag.TAG_COMPOUND);
         for (int i = 0; i < wpList.size(); i++) {
            CompoundTag wt = wpList.getCompound(i);
            var2.waypoints.add(new BlockPos(wt.getInt("x"), wt.getInt("y"), wt.getInt("z")));
         }
      }

      if (var0.hasUUID("Leader")) {
         var2.leader = var0.getUUID("Leader");
         var2.slot = var0.getInt("Slot");
      }

      return var2;
   }

   public void blowUpRaw(ServerLevel var1) {
      this.shatter(var1, true);
      this.detonate(var1, this.position);
   }

   public boolean spend() {
      if (this.munitions > 0) {
         this.munitions--;
         return true;
      } else {
         return false;
      }
   }
}
