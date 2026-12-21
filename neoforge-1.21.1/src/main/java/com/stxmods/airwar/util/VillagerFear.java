/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.registry.ModEntities;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Жители слышат летящий дрон за 10 блоков: паникуют как от зомби, потом прячутся. */
public final class VillagerFear {
    private static final double RADIUS = 10.0;
    private static final int PERIOD = 5;
    private static final Map<Villager, Long> SCARED = new HashMap<>();
    // одна невидимая "метка" на дрон, чтобы не создавать новую каждый раз
    private static final Map<DroneFlight, LivingEntity> NOISE = new WeakHashMap<>();

    private VillagerFear() {
    }

    public static void tick(ServerLevel level) {
        long now = level.getGameTime();
        if (now % PERIOD != 0L) {
            return;
        }
        for (DroneFlight flight : DroneFlightManager.get(level).flights()) {
            if (!flight.state().isAirborne()) {
                continue;
            }
            Vec3 pos = flight.position();
            for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(pos, pos).inflate(RADIUS),
                    v -> v.isAlive() && v.position().distanceToSqr(pos) <= RADIUS * RADIUS)) {
                LivingEntity noise = NOISE.get(flight);
                if (noise == null || noise.level() != level) {
                    noise = ModEntities.PROXY.get().create(level);
                    if (noise == null) {
                        break;
                    }
                    NOISE.put(flight, noise);
                }
                noise.setPos(pos.x, pos.y, pos.z);
                if (villager.isSleeping()) {
                    villager.stopSleeping();
                }
                villager.getBrain().setMemory(MemoryModuleType.NEAREST_HOSTILE, noise);
                SCARED.put(villager, now);
            }
        }
        if (SCARED.isEmpty()) {
            return;
        }
        // дрон улетел: бежать прятаться (та же реакция, что на колокол)
        SCARED.entrySet().removeIf(e -> {
            Villager villager = e.getKey();
            if (villager.isRemoved()) {
                return true;
            }
            if (villager.level() != level || now - e.getValue() < 20L) {
                return false;
            }
            villager.getBrain().eraseMemory(MemoryModuleType.NEAREST_HOSTILE);
            villager.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, now);
            return true;
        });
    }
}
