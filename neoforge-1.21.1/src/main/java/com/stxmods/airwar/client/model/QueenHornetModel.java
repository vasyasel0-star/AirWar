/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class QueenHornetModel {
   private static CubeListBuilder b(int var0) {
      return CubeListBuilder.create().texOffs(0, var0 * 16);
   }

   private static CubeListBuilder bx(int var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      return b(var0).addBox(var1, var2, var3, var4, var5, var6);
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = b(0)
         .addBox(-1.7F, -0.2F, -3.6F, 3.4F, 0.4F, 7.2F)
         .texOffs(0, 16)
         .addBox(-1.5F, -1.9F, -3.1F, 3.0F, 0.3F, 6.2F)
         .texOffs(0, 0)
         .addBox(-1.3F, -1.6F, -2.7F, 0.4F, 1.4F, 0.4F)
         .addBox(0.9F, -1.6F, -2.7F, 0.4F, 1.4F, 0.4F)
         .addBox(-1.3F, -1.6F, 2.3F, 0.4F, 1.4F, 0.4F)
         .addBox(0.9F, -1.6F, 2.3F, 0.4F, 1.4F, 0.4F)
         .addBox(-1.1F, -3.0F, 0.2F, 2.2F, 1.1F, 3.2F)
         .texOffs(0, 16)
         .addBox(-0.9F, -3.35F, 0.5F, 1.8F, 0.35F, 2.6F)
         .addBox(-1.15F, -2.6F, 1.5F, 2.3F, 0.3F, 0.6F)
         .texOffs(0, 32)
         .addBox(-1.0F, -1.75F, -4.4F, 2.0F, 1.35F, 1.7F)
         .texOffs(0, 0)
         .addBox(-0.6F, -1.5F, -4.75F, 1.2F, 0.85F, 0.4F)
         .texOffs(0, 80)
         .addBox(-0.35F, -1.3F, -4.9F, 0.7F, 0.45F, 0.2F)
         .texOffs(0, 16)
         .addBox(-0.5F, -1.95F, -4.2F, 1.0F, 0.2F, 1.2F)
         .texOffs(0, 64)
         .addBox(-0.7F, -3.1F, 3.5F, 0.4F, 0.3F, 0.5F)
         .addBox(0.3F, -3.1F, 3.5F, 0.4F, 0.3F, 0.5F)
         .texOffs(0, 0)
         .addBox(-0.3F, -2.1F, 3.0F, 0.6F, 0.5F, 0.6F)
         .addBox(-0.1F, -5.4F, 3.1F, 0.2F, 3.3F, 0.2F)
         .texOffs(0, 112)
         .addBox(-0.15F, -5.9F, 3.05F, 0.3F, 0.5F, 0.3F)
         .texOffs(0, 32)
         .addBox(-1.2F, -0.5F, 3.6F, 2.4F, 0.7F, 0.8F)
         .texOffs(0, 96)
         .addBox(-2.6F, 0.6F, -2.6F, 1.0F, 1.0F, 1.0F)
         .texOffs(0, 0)
         .addBox(-1.7F, 0.9F, -2.3F, 0.8F, 0.3F, 0.3F);
      PartDefinition var3 = var1.addOrReplaceChild("body", var2, PartPose.ZERO);
      float var4 = 1.9F;
      CubeListBuilder var5 = b(1)
         .addBox(-0.9F, -0.9F, -2.4F, 1.8F, 1.8F, 4.8F)
         .texOffs(0, 32)
         .addBox(-1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 0.7F)
         .texOffs(0, 96)
         .addBox(-0.95F, -0.95F, -2.5F, 1.9F, 1.9F, 0.5F);
      CubeListBuilder var6 = b(1)
         .addBox(-0.9F, -0.9F, -2.4F, 1.8F, 1.8F, 4.8F)
         .texOffs(0, 32)
         .addBox(-1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 0.7F)
         .texOffs(0, 96)
         .addBox(-0.95F, -0.95F, -2.5F, 1.9F, 1.9F, 0.5F);
      var3.addOrReplaceChild("mun_a", var5, PartPose.offset(0.0F, var4, 0.0F));
      var3.addOrReplaceChild("mun_b", var6, PartPose.offsetAndRotation(0.0F, var4, 0.0F, 0.0F, 0.0F, 0.7854F));
      var3.addOrReplaceChild("mun_cap", bx(0, -0.5F, -0.5F, 2.4F, 1.0F, 1.0F, 0.7F), PartPose.offset(0.0F, var4, 0.0F));
      var3.addOrReplaceChild("mun_clamp", bx(2, -0.5F, 0.1F, -1.6F, 1.0F, 0.8F, 0.6F), PartPose.offset(0.0F, 0.0F, 0.0F));
      var3.addOrReplaceChild("mun_clamp2", bx(2, -0.5F, 0.1F, 1.0F, 1.0F, 0.8F, 0.6F), PartPose.offset(0.0F, 0.0F, 0.0F));
      float var7 = 4.4F;
      int[][] var8 = new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};

      for (int var9 = 0; var9 < 4; var9++) {
         float var10 = (float)var8[var9][0];
         float var11 = (float)var8[var9][1];
         float var12 = (float)Math.atan2((double)(-var10), (double)(-var11));
         CubeListBuilder var13 = b(0)
            .addBox(-0.5F, -0.3F, -6.2F, 1.0F, 0.6F, 6.2F)
            .texOffs(0, 16)
            .addBox(-0.55F, -0.4F, -5.2F, 1.1F, 0.15F, 3.6F)
            .texOffs(0, 32)
            .addBox(-0.65F, -0.5F, -2.6F, 1.3F, 1.0F, 0.9F)
            .texOffs(0, 0)
            .addBox(-0.7F, -0.45F, -1.7F, 1.4F, 0.8F, 1.7F)
            .texOffs(0, 16)
            .addBox(-0.45F, -0.15F, -6.0F, 0.9F, 0.3F, 0.5F);
         var3.addOrReplaceChild("arm" + var9, var13, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, var12, 0.0F));
         CubeListBuilder var14 = b(0)
            .addBox(-0.9F, -1.1F, -0.9F, 1.8F, 1.1F, 1.8F)
            .texOffs(0, 64)
            .addBox(-0.65F, -1.35F, -0.65F, 1.3F, 0.25F, 1.3F)
            .texOffs(0, 16)
            .addBox(-0.75F, 0.0F, -0.75F, 1.5F, 0.3F, 1.5F);
         var3.addOrReplaceChild("motor" + var9, var14, PartPose.offset(var10 * var7, -0.3F, var11 * var7));
         CubeListBuilder var15 = b(0)
            .addBox(0.3F, -0.06F, -0.35F, 1.0F, 0.12F, 0.7F)
            .addBox(1.3F, -0.06F, -0.28F, 1.5F, 0.12F, 0.56F)
            .texOffs(0, 16)
            .addBox(-0.4F, -0.3F, -0.4F, 0.8F, 0.4F, 0.8F);
         PartDefinition var16 = var3.addOrReplaceChild("rotor" + var9, var15, PartPose.offset(var10 * var7, -1.75F, var11 * var7));
         CubeListBuilder var17 = b(0).addBox(0.3F, -0.06F, -0.35F, 1.0F, 0.12F, 0.7F).addBox(1.3F, -0.06F, -0.28F, 1.5F, 0.12F, 0.56F);
         var16.addOrReplaceChild("pb1", var17, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F));
         var16.addOrReplaceChild("pb2", var17, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.1888F, 0.0F));
      }

      return LayerDefinition.create(var0, 128, 128);
   }
}
