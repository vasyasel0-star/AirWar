/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Kept for the existing hooks; the real work is done by {@link BlastFx} (same as in the Forge version). */
public final class Fireballs {
    public static void spawn(Vec3 at, float power, boolean incendiary, boolean wreck, RandomSource random) {
        BlastFx.explosion(at, power, incendiary, wreck, random);
    }

    public static void tick() {
        BlastFx.tick();
    }

    public static void render(RenderLevelStageEvent event) {
        BlastFx.render(event);
    }

    public static void clear() {
        BlastFx.clear();
    }

    private Fireballs() {
    }
}
