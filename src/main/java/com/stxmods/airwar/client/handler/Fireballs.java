/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 */
package com.stxmods.airwar.client.handler;

import com.stxmods.airwar.client.handler.BlastFx;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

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

