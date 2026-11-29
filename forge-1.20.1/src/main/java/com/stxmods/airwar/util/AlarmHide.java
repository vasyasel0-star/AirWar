/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.entity.ai.memory.MemoryModuleType
 *  net.minecraft.world.entity.npc.Villager
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 */
package com.stxmods.airwar.util;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class AlarmHide {
    private static final double RADIUS = 64.0;

    private AlarmHide() {
    }

    public static void apply(Level level, BlockPos blockPos, boolean bl) {
        try {
            block6: {
                block5: {
                    if (level == null) break block5;
                    Objects.requireNonNull(level);
                    if (!bl) break block6;
                }
                return;
            }
            long l = level.getGameTime();
            for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(blockPos).inflate(64.0))) {
                villager.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, l);
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }
}

