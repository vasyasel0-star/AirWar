/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Тревога: жители в радиусе сирены бегут в дома, как по колоколу; отбой - выходят. */
public final class AlarmHide {
    private AlarmHide() {
    }

    public static void apply(Level level, BlockPos pos, boolean allClear) {
        if (level == null || level.isClientSide) {
            return;
        }
        long now = level.getGameTime();
        for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(pos).inflate(AirSystemConfig.sirenRadius()))) {
            if (!allClear) {
                villager.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, now);
            } else if (villager.getBrain().hasMemoryValue(MemoryModuleType.HEARD_BELL_TIME)) {
                villager.getBrain().eraseMemory(MemoryModuleType.HEARD_BELL_TIME);
                villager.getBrain().eraseMemory(MemoryModuleType.HIDING_PLACE);
                villager.getBrain().updateActivityFromSchedule(level.getDayTime(), now);
            }
        }
    }
}
