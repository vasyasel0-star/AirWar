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
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.client.handler;

import com.rbxlu.airsystem.client.handler.BlastOverlay;
import com.stxmods.airwar.client.handler.Fireballs;
import com.rbxlu.airsystem.client.handler.ScreenShakeHandler;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ImpactVisuals {
    private static final double SHOCK_SPEED = 2.4;
    private static final int SHOCK_TICKS = 18;
    private static final int COLUMN_TICKS = 150;
    private static final List<DelayedSound> PENDING = new ArrayList<DelayedSound>();
    private static final List<Blast> BLASTS = new ArrayList<Blast>();

    public static void spawn(Vec3 vec3, float f, boolean bl, boolean bl2) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel clientLevel = minecraft.level;
        if (clientLevel == null || minecraft.player == null) {
            return;
        }
        double d = minecraft.player.position().distanceTo(vec3);
        try { ScreenShakeHandler.add(vec3, f * (bl2 ? 0.5f : 1.0f)); } catch (Throwable t) { com.stxmods.airwar.util.RC.log(t); }
        try { ImpactVisuals.queueSounds(vec3, f, d); } catch (Throwable t) { com.stxmods.airwar.util.RC.log(t); }
        try { Fireballs.spawn(vec3, f, bl, bl2, clientLevel.random); } catch (Throwable t) { com.stxmods.airwar.util.RC.log(t); }
        float f2 = (float)Mth.clamp((double)(1.35 - d / 130.0), (double)0.0, (double)1.0);
        if (f2 <= 0.0f) {
            return;
        }
        ImpactVisuals.flash(minecraft, vec3, f, d, bl2);
        ImpactVisuals.fireball(clientLevel, vec3, f, bl, f2);
        BLASTS.add(new Blast(vec3, f, bl, bl2, f2));
    }

    private static void flash(Minecraft minecraft, Vec3 vec3, float f, double d, boolean bl) {
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        Vec3 vec32 = minecraft.player.getEyePosition();
        boolean bl2 = minecraft.level.clip(new ClipContext(vec32, vec3, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, (Entity)minecraft.player)).getType() == HitResult.Type.MISS;
        float f2 = (float)((double)f / (d * 0.14 + 2.2));
        if (!bl2) {
            f2 *= 0.22f;
        }
        if (bl) {
            f2 *= 0.5f;
        }
        BlastOverlay.flash(Mth.clamp((float)f2, (float)0.0f, (float)1.0f));
    }

    private static void fireball(ClientLevel clientLevel, Vec3 vec3, float f, boolean bl, float f2) {
        double d;
        double d2;
        int n;
        clientLevel.addParticle((ParticleOptions)ParticleTypes.FLASH, vec3.x, vec3.y + 0.5, vec3.z, 0.0, 0.0, 0.0);
        clientLevel.addParticle((ParticleOptions)ParticleTypes.EXPLOSION_EMITTER, vec3.x, vec3.y + 0.4, vec3.z, 0.0, 0.0, 0.0);
        int n2 = (int)(f * 16.0f * f2);
        for (n = 0; n < n2; ++n) {
            double d3 = clientLevel.random.nextDouble() * Math.PI * 2.0;
            double d4 = clientLevel.random.nextDouble() * Math.PI * 0.6 - 0.15;
            double d5 = 0.2 + clientLevel.random.nextDouble() * (double)f * 0.2;
            double d6 = Math.cos(d3) * Math.cos(d4) * d5;
            double d7 = Math.sin(d4) * d5;
            double d8 = Math.sin(d3) * Math.cos(d4) * d5;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.FLAME, vec3.x, vec3.y + 0.4, vec3.z, d6, d7, d8);
            if (n % 2 == 0) {
                clientLevel.addParticle((ParticleOptions)ParticleTypes.SMALL_FLAME, vec3.x, vec3.y + 0.4, vec3.z, d6 * 1.4, d7 * 1.4, d8 * 1.4);
            }
            if (n % 3 == 0) {
                clientLevel.addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, vec3.x, vec3.y + 0.5, vec3.z, d6 * 0.5, d7 * 0.5, d8 * 0.5);
            }
            if (!bl || n % 4 != 0) continue;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.LAVA, vec3.x, vec3.y + 0.3, vec3.z, d6, d7, d8);
        }
        n = (int)(f * 5.0f * f2);
        for (int i = 0; i < n; ++i) {
            double d9 = clientLevel.random.nextDouble() * Math.PI * 2.0;
            d2 = clientLevel.random.nextDouble() * Math.PI * 0.55;
            d = 0.6 + clientLevel.random.nextDouble() * (double)f * 0.35;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.FIREWORK, vec3.x, vec3.y + 0.5, vec3.z, Math.cos(d9) * Math.cos(d2) * d, Math.sin(d2) * d, Math.sin(d9) * Math.cos(d2) * d);
        }
        BlockState blockState = clientLevel.getBlockState(BlockPos.containing((Position)vec3).below());
        if (!blockState.isAir()) {
            int n3 = (int)(f * 10.0f * f2);
            for (int i = 0; i < n3; ++i) {
                d2 = clientLevel.random.nextDouble() * Math.PI * 2.0;
                d = 0.25 + clientLevel.random.nextDouble() * (double)f * 0.18;
                clientLevel.addParticle((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec3.x, vec3.y + 0.2, vec3.z, Math.cos(d2) * d, 0.35 + clientLevel.random.nextDouble() * 0.5, Math.sin(d2) * d);
            }
        }
    }

    private static void queueSounds(Vec3 vec3, float f, double d) {
        int n = (int)(d / 17.0);
        if (d < 48.0) {
            PENDING.add(new DelayedSound(vec3, (SoundEvent)ModSounds.EXPLOSION_NEAR.get(), Math.min(2.0f + f * 0.6f, 8.0f), 0.9f + (float)Math.random() * 0.2f, n));
            PENDING.add(new DelayedSound(vec3, (SoundEvent)ModSounds.EXPLOSION_DISTANT.get(), Math.min(1.5f + f * 0.4f, 6.0f), 0.75f, n + 1));
            PENDING.add(new DelayedSound(vec3, (SoundEvent)ModSounds.DEBRIS_FALL.get(), 1.8f, 1.0f, n + 14));
        } else {
            float f2 = (float)Mth.clamp((double)(6.0 - d / 60.0), (double)1.0, (double)6.0);
            PENDING.add(new DelayedSound(vec3, (SoundEvent)ModSounds.EXPLOSION_DISTANT.get(), f2, 0.8f, n));
        }
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel clientLevel = minecraft.level;
        if (clientLevel == null) {
            ImpactVisuals.clear();
            return;
        }
        ImpactVisuals.tickSounds(clientLevel);
        Iterator<Blast> iterator = BLASTS.iterator();
        while (iterator.hasNext()) {
            Blast blast = iterator.next();
            ++blast.age;
            if (ImpactVisuals.advance(clientLevel, blast)) continue;
            iterator.remove();
        }
    }

    private static boolean advance(ClientLevel clientLevel, Blast blast) {
        if (blast.age <= 5) {
            ImpactVisuals.expandingFire(clientLevel, blast);
        }
        if (blast.age <= 18) {
            ImpactVisuals.groundWave(clientLevel, blast);
            ImpactVisuals.airRing(clientLevel, blast);
        }
        if (blast.age <= 150) {
            ImpactVisuals.smokeColumn(clientLevel, blast);
            return true;
        }
        return false;
    }

    private static void expandingFire(ClientLevel clientLevel, Blast blast) {
        int n = (int)(blast.power * 4.0f * blast.detail);
        double d = (double)blast.power * 0.35 * (double)blast.age;
        for (int i = 0; i < n; ++i) {
            double d2 = clientLevel.random.nextDouble() * Math.PI * 2.0;
            double d3 = clientLevel.random.nextDouble() * Math.PI - 1.5707963267948966;
            double d4 = blast.at.x + Math.cos(d2) * Math.cos(d3) * d;
            double d5 = blast.at.y + 0.5 + Math.sin(d3) * d * 0.7;
            double d6 = blast.at.z + Math.sin(d2) * Math.cos(d3) * d;
            clientLevel.addParticle((ParticleOptions)(blast.age < 3 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE), d4, d5, d6, 0.0, 0.02, 0.0);
        }
    }

    private static void groundWave(ClientLevel clientLevel, Blast blast) {
        double d;
        int n;
        double d2 = 2.4 * (double)blast.age * Math.min(1.0, (double)blast.power / 4.0 + 0.4);
        int n2 = (int)Mth.clamp((double)(d2 * 3.0 * (double)blast.detail), (double)6.0, (double)90.0);
        double d3 = 1.0 - (double)blast.age / 18.0;
        for (n = 0; n < n2; ++n) {
            d = Math.PI * 2 * (double)n / (double)n2 + clientLevel.random.nextDouble() * 0.1;
            double d4 = blast.at.x + Math.cos(d) * d2;
            double d5 = blast.at.z + Math.sin(d) * d2;
            double d6 = blast.at.y + 0.1;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.SMOKE, d4, d6, d5, Math.cos(d) * 0.12, 0.04 * d3, Math.sin(d) * 0.12);
            if (n % 3 != 0) continue;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, d4, d6, d5, Math.cos(d) * 0.2, 0.02, Math.sin(d) * 0.2);
        }
        if (blast.age <= 4 && blast.detail > 0.5f) {
            for (n = 0; n < 6; ++n) {
                d = Math.PI * 2 * (double)n / 6.0;
                clientLevel.addParticle((ParticleOptions)ParticleTypes.CLOUD, blast.at.x + Math.cos(d) * d2 * 0.6, blast.at.y + 0.4, blast.at.z + Math.sin(d) * d2 * 0.6, 0.0, 0.0, 0.0);
            }
        }
    }

    private static void airRing(ClientLevel clientLevel, Blast blast) {
        if (blast.age > 10 || blast.detail < 0.4f) {
            return;
        }
        double d = 3.36 * (double)blast.age;
        int n = (int)Mth.clamp((double)(d * 2.0 * (double)blast.detail), (double)8.0, (double)64.0);
        for (int i = 0; i < n; ++i) {
            double d2 = Math.PI * 2 * (double)i / (double)n;
            double d3 = (clientLevel.random.nextDouble() - 0.3) * 0.9;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.CLOUD, blast.at.x + Math.cos(d2) * Math.cos(d3) * d, blast.at.y + 0.8 + Math.sin(d3) * d * 0.5, blast.at.z + Math.sin(d2) * Math.cos(d3) * d, 0.0, 0.01, 0.0);
        }
    }

    private static void smokeColumn(ClientLevel clientLevel, Blast blast) {
        int n;
        int n2 = Math.max(2, (int)(blast.power * 2.4f * blast.detail));
        double d = (double)blast.age * 0.07;
        double d2 = (double)blast.power * (0.3 + (double)blast.age * 0.008);
        for (n = 0; n < n2; ++n) {
            double d3 = clientLevel.random.nextDouble() * Math.PI * 2.0;
            double d4 = clientLevel.random.nextDouble() * d2;
            double d5 = blast.at.x + Math.cos(d3) * d4;
            double d6 = blast.at.z + Math.sin(d3) * d4;
            double d7 = blast.at.y + 0.6 + d * clientLevel.random.nextDouble();
            clientLevel.addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, d5, d7, d6, Math.cos(d3) * 0.015, 0.06 + clientLevel.random.nextDouble() * 0.05, Math.sin(d3) * 0.015);
            if (n % 2 != 0) continue;
            clientLevel.addParticle((ParticleOptions)ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, d5, d7, d6, 0.0, 0.02 + clientLevel.random.nextDouble() * 0.03, 0.0);
        }
        if (blast.age < 26) {
            n = Math.max(1, (int)(blast.power * 0.8f * blast.detail));
            for (int i = 0; i < n; ++i) {
                double d8 = clientLevel.random.nextDouble() * Math.PI * 2.0;
                double d9 = clientLevel.random.nextDouble() * d2 * 0.6;
                clientLevel.addParticle((ParticleOptions)ParticleTypes.FLAME, blast.at.x + Math.cos(d8) * d9, blast.at.y + 0.4 + clientLevel.random.nextDouble() * d * 0.5, blast.at.z + Math.sin(d8) * d9, 0.0, 0.05 + clientLevel.random.nextDouble() * 0.06, 0.0);
            }
        }
        if (blast.incendiary && blast.age % 3 == 0) {
            clientLevel.addParticle((ParticleOptions)ParticleTypes.ASH, blast.at.x + (clientLevel.random.nextDouble() - 0.5) * d2 * 2.0, blast.at.y + 1.0 + d, blast.at.z + (clientLevel.random.nextDouble() - 0.5) * d2 * 2.0, 0.0, 0.0, 0.0);
        }
    }

    private static void tickSounds(ClientLevel clientLevel) {
        if (PENDING.isEmpty()) {
            return;
        }
        ArrayList<DelayedSound> arrayList = new ArrayList<DelayedSound>();
        PENDING.removeIf(delayedSound -> {
            if (delayedSound.delay() <= 0) {
                arrayList.add(delayedSound);
                return true;
            }
            return false;
        });
        for (DelayedSound delayedSound2 : arrayList) {
            clientLevel.playLocalSound(delayedSound2.at().x, delayedSound2.at().y, delayedSound2.at().z, delayedSound2.sound(), SoundSource.BLOCKS, delayedSound2.volume(), delayedSound2.pitch(), false);
        }
        PENDING.replaceAll(delayedSound -> new DelayedSound(delayedSound.at(), delayedSound.sound(), delayedSound.volume(), delayedSound.pitch(), delayedSound.delay() - 1));
    }

    public static void clear() {
        PENDING.clear();
        BLASTS.clear();
    }

    private ImpactVisuals() {
    }

    private static final class Blast {
        private final Vec3 at;
        private final float power;
        private final boolean incendiary;
        private final boolean wreck;
        private final float detail;
        private int age;

        private Blast(Vec3 vec3, float f, boolean bl, boolean bl2, float f2) {
            this.at = vec3;
            this.power = f;
            this.incendiary = bl;
            this.wreck = bl2;
            this.detail = f2;
        }
    }

    private record DelayedSound(Vec3 at, SoundEvent sound, float volume, float pitch, int delay) {
    }
}

