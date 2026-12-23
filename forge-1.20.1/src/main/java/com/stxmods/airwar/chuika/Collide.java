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
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.event.tick.LevelTickEvent$Post
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.content.drone.OperatorEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;

public final class Collide {
    private static final double MIN_SPEED = 0.25;

    private Collide() {
    }

    private static boolean active(DroneFlight droneFlight) {
        DroneState droneState = droneFlight.state();
        if (!droneState.isAirborne() || droneState.isFinished() || droneFlight.engineDead()) {
            return false;
        }
        return droneState != DroneState.IDLE && droneState != DroneState.LAUNCH && droneState != DroneState.LANDING && droneState != DroneState.LANDED && droneState != DroneState.FALLING;
    }

    private static boolean boom(DroneFlight droneFlight) {
        return droneFlight.kind().getRole() == DroneKind.Role.KAMIKAZE || droneFlight.kind().isMultirotor();
    }

    private static AABB sweep(DroneFlight droneFlight) {
        return droneFlight.box().expandTowards(droneFlight.velocity()).inflate(0.2);
    }

    static void onTick(TickEvent.LevelTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        UUID uUID;
        Object object;
        Object object2 = post.level;
        if (!(object2 instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)object2;
        ArrayList<DroneFlight> object22 = new ArrayList<DroneFlight>();
        for (DroneFlight droneFlight : new ArrayList<DroneFlight>(DroneFlightManager.get(serverLevel).flights())) {
            if (!Collide.active(droneFlight)) continue;
            object22.add(droneFlight);
        }
        if (object22.isEmpty()) {
            return;
        }
        Iterator<DroneFlight> iterator = object22.iterator();
        block1: while (iterator.hasNext()) {
            DroneFlight droneFlight;
            droneFlight = iterator.next();
            if (!Collide.active(droneFlight) || droneFlight.velocity().length() < 0.25) continue;
            for (Entity droneFlight2 : serverLevel.getEntities((Entity)null, Collide.sweep(droneFlight))) {
                OperatorEntity operatorEntity;
                if (droneFlight2 instanceof com.stxmods.airwar.content.drone.ProxyEntity || droneFlight2 instanceof net.minecraft.world.entity.ambient.AmbientCreature
                      || droneFlight2 instanceof net.minecraft.world.entity.decoration.ArmorStand) continue;
                if (!(droneFlight2 instanceof LivingEntity living) || !living.isAlive() || living.isSpectator() || (uUID = droneFlight.operator()) != null && (uUID.equals(droneFlight2.getUUID()) || droneFlight2 instanceof OperatorEntity && uUID.equals((operatorEntity = (OperatorEntity)((Object)droneFlight2)).owner()))) continue;
                droneFlight.detonate(serverLevel, droneFlight.position());
                continue block1;
            }
        }
        for (int i = 0; i < object22.size(); ++i) {
            for (int j = i + 1; j < object22.size(); ++j) {
                double d;
                DroneFlight droneFlight2;
                DroneFlight droneFlight = object22.get(i);
                droneFlight2 = object22.get(j);
                if (!Collide.active(droneFlight) || !Collide.active(droneFlight2)) continue;
                object = droneFlight.leader();
                uUID = droneFlight2.leader();
                if (object != null && (((UUID)object).equals(droneFlight2.id()) || ((UUID)object).equals(uUID)) || uUID != null && uUID.equals(droneFlight.id()) || (d = droneFlight.velocity().length() + droneFlight2.velocity().length()) < 0.25 || !Collide.sweep(droneFlight).intersects(Collide.sweep(droneFlight2))) continue;
                Collide.hit(serverLevel, droneFlight);
                Collide.hit(serverLevel, droneFlight2);
            }
        }
    }

    private static void hit(ServerLevel serverLevel, DroneFlight droneFlight) {
        if (Collide.boom(droneFlight)) {
            droneFlight.detonate(serverLevel, droneFlight.position());
        } else {
            droneFlight.failEngine(serverLevel, null);
        }
    }
}

