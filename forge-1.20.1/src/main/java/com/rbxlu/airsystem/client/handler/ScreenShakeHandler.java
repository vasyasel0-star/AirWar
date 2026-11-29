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
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 */
package com.rbxlu.airsystem.client.handler;

import com.rbxlu.airsystem.util.AirSystemConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ViewportEvent;

public final class ScreenShakeHandler {
    private static final List<Shake> SHAKES = new ArrayList<Shake>();
    private static final RandomSource RANDOM = RandomSource.create();

    public static void add(Vec3 vec3, float f) {
        int n = Mth.clamp((int)((int)(f * 8.0f)), (int)14, (int)60);
        SHAKES.add(new Shake(vec3, f, n));
    }

    public static void tick() {
        Iterator<Shake> iterator = SHAKES.iterator();
        while (iterator.hasNext()) {
            Shake shake = iterator.next();
            if (++shake.age <= shake.duration) continue;
            iterator.remove();
        }
    }

    public static float currentIntensity() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || SHAKES.isEmpty()) {
            return 0.0f;
        }
        Vec3 vec3 = minecraft.player.position();
        float f = 0.0f;
        for (Shake shake : SHAKES) {
            double d = vec3.distanceTo(shake.origin);
            if (d > AirSystemConfig.shakeRadius()) continue;
            float f2 = (float)(1.0 - d / AirSystemConfig.shakeRadius());
            float f3 = 1.0f - (float)shake.age / (float)shake.duration;
            f += shake.power * f2 * f2 * f3 * 0.9f;
        }
        return Math.min(f, 14.0f);
    }

    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles computeCameraAngles) {
        float f = ScreenShakeHandler.currentIntensity();
        if (f <= 0.001f) {
            return;
        }
        computeCameraAngles.setYaw(computeCameraAngles.getYaw() + (RANDOM.nextFloat() - 0.5f) * f);
        computeCameraAngles.setPitch(computeCameraAngles.getPitch() + (RANDOM.nextFloat() - 0.5f) * f);
        computeCameraAngles.setRoll(computeCameraAngles.getRoll() + (RANDOM.nextFloat() - 0.5f) * f * 0.6f);
    }

    public static void clear() {
        SHAKES.clear();
    }

    private ScreenShakeHandler() {
    }

    private static final class Shake {
        private final Vec3 origin;
        private final float power;
        private final int duration;
        private int age;

        private Shake(Vec3 vec3, float f, int n) {
            this.origin = vec3;
            this.power = f;
            this.duration = n;
        }
    }
}

