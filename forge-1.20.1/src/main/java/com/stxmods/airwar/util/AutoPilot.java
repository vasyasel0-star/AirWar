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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.util;

import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class AutoPilot {
    private static final Map<Object, long[]> LAND = new WeakHashMap<Object, long[]>();
    private static final Map<Object, long[]> RTB = new WeakHashMap<Object, long[]>();
    private static final Map<Object, Boolean> COMMANDED = new WeakHashMap<Object, Boolean>();

    private AutoPilot() {
    }

    private static long count(Map<Object, long[]> map, DroneFlight droneFlight, boolean bl) {
        long l = System.currentTimeMillis();
        long[] lArray = map.get(droneFlight);
        if (lArray == null || l - lArray[1] > 1500L) {
            lArray = new long[]{0L, l};
            map.put(droneFlight, lArray);
        }
        if (bl) {
            lArray[0] = lArray[0] + 1L;
            lArray[1] = l;
        }
        return lArray[0];
    }

    public static double landRadius(DroneFlight droneFlight) {
        try {
            long l = AutoPilot.count(LAND, droneFlight, true);
            return Math.min(28.0, 3.0 + (double)Math.max(0L, l - 60L) * 0.12);
        }
        catch (Throwable throwable) {
            return 3.0;
        }
    }

    public static double captureRadius(DroneFlight droneFlight) {
        try {
            long l = AutoPilot.count(RTB, droneFlight, true);
            return Math.min(70.0, 26.0 + (double)Math.max(0L, l - 100L) * 0.15);
        }
        catch (Throwable throwable) {
            return 26.0;
        }
    }

    public static double captureAlt(DroneFlight droneFlight) {
        try {
            long l = AutoPilot.count(RTB, droneFlight, false);
            return Math.min(40.0, 10.0 + (double)Math.max(0L, l - 100L) * 0.12);
        }
        catch (Throwable throwable) {
            return 10.0;
        }
    }

    public static boolean homeOk(DroneFlight droneFlight) {
        try {
            return droneFlight.hasHome() || droneFlight.kind().getRecovery() == DroneKind.Recovery.RUNWAY;
        }
        catch (Throwable throwable) {
            return droneFlight.hasHome();
        }
    }

    public static void ensureHome(DroneFlight droneFlight, ServerLevel serverLevel) {
        try {
            int n;
            int n2;
            boolean bl = COMMANDED.containsKey(droneFlight);
            if (droneFlight.hasHome() && !bl) {
                return;
            }
            if (droneFlight.kind().getRecovery() != DroneKind.Recovery.RUNWAY) {
                return;
            }
            Vec3 vec3 = droneFlight.position();
            Vec3 vec32 = droneFlight.forward();
            double d = Math.sqrt(vec32.x * vec32.x + vec32.z * vec32.z);
            int n3 = (int)Math.floor(vec3.x);
            int n4 = (int)Math.floor(vec3.z);
            if (d > 1.0E-4 && serverLevel.hasChunkAt(new BlockPos(n2 = (int)Math.floor(vec3.x + vec32.x / d * 70.0), 64, n = (int)Math.floor(vec3.z + vec32.z / d * 70.0)))) {
                n3 = n2;
                n4 = n;
            }
            BlockPos blockPos = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(n3, 0, n4));
            droneFlight.setHome(blockPos);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static boolean commandLand(DroneFlight droneFlight, ServerLevel serverLevel) {
        COMMANDED.put(droneFlight, Boolean.TRUE);
        try {
            boolean bl = droneFlight.beginReturn(serverLevel);
            return bl;
        }
        finally {
            COMMANDED.remove(droneFlight);
        }
    }

    public static boolean softTouch(DroneFlight droneFlight, ServerLevel serverLevel) {
        if (CargoStore.relaxedTouch(droneFlight, serverLevel)) {
            return true;
        }
        try {
            if (!droneFlight.kind().canRecover()) {
                return false;
            }
            if (!droneFlight.state().isControllable()) {
                return false;
            }
            if (!droneFlight.manual() || (droneFlight.input & 0x20) == 0 || droneFlight.throttle > 0.5f) {
                return false;
            }
            Vec3 vec3 = droneFlight.velocity();
            Vec3 vec32 = droneFlight.position();
            if (vec3 == null || vec32 == null) {
                return false;
            }
            double d = Math.sqrt(vec3.x * vec3.x + vec3.y * vec3.y + vec3.z * vec3.z);
            double d2 = Math.max((double)droneFlight.kind().getApproachSpeed() * 1.4, 0.55);
            if (vec3.y < -0.45 || d > d2) {
                return false;
            }
            BlockPos blockPos = BlockPos.containing((double)vec32.x, (double)(vec32.y + 0.05), (double)vec32.z);
            if (!serverLevel.getBlockState(blockPos.below()).isSolid()) {
                return false;
            }
            droneFlight.touchDown(serverLevel, blockPos);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

