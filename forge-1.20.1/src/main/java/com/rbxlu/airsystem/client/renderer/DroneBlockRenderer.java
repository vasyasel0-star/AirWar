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
import com.rbxlu.airsystem.client.model.DroneModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.Property;

public class DroneBlockRenderer
implements BlockEntityRenderer<DroneBlockEntity> {
    private final BlockEntityRendererProvider.Context context;
    private final Map<DroneKind, DroneModel> models = new EnumMap<DroneKind, DroneModel>(DroneKind.class);

    public DroneBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    private DroneModel model(DroneKind droneKind2) {
        return this.models.computeIfAbsent(droneKind2, droneKind -> new DroneModel(this.context.bakeLayer(ModModelLayers.drone(droneKind)), (DroneKind)((Object)droneKind)));
    }

    public void render(DroneBlockEntity droneBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int n, int n2) {
      if (true) {
         return; // drawn by DroneFlightRenderer.renderBlocks (same render pass as flying drones)
      }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.05, 0.5);
        if (droneBlockEntity.getKind() == DroneKind.STRIZH) {
            poseStack.translate(0.0, 0.26, 0.0);
        }
        boolean onLauncher = false;
        if (droneBlockEntity.getLevel() != null && droneBlockEntity.getBlockPos() != null) {
            onLauncher = com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(droneBlockEntity.getLevel(), droneBlockEntity.getBlockPos());
        }
        float f2 = ((Direction)droneBlockEntity.getBlockState().getValue((Property)DroneBlock.FACING)).toYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - f2));
        if (onLauncher) {
            poseStack.translate(0.0, 0.0125, 0.0);
            poseStack.mulPose(Axis.XP.rotationDegrees(22.5f));
            if (droneBlockEntity.getKind() == com.rbxlu.airsystem.content.drone.DroneKind.MOLNIYA) {
               poseStack.translate(0.0, 0.23, 0.0); // booms rest on top of the launcher rails
            }
        }
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        DroneModel droneModel = this.model(droneBlockEntity.getKind());
        droneModel.setup(DroneState.IDLE, false, 0.0f, 0.0f);
        droneModel.render(poseStack, multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)droneBlockEntity.getKind().texture())), n, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
    }

    public int getViewDistance() {
        return 128;
    }

    public boolean shouldRenderOffScreen(DroneBlockEntity droneBlockEntity) {
        return true;
    }
}

