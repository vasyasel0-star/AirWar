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

public final class PlaneModels {
   private PlaneModels() {
   }

   public static LayerDefinition createRamIi() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.6F, -5.6F, -17.6F, 1.2F, 1.2F, 1.0F)
            .texOffs(0, 0)
            .addBox(-1.1F, -6.1F, -16.6F, 2.2F, 2.2F, 1.5F)
            .texOffs(0, 0)
            .addBox(-1.5F, -6.5F, -15.1F, 3.0F, 3.0F, 1.5F)
            .texOffs(0, 0)
            .addBox(-1.74F, -6.74F, -13.6F, 3.48F, 3.48F, 1.6F)
            .texOffs(0, 0)
            .addBox(-1.8F, -6.8F, -12.0F, 3.6F, 3.6F, 16.0F)
            .texOffs(0, 0)
            .addBox(-1.45F, -6.45F, 4.0F, 2.9F, 2.9F, 4.0F)
            .texOffs(0, 0)
            .addBox(-1.1F, -6.1F, 8.0F, 2.2F, 2.2F, 3.0F)
            .texOffs(128, 0)
            .addBox(-1.86F, -6.86F, -9.2F, 3.72F, 3.72F, 0.3F)
            .texOffs(192, 0)
            .addBox(-0.85F, -3.2F, -10.5F, 1.7F, 1.0F, 2.7F)
            .texOffs(192, 0)
            .addBox(-0.55F, -3.5F, -10.498F, 1.1F, 1.6F, 2.696F)
            .texOffs(128, 64)
            .addBox(-0.4F, -3.1F, -11.0F, 0.8F, 0.8F, 0.5F)
            .texOffs(0, 0)
            .addBox(0.0F, -6.0F, -6.6F, 6.5F, 1.4F, 5.2F)
            .texOffs(0, 0)
            .addBox(6.5F, -6.2F, -6.55F, 6.0F, 1.0F, 4.35F)
            .texOffs(0, 0)
            .addBox(12.5F, -6.5F, -6.5F, 4.3F, 1.0F, 3.5F)
            .texOffs(0, 64)
            .addBox(16.8F, -6.8F, -6.45F, 1.4F, 1.0F, 3.05F)
            .texOffs(64, 0)
            .addBox(17.6F, -8.6F, -6.1F, 0.35F, 2.6F, 2.1F)
            .texOffs(0, 0)
            .addBox(-6.5F, -6.0F, -6.6F, 6.5F, 1.4F, 5.2F)
            .texOffs(0, 0)
            .addBox(-12.5F, -6.2F, -6.55F, 6.0F, 1.0F, 4.35F)
            .texOffs(0, 0)
            .addBox(-16.8F, -6.5F, -6.5F, 4.3F, 1.0F, 3.5F)
            .texOffs(0, 64)
            .addBox(-18.2F, -6.8F, -6.45F, 1.4F, 1.0F, 3.05F)
            .texOffs(64, 0)
            .addBox(-17.95F, -8.6F, -6.1F, 0.35F, 2.6F, 2.1F)
            .texOffs(0, 0)
            .addBox(-0.3F, -9.0F, 7.0F, 0.6F, 3.2F, 4.0F)
            .texOffs(0, 0)
            .addBox(-0.3F, -11.0F, 8.2F, 0.6F, 2.2F, 3.2F)
            .texOffs(0, 0)
            .addBox(-0.3F, -12.2F, 9.4F, 0.6F, 1.3F, 2.2F)
            .texOffs(0, 0)
            .addBox(-4.6F, -12.9F, 9.2F, 4.6F, 0.5F, 2.2F)
            .texOffs(0, 0)
            .addBox(0.0F, -12.9F, 9.2F, 4.6F, 0.5F, 2.2F)
            .texOffs(0, 64)
            .addBox(-5.2F, -12.9F, 9.6F, 0.6F, 0.5F, 1.5F)
            .texOffs(0, 64)
            .addBox(4.6F, -12.9F, 9.6F, 0.6F, 0.5F, 1.5F)
            .texOffs(128, 0)
            .addBox(-0.95F, -5.95F, 11.0F, 1.9F, 1.9F, 1.3F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "t1",
         CubeListBuilder.create().texOffs(0, 0).addBox(-0.48F, -0.48F, -0.497F, 0.96F, 0.96F, 0.994F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -17.1F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "t2",
         CubeListBuilder.create().texOffs(0, 0).addBox(-0.88F, -0.88F, -0.747F, 1.76F, 1.76F, 1.494F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -15.85F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "t3",
         CubeListBuilder.create().texOffs(0, 0).addBox(-1.2F, -1.2F, -0.747F, 2.4F, 2.4F, 1.494F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -14.35F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "t4",
         CubeListBuilder.create().texOffs(0, 0).addBox(-1.392F, -1.392F, -0.797F, 2.784F, 2.784F, 1.594F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -12.8F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "t5",
         CubeListBuilder.create().texOffs(0, 0).addBox(-1.44F, -1.44F, -7.997F, 2.88F, 2.88F, 15.994F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -4.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var8 = var2.addOrReplaceChild(
         "t6",
         CubeListBuilder.create().texOffs(0, 0).addBox(-1.16F, -1.16F, -1.997F, 2.32F, 2.32F, 3.994F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 6.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "t7",
         CubeListBuilder.create().texOffs(0, 0).addBox(-0.88F, -0.88F, -1.497F, 1.76F, 1.76F, 2.994F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 9.5F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var10 = var2.addOrReplaceChild(
         "t8",
         CubeListBuilder.create().texOffs(128, 0).addBox(-1.488F, -1.488F, -0.147F, 2.976F, 2.976F, 0.294F),
         PartPose.offsetAndRotation(0.0F, -5.0F, -9.05F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var11 = var2.addOrReplaceChild(
         "t9",
         CubeListBuilder.create().texOffs(128, 64).addBox(-0.32F, -0.32F, -0.247F, 0.64F, 0.64F, 0.494F),
         PartPose.offsetAndRotation(0.0F, -2.7F, -10.75F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var12 = var2.addOrReplaceChild(
         "t10",
         CubeListBuilder.create().texOffs(128, 0).addBox(-0.76F, -0.76F, -0.647F, 1.52F, 1.52F, 1.294F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 11.65F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var13 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(192, 0)
            .addBox(-0.6F, -0.6F, 0.0F, 1.2F, 1.2F, 0.9F)
            .texOffs(192, 0)
            .addBox(-0.32F, -0.32F, 0.9F, 0.64F, 0.64F, 0.6F)
            .texOffs(128, 0)
            .addBox(0.5F, -0.475F, -0.09F, 1.3687F, 0.95F, 0.18F)
            .texOffs(128, 0)
            .addBox(1.8667F, -0.39F, -0.09F, 1.3687F, 0.78F, 0.18F)
            .texOffs(128, 0)
            .addBox(3.2333F, -0.275F, -0.09F, 1.3687F, 0.55F, 0.18F)
            .texOffs(128, 0)
            .addBox(-1.8667F, -0.475F, -0.09F, 1.3687F, 0.95F, 0.18F)
            .texOffs(128, 0)
            .addBox(-3.2333F, -0.39F, -0.09F, 1.3687F, 0.78F, 0.18F)
            .texOffs(128, 0)
            .addBox(-4.6F, -0.275F, -0.09F, 1.3687F, 0.55F, 0.18F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 12.3F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var14 = var13.addOrReplaceChild(
         "t11",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.48F, -0.48F, -0.447F, 0.96F, 0.96F, 0.894F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.45F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var15 = var13.addOrReplaceChild(
         "t12",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.256F, -0.256F, -0.297F, 0.512F, 0.512F, 0.594F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 1.2F, 0.0F, 0.0F, 0.7854F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createUj22() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-1.5F, -6.2F, -27.0F, 3.0F, 2.0F, 2.0F)
            .texOffs(0, 0)
            .addBox(-1.0F, -6.7F, -26.998F, 2.0F, 3.0F, 1.996F)
            .texOffs(0, 0)
            .addBox(-2.7F, -7.0F, -25.0F, 5.4F, 3.6F, 3.0F)
            .texOffs(0, 0)
            .addBox(-1.8F, -7.9F, -24.998F, 3.6F, 5.4F, 2.996F)
            .texOffs(0, 0)
            .addBox(-3.4F, -7.4F, -22.0F, 6.8F, 4.4F, 12.0F)
            .texOffs(0, 0)
            .addBox(-2.3F, -8.5F, -21.998F, 4.6F, 6.6F, 11.996F)
            .texOffs(0, 0)
            .addBox(-3.3F, -7.6F, -10.0F, 6.6F, 4.8F, 12.0F)
            .texOffs(0, 0)
            .addBox(-2.2F, -8.7F, -9.998F, 4.4F, 7.0F, 11.996F)
            .texOffs(0, 0)
            .addBox(-2.7F, -7.1F, 2.0F, 5.4F, 3.8F, 8.0F)
            .texOffs(0, 0)
            .addBox(-1.7F, -8.1F, 2.002F, 3.4F, 5.8F, 7.996F)
            .texOffs(0, 0)
            .addBox(-2.0F, -6.6F, 10.0F, 4.0F, 2.8F, 6.0F)
            .texOffs(0, 0)
            .addBox(-1.2F, -7.4F, 10.002F, 2.4F, 4.4F, 5.996F)
            .texOffs(0, 0)
            .addBox(-1.3F, -6.1F, 16.0F, 2.6F, 1.8F, 6.0F)
            .texOffs(0, 0)
            .addBox(-0.8F, -6.6F, 16.002F, 1.6F, 2.8F, 5.996F)
            .texOffs(64, 0)
            .addBox(-3.1F, -5.2F, -9.0F, 6.2F, 3.0F, 12.0F)
            .texOffs(64, 0)
            .addBox(-2.4F, -5.9F, -8.998F, 4.8F, 4.4F, 11.996F)
            .texOffs(128, 0)
            .addBox(-3.38F, -5.95F, -9.5F, 6.76F, 1.1F, 5.0F)
            .texOffs(128, 0)
            .addBox(-2.98F, -6.35F, -9.498F, 5.96F, 1.9F, 4.996F)
            .texOffs(128, 0)
            .addBox(-1.1F, -6.3F, -27.1F, 2.2F, 2.2F, 1.1F)
            .texOffs(0, 0)
            .addBox(0.0F, -9.9F, -8.0F, 13.0F, 1.5F, 9.2F)
            .texOffs(0, 0)
            .addBox(13.0F, -9.8F, -8.0F, 13.0F, 1.3F, 7.8F)
            .texOffs(0, 0)
            .addBox(26.0F, -9.7F, -8.0F, 10.0F, 1.1F, 6.4F)
            .texOffs(64, 0)
            .addBox(36.0F, -9.65F, -8.0F, 1.5F, 1.0F, 5.6F)
            .texOffs(0, 64)
            .addBox(18.9F, -10.04F, -5.6F, 4.2F, 0.15F, 4.2F)
            .texOffs(64, 64)
            .addBox(19.9F, -10.1F, -4.6F, 2.2F, 0.1F, 2.2F)
            .texOffs(128, 0)
            .addBox(4.3F, -3.2F, -2.6F, 0.6F, 4.6F, 0.6F)
            .texOffs(192, 0)
            .addBox(4.6F, 0.1F, -3.9F, 1.1F, 3.2F, 3.2F)
            .texOffs(0, 0)
            .addBox(-13.0F, -9.9F, -8.0F, 13.0F, 1.5F, 9.2F)
            .texOffs(0, 0)
            .addBox(-26.0F, -9.8F, -8.0F, 13.0F, 1.3F, 7.8F)
            .texOffs(0, 0)
            .addBox(-36.0F, -9.7F, -8.0F, 10.0F, 1.1F, 6.4F)
            .texOffs(64, 0)
            .addBox(-37.5F, -9.65F, -8.0F, 1.5F, 1.0F, 5.6F)
            .texOffs(0, 64)
            .addBox(-23.1F, -10.04F, -5.6F, 4.2F, 0.15F, 4.2F)
            .texOffs(64, 64)
            .addBox(-22.1F, -10.1F, -4.6F, 2.2F, 0.1F, 2.2F)
            .texOffs(128, 0)
            .addBox(-4.9F, -3.2F, -2.6F, 0.6F, 4.6F, 0.6F)
            .texOffs(192, 0)
            .addBox(-5.7F, 0.1F, -3.9F, 1.1F, 3.2F, 3.2F)
            .texOffs(128, 0)
            .addBox(-0.3F, -2.8F, -15.3F, 0.6F, 4.4F, 0.6F)
            .texOffs(192, 0)
            .addBox(-0.55F, 0.3F, -16.4F, 1.1F, 2.8F, 2.8F)
            .texOffs(0, 0)
            .addBox(-0.5F, -9.5F, 15.0F, 1.0F, 4.4F, 8.0F)
            .texOffs(0, 0)
            .addBox(-0.5F, -13.0F, 16.6F, 1.0F, 3.6F, 6.4F)
            .texOffs(0, 0)
            .addBox(-0.5F, -15.6F, 18.6F, 1.0F, 2.7F, 4.6F)
            .texOffs(0, 0)
            .addBox(0.0F, -6.6F, 18.0F, 8.0F, 0.9F, 5.0F)
            .texOffs(0, 0)
            .addBox(-8.0F, -6.6F, 18.0F, 8.0F, 0.9F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "t13",
         CubeListBuilder.create().texOffs(128, 0).addBox(-0.88F, -0.88F, -0.547F, 1.76F, 1.76F, 1.094F),
         PartPose.offsetAndRotation(0.0F, -5.2F, -26.55F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "v14",
         CubeListBuilder.create().texOffs(0, 64).addBox(-1.68F, -0.072F, -1.68F, 3.36F, 0.144F, 3.36F),
         PartPose.offsetAndRotation(21.0F, -9.965F, -3.5F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "v15",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.88F, -0.047F, -0.88F, 1.76F, 0.094F, 1.76F),
         PartPose.offsetAndRotation(21.0F, -10.05F, -3.5F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "strut16",
         CubeListBuilder.create().texOffs(128, 0).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 11.4F, 0.6F),
         PartPose.offsetAndRotation(13.0F, -8.3F, -3.0F, 0.0F, 0.0F, 1.0F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "x17",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.547F, -1.28F, -1.28F, 1.094F, 2.56F, 2.56F),
         PartPose.offsetAndRotation(5.15F, 1.7F, -2.3F, 0.7854F, 0.0F, 0.0F)
      );
      PartDefinition var8 = var2.addOrReplaceChild(
         "v18",
         CubeListBuilder.create().texOffs(0, 64).addBox(-1.68F, -0.072F, -1.68F, 3.36F, 0.144F, 3.36F),
         PartPose.offsetAndRotation(-21.0F, -9.965F, -3.5F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "v19",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.88F, -0.047F, -0.88F, 1.76F, 0.094F, 1.76F),
         PartPose.offsetAndRotation(-21.0F, -10.05F, -3.5F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var10 = var2.addOrReplaceChild(
         "strut20",
         CubeListBuilder.create().texOffs(128, 0).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 11.4F, 0.6F),
         PartPose.offsetAndRotation(-13.0F, -8.3F, -3.0F, 0.0F, 0.0F, -1.0F)
      );
      PartDefinition var11 = var2.addOrReplaceChild(
         "x21",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.547F, -1.28F, -1.28F, 1.094F, 2.56F, 2.56F),
         PartPose.offsetAndRotation(-5.15F, 1.7F, -2.3F, 0.7854F, 0.0F, 0.0F)
      );
      PartDefinition var12 = var2.addOrReplaceChild(
         "x22",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.547F, -1.12F, -1.12F, 1.094F, 2.24F, 2.24F),
         PartPose.offsetAndRotation(0.0F, 1.7F, -15.0F, 0.7854F, 0.0F, 0.0F)
      );
      PartDefinition var13 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(192, 0)
            .addBox(-0.9F, -0.9F, -1.6F, 1.8F, 1.8F, 1.6F)
            .texOffs(192, 0)
            .addBox(-0.5F, -0.5F, -2.4F, 1.0F, 1.0F, 0.8F)
            .texOffs(192, 0)
            .addBox(0.5F, -0.475F, -0.09F, 2.1687F, 0.95F, 0.18F)
            .texOffs(192, 0)
            .addBox(2.6667F, -0.39F, -0.09F, 2.1687F, 0.78F, 0.18F)
            .texOffs(192, 0)
            .addBox(4.8333F, -0.275F, -0.09F, 2.1687F, 0.55F, 0.18F)
            .texOffs(192, 0)
            .addBox(-2.6667F, -0.475F, -0.09F, 2.1687F, 0.95F, 0.18F)
            .texOffs(192, 0)
            .addBox(-4.8333F, -0.39F, -0.09F, 2.1687F, 0.78F, 0.18F)
            .texOffs(192, 0)
            .addBox(-7.0F, -0.275F, -0.09F, 2.1687F, 0.55F, 0.18F),
         PartPose.offsetAndRotation(0.0F, -5.2F, -27.2F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var14 = var13.addOrReplaceChild(
         "t23",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.72F, -0.72F, -0.797F, 1.44F, 1.44F, 1.594F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -0.8F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var15 = var13.addOrReplaceChild(
         "t24",
         CubeListBuilder.create().texOffs(192, 0).addBox(-0.4F, -0.4F, -0.397F, 0.8F, 0.8F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.7854F)
      );
      return WheelSwap.uj22(var0, 256, 256);
   }
}
