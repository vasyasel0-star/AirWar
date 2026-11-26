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
 *  net.neoforged.neoforge.client.event.RenderLevelStageEvent
 *  net.neoforged.neoforge.client.event.RenderLevelStageEvent$Stage
 *  org.joml.Matrix4f
 */
package com.rbxlu.airsystem.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rbxlu.airsystem.client.handler.TracerFix;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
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
            Tracer tracer2 = tracer;
            Tracer tracer3 = tracer;
            Vec3 vec32 = TracerFix.end(tracer2.from, tracer2.to, tracer2.age).subtract(TracerFix.start(tracer3.from, tracer3.to, tracer3.age)).normalize();
            Tracer tracer4 = tracer;
            Tracer tracer5 = tracer;
            Tracer tracer6 = tracer;
            vertexConsumer.addVertex(matrix4f, (float)TracerFix.start((Vec3)tracer4.from, (Vec3)tracer4.to, (int)tracer4.age).x, (float)TracerFix.start((Vec3)tracer5.from, (Vec3)tracer5.to, (int)tracer5.age).y, (float)TracerFix.start((Vec3)tracer6.from, (Vec3)tracer6.to, (int)tracer6.age).z).setColor(1.0f, 0.85f, 0.35f, f).setNormal((float)vec32.x, (float)vec32.y, (float)vec32.z);
            Tracer tracer7 = tracer;
            Tracer tracer8 = tracer;
            Tracer tracer9 = tracer;
            vertexConsumer.addVertex(matrix4f, (float)TracerFix.end((Vec3)tracer7.from, (Vec3)tracer7.to, (int)tracer7.age).x, (float)TracerFix.end((Vec3)tracer8.from, (Vec3)tracer8.to, (int)tracer8.age).y, (float)TracerFix.end((Vec3)tracer9.from, (Vec3)tracer9.to, (int)tracer9.age).z).setColor(1.0f, 0.45f, 0.1f, f * 0.6f).setNormal((float)vec32.x, (float)vec32.y, (float)vec32.z);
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

