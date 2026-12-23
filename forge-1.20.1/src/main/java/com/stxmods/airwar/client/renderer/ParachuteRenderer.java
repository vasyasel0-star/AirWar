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
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.stxmods.airwar.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ParachuteRenderer {
    private static final ResourceLocation CANOPY = new ResourceLocation((String)"airwar", (String)"textures/effect/canopy.png");
    private static final int GORES = 12;
    private static final int RINGS = 4;
    private static final double SKIRT = Math.toRadians(72.0);

    public static void render(PoseStack poseStack, MultiBufferSource multiBufferSource, ClientDroneStore.ClientDrone clientDrone, float f, int n) {
        float f2 = Math.max(1.1f, clientDrone.kind().getWingspan() * 0.6f);
        if (clientDrone.kind() == com.rbxlu.airsystem.content.drone.DroneKind.TU_141) {
            f2 = 2.8f; // long, heavy airframe: bigger canopy
        }
        float f3 = f2 * 1.7f;
        float f4 = (float)clientDrone.age() + f;
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin((float)(f4 * 0.09f)) * 6.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.cos((float)(f4 * 0.07f)) * 5.0f));
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)CANOPY));
        for (int i = 0; i < 4; ++i) {
            double d = SKIRT * (double)i / 4.0;
            double d2 = SKIRT * (double)(i + 1) / 4.0;
            for (int j = 0; j < 12; ++j) {
                double d3 = Math.PI * 2 * (double)j / 12.0;
                double d4 = Math.PI * 2 * (double)(j + 1) / 12.0;
                int n2 = j % 2 == 0 ? -2070998 : -1184797;
                Vector3f vector3f = ParachuteRenderer.dome(f2, f3, d, d3);
                Vector3f vector3f2 = ParachuteRenderer.dome(f2, f3, d, d4);
                Vector3f vector3f3 = ParachuteRenderer.dome(f2, f3, d2, d4);
                Vector3f vector3f4 = ParachuteRenderer.dome(f2, f3, d2, d3);
                ParachuteRenderer.quad(vertexConsumer, pose, vector3f, vector3f2, vector3f3, vector3f4, n2, n);
            }
        }
        float f5 = 0.025f;
        for (int i = 0; i < 12; i += 2) {
            Vector3f vector3f = ParachuteRenderer.dome(f2, f3, SKIRT, Math.PI * 2 * (double)i / 12.0);
            Vector3f vector3f5 = new Vector3f(0.0f, 0.3f, 0.0f);
            ParachuteRenderer.quad(vertexConsumer, pose, new Vector3f((Vector3fc)vector3f).add(-f5, 0.0f, 0.0f), new Vector3f((Vector3fc)vector3f).add(f5, 0.0f, 0.0f), new Vector3f((Vector3fc)vector3f5).add(f5, 0.0f, 0.0f), new Vector3f((Vector3fc)vector3f5).add(-f5, 0.0f, 0.0f), -12961226, n);
            ParachuteRenderer.quad(vertexConsumer, pose, new Vector3f((Vector3fc)vector3f).add(0.0f, 0.0f, -f5), new Vector3f((Vector3fc)vector3f).add(0.0f, 0.0f, f5), new Vector3f((Vector3fc)vector3f5).add(0.0f, 0.0f, f5), new Vector3f((Vector3fc)vector3f5).add(0.0f, 0.0f, -f5), -12961226, n);
        }
        poseStack.popPose();
    }

    private static Vector3f dome(float f, float f2, double d, double d2) {
        float f3 = (float)((double)f * Math.sin(d));
        float f4 = (float)((double)f2 + (double)f * 0.55 * Math.cos(d));
        return new Vector3f(f3 * (float)Math.cos(d2), f4, f3 * (float)Math.sin(d2));
    }

    private static void quad(VertexConsumer vertexConsumer, PoseStack.Pose pose, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, Vector3f vector3f4, int n, int n2) {
        Vector3f vector3f5 = new Vector3f((Vector3fc)vector3f3).sub((Vector3fc)vector3f).cross((Vector3fc)new Vector3f((Vector3fc)vector3f4).sub((Vector3fc)vector3f2)).normalize();
        ParachuteRenderer.vertex(vertexConsumer, pose, vector3f, 0.0f, 0.0f, n, n2, vector3f5);
        ParachuteRenderer.vertex(vertexConsumer, pose, vector3f2, 1.0f, 0.0f, n, n2, vector3f5);
        ParachuteRenderer.vertex(vertexConsumer, pose, vector3f3, 1.0f, 1.0f, n, n2, vector3f5);
        ParachuteRenderer.vertex(vertexConsumer, pose, vector3f4, 0.0f, 1.0f, n, n2, vector3f5);
    }

    private static void vertex(VertexConsumer vertexConsumer, PoseStack.Pose pose, Vector3f vector3f, float f, float f2, int n, int n2, Vector3f vector3f2) {
        float a = (float)(n >> 24 & 0xFF) / 255.0f;
        float r = (float)(n >> 16 & 0xFF) / 255.0f;
        float g = (float)(n >> 8 & 0xFF) / 255.0f;
        float b = (float)(n & 0xFF) / 255.0f;
        vertexConsumer.vertex(pose.pose(), vector3f.x, vector3f.y, vector3f.z).color(r, g, b, a).uv(f, f2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n2).normal(pose.normal(), vector3f2.x, vector3f2.y, vector3f2.z).endVertex();
    }

    private ParachuteRenderer() {
    }
}

