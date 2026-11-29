/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.util.AcroNet;
import com.stxmods.airwar.util.RC;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AcroQuat {
    private static final Map<DroneFlight, S> M = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<DroneFlight, float[]> RAMP = Collections.synchronizedMap(new WeakHashMap());
    private static final ClassValue<Boolean> VEH = new ClassValue<Boolean>(){

        @Override
        protected Boolean computeValue(Class<?> clazz) {
            if (!clazz.getName().startsWith("com.atsuishio.superbwarfare")) {
                return false;
            }
            for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
                if (!clazz2.getSimpleName().equals("VehicleEntity")) continue;
                return true;
            }
            return false;
        }
    };
    private static final int MOUSE = 0x40000000;
    private static final int STICKS = 1073740992;
    private static final Map<DroneFlight, ArrayDeque<Integer>> Q = Collections.synchronizedMap(new WeakHashMap());

    private AcroQuat() {
    }

    public static Quaternionf step(DroneFlight droneFlight) {
        AcroNet.pre(droneFlight);
        S s = M.get(droneFlight);
        Quaternionf quaternionf = new Quaternionf();
        if (s != null && s.y == droneFlight.yaw && s.p == droneFlight.pitch && s.r == droneFlight.roll) {
            quaternionf.x = s.q.x;
            quaternionf.y = s.q.y;
            quaternionf.z = s.q.z;
            quaternionf.w = s.q.w;
        } else {
            quaternionf.rotationYXZ((float)Math.toRadians(-droneFlight.yaw), (float)Math.toRadians(droneFlight.pitch), (float)Math.toRadians(droneFlight.roll));
        }
        quaternionf.rotateY((float)Math.toRadians(-droneFlight.yawRate)).rotateX((float)Math.toRadians(droneFlight.pitchRate)).rotateZ((float)Math.toRadians(droneFlight.rollRate));
        quaternionf.normalize();
        Vector3f vector3f = quaternionf.getEulerAnglesYXZ(new Vector3f());
        droneFlight.yaw = (float)(-Math.toDegrees(vector3f.y));
        droneFlight.pitch = (float)Math.toDegrees(vector3f.x);
        droneFlight.roll = (float)Math.toDegrees(vector3f.z);
        if (s == null) {
            s = new S();
            M.put(droneFlight, s);
        }
        s.q.x = quaternionf.x;
        s.q.y = quaternionf.y;
        s.q.z = quaternionf.z;
        s.q.w = quaternionf.w;
        s.y = droneFlight.yaw;
        s.p = droneFlight.pitch;
        s.r = droneFlight.roll;
        return quaternionf;
    }

    public static void assist(DroneFlight droneFlight2, Quaternionf quaternionf, float f) {
        Object object;
        boolean bl;
        int n;
        int n2 = n = droneFlight2.input;
        if ((n2 & ~(n2 >>> 1) & 0x40000000) == 0) {
            return;
        }
        boolean bl2 = (n & 1) != 0;
        boolean bl3 = bl = (n & 4) != 0;
        float[] fArrayRamp;
        if (!bl2 && (fArrayRamp = RAMP.get(droneFlight2)) != null) {
            fArrayRamp[0] = 0.0f;
        }
        if (!bl2 && !bl) {
            return;
        }
        Vec3 vel = droneFlight2.velocity;
        double d = vel.x;
        double d2 = vel.y;
        double d3 = vel.z;
        if (bl2) {
            Vector3f vector3f = quaternionf.transform(new Vector3f(0.0f, 0.34202015f, 0.9396926f));
            float[] fArray = RAMP.computeIfAbsent(droneFlight2, droneFlight -> new float[1]);
            fArray[0] = Math.min(1.0f, fArray[0] + 0.05f);
            double d4 = (double)f * 0.024525 * 0.4 * (double)fArray[0];
            d += (double)vector3f.x * d4;
            d2 += (double)vector3f.y * d4;
            d3 += (double)vector3f.z * d4;
        }
        if (bl) {
            double d5 = 0.88;
            d *= d5;
            d2 *= d5;
            d3 *= d5;
        }
        droneFlight2.velocity = new Vec3(d, d2, d3);
    }

    public static void vehicleHit(DroneFlight droneFlight, ServerLevel serverLevel) {
        Throwable throwable;
        try {
            if (!serverLevel.getFluidState(BlockPos.containing((double)droneFlight.position.x, (double)droneFlight.position.y, (double)droneFlight.position.z)).isEmpty()) {
                droneFlight.detonate(serverLevel, droneFlight.position);
                return;
            }
        }
        catch (Throwable throwable2) {
            RC.log(throwable2);
            throwable = throwable2;
        }
        if ((serverLevel.getGameTime() & 1L) != 0L) {
            return;
        }
        try {
            AABB aabb = droneFlight.box().expandTowards(droneFlight.velocity).inflate(0.3);
            for (Entity entity : serverLevel.getEntitiesOfClass(Entity.class, aabb)) {
                if (entity.isRemoved() || !VEH.get(entity.getClass()).booleanValue() || !entity.getBoundingBox().intersects(aabb)) continue;
                droneFlight.detonate(serverLevel, droneFlight.position);
                return;
            }
        }
        catch (Throwable throwable3) {
            RC.log(throwable3);
            throwable = throwable3;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void queue(DroneFlight droneFlight2, int n) {
        ArrayDeque arrayDeque;
        int n2 = n;
        if ((n2 & ~(n2 >>> 1) & 0x40000000) == 0) {
            Q.remove(droneFlight2);
            return;
        }
        ArrayDeque arrayDeque2 = arrayDeque = Q.computeIfAbsent(droneFlight2, droneFlight -> new ArrayDeque());
        synchronized (arrayDeque2) {
            arrayDeque.addLast(n);
            while (arrayDeque.size() > 4) {
                arrayDeque.pollFirst();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void pop(DroneFlight droneFlight) {
        int n;
        int n2 = n = droneFlight.input;
        if ((n2 & ~(n2 >>> 1) & 0x40000000) == 0) {
            return;
        }
        ArrayDeque<Integer> arrayDeque = Q.get(droneFlight);
        int n3 = 0;
        int n4 = 0;
        int n5 = 0;
        int n6 = n;
        if (arrayDeque != null) {
            ArrayDeque<Integer> arrayDeque2 = arrayDeque;
            synchronized (arrayDeque2) {
                Integer n7;
                while ((n7 = arrayDeque.pollFirst()) != null) {
                    ++n3;
                    n4 += (n7 >> 10 & 0xFF) - 128;
                    n5 += (n7 >> 18 & 0xFF) - 128;
                    n6 = n7;
                }
            }
        }
        if (n3 == 0) {
            droneFlight.input = n & 0xC000033F | 0x20000 | 0x2000000;
            return;
        }
        n4 = Math.max(-127, Math.min(127, n4));
        n5 = Math.max(-127, Math.min(127, n5));
        droneFlight.input = n6 & 0xFC0003FF | n4 + 128 << 10 | n5 + 128 << 18;
    }

    public static int force(int n, int n2) {
        int n3 = n2;
        return (n3 & ~(n3 >>> 1) & 0x40000000) != 0 ? ~n2 : n;
    }

    public static float smooth(DroneFlight droneFlight, float f) {
        try {
            Vec3 vec3 = droneFlight.velocity;
            float f2 = (float)Math.sqrt(vec3.x * vec3.x + vec3.y * vec3.y + vec3.z * vec3.z);
            if (f > f2 + 0.024f) {
                return f2 + 0.024f;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
        return f;
    }

    public static Vec3 fixCam(Vec3 vec3) {
        try {
            BlockPos blockPos;
            ClientLevel clientLevel = Minecraft.getInstance().level;
            if (clientLevel == null) {
                return vec3;
            }
            double d = vec3.y;
            for (int i = 0; i < 3 && clientLevel.getBlockState(blockPos = BlockPos.containing((double)vec3.x, (double)d, (double)vec3.z)).canOcclude(); ++i) {
                d = Math.floor(d) + 1.0 + 0.02;
            }
            return d == vec3.y ? vec3 : new Vec3(vec3.x, d, vec3.z);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return vec3;
        }
    }

    private static final class S {
        final Quaternionf q = new Quaternionf();
        float y;
        float p;
        float r;

        private S() {
        }
    }
}

