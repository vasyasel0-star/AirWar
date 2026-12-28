/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ViewportEvent;

/** Shake driven by one shared "stress" value; a blast is felt when its shockwave reaches the player. */
public final class CameraShake {
    private static final float BLOCKS_PER_TICK = 17.0F;
    private static final ArrayDeque<Wave> waves = new ArrayDeque<>();
    private static float stress;
    private static int clock;

    private record Wave(int arrival, float strength) {}

    public static void add(Vec3 source, float power) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        double distance = player.position().distanceTo(source);
        double reach = 96.0;
        if (distance >= reach) return;
        float closeness = 1.0F - (float) (distance / reach);
        float strength = Mth.clamp(Mth.sqrt(power) * 0.3F * closeness, 0.0F, 1.0F);
        waves.add(new Wave(clock + (int) (distance / BLOCKS_PER_TICK), strength));
    }

    public static void tick() {
        clock++;
        stress = Math.max(0.0F, stress - 0.028F);
        waves.removeIf(wave -> {
            if (wave.arrival() > clock) return false;
            stress = Math.min(1.0F, stress + wave.strength());
            return true;
        });
    }

    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (stress <= 0.0F) return;
        float time = clock + (float) event.getPartialTick();
        float amount = stress * stress * 7.0F;
        event.setYaw(event.getYaw() + wobble(time, 1.9F) * amount);
        event.setPitch(event.getPitch() + wobble(time, 2.3F) * amount);
        event.setRoll(event.getRoll() + wobble(time, 1.4F) * amount * 0.8F);
    }

    private static float wobble(float time, float rate) {
        return 0.65F * Mth.sin(time * rate) + 0.35F * Mth.sin(time * rate * 2.7F + rate * 5.0F);
    }

    public static void clear() {
        waves.clear();
        stress = 0.0F;
    }

    private CameraShake() {}
}
