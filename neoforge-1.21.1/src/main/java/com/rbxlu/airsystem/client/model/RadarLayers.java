/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RadarLayers {
   private RadarLayers() {
   }

   public static LayerDefinition createRadar() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "dish",
         CubeListBuilder.create().texOffs(0, 22).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 3.0F, 10.0F).texOffs(40, 22).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 4.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "antenna",
         CubeListBuilder.create()
            .texOffs(34, 0)
            .addBox(-1.5F, -8.0F, -3.5F, 3.0F, 19.0F, 3.0F)
            .texOffs(46, 0)
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 12.0F)
            .texOffs(74, 0)
            .addBox(-2.0F, -2.0F, 11.5F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.1F, 0.0F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "seg0",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-12.0F, 0.0F, 2.5714F, 0.0F, 0.4049F, 0.0F)
      );
      PartDefinition var5 = var3.addOrReplaceChild(
         "seg1",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-8.0F, 0.0F, 1.1429F, 0.0F, 0.2783F, 0.0F)
      );
      PartDefinition var6 = var3.addOrReplaceChild(
         "seg2",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-4.0F, 0.0F, 0.2857F, 0.0F, 0.1419F, 0.0F)
      );
      PartDefinition var7 = var3.addOrReplaceChild(
         "seg3",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.0F, 0.0F)
      );
      PartDefinition var8 = var3.addOrReplaceChild(
         "seg4",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(4.0F, 0.0F, 0.2857F, 0.0F, -0.1419F, 0.0F)
      );
      PartDefinition var9 = var3.addOrReplaceChild(
         "seg5",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(8.0F, 0.0F, 1.1429F, 0.0F, -0.2783F, 0.0F)
      );
      PartDefinition var10 = var3.addOrReplaceChild(
         "seg6",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -7.0F, -0.5F, 4.0F, 14.0F, 1.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(10, 0)
            .addBox(-2.0F, 6.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, -4.5F, -2.5F, 4.0F, 1.0F, 2.0F)
            .texOffs(22, 0)
            .addBox(-2.0F, 3.5F, -2.5F, 4.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(12.0F, 0.0F, 2.5714F, 0.0F, -0.4049F, 0.0F)
      );
      PartDefinition var11 = var3.addOrReplaceChild(
         "strut_top",
         CubeListBuilder.create().texOffs(90, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 14.0F),
         PartPose.offsetAndRotation(0.0F, -7.5F, 0.5F, -0.559F, 0.0F, 0.0F)
      );
      PartDefinition var12 = var3.addOrReplaceChild(
         "strut_bot",
         CubeListBuilder.create().texOffs(90, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 14.0F),
         PartPose.offsetAndRotation(0.0F, 7.5F, 0.5F, 0.559F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }
}
