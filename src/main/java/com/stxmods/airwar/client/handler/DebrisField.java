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
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.client.model.DebrisModel;
import com.stxmods.airwar.network.payload.DebrisPayload;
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
        ClientLevel clientLevel = Minecraft.m_91087_().f_91073_;
        if (clientLevel == null || debrisPayload.kind() < 0 || debrisPayload.kind() >= DroneKind.values().length) {
            return;
        }
        DroneKind droneKind = DroneKind.values()[debrisPayload.kind()];
        RandomSource randomSource = clientLevel.m_213780_();
        Vec3 vec3 = new Vec3(debrisPayload.x(), debrisPayload.y(), debrisPayload.z());
        Vec3 vec32 = new Vec3((double)debrisPayload.velocity().x(), (double)debrisPayload.velocity().y(), (double)debrisPayload.velocity().z());
        float f = Mth.m_14036_((float)(droneKind.getLength() / 3.5f), (float)0.45f, (float)1.6f);
        int n = Mth.m_14045_((int)Math.round(6.0f + droneKind.getLength() * 3.0f), (int)8, (int)26);
        if (!debrisPayload.airburst()) {
            n = Math.max(5, n / 2);
        }
        Burst burst = new Burst();
        for (int i = 0; i < n; ++i) {
            Vec3 vec33 = new Vec3(randomSource.m_188583_(), randomSource.m_188583_(), randomSource.m_188583_()).m_82541_().m_82490_(0.12 + randomSource.m_188500_() * 0.35);
            Vec3 vec34 = debrisPayload.airburst() ? vec32.m_82490_(0.55 + randomSource.m_188500_() * 0.3).m_82549_(vec33).m_82520_(0.0, 0.08, 0.0) : new Vec3(vec33.f_82479_ * 1.3, 0.2 + randomSource.m_188500_() * 0.35, vec33.f_82481_ * 1.3);
            int n2 = randomSource.m_188503_(DebrisModel.shapes());
            float f2 = f * (0.6f + randomSource.m_188501_() * 0.8f);
            boolean bl = randomSource.m_188501_() < (debrisPayload.airburst() ? 0.3f : 0.45f);
            Vec3 vec35 = vec3.m_82520_((randomSource.m_188500_() - 0.5) * (double)droneKind.getWingspan() * 0.5, (randomSource.m_188500_() - 0.5) * 0.4, (randomSource.m_188500_() - 0.5) * (double)droneKind.getLength() * 0.5);
            PIECES.add(new Piece(droneKind, n2, f2, bl, burst, vec35, vec34, randomSource));
        }
        while (PIECES.size() > 400) {
            PIECES.remove(0);
        }
    }

    public static void tick() {
        ClientLevel clientLevel = Minecraft.m_91087_().f_91073_;
        if (clientLevel == null) {
            PIECES.clear();
            return;
        }
        if (PIECES.isEmpty()) {
            return;
        }
        RandomSource randomSource = clientLevel.m_213780_();
        Iterator<Piece> iterator = PIECES.iterator();
        while (iterator.hasNext()) {
            Piece piece = iterator.next();
            ++piece.age;
            piece.previous = piece.position;
            if (piece.resting()) {
                ++piece.rested;
                if (piece.burning && piece.rested < 300 && randomSource.m_188503_(4) == 0) {
                    clientLevel.m_7106_((ParticleOptions)ParticleTypes.f_123762_, piece.position.f_82479_, piece.position.f_82480_ + 0.1, piece.position.f_82481_, 0.0, 0.04, 0.0);
                }
                if (piece.rested > 60) {
                    piece.position = piece.position.m_82492_(0.0, 0.02, 0.0);
                }
                if (piece.rested <= 70) continue;
                iterator.remove();
                continue;
            }
            DebrisField.fly(clientLevel, piece, randomSource);
            DebrisField.trail(clientLevel, piece, randomSource);
            if (piece.age <= 1200 && !(piece.position.f_82480_ < (double)(clientLevel.m_141937_() - 16))) continue;
            iterator.remove();
        }
    }

    private static void fly(ClientLevel clientLevel, Piece piece, RandomSource randomSource) {
        Vec3 vec3;
        BlockPos blockPos;
        boolean bl = DebrisModel.isSheet(piece.shape);
        double d = bl ? 0.94 : 0.985;
        Vec3 vec32 = piece.velocity.m_82490_(d).m_82520_(0.0, -0.045 * (bl ? 0.6 : 1.0), 0.0);
        if (bl) {
            vec32 = vec32.m_82520_((randomSource.m_188500_() - 0.5) * 0.03, 0.0, (randomSource.m_188500_() - 0.5) * 0.03);
        }
        if (!clientLevel.m_8055_(blockPos = BlockPos.m_274446_((Position)(vec3 = piece.position.m_82549_(vec32)))).m_60812_((BlockGetter)clientLevel, blockPos).m_83281_()) {
            float f = DebrisModel.halfHeight(piece.shape) * piece.scale;
            double d2 = (double)blockPos.m_123342_() + clientLevel.m_8055_(blockPos).m_60812_((BlockGetter)clientLevel, blockPos).m_83297_(Direction.Axis.Y);
            vec3 = new Vec3(vec3.f_82479_, d2 + (double)f, vec3.f_82481_);
            if (Math.abs(vec32.f_82480_) < 0.12) {
                piece.rested = 0;
                piece.velocity = Vec3.f_82478_;
                piece.pitch = (float)Math.round(piece.pitch / 180.0f) * 180.0f;
                piece.roll = (float)Math.round(piece.roll / 180.0f) * 180.0f;
                DebrisField.land(clientLevel, piece);
            } else {
                vec32 = new Vec3(vec32.f_82479_ * 0.55, -vec32.f_82480_ * 0.3, vec32.f_82481_ * 0.55);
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
        clientLevel.m_7785_(piece.position.f_82479_, piece.position.f_82480_, piece.position.f_82481_, (SoundEvent)ModSounds.DEBRIS_FALL.get(), SoundSource.BLOCKS, 1.4f, 0.85f + clientLevel.m_213780_().m_188501_() * 0.3f, true);
    }

    private static void trail(ClientLevel clientLevel, Piece piece, RandomSource randomSource) {
        Vec3 vec3 = piece.position;
        if (piece.burning) {
            clientLevel.m_7106_((ParticleOptions)ParticleTypes.f_123744_, vec3.f_82479_, vec3.f_82480_, vec3.f_82481_, 0.0, 0.01, 0.0);
            clientLevel.m_7106_((ParticleOptions)ParticleTypes.f_123755_, vec3.f_82479_, vec3.f_82480_, vec3.f_82481_, 0.0, 0.02, 0.0);
        } else if (piece.age < 60 && randomSource.m_188503_(3) == 0) {
            clientLevel.m_7106_((ParticleOptions)ParticleTypes.f_123762_, vec3.f_82479_, vec3.f_82480_, vec3.f_82481_, 0.0, 0.01, 0.0);
        }
    }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || PIECES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        if (model == null) {
            model = new DebrisModel(minecraft.m_167973_().m_171103_(ModModelLayers.DEBRIS));
        }
        float f = renderLevelStageEvent.getPartialTick();
        Vec3 vec3 = renderLevelStageEvent.getCamera().m_90583_();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.m_91269_().m_110104_();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (Piece piece : PIECES) {
            Vec3 vec32 = piece.previous.m_165921_(piece.position, (double)f);
            if (vec32.m_82557_(vec3) > 65536.0) continue;
            float f2 = piece.resting() ? 0.0f : f;
            poseStack.m_85836_();
            poseStack.m_85837_(vec32.f_82479_ - vec3.f_82479_, vec32.f_82480_ - vec3.f_82480_, vec32.f_82481_ - vec3.f_82481_);
            poseStack.m_252781_(Axis.f_252436_.m_252977_(piece.yaw + piece.spinYaw * f2));
            poseStack.m_252781_(Axis.f_252529_.m_252977_(piece.pitch + piece.spinPitch * f2));
            poseStack.m_252781_(Axis.f_252403_.m_252977_(piece.roll + piece.spinRoll * f2));
            poseStack.m_85841_(piece.scale, piece.scale, piece.scale);
            mutableBlockPos.m_122178_(Mth.m_14107_((double)vec32.f_82479_), Mth.m_14107_((double)(vec32.f_82480_ + 0.5)), Mth.m_14107_((double)vec32.f_82481_));
            int n = piece.burning ? -9805222 : -1;
            model.piece(piece.shape).m_104306_(poseStack, bufferSource.m_6299_(RenderType.m_110458_((ResourceLocation)piece.kind.texture())), LevelRenderer.m_109541_((BlockAndTintGetter)minecraft.f_91073_, (BlockPos)mutableBlockPos), OverlayTexture.f_118083_, 1.0f, 1.0f, 1.0f, 1.0f);
            poseStack.m_85849_();
        }
        bufferSource.m_109911_();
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
            this.yaw = randomSource.m_188501_() * 360.0f;
            this.pitch = randomSource.m_188501_() * 360.0f;
            this.roll = randomSource.m_188501_() * 360.0f;
            this.spinYaw = (randomSource.m_188501_() - 0.5f) * 40.0f;
            this.spinPitch = (randomSource.m_188501_() - 0.5f) * 40.0f;
            this.spinRoll = (randomSource.m_188501_() - 0.5f) * 40.0f;
        }

        boolean resting() {
            return this.rested >= 0;
        }
    }
}

