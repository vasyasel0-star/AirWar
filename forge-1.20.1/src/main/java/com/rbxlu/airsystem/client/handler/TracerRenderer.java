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
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  org.joml.Matrix4f
 */
package com.rbxlu.airsystem.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.client.handler.TracerFix;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

public final class TracerRenderer {
    private static final int LIFETIME = 5;
    private static final List<Tracer> TRACERS = new ArrayList<Tracer>();

    public static void add(Vec3 vec3, Vec3 vec32) {
        TRACERS.add(new Tracer(vec3, vec32));
        if (TRACERS.size() > 256) {
            TRACERS.remove(0);
        }
    }

    public static void tick() {
        Iterator<Tracer> iterator = TRACERS.iterator();
        while (iterator.hasNext()) {
            if (++iterator.next().age <= 5) continue;
            iterator.remove();
        }
    }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        if (TRACERS.isEmpty() || renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Vec3 vec3 = renderLevelStageEvent.getCamera().getPosition();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-vec3.x, -vec3.y, -vec3.z);
        Matrix4f matrix4f = poseStack.last().pose();
        for (Tracer tracer : TRACERS) {
            float f = 1.0f - (float)tracer.age / 5.0f;
            Vec3 start = TracerFix.start(tracer.from, tracer.to, tracer.age);
            Vec3 end = TracerFix.end(tracer.from, tracer.to, tracer.age);
            Vec3 vec32 = end.subtract(start).normalize();
            vertexConsumer.vertex(matrix4f, (float)start.x, (float)start.y, (float)start.z).color(1.0f, 0.85f, 0.35f, f).normal((float)vec32.x, (float)vec32.y, (float)vec32.z).endVertex();
            vertexConsumer.vertex(matrix4f, (float)end.x, (float)end.y, (float)end.z).color(1.0f, 0.45f, 0.1f, f * 0.6f).normal((float)vec32.x, (float)vec32.y, (float)vec32.z).endVertex();
        }
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }

    public static void clear() {
        TRACERS.clear();
    }

    private TracerRenderer() {
    }

    private static final class Tracer {
        private final Vec3 from;
        private final Vec3 to;
        private int age;

        private Tracer(Vec3 vec3, Vec3 vec32) {
            this.from = vec3;
            this.to = vec32;
        }
    }
}

