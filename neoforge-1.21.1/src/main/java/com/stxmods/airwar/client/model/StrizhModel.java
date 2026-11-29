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

public final class StrizhModel {
   private StrizhModel() {
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(107, 11)
            .addBox(-0.5F, -0.5F, -8.01F, 0.999F, 0.999F, 0.82F)
            .texOffs(50, 11)
            .addBox(-0.843F, -0.843F, -7.21F, 1.686F, 1.686F, 0.82F)
            .texOffs(58, 11)
            .addBox(-1.058F, -1.058F, -6.41F, 2.117F, 2.117F, 0.82F)
            .texOffs(74, 0)
            .addBox(-1.216F, -1.216F, -5.61F, 2.432F, 2.432F, 0.82F)
            .texOffs(83, 0)
            .addBox(-1.336F, -1.336F, -4.81F, 2.673F, 2.673F, 0.82F)
            .texOffs(92, 0)
            .addBox(-1.429F, -1.429F, -4.01F, 2.858F, 2.858F, 0.82F)
            .texOffs(102, 0)
            .addBox(-1.499F, -1.499F, -3.21F, 2.998F, 2.998F, 0.82F)
            .texOffs(112, 0)
            .addBox(-1.549F, -1.549F, -2.41F, 3.098F, 3.098F, 0.82F)
            .texOffs(0, 11)
            .addBox(-1.582F, -1.582F, -1.61F, 3.164F, 3.164F, 0.82F)
            .texOffs(8, 0)
            .addBox(-1.598F, -1.598F, -0.81F, 3.196F, 3.196F, 0.82F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, -0.01F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 1.29F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 2.59F, 3.2F, 3.2F, 1.32F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, 3.89F, 3.2F, 3.2F, 1.32F)
            .texOffs(10, 11)
            .addBox(-1.44F, -1.44F, 5.19F, 2.88F, 2.88F, 0.82F)
            .texOffs(20, 11)
            .addBox(-1.24F, -1.24F, 5.99F, 2.48F, 2.48F, 0.82F)
            .texOffs(66, 11)
            .addBox(-1.04F, -1.04F, 6.79F, 2.08F, 2.08F, 0.82F)
            .texOffs(74, 11)
            .addBox(-0.84F, -0.84F, 7.6F, 1.68F, 1.68F, 0.7F)
            .texOffs(0, 0)
            .addBox(-0.16F, -2.9F, 5.4F, 0.32F, 5.8F, 2.6F)
            .texOffs(81, 11)
            .addBox(-2.9F, -0.16F, 5.4F, 5.8F, 0.32F, 2.6F)
            .texOffs(113, 11)
            .addBox(-0.3F, -0.3F, -8.45F, 0.6F, 0.6F, 0.5F),
         PartPose.ZERO
      );
      var2.addOrReplaceChild(
         "cam",
         CubeListBuilder.create()
            .texOffs(118, 11)
            .addBox(-0.75F, 1.55F, -5.9F, 1.5F, 0.55F, 1.3F)
            .texOffs(28, 17)
            .addBox(-0.5F, 1.45F, -6.3F, 1.0F, 0.4F, 0.5F),
         PartPose.ZERO
      );
      var2.addOrReplaceChild(
         "p1",
         CubeListBuilder.create()
            .texOffs(107, 11)
            .addBox(-0.5F, -0.5F, -8.01F, 0.999F, 0.999F, 0.82F)
            .texOffs(50, 11)
            .addBox(-0.843F, -0.843F, -7.21F, 1.686F, 1.686F, 0.82F)
            .texOffs(58, 11)
            .addBox(-1.058F, -1.058F, -6.41F, 2.117F, 2.117F, 0.82F)
            .texOffs(74, 0)
            .addBox(-1.216F, -1.216F, -5.61F, 2.432F, 2.432F, 0.82F)
            .texOffs(83, 0)
            .addBox(-1.336F, -1.336F, -4.81F, 2.673F, 2.673F, 0.82F)
            .texOffs(92, 0)
            .addBox(-1.429F, -1.429F, -4.01F, 2.858F, 2.858F, 0.82F)
            .texOffs(102, 0)
            .addBox(-1.499F, -1.499F, -3.21F, 2.998F, 2.998F, 0.82F)
            .texOffs(112, 0)
            .addBox(-1.549F, -1.549F, -2.41F, 3.098F, 3.098F, 0.82F)
            .texOffs(0, 11)
            .addBox(-1.582F, -1.582F, -1.61F, 3.164F, 3.164F, 0.82F)
            .texOffs(8, 0)
            .addBox(-1.598F, -1.598F, -0.81F, 3.196F, 3.196F, 0.82F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, -0.01F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 1.29F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 2.59F, 3.2F, 3.2F, 1.32F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, 3.89F, 3.2F, 3.2F, 1.32F)
            .texOffs(10, 11)
            .addBox(-1.44F, -1.44F, 5.19F, 2.88F, 2.88F, 0.82F)
            .texOffs(20, 11)
            .addBox(-1.24F, -1.24F, 5.99F, 2.48F, 2.48F, 0.82F)
            .texOffs(66, 11)
            .addBox(-1.04F, -1.04F, 6.79F, 2.08F, 2.08F, 0.82F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.393F)
      );
      var2.addOrReplaceChild(
         "p2",
         CubeListBuilder.create()
            .texOffs(107, 11)
            .addBox(-0.5F, -0.5F, -8.01F, 0.999F, 0.999F, 0.82F)
            .texOffs(50, 11)
            .addBox(-0.843F, -0.843F, -7.21F, 1.686F, 1.686F, 0.82F)
            .texOffs(58, 11)
            .addBox(-1.058F, -1.058F, -6.41F, 2.117F, 2.117F, 0.82F)
            .texOffs(74, 0)
            .addBox(-1.216F, -1.216F, -5.61F, 2.432F, 2.432F, 0.82F)
            .texOffs(83, 0)
            .addBox(-1.336F, -1.336F, -4.81F, 2.673F, 2.673F, 0.82F)
            .texOffs(92, 0)
            .addBox(-1.429F, -1.429F, -4.01F, 2.858F, 2.858F, 0.82F)
            .texOffs(102, 0)
            .addBox(-1.499F, -1.499F, -3.21F, 2.998F, 2.998F, 0.82F)
            .texOffs(112, 0)
            .addBox(-1.549F, -1.549F, -2.41F, 3.098F, 3.098F, 0.82F)
            .texOffs(0, 11)
            .addBox(-1.582F, -1.582F, -1.61F, 3.164F, 3.164F, 0.82F)
            .texOffs(8, 0)
            .addBox(-1.598F, -1.598F, -0.81F, 3.196F, 3.196F, 0.82F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, -0.01F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 1.29F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 2.59F, 3.2F, 3.2F, 1.32F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, 3.89F, 3.2F, 3.2F, 1.32F)
            .texOffs(10, 11)
            .addBox(-1.44F, -1.44F, 5.19F, 2.88F, 2.88F, 0.82F)
            .texOffs(20, 11)
            .addBox(-1.24F, -1.24F, 5.99F, 2.48F, 2.48F, 0.82F)
            .texOffs(66, 11)
            .addBox(-1.04F, -1.04F, 6.79F, 2.08F, 2.08F, 0.82F)
            .texOffs(74, 11)
            .addBox(-0.84F, -0.84F, 7.6F, 1.68F, 1.68F, 0.7F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p3",
         CubeListBuilder.create()
            .texOffs(107, 11)
            .addBox(-0.5F, -0.5F, -8.01F, 0.999F, 0.999F, 0.82F)
            .texOffs(50, 11)
            .addBox(-0.843F, -0.843F, -7.21F, 1.686F, 1.686F, 0.82F)
            .texOffs(58, 11)
            .addBox(-1.058F, -1.058F, -6.41F, 2.117F, 2.117F, 0.82F)
            .texOffs(74, 0)
            .addBox(-1.216F, -1.216F, -5.61F, 2.432F, 2.432F, 0.82F)
            .texOffs(83, 0)
            .addBox(-1.336F, -1.336F, -4.81F, 2.673F, 2.673F, 0.82F)
            .texOffs(92, 0)
            .addBox(-1.429F, -1.429F, -4.01F, 2.858F, 2.858F, 0.82F)
            .texOffs(102, 0)
            .addBox(-1.499F, -1.499F, -3.21F, 2.998F, 2.998F, 0.82F)
            .texOffs(112, 0)
            .addBox(-1.549F, -1.549F, -2.41F, 3.098F, 3.098F, 0.82F)
            .texOffs(0, 11)
            .addBox(-1.582F, -1.582F, -1.61F, 3.164F, 3.164F, 0.82F)
            .texOffs(8, 0)
            .addBox(-1.598F, -1.598F, -0.81F, 3.196F, 3.196F, 0.82F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, -0.01F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 1.29F, 3.2F, 3.2F, 1.32F)
            .texOffs(31, 0)
            .addBox(-1.6F, -1.6F, 2.59F, 3.2F, 3.2F, 1.32F)
            .texOffs(19, 0)
            .addBox(-1.6F, -1.6F, 3.89F, 3.2F, 3.2F, 1.32F)
            .texOffs(10, 11)
            .addBox(-1.44F, -1.44F, 5.19F, 2.88F, 2.88F, 0.82F)
            .texOffs(20, 11)
            .addBox(-1.24F, -1.24F, 5.99F, 2.48F, 2.48F, 0.82F)
            .texOffs(66, 11)
            .addBox(-1.04F, -1.04F, 6.79F, 2.08F, 2.08F, 0.82F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.178F)
      );
      var2.addOrReplaceChild(
         "p4",
         CubeListBuilder.create().texOffs(43, 0).addBox(1.6F, -0.3F, -2.0F, 4.7F, 0.6F, 4.0F).texOffs(29, 11).addBox(1.6F, -0.38F, -1.2F, 4.7F, 0.76F, 2.4F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.8F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p5",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "p6",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.393F)
      );
      var2.addOrReplaceChild(
         "p7",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p8",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 1.178F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "rotor0",
         CubeListBuilder.create()
            .texOffs(33, 17)
            .addBox(-1.75F, -0.24F, -0.08F, 3.5F, 0.48F, 0.16F)
            .texOffs(46, 11)
            .addBox(-0.24F, -1.75F, -0.08F, 0.48F, 3.5F, 0.16F)
            .texOffs(23, 17)
            .addBox(-0.4F, -0.4F, -0.35F, 0.8F, 0.8F, 0.7F),
         PartPose.offset(4.879F, 4.879F, 7.35F)
      );
      var3.addOrReplaceChild("axial", CubeListBuilder.create(), PartPose.ZERO);
      var2.addOrReplaceChild(
         "p9",
         CubeListBuilder.create().texOffs(43, 0).addBox(1.6F, -0.3F, -2.0F, 4.7F, 0.6F, 4.0F).texOffs(29, 11).addBox(1.6F, -0.38F, -1.2F, 4.7F, 0.76F, 2.4F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.8F, 0.0F, 0.0F, 2.356F)
      );
      var2.addOrReplaceChild(
         "p10",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "p11",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.393F)
      );
      var2.addOrReplaceChild(
         "p12",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p13",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, 4.879F, 4.8F, 0.0F, 0.0F, 1.178F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "rotor1",
         CubeListBuilder.create()
            .texOffs(33, 17)
            .addBox(-1.75F, -0.24F, -0.08F, 3.5F, 0.48F, 0.16F)
            .texOffs(46, 11)
            .addBox(-0.24F, -1.75F, -0.08F, 0.48F, 3.5F, 0.16F)
            .texOffs(23, 17)
            .addBox(-0.4F, -0.4F, -0.35F, 0.8F, 0.8F, 0.7F),
         PartPose.offset(-4.879F, 4.879F, 7.35F)
      );
      var4.addOrReplaceChild("axial", CubeListBuilder.create(), PartPose.ZERO);
      var2.addOrReplaceChild(
         "p14",
         CubeListBuilder.create().texOffs(43, 0).addBox(1.6F, -0.3F, -2.0F, 4.7F, 0.6F, 4.0F).texOffs(29, 11).addBox(1.6F, -0.38F, -1.2F, 4.7F, 0.76F, 2.4F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.8F, 0.0F, 0.0F, -0.785F)
      );
      var2.addOrReplaceChild(
         "p15",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "p16",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.393F)
      );
      var2.addOrReplaceChild(
         "p17",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p18",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 1.178F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "rotor2",
         CubeListBuilder.create()
            .texOffs(33, 17)
            .addBox(-1.75F, -0.24F, -0.08F, 3.5F, 0.48F, 0.16F)
            .texOffs(46, 11)
            .addBox(-0.24F, -1.75F, -0.08F, 0.48F, 3.5F, 0.16F)
            .texOffs(23, 17)
            .addBox(-0.4F, -0.4F, -0.35F, 0.8F, 0.8F, 0.7F),
         PartPose.offset(4.879F, -4.879F, 7.35F)
      );
      var5.addOrReplaceChild("axial", CubeListBuilder.create(), PartPose.ZERO);
      var2.addOrReplaceChild(
         "p19",
         CubeListBuilder.create().texOffs(43, 0).addBox(1.6F, -0.3F, -2.0F, 4.7F, 0.6F, 4.0F).texOffs(29, 11).addBox(1.6F, -0.38F, -1.2F, 4.7F, 0.76F, 2.4F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.8F, 0.0F, 0.0F, -2.356F)
      );
      var2.addOrReplaceChild(
         "p20",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "p21",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.393F)
      );
      var2.addOrReplaceChild(
         "p22",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 0.785F)
      );
      var2.addOrReplaceChild(
         "p23",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.36F, -0.36F, -2.6F, 0.72F, 0.72F, 0.52F)
            .texOffs(5, 17)
            .addBox(-0.6F, -0.6F, -2.1F, 1.2F, 1.2F, 0.52F)
            .texOffs(100, 11)
            .addBox(-0.76F, -0.76F, -1.6F, 1.52F, 1.52F, 0.52F)
            .texOffs(63, 0)
            .addBox(-0.8F, -0.8F, -1.1F, 1.6F, 1.6F, 2.42F)
            .texOffs(11, 17)
            .addBox(-0.72F, -0.72F, 1.3F, 1.44F, 1.44F, 0.52F)
            .texOffs(17, 17)
            .addBox(-0.56F, -0.56F, 1.8F, 1.12F, 1.12F, 0.52F),
         PartPose.offsetAndRotation(-4.879F, -4.879F, 4.8F, 0.0F, 0.0F, 1.178F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "rotor3",
         CubeListBuilder.create()
            .texOffs(33, 17)
            .addBox(-1.75F, -0.24F, -0.08F, 3.5F, 0.48F, 0.16F)
            .texOffs(46, 11)
            .addBox(-0.24F, -1.75F, -0.08F, 0.48F, 3.5F, 0.16F)
            .texOffs(23, 17)
            .addBox(-0.4F, -0.4F, -0.35F, 0.8F, 0.8F, 0.7F),
         PartPose.offset(-4.879F, -4.879F, 7.35F)
      );
      var6.addOrReplaceChild("axial", CubeListBuilder.create(), PartPose.ZERO);
      return LayerDefinition.create(var0, 128, 128);
   }
}
