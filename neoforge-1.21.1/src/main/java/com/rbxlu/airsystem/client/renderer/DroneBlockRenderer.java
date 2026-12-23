/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;

public class DroneBlockRenderer implements BlockEntityRenderer<DroneBlockEntity> {
   private final Context context;
   private final Map<DroneKind, DroneModel> models = new EnumMap<>(DroneKind.class);

   public DroneBlockRenderer(Context var1) {
      this.context = var1;
   }

   private DroneModel model(DroneKind var1) {
      return this.models.computeIfAbsent(var1, var1x -> new DroneModel(this.context.bakeLayer(ModModelLayers.drone(var1x)), var1x));
   }

   public void render(DroneBlockEntity var1, float var2, PoseStack var3, MultiBufferSource var4, int var5, int var6) {
      if (true) {
         return; // drawn by DroneFlightRenderer.renderBlocks (same render pass as flying drones)
      }

      var3.pushPose();
      var3.translate(0.5, 0.05, 0.5);
      if (var1.getKind() == DroneKind.STRIZH) {
         var3.translate(0.0, 0.26, 0.0);
      }

      float var7 = ((Direction)var1.getBlockState().getValue(DroneBlock.FACING)).toYRot();
      var3.mulPose(Axis.YP.rotationDegrees(180.0F - var7));
      if (var1.getLevel() != null && var1.getBlockPos() != null && com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(var1.getLevel(), var1.getBlockPos())) {
         var3.translate(0.0, 0.0125, 0.0);
         var3.mulPose(Axis.XP.rotationDegrees(22.5F));
         if (var1.getKind() == com.rbxlu.airsystem.content.drone.DroneKind.MOLNIYA) {
            var3.translate(0.0, 0.23, 0.0); // booms rest on top of the launcher rails
         }
      }
      var3.scale(-1.0F, -1.0F, 1.0F);
      DroneModel var8 = this.model(var1.getKind());
      var8.setup(DroneState.IDLE, false, 0.0F, 0.0F);
      var8.render(var3, var4.getBuffer(RenderType.entityCutoutNoCull(var1.getKind().texture())), var5, OverlayTexture.NO_OVERLAY, -1);
      var3.popPose();
   }

   public int getViewDistance() {
      return 128;
   }

   public boolean shouldRenderOffScreen(DroneBlockEntity var1) {
      return true;
   }
}
