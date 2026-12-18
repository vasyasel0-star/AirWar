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
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level$ExplosionInteraction
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.LightBlock
 *  net.minecraft.world.level.block.StainedGlassPaneBlock
 *  net.minecraft.world.level.block.TransparentBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.rbxlu.airsystem.util;

import com.rbxlu.airsystem.network.payload.ImpactPayload;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.registry.ModTags;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.SbwCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.rbxlu.airsystem.network.ModNetwork;

public final class ImpactEffects {
    private static final List<Shockwave> ACTIVE_WAVES = new ArrayList<Shockwave>();
    private static final List<Flare> FLARES = new ArrayList<Flare>();

    public static void detonateWarhead(ServerLevel serverLevel, Vec3 vec3, float f, boolean bl, int n, @Nullable Entity entity) {
        SbwCompat.damageVehicles(serverLevel, vec3, f, entity);
        serverLevel.explode(entity, serverLevel.damageSources().explosion(entity, null), null, vec3.x, vec3.y, vec3.z, f * AirSystemConfig.blastPower(), bl, Level.ExplosionInteraction.TNT, false);
        ImpactEffects.throwEntities(serverLevel, vec3, f);
        if (AirSystemConfig.startFires()) {
            ImpactEffects.igniteArea(serverLevel, vec3, bl ? Math.max(3, (int)(f * 1.6f)) : 2);
        }
        ImpactEffects.flare(serverLevel, vec3, 15, 20);
        if (n > 0 && AirSystemConfig.breakWindows()) {
            ImpactEffects.queueShockwave(serverLevel, vec3, n);
        }
        ImpactEffects.broadcastImpact(serverLevel, vec3, f, bl, false);
    }

    public static void crashWreck(ServerLevel serverLevel, Vec3 vec3, @Nullable Entity entity) {
        serverLevel.explode(entity, serverLevel.damageSources().explosion(entity, null), null, vec3.x, vec3.y, vec3.z, 1.6f, false, Level.ExplosionInteraction.TNT);
        ImpactEffects.queueShockwave(serverLevel, vec3, 6);
        if (AirSystemConfig.startFires() && serverLevel.random.nextBoolean()) {
            ImpactEffects.igniteArea(serverLevel, vec3, 2);
        }
        ImpactEffects.flare(serverLevel, vec3, 11, 4);
        ImpactEffects.broadcastImpact(serverLevel, vec3, 1.6f, false, true);
    }

    /**
     * Rocket start from a launcher: tells nearby clients to draw the smoke plume and lights the pad.
     * Does nothing for drones that are not on a launcher (and for multirotors / FPV).
     */
    public static void launchFx(ServerLevel serverLevel, com.rbxlu.airsystem.content.drone.DroneFlight flight, BlockPos pad) {
        if (flight == null || !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher((BlockGetter)serverLevel, pad)) {
            return;
        }
        com.rbxlu.airsystem.content.drone.DroneKind kind = flight.kind();
        if (kind.getLaunch() == com.rbxlu.airsystem.content.drone.DroneKind.Launch.VERTICAL) {
            return;
        }
        Vec3 at = new Vec3(pad.getX() + 0.5, pad.getY() + 0.05, pad.getZ() + 0.5);
        ModNetwork.sendToAllAround(serverLevel, at, 1200.0, new com.rbxlu.airsystem.network.payload.LaunchFxPayload(flight.netId(), at.x, at.y, at.z, flight.yaw(), kind.getLength()));
        ImpactEffects.flare(serverLevel, at.add(0.0, 0.5, 0.0), 15, 45);
    }

    private static void throwEntities(ServerLevel serverLevel, Vec3 vec3, float f) {
        double d = (double)f * 3.0;
        AABB aABB = new AABB(vec3.x - d, vec3.y - d, vec3.z - d, vec3.x + d, vec3.y + d, vec3.z + d);
        for (Entity entity : serverLevel.getEntities((Entity)null, aABB, Entity::isPushable)) {
            Vec3 vec32 = entity.position().add(0.0, (double)entity.getBbHeight() * 0.5, 0.0).subtract(vec3);
            double d2 = vec32.length();
            if (d2 > d || d2 < 1.0E-4) continue;
            double d3 = 1.0 - d2 / d;
            Vec3 vec33 = vec32.scale(1.0 / d2).scale(d3 * d3 * (double)f * 0.55);
            entity.setDeltaMovement(entity.getDeltaMovement().add(vec33.x, vec33.y + d3 * 0.35, vec33.z));
            entity.hurtMarked = true;
        }
    }

    private static void igniteArea(ServerLevel serverLevel, Vec3 vec3, int n) {
        BlockPos blockPos = BlockPos.containing((Position)vec3);
        int n2 = n * n;
        for (int i = 0; i < n2; ++i) {
            BlockPos blockPos2 = blockPos.offset(serverLevel.random.nextInt(n * 2 + 1) - n, serverLevel.random.nextInt(5) - 2, serverLevel.random.nextInt(n * 2 + 1) - n);
            if (blockPos2.distSqr((Vec3i)blockPos) > (double)n * (double)n || !serverLevel.getBlockState(blockPos2).isAir() || !serverLevel.getBlockState(blockPos2.below()).isSolidRender((BlockGetter)serverLevel, blockPos2.below())) continue;
            serverLevel.setBlockAndUpdate(blockPos2, Blocks.FIRE.defaultBlockState());
        }
    }

    private static void flare(ServerLevel serverLevel, Vec3 vec3, int n, int n2) {
        BlockPos blockPos = BlockPos.containing((Position)vec3);
        for (int i = 0; i < 3; ++i) {
            BlockPos blockPos2 = blockPos.above(i);
            if (!serverLevel.isLoaded(blockPos2) || !serverLevel.getBlockState(blockPos2).isAir()) continue;
            serverLevel.setBlock(blockPos2, (BlockState)Blocks.LIGHT.defaultBlockState().setValue((Property)LightBlock.LEVEL, (Comparable)Integer.valueOf(n)), 2);
            FLARES.add(new Flare(serverLevel, blockPos2, serverLevel.getGameTime() + (long)n2));
            return;
        }
    }

    private static void putOut(Flare flare) {
        if (flare.level().isLoaded(flare.pos()) && flare.level().getBlockState(flare.pos()).is(Blocks.LIGHT)) {
            flare.level().setBlock(flare.pos(), Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void queueShockwave(ServerLevel serverLevel, Vec3 vec3, int n) {
        BlockPos blockPos2 = BlockPos.containing((Position)vec3);
        int n2 = Math.min(n, 16);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        BlockPos.betweenClosedStream((BlockPos)blockPos2.offset(-n, -n2, -n), (BlockPos)blockPos2.offset(n, n2, n)).forEach(blockPos -> {
            if (blockPos.distToCenterSqr((Position)vec3) > (double)n * (double)n) {
                return;
            }
            if (ImpactEffects.isFragile(serverLevel.getBlockState(blockPos))) {
                arrayList.add(blockPos.immutable());
            }
        });
        if (arrayList.isEmpty()) {
            return;
        }
        arrayList.sort(Comparator.comparingDouble(blockPos -> blockPos.distToCenterSqr((Position)vec3)));
        ACTIVE_WAVES.add(new Shockwave(serverLevel, vec3, n, arrayList));
    }

    public static boolean isFragile(BlockState blockState) {
        if (blockState.isAir()) {
            return false;
        }
        if (blockState.is(ModTags.Blocks.SHOCKWAVE_FRAGILE)) {
            return true;
        }
        return blockState.getBlock() instanceof AbstractGlassBlock || blockState.getBlock() instanceof StainedGlassPaneBlock || blockState.is(Blocks.GLASS_PANE) || blockState.is(Blocks.TINTED_GLASS);
    }

    private static void broadcastImpact(ServerLevel serverLevel, Vec3 vec3, float f, boolean bl, boolean bl2) {
        ImpactPayload impactPayload = new ImpactPayload(vec3.x, vec3.y, vec3.z, f, bl, bl2);
        // the picture is sent much farther than the sound radius, otherwise a far explosion is invisible for everybody who is not next to it
        double vis = Math.max(AirSystemConfig.distantSoundRadius(), 2048.0);
        double d = vis * vis;
        for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (!(serverPlayer.position().distanceToSqr(vec3) <= d)) continue;
            ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, impactPayload);
        }
    }

    public static void hitSparks(ServerLevel serverLevel, Vec3 vec3) {
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.CRIT, vec3.x, vec3.y, vec3.z, 8, 0.15, 0.15, 0.15, 0.05);
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.SMOKE, vec3.x, vec3.y, vec3.z, 4, 0.1, 0.1, 0.1, 0.01);
    }

    public static void tick() {
        FLARES.removeIf(flare -> {
            if (flare.level().getGameTime() < flare.until()) {
                return false;
            }
            ImpactEffects.putOut(flare);
            return true;
        });
        Iterator<Shockwave> iterator = ACTIVE_WAVES.iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().tick()) continue;
            iterator.remove();
        }
    }

    public static void clear() {
        FLARES.forEach(ImpactEffects::putOut);
        FLARES.clear();
        ACTIVE_WAVES.clear();
    }

    private ImpactEffects() {
    }

    private record Flare(ServerLevel level, BlockPos pos, long until) {
    }

    private static final class Shockwave {
        private final ServerLevel level;
        private final Vec3 origin;
        private final int maxRadius;
        private final List<BlockPos> fragile;
        private int tick;
        private int cursor;
        private int soundCooldown;

        private Shockwave(ServerLevel serverLevel, Vec3 vec3, int n, List<BlockPos> list) {
            this.level = serverLevel;
            this.origin = vec3;
            this.maxRadius = n;
            this.fragile = list;
        }

        private boolean tick() {
            BlockPos blockPos;
            ++this.tick;
            double d = (double)this.maxRadius * ((double)this.tick / (double)AirSystemConfig.shockwaveTicks());
            boolean bl = false;
            while (this.cursor < this.fragile.size() && !((blockPos = this.fragile.get(this.cursor)).distToCenterSqr((Position)this.origin) > d * d)) {
                ++this.cursor;
                BlockState blockState = this.level.getBlockState(blockPos);
                if (!ImpactEffects.isFragile(blockState)) continue;
                double d2 = Math.sqrt(blockPos.distToCenterSqr((Position)this.origin));
                double d3 = 1.0 - d2 / ((double)this.maxRadius + 1.0) * 0.85;
                if (this.level.random.nextDouble() > d3) continue;
                this.level.destroyBlock(blockPos, false);
                this.level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, blockState), (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.05);
                bl = true;
            }
            if (bl && --this.soundCooldown <= 0) {
                this.soundCooldown = 3;
                double d4 = Math.max(4.0, d);
                Vec3 vec3 = this.origin.add((this.level.random.nextDouble() - 0.5) * d4, 0.0, (this.level.random.nextDouble() - 0.5) * d4);
                this.level.playSound(null, vec3.x, vec3.y, vec3.z, (SoundEvent)ModSounds.WINDOW_SHATTER.get(), SoundSource.BLOCKS, 1.1f, 0.9f + this.level.random.nextFloat() * 0.3f);
            }
            return this.cursor >= this.fragile.size() || this.tick > AirSystemConfig.shockwaveTicks() + 4;
        }
    }
}

