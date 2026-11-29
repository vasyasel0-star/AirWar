/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class RadarRenderer implements BlockEntityRenderer<RadarBlockEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("airwar", "textures/entity/radar.png");
   private static final float DEGREES_PER_TICK = 3.0F;
   private final ModelPart root;
   private final ModelPart dish;

   public RadarRenderer(Context var1) {
      this.root = var1.bakeLayer(ModModelLayers.RADAR);
      this.dish = this.root.getChild("dish");
   }

   public void render(RadarBlockEntity var1, float var2, PoseStack var3, MultiBufferSource var4, int var5, int var6) {
      if (var1.getLevel() != null) {
         float var7 = (float)var1.getLevel().getGameTime() + var2;
         this.dish.yRot = var7 * 3.0F % 360.0F * (float) (Math.PI / 180.0);
         var3.pushPose();
         var3.translate(0.5, 0.0, 0.5);
         float var8 = ((Direction)var1.getBlockState().getValue(RadarBlock.FACING)).toYRot();
         var3.mulPose(Axis.YP.rotationDegrees(180.0F - var8));
         var3.scale(-1.0F, -1.0F, 1.0F);
         var3.scale(1.2F, 1.2F, 1.2F);
         this.root.render(var3, var4.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), var5, OverlayTexture.NO_OVERLAY, -1);
         var3.popPose();
      }
   }

   public int getViewDistance() {
      return 128;
   }
}
