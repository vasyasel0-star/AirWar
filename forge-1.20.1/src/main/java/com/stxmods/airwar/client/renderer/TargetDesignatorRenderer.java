/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class TargetDesignatorRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation WHITE_TEX = new ResourceLocation("airwar", "textures/misc/thermal_white.png");
    private static TargetDesignatorRenderer instance;

    private TargetDesignatorRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
        super(dispatcher, models);
    }

    public static TargetDesignatorRenderer getInstance() {
        if (instance == null) {
            Minecraft mc = Minecraft.getInstance();
            instance = new TargetDesignatorRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels());
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        if (ctx == ItemDisplayContext.GUI) {
            ps.mulPose(Axis.YP.rotationDegrees(25.0f));
            ps.mulPose(Axis.XP.rotationDegrees(-12.0f));
            ps.scale(1.05f, 1.05f, 1.05f);
            // body plus antenna spans y -0.29..0.565: centre it so it stays inside the slot
            ps.translate(0.0, -0.1375, 0.0);
        } else if (ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            ps.translate(0.0, 0.04, 0.02);
            ps.mulPose(Axis.YP.rotationDegrees(ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ? -14.0f : 14.0f));
            ps.mulPose(Axis.XP.rotationDegrees(-10.0f));
            ps.scale(0.9f, 0.9f, 0.9f);
        } else if (ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            ps.translate(0.0, 0.05, 0.0);
            ps.mulPose(Axis.XP.rotationDegrees(65.0f));
            ps.scale(0.65f, 0.65f, 0.65f);
        } else {
            ps.scale(0.8f, 0.8f, 0.8f);
        }

        boolean linked = ModDataComponents.get(stack, ModDataComponents.LINKED_DRONE) != null
                || ModDataComponents.get(stack, ModDataComponents.LINKED_FLIGHT) != null
                || !ModDataComponents.getOrDefault(stack, ModDataComponents.GROUP_PADS, java.util.List.of()).isEmpty()
                || !ModDataComponents.getOrDefault(stack, ModDataComponents.GROUP_FLIGHTS, java.util.List.of()).isEmpty();
        ModDataComponents.TargetPoint target = ModDataComponents.get(stack, ModDataComponents.TARGET_POINT);

        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));
        // Main rugged phone body (width 0.34, height 0.58, depth 0.06)
        drawBox(ps, vc, light, overlay, -0.17f, -0.29f, -0.03f, 0.17f, 0.29f, 0.03f, 0.14f, 0.16f, 0.18f);
        // Side rubberized bumper accents
        drawBox(ps, vc, light, overlay, -0.185f, -0.26f, -0.025f, -0.17f, 0.26f, 0.025f, 0.08f, 0.09f, 0.10f);
        drawBox(ps, vc, light, overlay, 0.17f, -0.26f, -0.025f, 0.185f, 0.26f, 0.025f, 0.08f, 0.09f, 0.10f);
        // Screen bezel / OLED display on front (+z = 0.031)
        drawBox(ps, vc, light, overlay, -0.14f, -0.21f, 0.028f, 0.14f, 0.23f, 0.033f, 0.03f, 0.08f, 0.05f);
        // Bottom speaker grille / tactical buttons
        drawBox(ps, vc, light, overlay, -0.09f, -0.26f, 0.029f, -0.03f, -0.235f, 0.035f, 0.25f, 0.28f, 0.30f);
        drawBox(ps, vc, light, overlay, 0.03f, -0.26f, 0.029f, 0.09f, -0.235f, 0.035f, 0.25f, 0.28f, 0.30f);
        // Whip antenna on top-right
        drawBox(ps, vc, light, overlay, 0.09f, 0.29f, -0.015f, 0.135f, 0.34f, 0.015f, 0.10f, 0.11f, 0.12f);
        drawBox(ps, vc, light, overlay, 0.102f, 0.34f, -0.010f, 0.123f, 0.54f, 0.010f, 0.18f, 0.20f, 0.22f);
        // Glowing status LED at antenna base / top bezel
        if (linked) {
            drawBox(ps, vc, 0x00F000F0, overlay, 0.10f, 0.54f, -0.012f, 0.125f, 0.565f, 0.012f, 0.20f, 0.95f, 0.45f);
        } else {
            drawBox(ps, vc, 0x00F000F0, overlay, 0.10f, 0.54f, -0.012f, 0.125f, 0.565f, 0.012f, 0.95f, 0.25f, 0.25f);
        }

        // Render live coordinates on the 3D screen when held or displayed
        if (ctx != ItemDisplayContext.GROUND) {
            Font font = Minecraft.getInstance().font;
            ps.pushPose();
            ps.translate(-0.125f, 0.20f, 0.036f);
            float textScale = 0.0042f;
            ps.scale(textScale, -textScale, textScale);
            Matrix4f mat = ps.last().pose();
            String linkStr = linked ? "LINK: OK" : "NO LINK";
            int linkCol = linked ? 0xFF39FF88 : 0xFFFF5555;
            font.drawInBatch(linkStr, 0, 0, linkCol, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
            BlockPos liveAim = null;
            Minecraft mc = Minecraft.getInstance();
            if (linked && mc.player != null && (ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) {
                net.minecraft.world.phys.HitResult hit = mc.player.pick(240.0, 0.0f, false);
                if (hit instanceof net.minecraft.world.phys.BlockHitResult bhr && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    liveAim = bhr.getBlockPos();
                }
            }
            if (liveAim != null) {
                font.drawInBatch("X:" + liveAim.getX(), 0, 14, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("Y:" + liveAim.getY(), 0, 26, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("Z:" + liveAim.getZ(), 0, 38, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
            } else if (target != null) {
                font.drawInBatch("X:" + target.x(), 0, 14, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("Y:" + target.y(), 0, 26, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("Z:" + target.z(), 0, 38, 0xFFB8FFD0, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
            } else if (linked) {
                font.drawInBatch("AIM BLOCK", 0, 18, 0xFF8BE8A8, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("PKM: MENU", 0, 32, 0xFF8BE8A8, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
            } else {
                font.drawInBatch("LINK UAV", 0, 18, 0xFFAA6666, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
                font.drawInBatch("FIRST", 0, 32, 0xFFAA6666, false, mat, buf, Font.DisplayMode.NORMAL, 0, 0x00F000F0);
            }
            ps.popPose();
        }

        ps.popPose();
    }

    private static void drawBox(PoseStack ps, VertexConsumer vc, int light, int overlay,
                                float x0, float y0, float z0, float x1, float y1, float z1,
                                float r, float g, float b) {
        PoseStack.Pose pose = ps.last();
        Matrix4f m4 = pose.pose();
        Matrix3f m3 = pose.normal();
        // Front (+Z)
        quad(vc, m4, m3, light, overlay, r, g, b, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        // Back (-Z)
        quad(vc, m4, m3, light, overlay, r * 0.8f, g * 0.8f, b * 0.8f, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        // Left (-X)
        quad(vc, m4, m3, light, overlay, r * 0.85f, g * 0.85f, b * 0.85f, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        // Right (+X)
        quad(vc, m4, m3, light, overlay, r * 0.85f, g * 0.85f, b * 0.85f, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        // Top (+Y)
        quad(vc, m4, m3, light, overlay, r * 1.05f, g * 1.05f, b * 1.05f, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        // Bottom (-Y)
        quad(vc, m4, m3, light, overlay, r * 0.7f, g * 0.7f, b * 0.7f, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    private static void quad(VertexConsumer vc, Matrix4f m4, Matrix3f m3, int light, int overlay,
                             float r, float g, float b, float nx, float ny, float nz,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3) {
        vc.vertex(m4, x0, y0, z0).color(r, g, b, 1f).uv(0f, 0f).overlayCoords(overlay).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x1, y1, z1).color(r, g, b, 1f).uv(1f, 0f).overlayCoords(overlay).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x2, y2, z2).color(r, g, b, 1f).uv(1f, 1f).overlayCoords(overlay).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x3, y3, z3).color(r, g, b, 1f).uv(0f, 1f).overlayCoords(overlay).uv2(light).normal(m3, nx, ny, nz).endVertex();
    }
}
