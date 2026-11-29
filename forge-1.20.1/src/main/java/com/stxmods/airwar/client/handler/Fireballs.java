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
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class Fireballs {
    private static final ResourceLocation FLASH = Fireballs.texture("flash");
    private static final ResourceLocation[] FIRE = new ResourceLocation[]{Fireballs.texture("fire_0"), Fireballs.texture("fire_1"), Fireballs.texture("fire_2"), Fireballs.texture("fire_3")};
    private static int dbg;
    private static final int FLASH_TICKS = 7;
    private static final double FLASH_REACH = 640.0;
    private static final double FIRE_REACH = 260.0;
    private static final int MAX_BALLS = 48;
    private static final List<Ball> BALLS = new ArrayList<Ball>();

    public static void spawn(Vec3 vec3, float f, boolean bl, boolean bl2, RandomSource randomSource) {
        float f2 = 0.9f + f * (bl2 ? 0.35f : 0.5f);
        int n = Mth.clamp((int)Math.round(5.0f + f * (bl ? 4.0f : 3.0f)), (int)6, (int)34);
        int n2 = 0;
        ArrayList<Puff> arrayList = new ArrayList<Puff>();
        for (int i = 0; i < n; ++i) {
            Vec3 vec32 = new Vec3(randomSource.nextGaussian(), randomSource.nextGaussian() * 0.7 + 0.25, randomSource.nextGaussian()).normalize();
            double d = (double)f2 * 0.45 * Math.sqrt(randomSource.nextDouble());
            int n3 = 12 + randomSource.nextInt(10) + (bl ? 10 : 0);
            int n4 = randomSource.nextInt(4);
            arrayList.add(new Puff(vec32.scale(d), vec32.scale((double)f2 * 0.05).add(0.0, 0.035 + randomSource.nextDouble() * 0.03, 0.0), f2 * (0.55f + randomSource.nextFloat() * 0.6f), randomSource.nextFloat() * 360.0f, (randomSource.nextFloat() - 0.5f) * 8.0f, randomSource.nextInt(FIRE.length), n4, n3));
            n2 = Math.max(n2, n4 + n3);
        }
        Ball ball = new Ball(vec3, f * (bl2 ? 0.6f : 1.0f), Math.max(n2, 7));
        ball.puffs.addAll(arrayList);
        BALLS.add(ball);
        System.out.println("[AirWar] fireball spawned at " + vec3);
        while (BALLS.size() > 48) {
            BALLS.remove(0);
        }
    }

    public static void tick() {
        Iterator<Ball> iterator = BALLS.iterator();
        while (iterator.hasNext()) {
            Ball ball = iterator.next();
            if (++ball.age <= ball.lifetime) continue;
            iterator.remove();
        }
    }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BALLS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (dbg++ % 40 == 0) { System.out.println("[AirWar] fireball render, balls=" + BALLS.size()); }
        float f = renderLevelStageEvent.getPartialTick();
        Camera camera = renderLevelStageEvent.getCamera();
        Vec3 vec3 = camera.getPosition();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        for (Ball ball : BALLS) {
            double d = ball.at.distanceTo(vec3);
            float f2 = (float)ball.age + f;
            if (d < 260.0) {
                for (Puff puff : ball.puffs) {
                    Fireballs.fire(poseStack, (MultiBufferSource)bufferSource, camera, vec3, ball, puff, f2);
                }
            }
            if (!(d < 640.0) || !(f2 < 7.0f)) continue;
            Fireballs.flash(poseStack, (MultiBufferSource)bufferSource, camera, vec3, ball, f2, d);
        }
        bufferSource.endBatch();
    }

    private static void flash(PoseStack poseStack, MultiBufferSource multiBufferSource, Camera camera, Vec3 vec3, Ball ball, float f, double d) {
        float f2 = f / 7.0f;
        float f3 = (1.0f - f2) * (1.0f - f2);
        float f4 = (2.5f + ball.power * 2.2f) * (0.55f + 0.45f * Mth.sqrt((float)f2)) + (float)d * 0.012f;
        Fireballs.billboard(poseStack, multiBufferSource.getBuffer(RenderType.eyes((ResourceLocation)FLASH)), camera, vec3, ball.at, f4, 0.0f, f3, f3 * 0.96f, f3 * 0.85f);
    }

    private static void fire(PoseStack poseStack, MultiBufferSource multiBufferSource, Camera camera, Vec3 vec3, Ball ball, Puff puff, float f) {
        float f2;
        float f3;
        float f4;
        float f5;
        float f6 = f - (float)puff.delay;
        if (f6 <= 0.0f || f6 >= (float)puff.life) {
            return;
        }
        float f7 = f6 / (float)puff.life;
        if (f7 < 0.18f) {
            f5 = f7 / 0.18f;
            f4 = 1.0f;
            f3 = Mth.lerp((float)f5, (float)0.95f, (float)0.62f);
            f2 = Mth.lerp((float)f5, (float)0.75f, (float)0.18f);
        } else if (f7 < 0.55f) {
            f5 = (f7 - 0.18f) / 0.37f;
            f4 = Mth.lerp((float)f5, (float)1.0f, (float)0.78f);
            f3 = Mth.lerp((float)f5, (float)0.62f, (float)0.22f);
            f2 = Mth.lerp((float)f5, (float)0.18f, (float)0.04f);
        } else {
            f5 = (f7 - 0.55f) / 0.45f;
            f4 = Mth.lerp((float)f5, (float)0.78f, (float)0.18f);
            f3 = Mth.lerp((float)f5, (float)0.22f, (float)0.03f);
            f2 = Mth.lerp((float)f5, (float)0.04f, (float)0.01f);
        }
        f5 = 1.0f - f7 * f7;
        Vec3 vec32 = ball.at.add(puff.offset.scale(1.0 + (double)f7 * 1.4)).add(puff.drift.scale((double)f6));
        float f8 = puff.size * (0.45f + 0.75f * Mth.sqrt((float)f7));
        Fireballs.billboard(poseStack, multiBufferSource.getBuffer(RenderType.eyes((ResourceLocation)FIRE[puff.texture])), camera, vec3, vec32, f8, puff.roll + puff.spin * f6, f4 * f5, f3 * f5, f2 * f5);
    }

    private static void billboard(PoseStack poseStack, VertexConsumer vertexConsumer, Camera camera, Vec3 vec3, Vec3 vec32, float f, float f2, float f3, float f4, float f5) {
        poseStack.pushPose();
        poseStack.translate(vec32.x - vec3.x, vec32.y - vec3.y, vec32.z - vec3.z);
        poseStack.mulPose(camera.rotation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(f2));
        poseStack.scale(f, f, f);
        PoseStack.Pose pose = poseStack.last();
        Fireballs.vertex(vertexConsumer, pose, 1.0f, -1.0f, 1.0f, 1.0f, f3, f4, f5);
        Fireballs.vertex(vertexConsumer, pose, 1.0f, 1.0f, 1.0f, 0.0f, f3, f4, f5);
        Fireballs.vertex(vertexConsumer, pose, -1.0f, 1.0f, 0.0f, 0.0f, f3, f4, f5);
        Fireballs.vertex(vertexConsumer, pose, -1.0f, -1.0f, 0.0f, 1.0f, f3, f4, f5);
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer vertexConsumer, PoseStack.Pose pose, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        vertexConsumer.vertex(pose.pose(), f, f2, 0.0f).color(f5, f6, f7, 1.0f).uv(f3, f4).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(pose.normal(), 0.0f, 0.0f, 1.0f).endVertex();
    }

    public static void clear() {
        BALLS.clear();
    }

    private static ResourceLocation texture(String string) {
        return new ResourceLocation((String)"airwar", (String)("textures/effect/" + string + ".png"));
    }

    private Fireballs() {
    }

    private static final class Puff {
        final Vec3 offset;
        final Vec3 drift;
        final float size;
        final float roll;
        final float spin;
        final int texture;
        final int delay;
        final int life;

        Puff(Vec3 vec3, Vec3 vec32, float f, float f2, float f3, int n, int n2, int n3) {
            this.offset = vec3;
            this.drift = vec32;
            this.size = f;
            this.roll = f2;
            this.spin = f3;
            this.texture = n;
            this.delay = n2;
            this.life = n3;
        }
    }

    private static final class Ball {
        final Vec3 at;
        final float power;
        final List<Puff> puffs = new ArrayList<Puff>();
        final int lifetime;
        int age;

        Ball(Vec3 vec3, float f, int n) {
            this.at = vec3;
            this.power = f;
            this.lifetime = n;
        }
    }
}

