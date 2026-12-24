/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.stxmods.airwar.content.drone.DroneFit;
import com.stxmods.airwar.content.drone.QuadSpec;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** A manually flown FPV that touches the ground slowly and on low throttle lands instead of just lying there. */
public final class SoftLand {
    private static final Set<DroneFlight> AIRBORNE = Collections.newSetFromMap(new WeakHashMap<DroneFlight, Boolean>());

    private SoftLand() {
    }

    public static void observe(DroneFlight flight, ServerLevel level) {
        Vec3 p = flight.position();
        if (level.getBlockState(BlockPos.containing(p.x, p.y - 1.0, p.z)).isAir()) {
            AIRBORNE.add(flight);
        }
    }

    /** impact is the velocity just before the contact. Returns true if the drone is now a parked block. */
    public static boolean tryLand(DroneFlight flight, ServerLevel level, Vec3 impact) {
        QuadSpec spec = QuadSpec.of(flight.kind());
        if (spec == null || (spec.selfLevel() && !flight.kind().getId().startsWith("fpv")) || !AIRBORNE.contains(flight)) {
            return false;
        }
        boolean lowGas = (flight.input & 0x20) != 0 || flight.throttle() <= spec.hoverThrottle() * 1.05f;
        if (!lowGas || (flight.input & 0x10) != 0) {
            return false;
        }
        if (impact.y < -0.62 || impact.x * impact.x + impact.z * impact.z > 0.45 * 0.45
                || Math.abs(flight.pitch()) > 35.0f || Math.abs(flight.roll()) > 35.0f) {
            return false;
        }
        Vec3 p = flight.position();
        BlockPos pos = BlockPos.containing(p.x, p.y + 0.05, p.z);
        if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos.below()).isSolid()) {
            return false;
        }
        DroneFit fit = flight.fit();
        int fuel = flight.fuel();
        AIRBORNE.remove(flight);
        flight.touchDown(level, pos);
        // keep what was on board: no free warhead or fuel after landing
        if (level.getBlockEntity(pos) instanceof DroneBlockEntity parked) {
            parked.setFit(new DroneFit(fit.camera(), fit.guidance(), fit.warhead(), Math.max(0, fuel)));
        }
        return true;
    }
}
