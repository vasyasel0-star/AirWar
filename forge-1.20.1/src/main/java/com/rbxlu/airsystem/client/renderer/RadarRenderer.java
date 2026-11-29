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
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.blockentity.BlockEntityRenderer
 *  net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.level.block.state.properties.Property
 */
package com.rbxlu.airsystem.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.radar.RadarBlock;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.Property;

public class RadarRenderer
implements BlockEntityRenderer<RadarBlockEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation((String)"airwar", (String)"textures/entity/radar.png");
    private static final float DEGREES_PER_TICK = 3.0f;
    private final ModelPart root;
    private final ModelPart dish;

    public RadarRenderer(BlockEntityRendererProvider.Context context) {
        this.root = context.bakeLayer(ModModelLayers.RADAR);
        this.dish = this.root.getChild("dish");
    }

    public void render(RadarBlockEntity radarBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int n, int n2) {
        if (radarBlockEntity.getLevel() == null) {
            return;
        }
        float f2 = (float)radarBlockEntity.getLevel().getGameTime() + f;
        this.dish.yRot = f2 * 3.0f % 360.0f * ((float)Math.PI / 180);
        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        float f3 = ((Direction)radarBlockEntity.getBlockState().getValue((Property)RadarBlock.FACING)).toYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - f3));
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.scale(1.2f, 1.2f, 1.2f);
        this.root.render(poseStack, multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)TEXTURE)), n, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();
    }

    public int getViewDistance() {
        return 128;
    }
}

