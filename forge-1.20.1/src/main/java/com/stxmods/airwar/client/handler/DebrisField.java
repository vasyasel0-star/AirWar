/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.stxmods.airwar.client.model.DebrisModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class DebrisField {
    private static final int MAX_PIECES = 400;
    private static final double GRAVITY = 0.045;
    private static final int RESTING_TICKS = 600;
    private static final int SINKING_TICKS = 40;
    private static final List<Piece> PIECES = new ArrayList<Piece>();
    @Nullable
    private static DebrisModel model;

    public static void spawn(DebrisPayload debrisPayload) {
        ClientLevel clientLevel = Minecraft.getInstance().level;
        if (clientLevel == null || debrisPayload.kind() < 0 || debrisPayload.kind() >= DroneKind.values().length) {
            return;
        }
        DroneKind droneKind = DroneKind.values()[debrisPayload.kind()];
        RandomSource randomSource = clientLevel.getRandom();
        Vec3 vec3 = new Vec3(debrisPayload.x(), debrisPayload.y(), debrisPayload.z());
        Vec3 vec32 = new Vec3((double)debrisPayload.velocity().x(), (double)debrisPayload.velocity().y(), (double)debrisPayload.velocity().z());
        float f = Mth.clamp((float)(droneKind.getLength() / 3.5f), (float)0.45f, (float)1.6f);
        int n = Mth.clamp((int)Math.round(6.0f + droneKind.getLength() * 3.0f), (int)8, (int)26);
        if (!debrisPayload.airburst()) {
            n = Math.max(5, n / 2);
        }
        Burst burst = new Burst();
        for (int i = 0; i < n; ++i) {
            Vec3 vec33 = new Vec3(randomSource.nextGaussian(), randomSource.nextGaussian(), randomSource.nextGaussian()).normalize().scale(0.12 + randomSource.nextDouble() * 0.35);
            Vec3 vec34 = debrisPayload.airburst() ? vec32.scale(0.55 + randomSource.nextDouble() * 0.3).add(vec33).add(0.0, 0.08, 0.0) : new Vec3(vec33.x * 1.3, 0.2 + randomSource.nextDouble() * 0.35, vec33.z * 1.3);
            int n2 = randomSource.nextInt(DebrisModel.shapes());
            float f2 = f * (0.6f + randomSource.nextFloat() * 0.8f);
            boolean bl = randomSource.nextFloat() < (debrisPayload.airburst() ? 0.3f : 0.45f);
            Vec3 vec35 = vec3.add((randomSource.nextDouble() - 0.5) * (double)droneKind.getWingspan() * 0.5, (randomSource.nextDouble() - 0.5) * 0.4, (randomSource.nextDouble() - 0.5) * (double)droneKind.getLength() * 0.5);
            PIECES.add(new Piece(droneKind, n2, f2, bl, burst, vec35, vec34, randomSource));
        }
        while (PIECES.size() > 400) {
            PIECES.remove(0);
        }
    }

    public static void tick() {
        ClientLevel clientLevel = Minecraft.getInstance().level;
        if (clientLevel == null) {
            PIECES.clear();
            return;
        }
        if (PIECES.isEmpty()) {
            return;
        }
        RandomSource randomSource = clientLevel.getRandom();
        Iterator<Piece> iterator = PIECES.iterator();
        while (iterator.hasNext()) {
            Piece piece = iterator.next();
            ++piece.age;
            piece.previous = piece.position;
            if (piece.resting()) {
                ++piece.rested;
                if (piece.burning && piece.rested < 300 && randomSource.nextInt(4) == 0) {
                    clientLevel.addParticle((ParticleOptions)ParticleTypes.SMOKE, piece.position.x, piece.position.y + 0.1, piece.position.z, 0.0, 0.04, 0.0);
                }
                if (piece.rested > 60) {
                    piece.position = piece.position.subtract(0.0, 0.02, 0.0);
                }
                if (piece.rested <= 70) continue;
                iterator.remove();
                continue;
            }
            DebrisField.fly(clientLevel, piece, randomSource);
            DebrisField.trail(clientLevel, piece, randomSource);
            if (piece.age <= 1200 && !(piece.position.y < (double)(clientLevel.getMinBuildHeight() - 16))) continue;
            iterator.remove();
        }
    }

    private static void fly(ClientLevel clientLevel, Piece piece, RandomSource randomSource) {
        Vec3 vec3;
        BlockPos blockPos;
        boolean bl = DebrisModel.isSheet(piece.shape);
        double d = bl ? 0.94 : 0.985;
        Vec3 vec32 = piece.velocity.scale(d).add(0.0, -0.045 * (bl ? 0.6 : 1.0), 0.0);
        if (bl) {
            vec32 = vec32.add((randomSource.nextDouble() - 0.5) * 0.03, 0.0, (randomSource.nextDouble() - 0.5) * 0.03);
        }
        if (!clientLevel.getBlockState(blockPos = BlockPos.containing((Position)(vec3 = piece.position.add(vec32)))).getCollisionShape((BlockGetter)clientLevel, blockPos).isEmpty()) {
            float f = DebrisModel.halfHeight(piece.shape) * piece.scale;
            double d2 = (double)blockPos.getY() + clientLevel.getBlockState(blockPos).getCollisionShape((BlockGetter)clientLevel, blockPos).max(Direction.Axis.Y);
            vec3 = new Vec3(vec3.x, d2 + (double)f, vec3.z);
            if (Math.abs(vec32.y) < 0.12) {
                piece.rested = 0;
                piece.velocity = Vec3.ZERO;
                piece.pitch = (float)Math.round(piece.pitch / 180.0f) * 180.0f;
                piece.roll = (float)Math.round(piece.roll / 180.0f) * 180.0f;
                DebrisField.land(clientLevel, piece);
            } else {
                vec32 = new Vec3(vec32.x * 0.55, -vec32.y * 0.3, vec32.z * 0.55);
                piece.spinYaw *= 0.5f;
                piece.spinPitch *= 0.5f;
                piece.spinRoll *= 0.5f;
                DebrisField.land(clientLevel, piece);
            }
        }
        piece.position = vec3;
        piece.velocity = vec32;
        piece.yaw += piece.spinYaw;
        piece.pitch += piece.spinPitch;
        piece.roll += piece.spinRoll;
    }

    private static void land(ClientLevel clientLevel, Piece piece) {
        if (piece.burst.heard) {
            return;
        }
        piece.burst.heard = true;
        clientLevel.playLocalSound(piece.position.x, piece.position.y, piece.position.z, (SoundEvent)ModSounds.DEBRIS_FALL.get(), SoundSource.BLOCKS, 1.4f, 0.85f + clientLevel.getRandom().nextFloat() * 0.3f, true);
    }

    private static void trail(ClientLevel clientLevel, Piece piece, RandomSource randomSource) {
        Vec3 vec3 = piece.position;
        if (piece.burning) {
            clientLevel.addParticle((ParticleOptions)ParticleTypes.FLAME, vec3.x, vec3.y, vec3.z, 0.0, 0.01, 0.0);
            clientLevel.addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, vec3.x, vec3.y, vec3.z, 0.0, 0.02, 0.0);
        } else if (piece.age < 60 && randomSource.nextInt(3) == 0) {
            clientLevel.addParticle((ParticleOptions)ParticleTypes.SMOKE, vec3.x, vec3.y, vec3.z, 0.0, 0.01, 0.0);
        }
    }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || PIECES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (model == null) {
            model = new DebrisModel(minecraft.getEntityModels().bakeLayer(ModModelLayers.DEBRIS));
        }
        float f = renderLevelStageEvent.getPartialTick();
        Vec3 vec3 = renderLevelStageEvent.getCamera().getPosition();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (Piece piece : PIECES) {
            Vec3 vec32 = piece.previous.lerp(piece.position, (double)f);
            if (vec32.distanceToSqr(vec3) > 65536.0) continue;
            float f2 = piece.resting() ? 0.0f : f;
            poseStack.pushPose();
            poseStack.translate(vec32.x - vec3.x, vec32.y - vec3.y, vec32.z - vec3.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(piece.yaw + piece.spinYaw * f2));
            poseStack.mulPose(Axis.XP.rotationDegrees(piece.pitch + piece.spinPitch * f2));
            poseStack.mulPose(Axis.ZP.rotationDegrees(piece.roll + piece.spinRoll * f2));
            poseStack.scale(piece.scale, piece.scale, piece.scale);
            mutableBlockPos.set(Mth.floor((double)vec32.x), Mth.floor((double)(vec32.y + 0.5)), Mth.floor((double)vec32.z));
            int n = piece.burning ? -9805222 : -1;
            model.piece(piece.shape).render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)piece.kind.texture())), LevelRenderer.getLightColor((BlockAndTintGetter)minecraft.level, (BlockPos)mutableBlockPos), OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
            poseStack.popPose();
        }
        bufferSource.endBatch();
    }

    public static void clear() {
        PIECES.clear();
        model = null;
    }

    private DebrisField() {
    }

    private static final class Burst {
        boolean heard;

        private Burst() {
        }
    }

    private static final class Piece {
        final DroneKind kind;
        final int shape;
        final float scale;
        final boolean burning;
        final Burst burst;
        Vec3 position;
        Vec3 previous;
        Vec3 velocity;
        float yaw;
        float pitch;
        float roll;
        float spinYaw;
        float spinPitch;
        float spinRoll;
        int age;
        int rested = -1;

        Piece(DroneKind droneKind, int n, float f, boolean bl, Burst burst, Vec3 vec3, Vec3 vec32, RandomSource randomSource) {
            this.kind = droneKind;
            this.shape = n;
            this.scale = f;
            this.burning = bl;
            this.burst = burst;
            this.position = vec3;
            this.previous = vec3;
            this.velocity = vec32;
            this.yaw = randomSource.nextFloat() * 360.0f;
            this.pitch = randomSource.nextFloat() * 360.0f;
            this.roll = randomSource.nextFloat() * 360.0f;
            this.spinYaw = (randomSource.nextFloat() - 0.5f) * 40.0f;
            this.spinPitch = (randomSource.nextFloat() - 0.5f) * 40.0f;
            this.spinRoll = (randomSource.nextFloat() - 0.5f) * 40.0f;
        }

        boolean resting() {
            return this.rested >= 0;
        }
    }
}

