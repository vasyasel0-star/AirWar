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
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.rbxlu.airsystem.util;

import com.stxmods.airwar.util.Lift;
import net.minecraftforge.common.ForgeConfigSpec;

public final class AirSystemConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.IntValue DRONE_FLIGHT_TICKS = BUILDER.comment("Ticks a drone stays airborne before it runs out of fuel").defineInRange("drone.flightTicks", 12000, 600, 432000);
    private static final ForgeConfigSpec.IntValue CRUISE_ALTITUDE = BUILDER.comment("How many blocks above the target a drone cruises").defineInRange("drone.cruiseAltitude", 70, 10, 300);
    private static final ForgeConfigSpec.DoubleValue ENGINE_FAILURE_CHANCE = BUILDER.comment("Chance a hit knocks the engine out").defineInRange("drone.engineFailureChance", 0.2, 0.0, 1.0);
    private static final ForgeConfigSpec.DoubleValue CONTROL_RANGE = BUILDER.comment("Remote control link range, in blocks").defineInRange("drone.controlRange", 4000.0, 64.0, 100000.0);
    private static final ForgeConfigSpec.IntValue CHUNK_LOAD_RADIUS = BUILDER.comment("Radius of force-loaded chunks around a drone, in chunks").defineInRange("drone.chunkLoadRadius", 1, 1, 8);
    private static final ForgeConfigSpec.DoubleValue SYNC_RANGE = BUILDER.comment("Distance at which a player is sent nearby drones, in blocks").defineInRange("drone.syncRange", 192.0, 64.0, 2048.0);
    private static final ForgeConfigSpec.IntValue MAX_FLIGHTS = BUILDER.comment("Maximum drones airborne at once per dimension").defineInRange("drone.maxFlights", 32, 1, 512);
    private static final ForgeConfigSpec.DoubleValue SHAKE_RADIUS = BUILDER.comment("Radius within which players feel the screen shake").defineInRange("impact.shakeRadius", 90.0, 8.0, 512.0);
    private static final ForgeConfigSpec.DoubleValue DISTANT_SOUND_RADIUS = BUILDER.comment("Radius within which a distant detonation is heard").defineInRange("impact.distantSoundRadius", 320.0, 32.0, 2048.0);
    private static final ForgeConfigSpec.IntValue SHOCKWAVE_TICKS = BUILDER.comment("Ticks the blast wave takes to reach the edge of its radius").defineInRange("impact.shockwaveTicks", 16, 1, 200);
    private static final ForgeConfigSpec.BooleanValue BREAK_WINDOWS = BUILDER.comment("Whether the blast wave breaks glass").define("impact.breakWindows", true);
    private static final ForgeConfigSpec.BooleanValue START_FIRES = BUILDER.comment("Whether warheads and burning wrecks set the ground on fire").define("impact.startFires", true);
    private static final ForgeConfigSpec.IntValue SIREN_RADIUS = BUILDER.comment("Air raid siren audible radius, in blocks").defineInRange("alarm.sirenRadius", 160, 16, 512);
    private static final ForgeConfigSpec.IntValue ALERT_DURATION = BUILDER.comment("Seconds an alert sounds before the siren stops by itself. 0 means it sounds until all-clear or a second press").defineInRange("alarm.alertSeconds", 20, 0, 3600);
    private static final ForgeConfigSpec.DoubleValue GROUP_SCATTER = BUILDER.comment("How far off the aim point a grouped launch may land, in blocks. A salvo is aimed at a place, not at a block").defineInRange("drone.groupScatter", 18.0, 0.0, 256.0);
    private static final ForgeConfigSpec.DoubleValue BLAST_POWER = BUILDER.comment("Multiplier on warhead power against terrain; 1.0 matches plain TNT").defineInRange("impact.blastPower", 2.2, 0.2, 8.0);
    private static final ForgeConfigSpec.IntValue RADAR_RANGE = BUILDER.comment("Radar station detection range, in blocks").defineInRange("radar.range", 320, 64, 2048);
    private static final ForgeConfigSpec.IntValue RADAR_SWEEP = BUILDER.comment("Ticks between radar sweeps; contacts on the scope refresh this often").defineInRange("radar.sweepTicks", 20, 4, 200);
    public static final ForgeConfigSpec SPEC;
    public static final double SOUND_BLOCKS_PER_TICK = 17.0;
    private static boolean loaded;
    private static final ForgeConfigSpec.IntValue LIFT_ASSIST;
    private static final ForgeConfigSpec.IntValue DEV_GRAVITY;
    private static final ForgeConfigSpec.IntValue DEV_DRAG;
    private static final ForgeConfigSpec.IntValue DEV_THRUST;

    public static void markLoaded() {
        loaded = true;
    }

    public static int droneFlightTicks() {
        return loaded ? (Integer)DRONE_FLIGHT_TICKS.get() : 12000;
    }

    public static int cruiseAltitude() {
        return loaded ? (Integer)CRUISE_ALTITUDE.get() : 70;
    }

    public static float engineFailureChance() {
        return (float)(loaded ? (Double)ENGINE_FAILURE_CHANCE.get() : 0.2);
    }

    public static double controlRange() {
        return loaded ? (Double)CONTROL_RANGE.get() : 4000.0;
    }

    public static int chunkLoadRadius() {
        return loaded ? (Integer)CHUNK_LOAD_RADIUS.get() : 2;
    }

    public static double syncRange() {
        // drones must be sent to the client far enough to be seen up to the 600-block draw limit (old configs still say 192)
        return Math.max(640.0, loaded ? (Double)SYNC_RANGE.get() : 320.0);
    }

    public static int maxFlights() {
        return loaded ? (Integer)MAX_FLIGHTS.get() : 64;
    }

    public static double shakeRadius() {
        return loaded ? (Double)SHAKE_RADIUS.get() : 90.0;
    }

    public static double distantSoundRadius() {
        return loaded ? (Double)DISTANT_SOUND_RADIUS.get() : 320.0;
    }

    public static int shockwaveTicks() {
        return loaded ? (Integer)SHOCKWAVE_TICKS.get() : 16;
    }

    public static boolean breakWindows() {
        return !loaded || (Boolean)BREAK_WINDOWS.get() != false;
    }

    public static boolean startFires() {
        return !loaded || (Boolean)START_FIRES.get() != false;
    }

    public static double friendlyRadius() {
        return 70.0;
    }

    public static int sirenRadius() {
        return loaded ? (Integer)SIREN_RADIUS.get() : 160;
    }

    public static int alertDurationTicks() {
        return (loaded ? (Integer)ALERT_DURATION.get() : 20) * 20;
    }

    public static double groupScatter() {
        return loaded ? (Double)GROUP_SCATTER.get() : 18.0;
    }

    public static float blastPower() {
        return loaded ? ((Double)BLAST_POWER.get()).floatValue() : 2.2f;
    }

    public static int radarRange() {
        return loaded ? (Integer)RADAR_RANGE.get() : 320;
    }

    public static int radarSweepTicks() {
        return loaded ? (Integer)RADAR_SWEEP.get() : 20;
    }

    private AirSystemConfig() {
    }

    static {
        LIFT_ASSIST = BUILDER.comment("Quad drones: extra lift while SPACE is held, in percent. Compensates the thrust lost when the drone is tilted (looking down while flying forward). 0 = off (old behaviour), 100 = full level-flight lift at any tilt").defineInRange("drone.liftAssist", 50, 0, 100);
        DEV_GRAVITY = BUILDER.comment("Developer: gravity multiplier for quad drones, in percent").defineInRange("dev.gravityPercent", 100, 10, 300);
        DEV_DRAG = BUILDER.comment("Developer: air drag multiplier for quad drones, in percent").defineInRange("dev.dragPercent", 100, 0, 300);
        DEV_THRUST = BUILDER.comment("Developer: engine thrust multiplier for quad drones, in percent").defineInRange("dev.thrustPercent", 100, 10, 300);
        SPEC = BUILDER.build();
    }

    public static int liftAssist() {
        return Lift.get(LIFT_ASSIST, loaded, 50);
    }

    public static int devGravityPercent() {
        return Lift.get(DEV_GRAVITY, loaded, 100);
    }

    public static int devDragPercent() {
        return Lift.get(DEV_DRAG, loaded, 100);
    }

    public static int devThrustPercent() {
        return Lift.get(DEV_THRUST, loaded, 100);
    }
}

