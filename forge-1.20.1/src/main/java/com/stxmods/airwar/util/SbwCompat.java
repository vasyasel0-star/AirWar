/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.RC;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SbwCompat {
    private static final String SBW_PKG = "com.atsuishio.superbwarfare";
    private static final float DAMAGE_PER_POWER = 60.0f;
    private static final float RADIUS_PER_POWER = 1.8f;
    private static final Map<Class<?>, Boolean> VEHICLE = new HashMap();
    private static final Map<Class<?>, Method[]> METHODS = new HashMap();

    private SbwCompat() {
    }

    public static void damageVehicles(ServerLevel serverLevel, Vec3 vec3, float f, Entity entity) {
        try {
            float f2 = f * AirSystemConfig.blastPower();
            if (f2 <= 0.0f) {
                return;
            }
            double d = Math.max(4.0, (double)(f2 * 1.8f));
            AABB aABB = new AABB(vec3.x - d, vec3.y - d, vec3.z - d, vec3.x + d, vec3.y + d, vec3.z + d);
            List<Entity> list = serverLevel.getEntitiesOfClass(Entity.class, aABB);
            if (list == null) {
                return;
            }
            for (Entity entity2 : list) {
                double d2;
                double d3;
                if (entity2 == null || entity2 == entity || !SbwCompat.isVehicle(entity2)) continue;
                AABB aABB2 = entity2.getBoundingBox();
                double d4 = Math.max(Math.max(aABB2.minX - vec3.x, 0.0), vec3.x - aABB2.maxX);
                double d5 = Math.sqrt(d4 * d4 + (d3 = Math.max(Math.max(aABB2.minY - vec3.y, 0.0), vec3.y - aABB2.maxY)) * d3 + (d2 = Math.max(Math.max(aABB2.minZ - vec3.z, 0.0), vec3.z - aABB2.maxZ)) * d2);
                if (d5 > d) continue;
                double d6 = 1.0 - 0.7 * (d5 / d);
                float f3 = (float)((double)(f2 * 60.0f) * d6);
                SbwCompat.apply(serverLevel, entity2, f3, entity);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    private static synchronized boolean isVehicle(Entity entity) {
        Class<?> clazz = entity.getClass();
        Boolean bl = VEHICLE.get(clazz);
        if (bl == null) {
            boolean bl2 = false;
            if (clazz.getName().startsWith(SBW_PKG)) {
                for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
                    if (!clazz2.getSimpleName().equals("VehicleEntity")) continue;
                    bl2 = true;
                    break;
                }
            }
            bl = bl2;
            VEHICLE.put(clazz, bl);
        }
        return bl;
    }

    private static synchronized Method[] methods(Class<?> clazz) {
        Method[] methodArray = METHODS.get(clazz);
        if (methodArray == null) {
            methodArray = new Method[]{SbwCompat.find(clazz, "getHealth", new Class[0]), SbwCompat.find(clazz, "setHealth", Float.TYPE), SbwCompat.find(clazz, "destroy", new Class[0])};
            METHODS.put(clazz, methodArray);
        }
        return methodArray;
    }

    private static Method find(Class<?> clazz, String string, Class<?> ... classArray) {
        try {
            Method method = RC.getMethod(clazz, string, classArray);
            try {
                method.setAccessible(true);
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
            }
            return method;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable3 = throwable;
            return null;
        }
    }

    private static Float health(Entity entity, Method[] methodArray) {
        try {
            if (methodArray[0] == null) {
                return null;
            }
            Object object = methodArray[0].invoke(entity, new Object[0]);
            return object instanceof Number ? Float.valueOf(((Number)object).floatValue()) : null;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return null;
        }
    }

    private static void apply(ServerLevel serverLevel, Entity entity, float f, Entity entity2) {
        Serializable serializable;
        Method[] methodArray = SbwCompat.methods(entity.getClass());
        Float f2 = SbwCompat.health(entity, methodArray);
        try {
            DamageSource damageSource = serverLevel.damageSources().explosion(entity2, null);
            entity.hurt(damageSource, f);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
        }
        if (f2 == null || !entity.isAlive()) {
            return;
        }
        serializable = SbwCompat.health(entity, methodArray);
        if (serializable == null) {
            return;
        }
        if (((Float)serializable).floatValue() > f2.floatValue() - f * 0.5f && methodArray[1] != null) {
            float f3 = f2.floatValue() - f;
            try {
                methodArray[1].invoke(entity, Float.valueOf(f3));
                serializable = Float.valueOf(f3);
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
            }
        }
        if (!(f2.floatValue() <= 0.0f) && ((Float)serializable).floatValue() <= 0.0f && entity.isAlive() && methodArray[2] != null) {
            try {
                methodArray[2].invoke(entity, new Object[0]);
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable3 = throwable;
            }
        }
    }
}

