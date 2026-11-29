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
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.level.ExplosionEvent$Start
 *  net.minecraftforge.event.server.ServerStoppingEvent
 *  net.minecraftforge.event.tick.LevelTickEvent$Pre
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.util.TaczCompat;
import com.stxmods.airwar.util.Tweaks;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.TickEvent;

public final class DroneKill {
    private static final Map<Level, List<Entity>> TRACKED = new IdentityHashMap<Level, List<Entity>>();
    private static final List<Object[]> PENDING = new ArrayList<Object[]>();
    private static final int MAX_DEPTH = 32;
    private static final double MAX_SEGMENT_SQR = 1048576.0;
    private static final double BLAST_RADIUS = 8.0;
    private static int depth;
    private static final ClassValue<Integer> MODE;
    private static final ClassValue<Boolean> GUN;

    private DroneKill() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(DroneKill::onJoin);
        MinecraftForge.EVENT_BUS.addListener(DroneKill::onLevelPre);
        MinecraftForge.EVENT_BUS.addListener(DroneKill::onExplosionStart);
        MinecraftForge.EVENT_BUS.addListener(DroneKill::onStopping);
    }

    private static void onJoin(EntityJoinLevelEvent entityJoinLevelEvent) {
        Level level2 = entityJoinLevelEvent.getLevel();
        if (!(level2 instanceof ServerLevel)) {
            return;
        }
        Entity entity = entityJoinLevelEvent.getEntity();
        int n = MODE.get(entity.getClass());
        if (n == 0 || n == 2 && !TaczCompat.isGunProjectile(entity)) {
            return;
        }
        TRACKED.computeIfAbsent(level2, level -> new ArrayList()).add(entity);
    }

    private static void onLevelPre(TickEvent.LevelTickEvent pre) {
        if (pre.phase != TickEvent.Phase.START) {
            return;
        }
        Level level = pre.level;
        List<Entity> list = TRACKED.get(level);
        if (list != null && !list.isEmpty()) {
            list.removeIf(Entity::isRemoved);
        }
        if (!PENDING.isEmpty()) {
            ArrayList<Object[]> arrayList = new ArrayList<Object[]>(PENDING);
            PENDING.clear();
            for (Object[] objectArray : arrayList) {
                DroneKill.destroy((DroneFlight)objectArray[0], (ServerLevel)objectArray[1]);
            }
        }
    }

    private static void onExplosionStart(ExplosionEvent.Start start) {
        Level level = start.getLevel();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            DroneKill.chain(serverLevel, start.getExplosion().getPosition());
        }
    }

    private static void onStopping(ServerStoppingEvent serverStoppingEvent) {
        TRACKED.clear();
        PENDING.clear();
        depth = 0;
    }

    public static void chain(ServerLevel serverLevel, Vec3 vec3) {
        AABB aABB = new AABB(vec3, vec3).inflate(8.0);
        for (DroneFlight droneFlight : DroneFlightManager.get(serverLevel).inBox(aABB)) {
            DroneKill.destroy(droneFlight, serverLevel);
        }
    }

    public static void destroy(DroneFlight droneFlight, ServerLevel serverLevel) {
        if (droneFlight.state().isFinished()) {
            return;
        }
        if (depth >= 32) {
            PENDING.add(new Object[]{droneFlight, serverLevel});
            return;
        }
        ++depth;
        try {
            droneFlight.blowUpRaw(serverLevel);
        }
        finally {
            --depth;
        }
    }

    public static void scan(ServerLevel serverLevel, DroneFlight droneFlight) {
        List<Entity> list = TRACKED.get(serverLevel);
        if (list == null || list.isEmpty()) {
            return;
        }
        AABB aABB = droneFlight.box();
        AABB aABB2 = null;
        int n = list.size();
        for (int i = 0; i < n; ++i) {
            Entity entity;
            Vec3 vec3;
            Entity entity2 = list.get(i);
            if (entity2.tickCount < 1) continue;
            boolean bl = !(entity2 instanceof Projectile) || GUN.get(entity2.getClass()) != false;
            boolean bl2 = entity2.isRemoved();
            if (bl2 && !bl) continue;
            Vec3 vec32 = entity2.position();
            Vec3 vec33 = new Vec3(entity2.xo, entity2.yo, entity2.zo);
            if (bl) {
                if (aABB2 == null) {
                    aABB2 = aABB.inflate(0.35);
                }
                vec3 = DroneKill.sweep(aABB2, vec33, vec32, true);
            } else {
                vec3 = DroneKill.sweep(aABB, vec33, vec32, false);
                if (vec3 == null) {
                    vec3 = DroneKill.sweep(aABB, vec32.subtract(entity2.getDeltaMovement()), vec32, false);
                }
            }
            if (vec3 == null) continue;
            if (bl & Tweaks.notBullet(entity2)) {
                if (!bl2) {
                    entity2.discard();
                }
                DroneKill.destroy(droneFlight, serverLevel);
                return;
            }
            Entity owner = null;
            if (entity2 instanceof Projectile) {
                Projectile projectile = (Projectile)entity2;
                owner = projectile.getOwner();
            }
            if (!droneFlight.hit(serverLevel, vec3, true, owner)) continue;
            entity2.discard();
        }
    }

    private static Vec3 sweep(AABB aABB, Vec3 vec3, Vec3 vec32, boolean bl) {
        double d = vec32.x - vec3.x;
        double d2 = vec32.y - vec3.y;
        double d3 = vec32.z - vec3.z;
        if (d * d + d2 * d2 + d3 * d3 > 1048576.0) {
            return null;
        }
        if (bl && aABB.contains(vec3)) {
            return vec3;
        }
        Optional optional = aABB.clip(vec3, vec32);
        if (optional.isPresent()) {
            return (Vec3)optional.get();
        }
        return bl && aABB.contains(vec32) ? vec32 : null;
    }

    static {
        MODE = new ClassValue<Integer>(){

            @Override
            protected Integer computeValue(Class<?> clazz) {
                if (Projectile.class.isAssignableFrom(clazz)) {
                    return 1;
                }
                String string = clazz.getName();
                if (string.startsWith("net.minecraft.") || string.startsWith("com.rbxlu.") || string.startsWith("com.stxmods.") || string.startsWith("java.")) {
                    return 0;
                }
                return 2;
            }
        };
        GUN = new ClassValue<Boolean>(){

            @Override
            protected Boolean computeValue(Class<?> clazz) {
                String string = clazz.getName();
                return string.startsWith("com.tacz.guns") || string.startsWith("com.atsuishio.superbwarfare");
            }
        };
    }
}

