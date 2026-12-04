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

public class NewUavModels {
   public static LayerDefinition createOrion() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(84, 55)
            .addBox(0.0F, -9.5F, -12.0F, 18.0F, 2.0F, 15.0F)
            .texOffs(150, 55)
            .addBox(-18.0F, -9.5F, -12.0F, 18.0F, 2.0F, 15.0F)
            .texOffs(0, 74)
            .addBox(18.0F, -9.5F, -10.8F, 22.0F, 2.0F, 12.0F)
            .texOffs(68, 74)
            .addBox(-40.0F, -9.5F, -10.8F, 22.0F, 2.0F, 12.0F)
            .texOffs(136, 74)
            .addBox(40.0F, -9.5F, -9.6F, 16.0F, 2.0F, 9.0F)
            .texOffs(186, 74)
            .addBox(-56.0F, -9.5F, -9.6F, 16.0F, 2.0F, 9.0F)
            .texOffs(0, 88)
            .addBox(56.0F, -9.5F, -8.4F, 8.0F, 2.0F, 6.0F)
            .texOffs(28, 88)
            .addBox(-64.0F, -9.5F, -8.4F, 8.0F, 2.0F, 6.0F)
            .texOffs(136, 106)
            .addBox(-0.5F, -3.75F, -27.0F, 1.0F, 6.0F, 1.0F)
            .texOffs(54, 0)
            .addBox(2.0F, -6.5F, -4.0F, 1.0F, 9.25F, 1.0F)
            .texOffs(60, 0)
            .addBox(-3.0F, -6.5F, -4.0F, 1.0F, 9.25F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "tail_l",
         CubeListBuilder.create()
            .texOffs(156, 106)
            .addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 11.0F)
            .texOffs(182, 106)
            .addBox(-1.0F, -16.75F, 0.0F, 2.0F, 2.0F, 11.0F),
         PartPose.offsetAndRotation(0.0F, -8.0F, 24.0F, 0.0F, 0.0F, 0.7F)
      );
      var2.addOrReplaceChild(
         "tail_r",
         CubeListBuilder.create()
            .texOffs(208, 106)
            .addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 11.0F)
            .texOffs(0, 134)
            .addBox(-1.0F, -16.75F, 0.0F, 2.0F, 2.0F, 11.0F),
         PartPose.offsetAndRotation(0.0F, -8.0F, 24.0F, 0.0F, 0.0F, -0.7F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(80, 134)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(0, 0)
            .addBox(-11.0F, -0.5F, -0.5F, 22.0F, 1.0F, 1.0F)
            .texOffs(48, 0)
            .addBox(-0.5F, -11.0F, -0.5F, 1.0F, 22.0F, 1.0F),
         PartPose.offset(0.0F, -7.0F, 37.0F)
      );
      var2.addOrReplaceChild(
         "hull8_0",
         CubeListBuilder.create()
            .texOffs(66, 0)
            .addBox(-0.9F, -0.3728F, -44.0F, 1.8F, 0.7456F, 0.4F)
            .texOffs(73, 0)
            .addBox(-1.35F, -0.5592F, -43.6F, 2.7F, 1.1184F, 0.6F)
            .texOffs(82, 0)
            .addBox(-1.8F, -0.7456F, -43.0F, 3.6F, 1.4912F, 1.0F)
            .texOffs(94, 0)
            .addBox(-2.25F, -0.932F, -42.0F, 4.5F, 1.864F, 0.8F)
            .texOffs(238, 7)
            .addBox(-2.2F, -0.9113F, 28.0F, 4.4F, 1.8225F, 2.0F)
            .texOffs(188, 8)
            .addBox(-2.0F, -0.8284F, 30.0F, 4.0F, 1.6569F, 1.0F)
            .texOffs(200, 8)
            .addBox(-1.85F, -0.7663F, 31.0F, 3.7F, 1.5326F, 1.5F)
            .texOffs(0, 11)
            .addBox(-1.6F, -0.6627F, 32.5F, 3.2F, 1.3255F, 1.5F)
            .texOffs(245, 0)
            .addBox(-1.35F, -0.5592F, 34.0F, 2.7F, 1.1184F, 1.2F)
            .texOffs(213, 8)
            .addBox(-1.05F, -0.4349F, 35.2F, 2.1F, 0.8698F, 0.8F),
         PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull8_1",
         CubeListBuilder.create()
            .texOffs(66, 0)
            .addBox(-0.9F, -0.3728F, -44.0F, 1.8F, 0.7456F, 0.4F)
            .texOffs(73, 0)
            .addBox(-1.35F, -0.5592F, -43.6F, 2.7F, 1.1184F, 0.6F)
            .texOffs(82, 0)
            .addBox(-1.8F, -0.7456F, -43.0F, 3.6F, 1.4912F, 1.0F)
            .texOffs(94, 0)
            .addBox(-2.25F, -0.932F, -42.0F, 4.5F, 1.864F, 0.8F)
            .texOffs(238, 7)
            .addBox(-2.2F, -0.9113F, 28.0F, 4.4F, 1.8225F, 2.0F)
            .texOffs(188, 8)
            .addBox(-2.0F, -0.8284F, 30.0F, 4.0F, 1.6569F, 1.0F)
            .texOffs(200, 8)
            .addBox(-1.85F, -0.7663F, 31.0F, 3.7F, 1.5326F, 1.5F)
            .texOffs(0, 11)
            .addBox(-1.6F, -0.6627F, 32.5F, 3.2F, 1.3255F, 1.5F)
            .texOffs(245, 0)
            .addBox(-1.35F, -0.5592F, 34.0F, 2.7F, 1.1184F, 1.2F)
            .texOffs(213, 8)
            .addBox(-1.05F, -0.4349F, 35.2F, 2.1F, 0.8698F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull8_2",
         CubeListBuilder.create()
            .texOffs(66, 0)
            .addBox(-0.9F, -0.3728F, -44.0F, 1.8F, 0.7456F, 0.4F)
            .texOffs(73, 0)
            .addBox(-1.35F, -0.5592F, -43.6F, 2.7F, 1.1184F, 0.6F)
            .texOffs(82, 0)
            .addBox(-1.8F, -0.7456F, -43.0F, 3.6F, 1.4912F, 1.0F)
            .texOffs(94, 0)
            .addBox(-2.25F, -0.932F, -42.0F, 4.5F, 1.864F, 0.8F)
            .texOffs(238, 7)
            .addBox(-2.2F, -0.9113F, 28.0F, 4.4F, 1.8225F, 2.0F)
            .texOffs(188, 8)
            .addBox(-2.0F, -0.8284F, 30.0F, 4.0F, 1.6569F, 1.0F)
            .texOffs(200, 8)
            .addBox(-1.85F, -0.7663F, 31.0F, 3.7F, 1.5326F, 1.5F)
            .texOffs(0, 11)
            .addBox(-1.6F, -0.6627F, 32.5F, 3.2F, 1.3255F, 1.5F)
            .texOffs(245, 0)
            .addBox(-1.35F, -0.5592F, 34.0F, 2.7F, 1.1184F, 1.2F)
            .texOffs(213, 8)
            .addBox(-1.05F, -0.4349F, 35.2F, 2.1F, 0.8698F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull8_3",
         CubeListBuilder.create()
            .texOffs(66, 0)
            .addBox(-0.9F, -0.3728F, -44.0F, 1.8F, 0.7456F, 0.4F)
            .texOffs(73, 0)
            .addBox(-1.35F, -0.5592F, -43.6F, 2.7F, 1.1184F, 0.6F)
            .texOffs(82, 0)
            .addBox(-1.8F, -0.7456F, -43.0F, 3.6F, 1.4912F, 1.0F)
            .texOffs(94, 0)
            .addBox(-2.25F, -0.932F, -42.0F, 4.5F, 1.864F, 0.8F)
            .texOffs(238, 7)
            .addBox(-2.2F, -0.9113F, 28.0F, 4.4F, 1.8225F, 2.0F)
            .texOffs(188, 8)
            .addBox(-2.0F, -0.8284F, 30.0F, 4.0F, 1.6569F, 1.0F)
            .texOffs(200, 8)
            .addBox(-1.85F, -0.7663F, 31.0F, 3.7F, 1.5326F, 1.5F)
            .texOffs(0, 11)
            .addBox(-1.6F, -0.6627F, 32.5F, 3.2F, 1.3255F, 1.5F)
            .texOffs(245, 0)
            .addBox(-1.35F, -0.5592F, 34.0F, 2.7F, 1.1184F, 1.2F)
            .texOffs(213, 8)
            .addBox(-1.05F, -0.4349F, 35.2F, 2.1F, 0.8698F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_0",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull16_1",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.3927F)
      );
      var2.addOrReplaceChild(
         "hull16_2",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull16_3",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 1.1781F)
      );
      var2.addOrReplaceChild(
         "hull16_4",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull16_5",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 1.9635F)
      );
      var2.addOrReplaceChild(
         "hull16_6",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_7",
         CubeListBuilder.create()
            .texOffs(107, 0)
            .addBox(-2.6F, -0.5172F, -41.2F, 5.2F, 1.0343F, 1.0F)
            .texOffs(122, 0)
            .addBox(-2.9F, -0.5768F, -40.2F, 5.8F, 1.1537F, 1.2F)
            .texOffs(139, 0)
            .addBox(-3.2F, -0.6365F, -39.0F, 6.4F, 1.273F, 1.2F)
            .texOffs(157, 0)
            .addBox(-3.45F, -0.6862F, -37.8F, 6.9F, 1.3725F, 0.8F)
            .texOffs(175, 0)
            .addBox(-3.7F, -0.736F, -37.0F, 7.4F, 1.472F, 2.0F)
            .texOffs(196, 0)
            .addBox(-3.85F, -0.7658F, -35.0F, 7.7F, 1.5316F, 4.0F)
            .texOffs(222, 0)
            .addBox(-3.75F, -0.7459F, -31.0F, 7.5F, 1.4918F, 3.0F)
            .texOffs(0, 4)
            .addBox(-3.55F, -0.7061F, -28.0F, 7.1F, 1.4123F, 3.0F)
            .texOffs(23, 4)
            .addBox(-3.4F, -0.6763F, -25.0F, 6.8F, 1.3526F, 3.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -22.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, -14.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, -6.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(98, 5)
            .addBox(-3.3F, -0.6564F, 2.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(66, 5)
            .addBox(-3.3F, -0.6564F, 10.0F, 6.6F, 1.3128F, 8.0F)
            .texOffs(130, 5)
            .addBox(-3.2F, -0.6365F, 18.0F, 6.4F, 1.273F, 4.0F)
            .texOffs(153, 5)
            .addBox(-2.95F, -0.5868F, 22.0F, 5.9F, 1.1736F, 2.0F)
            .texOffs(171, 6)
            .addBox(-2.7F, -0.5371F, 24.0F, 5.4F, 1.0741F, 2.0F)
            .texOffs(222, 7)
            .addBox(-2.45F, -0.4873F, 26.0F, 4.9F, 0.9747F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 2.7489F)
      );
      var2.addOrReplaceChild(
         "radome8_0",
         CubeListBuilder.create()
            .texOffs(12, 11)
            .addBox(-0.8F, -0.3314F, -34.0F, 1.6F, 0.6627F, 0.6F)
            .texOffs(19, 11)
            .addBox(-1.25F, -0.5178F, -33.4F, 2.5F, 1.0355F, 0.8F)
            .texOffs(28, 11)
            .addBox(-1.55F, -0.642F, -32.6F, 3.1F, 1.2841F, 1.0F)
            .texOffs(153, 11)
            .addBox(-1.7F, -0.7042F, -31.6F, 3.4F, 1.4083F, 2.6F)
            .texOffs(168, 12)
            .addBox(-1.5F, -0.6213F, -29.0F, 3.0F, 1.2426F, 1.2F)
            .texOffs(39, 11)
            .addBox(-1.15F, -0.4763F, -27.8F, 2.3F, 0.9527F, 1.0F)
            .texOffs(179, 12)
            .addBox(-0.8F, -0.3314F, -26.8F, 1.6F, 0.6627F, 0.8F),
         PartPose.offset(0.0F, -11.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "radome8_1",
         CubeListBuilder.create()
            .texOffs(12, 11)
            .addBox(-0.8F, -0.3314F, -34.0F, 1.6F, 0.6627F, 0.6F)
            .texOffs(19, 11)
            .addBox(-1.25F, -0.5178F, -33.4F, 2.5F, 1.0355F, 0.8F)
            .texOffs(28, 11)
            .addBox(-1.55F, -0.642F, -32.6F, 3.1F, 1.2841F, 1.0F)
            .texOffs(153, 11)
            .addBox(-1.7F, -0.7042F, -31.6F, 3.4F, 1.4083F, 2.6F)
            .texOffs(168, 12)
            .addBox(-1.5F, -0.6213F, -29.0F, 3.0F, 1.2426F, 1.2F)
            .texOffs(39, 11)
            .addBox(-1.15F, -0.4763F, -27.8F, 2.3F, 0.9527F, 1.0F)
            .texOffs(179, 12)
            .addBox(-0.8F, -0.3314F, -26.8F, 1.6F, 0.6627F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "radome8_2",
         CubeListBuilder.create()
            .texOffs(12, 11)
            .addBox(-0.8F, -0.3314F, -34.0F, 1.6F, 0.6627F, 0.6F)
            .texOffs(19, 11)
            .addBox(-1.25F, -0.5178F, -33.4F, 2.5F, 1.0355F, 0.8F)
            .texOffs(28, 11)
            .addBox(-1.55F, -0.642F, -32.6F, 3.1F, 1.2841F, 1.0F)
            .texOffs(153, 11)
            .addBox(-1.7F, -0.7042F, -31.6F, 3.4F, 1.4083F, 2.6F)
            .texOffs(168, 12)
            .addBox(-1.5F, -0.6213F, -29.0F, 3.0F, 1.2426F, 1.2F)
            .texOffs(39, 11)
            .addBox(-1.15F, -0.4763F, -27.8F, 2.3F, 0.9527F, 1.0F)
            .texOffs(179, 12)
            .addBox(-0.8F, -0.3314F, -26.8F, 1.6F, 0.6627F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "radome8_3",
         CubeListBuilder.create()
            .texOffs(12, 11)
            .addBox(-0.8F, -0.3314F, -34.0F, 1.6F, 0.6627F, 0.6F)
            .texOffs(19, 11)
            .addBox(-1.25F, -0.5178F, -33.4F, 2.5F, 1.0355F, 0.8F)
            .texOffs(28, 11)
            .addBox(-1.55F, -0.642F, -32.6F, 3.1F, 1.2841F, 1.0F)
            .texOffs(153, 11)
            .addBox(-1.7F, -0.7042F, -31.6F, 3.4F, 1.4083F, 2.6F)
            .texOffs(168, 12)
            .addBox(-1.5F, -0.6213F, -29.0F, 3.0F, 1.2426F, 1.2F)
            .texOffs(39, 11)
            .addBox(-1.15F, -0.4763F, -27.8F, 2.3F, 0.9527F, 1.0F)
            .texOffs(179, 12)
            .addBox(-0.8F, -0.3314F, -26.8F, 1.6F, 0.6627F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "spine8_0",
         CubeListBuilder.create()
            .texOffs(213, 12)
            .addBox(-0.8F, -0.3314F, -8.0F, 1.6F, 0.6627F, 0.8F)
            .texOffs(220, 12)
            .addBox(-1.2F, -0.4971F, -7.2F, 2.4F, 0.9941F, 1.4F)
            .texOffs(0, 16)
            .addBox(-1.5F, -0.6213F, -5.8F, 3.0F, 1.2426F, 12.8F)
            .texOffs(54, 13)
            .addBox(-1.2F, -0.4971F, 7.0F, 2.4F, 0.9941F, 2.0F)
            .texOffs(230, 12)
            .addBox(-0.8F, -0.3314F, 9.0F, 1.6F, 0.6627F, 1.0F),
         PartPose.offset(0.0F, -10.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "spine8_1",
         CubeListBuilder.create()
            .texOffs(213, 12)
            .addBox(-0.8F, -0.3314F, -8.0F, 1.6F, 0.6627F, 0.8F)
            .texOffs(220, 12)
            .addBox(-1.2F, -0.4971F, -7.2F, 2.4F, 0.9941F, 1.4F)
            .texOffs(0, 16)
            .addBox(-1.5F, -0.6213F, -5.8F, 3.0F, 1.2426F, 12.8F)
            .texOffs(54, 13)
            .addBox(-1.2F, -0.4971F, 7.0F, 2.4F, 0.9941F, 2.0F)
            .texOffs(230, 12)
            .addBox(-0.8F, -0.3314F, 9.0F, 1.6F, 0.6627F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "spine8_2",
         CubeListBuilder.create()
            .texOffs(213, 12)
            .addBox(-0.8F, -0.3314F, -8.0F, 1.6F, 0.6627F, 0.8F)
            .texOffs(220, 12)
            .addBox(-1.2F, -0.4971F, -7.2F, 2.4F, 0.9941F, 1.4F)
            .texOffs(0, 16)
            .addBox(-1.5F, -0.6213F, -5.8F, 3.0F, 1.2426F, 12.8F)
            .texOffs(54, 13)
            .addBox(-1.2F, -0.4971F, 7.0F, 2.4F, 0.9941F, 2.0F)
            .texOffs(230, 12)
            .addBox(-0.8F, -0.3314F, 9.0F, 1.6F, 0.6627F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "spine8_3",
         CubeListBuilder.create()
            .texOffs(213, 12)
            .addBox(-0.8F, -0.3314F, -8.0F, 1.6F, 0.6627F, 0.8F)
            .texOffs(220, 12)
            .addBox(-1.2F, -0.4971F, -7.2F, 2.4F, 0.9941F, 1.4F)
            .texOffs(0, 16)
            .addBox(-1.5F, -0.6213F, -5.8F, 3.0F, 1.2426F, 12.8F)
            .texOffs(54, 13)
            .addBox(-1.2F, -0.4971F, 7.0F, 2.4F, 0.9941F, 2.0F)
            .texOffs(230, 12)
            .addBox(-0.8F, -0.3314F, 9.0F, 1.6F, 0.6627F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hump8_0",
         CubeListBuilder.create()
            .texOffs(130, 13)
            .addBox(-1.0F, -0.4142F, 14.0F, 2.0F, 0.8284F, 1.0F)
            .texOffs(138, 13)
            .addBox(-1.45F, -0.6006F, 15.0F, 2.9F, 1.2012F, 1.5F)
            .texOffs(238, 13)
            .addBox(-1.7F, -0.7042F, 16.5F, 3.4F, 1.4083F, 3.5F)
            .texOffs(186, 13)
            .addBox(-1.4F, -0.5799F, 20.0F, 2.8F, 1.1598F, 1.4F)
            .texOffs(197, 14)
            .addBox(-0.95F, -0.3935F, 21.4F, 1.9F, 0.787F, 0.6F),
         PartPose.offset(0.0F, -10.6F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hump8_1",
         CubeListBuilder.create()
            .texOffs(130, 13)
            .addBox(-1.0F, -0.4142F, 14.0F, 2.0F, 0.8284F, 1.0F)
            .texOffs(138, 13)
            .addBox(-1.45F, -0.6006F, 15.0F, 2.9F, 1.2012F, 1.5F)
            .texOffs(238, 13)
            .addBox(-1.7F, -0.7042F, 16.5F, 3.4F, 1.4083F, 3.5F)
            .texOffs(186, 13)
            .addBox(-1.4F, -0.5799F, 20.0F, 2.8F, 1.1598F, 1.4F)
            .texOffs(197, 14)
            .addBox(-0.95F, -0.3935F, 21.4F, 1.9F, 0.787F, 0.6F),
         PartPose.offsetAndRotation(0.0F, -10.6F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hump8_2",
         CubeListBuilder.create()
            .texOffs(130, 13)
            .addBox(-1.0F, -0.4142F, 14.0F, 2.0F, 0.8284F, 1.0F)
            .texOffs(138, 13)
            .addBox(-1.45F, -0.6006F, 15.0F, 2.9F, 1.2012F, 1.5F)
            .texOffs(238, 13)
            .addBox(-1.7F, -0.7042F, 16.5F, 3.4F, 1.4083F, 3.5F)
            .texOffs(186, 13)
            .addBox(-1.4F, -0.5799F, 20.0F, 2.8F, 1.1598F, 1.4F)
            .texOffs(197, 14)
            .addBox(-0.95F, -0.3935F, 21.4F, 1.9F, 0.787F, 0.6F),
         PartPose.offsetAndRotation(0.0F, -10.6F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hump8_3",
         CubeListBuilder.create()
            .texOffs(130, 13)
            .addBox(-1.0F, -0.4142F, 14.0F, 2.0F, 0.8284F, 1.0F)
            .texOffs(138, 13)
            .addBox(-1.45F, -0.6006F, 15.0F, 2.9F, 1.2012F, 1.5F)
            .texOffs(238, 13)
            .addBox(-1.7F, -0.7042F, 16.5F, 3.4F, 1.4083F, 3.5F)
            .texOffs(186, 13)
            .addBox(-1.4F, -0.5799F, 20.0F, 2.8F, 1.1598F, 1.4F)
            .texOffs(197, 14)
            .addBox(-0.95F, -0.3935F, 21.4F, 1.9F, 0.787F, 0.6F),
         PartPose.offsetAndRotation(0.0F, -10.6F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "ant8_0",
         CubeListBuilder.create()
            .texOffs(205, 14)
            .addBox(-0.5F, -0.2071F, -20.0F, 1.0F, 0.4142F, 0.5F)
            .texOffs(39, 15)
            .addBox(-0.85F, -0.3521F, -19.5F, 1.7F, 0.7042F, 1.3F)
            .texOffs(65, 17)
            .addBox(-1.0F, -0.4142F, -18.2F, 2.0F, 0.8284F, 3.0F)
            .texOffs(179, 16)
            .addBox(-0.65F, -0.2692F, -15.2F, 1.3F, 0.5385F, 1.2F),
         PartPose.offset(0.0F, -11.5F, 0.0F)
      );
      var2.addOrReplaceChild(
         "ant8_1",
         CubeListBuilder.create()
            .texOffs(205, 14)
            .addBox(-0.5F, -0.2071F, -20.0F, 1.0F, 0.4142F, 0.5F)
            .texOffs(39, 15)
            .addBox(-0.85F, -0.3521F, -19.5F, 1.7F, 0.7042F, 1.3F)
            .texOffs(65, 17)
            .addBox(-1.0F, -0.4142F, -18.2F, 2.0F, 0.8284F, 3.0F)
            .texOffs(179, 16)
            .addBox(-0.65F, -0.2692F, -15.2F, 1.3F, 0.5385F, 1.2F),
         PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "ant8_2",
         CubeListBuilder.create()
            .texOffs(205, 14)
            .addBox(-0.5F, -0.2071F, -20.0F, 1.0F, 0.4142F, 0.5F)
            .texOffs(39, 15)
            .addBox(-0.85F, -0.3521F, -19.5F, 1.7F, 0.7042F, 1.3F)
            .texOffs(65, 17)
            .addBox(-1.0F, -0.4142F, -18.2F, 2.0F, 0.8284F, 3.0F)
            .texOffs(179, 16)
            .addBox(-0.65F, -0.2692F, -15.2F, 1.3F, 0.5385F, 1.2F),
         PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "ant8_3",
         CubeListBuilder.create()
            .texOffs(205, 14)
            .addBox(-0.5F, -0.2071F, -20.0F, 1.0F, 0.4142F, 0.5F)
            .texOffs(39, 15)
            .addBox(-0.85F, -0.3521F, -19.5F, 1.7F, 0.7042F, 1.3F)
            .texOffs(65, 17)
            .addBox(-1.0F, -0.4142F, -18.2F, 2.0F, 0.8284F, 3.0F)
            .texOffs(179, 16)
            .addBox(-0.65F, -0.2692F, -15.2F, 1.3F, 0.5385F, 1.2F),
         PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "turret8_0",
         CubeListBuilder.create()
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -29.0F, 1.4F, 0.5799F, 0.5F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -28.5F, 2.2F, 0.9113F, 0.5F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -28.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(87, 17)
            .addBox(-1.5F, -0.6213F, -27.0F, 3.0F, 1.2426F, 1.0F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -26.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -25.0F, 2.2F, 0.9113F, 0.5F)
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -24.5F, 1.4F, 0.5799F, 0.5F),
         PartPose.offset(0.0F, 1.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "turret8_1",
         CubeListBuilder.create()
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -29.0F, 1.4F, 0.5799F, 0.5F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -28.5F, 2.2F, 0.9113F, 0.5F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -28.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(87, 17)
            .addBox(-1.5F, -0.6213F, -27.0F, 3.0F, 1.2426F, 1.0F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -26.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -25.0F, 2.2F, 0.9113F, 0.5F)
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -24.5F, 1.4F, 0.5799F, 0.5F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "turret8_2",
         CubeListBuilder.create()
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -29.0F, 1.4F, 0.5799F, 0.5F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -28.5F, 2.2F, 0.9113F, 0.5F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -28.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(87, 17)
            .addBox(-1.5F, -0.6213F, -27.0F, 3.0F, 1.2426F, 1.0F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -26.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -25.0F, 2.2F, 0.9113F, 0.5F)
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -24.5F, 1.4F, 0.5799F, 0.5F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "turret8_3",
         CubeListBuilder.create()
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -29.0F, 1.4F, 0.5799F, 0.5F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -28.5F, 2.2F, 0.9113F, 0.5F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -28.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(87, 17)
            .addBox(-1.5F, -0.6213F, -27.0F, 3.0F, 1.2426F, 1.0F)
            .texOffs(77, 17)
            .addBox(-1.4F, -0.5799F, -26.0F, 2.8F, 1.1598F, 1.0F)
            .texOffs(230, 16)
            .addBox(-1.1F, -0.4556F, -25.0F, 2.2F, 0.9113F, 0.5F)
            .texOffs(210, 16)
            .addBox(-0.7F, -0.2899F, -24.5F, 1.4F, 0.5799F, 0.5F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "podr8_0",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offset(2.5F, 2.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "podr8_1",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "podr8_2",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "podr8_3",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "podl8_0",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offset(-2.5F, 2.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "podl8_1",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(-2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "podl8_2",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(-2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "podl8_3",
         CubeListBuilder.create()
            .texOffs(97, 17)
            .addBox(-0.6F, -0.2485F, -6.5F, 1.2F, 0.4971F, 0.5F)
            .texOffs(103, 17)
            .addBox(-1.0F, -0.4142F, -6.0F, 2.0F, 0.8284F, 0.5F)
            .texOffs(110, 17)
            .addBox(-1.3F, -0.5385F, -5.5F, 2.6F, 1.077F, 1.0F)
            .texOffs(120, 17)
            .addBox(-1.5F, -0.6213F, -4.5F, 3.0F, 1.2426F, 2.0F)
            .texOffs(168, 17)
            .addBox(-1.3F, -0.5385F, -2.5F, 2.6F, 1.077F, 0.5F)
            .texOffs(216, 17)
            .addBox(-0.9F, -0.3728F, -2.0F, 1.8F, 0.7456F, 0.5F),
         PartPose.offsetAndRotation(-2.5F, 2.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "stA8_0",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offset(17.5F, -5.3F, 0.0F)
      );
      var2.addOrReplaceChild(
         "stA8_1",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "stA8_2",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "stA8_3",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "stB8_0",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offset(-17.5F, -5.3F, 0.0F)
      );
      var2.addOrReplaceChild(
         "stB8_1",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "stB8_2",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "stB8_3",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-17.5F, -5.3F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "stC8_0",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offset(29.5F, -5.3F, 0.0F)
      );
      var2.addOrReplaceChild(
         "stC8_1",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "stC8_2",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "stC8_3",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "stD8_0",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offset(-29.5F, -5.3F, 0.0F)
      );
      var2.addOrReplaceChild(
         "stD8_1",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "stD8_2",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "stD8_3",
         CubeListBuilder.create()
            .texOffs(34, 16)
            .addBox(-0.45F, -0.1864F, -12.0F, 0.9F, 0.3728F, 0.4F)
            .texOffs(223, 17)
            .addBox(-0.8F, -0.3314F, -11.6F, 1.6F, 0.6627F, 0.5F)
            .texOffs(54, 18)
            .addBox(-1.1F, -0.4556F, -11.1F, 2.2F, 0.9113F, 0.8F)
            .texOffs(132, 18)
            .addBox(-1.3F, -0.5385F, -10.3F, 2.6F, 1.077F, 1.3F)
            .texOffs(142, 18)
            .addBox(-1.5F, -0.6213F, -9.0F, 3.0F, 1.2426F, 2.0F)
            .texOffs(186, 18)
            .addBox(-1.5F, -0.6213F, -7.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(230, 20)
            .addBox(-1.5F, -0.6213F, -2.0F, 3.0F, 1.2426F, 5.0F)
            .texOffs(154, 18)
            .addBox(-1.42F, -0.5882F, 3.0F, 2.84F, 1.1764F, 1.6F)
            .texOffs(34, 20)
            .addBox(-1.15F, -0.4763F, 4.6F, 2.3F, 0.9527F, 0.9F)
            .texOffs(177, 20)
            .addBox(-0.8F, -0.3314F, 5.5F, 1.6F, 0.6627F, 0.5F),
         PartPose.offsetAndRotation(-29.5F, -5.3F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      return WheelSwap.orion(var0, 256, 256);
   }

   public static LayerDefinition createLancet1() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, 0.0F));
      var2.addOrReplaceChild(
         "wing0",
         CubeListBuilder.create()
            .texOffs(96, 0)
            .addBox(-4.5F, -0.5F, -2.0F, 9.0F, 1.0F, 4.0F)
            .texOffs(0, 15)
            .addBox(-6.2F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F)
            .texOffs(12, 15)
            .addBox(4.2F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -1.0F, -1.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "fin0",
         CubeListBuilder.create().texOffs(24, 15).addBox(-4.0F, -0.5F, -1.0F, 8.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "wing1",
         CubeListBuilder.create()
            .texOffs(44, 15)
            .addBox(-4.5F, -0.5F, -2.0F, 9.0F, 1.0F, 4.0F)
            .texOffs(70, 15)
            .addBox(-6.2F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F)
            .texOffs(82, 15)
            .addBox(4.2F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -1.0F, -1.0F, 0.0F, 0.0F, -0.7854F)
      );
      var2.addOrReplaceChild(
         "fin1",
         CubeListBuilder.create().texOffs(94, 15).addBox(-4.0F, -0.5F, -1.0F, 8.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, 0.0F, 0.0F, -0.7854F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(18, 20).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F).texOffs(0, 0).addBox(-4.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -1.0F, 11.6F)
      );
      var2.addOrReplaceChild(
         "hull8_0",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.55F, -0.2278F, -12.5F, 1.1F, 0.4556F, 0.3F)
            .texOffs(25, 0)
            .addBox(-0.9F, -0.3728F, -12.2F, 1.8F, 0.7456F, 0.4F)
            .texOffs(32, 0)
            .addBox(-1.15F, -0.4763F, -11.8F, 2.3F, 0.9527F, 0.5F)
            .texOffs(40, 0)
            .addBox(-1.33F, -0.5509F, -11.3F, 2.66F, 1.1018F, 0.6F)
            .texOffs(75, 6)
            .addBox(-1.25F, -0.5178F, 8.95F, 2.5F, 1.0355F, 0.95F)
            .texOffs(84, 6)
            .addBox(-0.95F, -0.3935F, 9.9F, 1.9F, 0.787F, 0.6F)
            .texOffs(122, 0)
            .addBox(-0.6F, -0.2485F, 10.5F, 1.2F, 0.4971F, 0.4F),
         PartPose.offset(0.0F, -1.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull8_1",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.55F, -0.2278F, -12.5F, 1.1F, 0.4556F, 0.3F)
            .texOffs(25, 0)
            .addBox(-0.9F, -0.3728F, -12.2F, 1.8F, 0.7456F, 0.4F)
            .texOffs(32, 0)
            .addBox(-1.15F, -0.4763F, -11.8F, 2.3F, 0.9527F, 0.5F)
            .texOffs(40, 0)
            .addBox(-1.33F, -0.5509F, -11.3F, 2.66F, 1.1018F, 0.6F)
            .texOffs(75, 6)
            .addBox(-1.25F, -0.5178F, 8.95F, 2.5F, 1.0355F, 0.95F)
            .texOffs(84, 6)
            .addBox(-0.95F, -0.3935F, 9.9F, 1.9F, 0.787F, 0.6F)
            .texOffs(122, 0)
            .addBox(-0.6F, -0.2485F, 10.5F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull8_2",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.55F, -0.2278F, -12.5F, 1.1F, 0.4556F, 0.3F)
            .texOffs(25, 0)
            .addBox(-0.9F, -0.3728F, -12.2F, 1.8F, 0.7456F, 0.4F)
            .texOffs(32, 0)
            .addBox(-1.15F, -0.4763F, -11.8F, 2.3F, 0.9527F, 0.5F)
            .texOffs(40, 0)
            .addBox(-1.33F, -0.5509F, -11.3F, 2.66F, 1.1018F, 0.6F)
            .texOffs(75, 6)
            .addBox(-1.25F, -0.5178F, 8.95F, 2.5F, 1.0355F, 0.95F)
            .texOffs(84, 6)
            .addBox(-0.95F, -0.3935F, 9.9F, 1.9F, 0.787F, 0.6F)
            .texOffs(122, 0)
            .addBox(-0.6F, -0.2485F, 10.5F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull8_3",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.55F, -0.2278F, -12.5F, 1.1F, 0.4556F, 0.3F)
            .texOffs(25, 0)
            .addBox(-0.9F, -0.3728F, -12.2F, 1.8F, 0.7456F, 0.4F)
            .texOffs(32, 0)
            .addBox(-1.15F, -0.4763F, -11.8F, 2.3F, 0.9527F, 0.5F)
            .texOffs(40, 0)
            .addBox(-1.33F, -0.5509F, -11.3F, 2.66F, 1.1018F, 0.6F)
            .texOffs(75, 6)
            .addBox(-1.25F, -0.5178F, 8.95F, 2.5F, 1.0355F, 0.95F)
            .texOffs(84, 6)
            .addBox(-0.95F, -0.3935F, 9.9F, 1.9F, 0.787F, 0.6F)
            .texOffs(122, 0)
            .addBox(-0.6F, -0.2485F, 10.5F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_0",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offset(0.0F, -1.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull16_1",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.3927F)
      );
      var2.addOrReplaceChild(
         "hull16_2",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull16_3",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.1781F)
      );
      var2.addOrReplaceChild(
         "hull16_4",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull16_5",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.9635F)
      );
      var2.addOrReplaceChild(
         "hull16_6",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_7",
         CubeListBuilder.create()
            .texOffs(49, 0)
            .addBox(-1.45F, -0.2884F, -10.7F, 2.9F, 0.5768F, 0.8F)
            .texOffs(59, 0)
            .addBox(-1.5F, -0.2984F, -9.9F, 3.0F, 0.5967F, 0.6F)
            .texOffs(69, 0)
            .addBox(-1.5F, -0.2984F, -9.3F, 3.0F, 0.5967F, 0.375F)
            .texOffs(78, 0)
            .addBox(-1.5F, -0.2984F, -8.925F, 3.0F, 0.5967F, 2.525F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, -6.4F, 3.0F, 0.5967F, 0.6F)
            .texOffs(10, 4)
            .addBox(-1.5F, -0.2984F, -5.8F, 3.0F, 0.5967F, 2.4F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -3.4F, 3.5F, 0.6962F, 0.4F)
            .texOffs(33, 4)
            .addBox(-2.0F, -0.3978F, -3.0F, 4.0F, 0.7956F, 1.2F)
            .texOffs(23, 4)
            .addBox(-1.75F, -0.3481F, -1.8F, 3.5F, 0.6962F, 0.4F)
            .texOffs(46, 4)
            .addBox(-1.5F, -0.2984F, -1.4F, 3.0F, 0.5967F, 3.4F)
            .texOffs(0, 4)
            .addBox(-1.5F, -0.2984F, 2.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(61, 4)
            .addBox(-1.5F, -0.2984F, 2.6F, 3.0F, 0.5967F, 2.9F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 5.5F, 3.5F, 0.6962F, 0.3F)
            .texOffs(102, 5)
            .addBox(-2.0F, -0.3978F, 5.8F, 4.0F, 0.7956F, 0.4F)
            .texOffs(92, 5)
            .addBox(-1.75F, -0.3481F, 6.2F, 3.5F, 0.6962F, 0.3F)
            .texOffs(113, 5)
            .addBox(-1.5F, -0.2984F, 6.5F, 3.0F, 0.5967F, 2.45F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 2.7489F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createLancet3() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, 0.0F));
      var2.addOrReplaceChild(
         "wing0",
         CubeListBuilder.create()
            .texOffs(0, 20)
            .addBox(-6.0F, -0.5F, -3.0F, 12.0F, 1.0F, 6.0F)
            .texOffs(36, 20)
            .addBox(-7.7F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F)
            .texOffs(52, 20)
            .addBox(5.7F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "fin0",
         CubeListBuilder.create().texOffs(68, 20).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 8.2F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "wing1",
         CubeListBuilder.create()
            .texOffs(0, 27)
            .addBox(-6.0F, -0.5F, -3.0F, 12.0F, 1.0F, 6.0F)
            .texOffs(36, 27)
            .addBox(-7.7F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F)
            .texOffs(52, 27)
            .addBox(5.7F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, 0.0F, 0.0F, -0.7854F)
      );
      var2.addOrReplaceChild(
         "fin1",
         CubeListBuilder.create().texOffs(68, 27).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 8.2F, 0.0F, 0.0F, -0.7854F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(112, 27).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F).texOffs(0, 0).addBox(-4.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -2.0F, 14.1F)
      );
      var2.addOrReplaceChild(
         "hull8_0",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.8F, -0.3314F, -14.9F, 1.6F, 0.6627F, 0.4F)
            .texOffs(27, 0)
            .addBox(-1.2F, -0.4971F, -14.5F, 2.4F, 0.9941F, 0.5F)
            .texOffs(0, 8)
            .addBox(-1.25F, -0.5178F, 11.375F, 2.5F, 1.0355F, 0.925F)
            .texOffs(27, 8)
            .addBox(-0.95F, -0.3935F, 12.3F, 1.9F, 0.787F, 0.7F)
            .texOffs(72, 3)
            .addBox(-0.6F, -0.2485F, 13.0F, 1.2F, 0.4971F, 0.4F),
         PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull8_1",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.8F, -0.3314F, -14.9F, 1.6F, 0.6627F, 0.4F)
            .texOffs(27, 0)
            .addBox(-1.2F, -0.4971F, -14.5F, 2.4F, 0.9941F, 0.5F)
            .texOffs(0, 8)
            .addBox(-1.25F, -0.5178F, 11.375F, 2.5F, 1.0355F, 0.925F)
            .texOffs(27, 8)
            .addBox(-0.95F, -0.3935F, 12.3F, 1.9F, 0.787F, 0.7F)
            .texOffs(72, 3)
            .addBox(-0.6F, -0.2485F, 13.0F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull8_2",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.8F, -0.3314F, -14.9F, 1.6F, 0.6627F, 0.4F)
            .texOffs(27, 0)
            .addBox(-1.2F, -0.4971F, -14.5F, 2.4F, 0.9941F, 0.5F)
            .texOffs(0, 8)
            .addBox(-1.25F, -0.5178F, 11.375F, 2.5F, 1.0355F, 0.925F)
            .texOffs(27, 8)
            .addBox(-0.95F, -0.3935F, 12.3F, 1.9F, 0.787F, 0.7F)
            .texOffs(72, 3)
            .addBox(-0.6F, -0.2485F, 13.0F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull8_3",
         CubeListBuilder.create()
            .texOffs(20, 0)
            .addBox(-0.8F, -0.3314F, -14.9F, 1.6F, 0.6627F, 0.4F)
            .texOffs(27, 0)
            .addBox(-1.2F, -0.4971F, -14.5F, 2.4F, 0.9941F, 0.5F)
            .texOffs(0, 8)
            .addBox(-1.25F, -0.5178F, 11.375F, 2.5F, 1.0355F, 0.925F)
            .texOffs(27, 8)
            .addBox(-0.95F, -0.3935F, 12.3F, 1.9F, 0.787F, 0.7F)
            .texOffs(72, 3)
            .addBox(-0.6F, -0.2485F, 13.0F, 1.2F, 0.4971F, 0.4F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_0",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "hull16_1",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.3927F)
      );
      var2.addOrReplaceChild(
         "hull16_2",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      var2.addOrReplaceChild(
         "hull16_3",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.1781F)
      );
      var2.addOrReplaceChild(
         "hull16_4",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      var2.addOrReplaceChild(
         "hull16_5",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.9635F)
      );
      var2.addOrReplaceChild(
         "hull16_6",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 2.3562F)
      );
      var2.addOrReplaceChild(
         "hull16_7",
         CubeListBuilder.create()
            .texOffs(35, 0)
            .addBox(-1.5F, -0.2984F, -14.0F, 3.0F, 0.5967F, 0.6F)
            .texOffs(45, 0)
            .addBox(-1.75F, -0.3481F, -13.4F, 3.5F, 0.6962F, 0.7F)
            .texOffs(56, 0)
            .addBox(-1.92F, -0.3819F, -12.7F, 3.84F, 0.7638F, 0.8F)
            .texOffs(68, 0)
            .addBox(-2.0F, -0.3978F, -11.9F, 4.0F, 0.7956F, 0.1625F)
            .texOffs(79, 0)
            .addBox(-2.0F, -0.3978F, -11.7375F, 4.0F, 0.7956F, 3.7375F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, -8.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(109, 0)
            .addBox(-2.0F, -0.3978F, -7.3F, 4.0F, 0.7956F, 3.025F)
            .texOffs(0, 4)
            .addBox(-2.15F, -0.4277F, -4.275F, 4.3F, 0.8553F, 0.475F)
            .texOffs(12, 4)
            .addBox(-2.5F, -0.4973F, -3.8F, 5.0F, 0.9946F, 1.025F)
            .texOffs(27, 4)
            .addBox(-2.15F, -0.4277F, -2.775F, 4.3F, 0.8553F, 0.5F)
            .texOffs(39, 4)
            .addBox(-2.0F, -0.3978F, -2.275F, 4.0F, 0.7956F, 3.275F)
            .texOffs(97, 0)
            .addBox(-2.0F, -0.3978F, 1.0F, 4.0F, 0.7956F, 0.7F)
            .texOffs(56, 4)
            .addBox(-2.0F, -0.3978F, 1.7F, 4.0F, 0.7956F, 2.5625F)
            .texOffs(97, 4)
            .addBox(-1.85F, -0.368F, 4.2625F, 3.7F, 0.736F, 1.2375F)
            .texOffs(109, 6)
            .addBox(-1.65F, -0.3282F, 5.5F, 3.3F, 0.6564F, 1.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.0F, 3.7F, 0.736F, 0.25F)
            .texOffs(82, 7)
            .addBox(-2.0F, -0.3978F, 7.25F, 4.0F, 0.7956F, 0.5F)
            .texOffs(72, 7)
            .addBox(-1.85F, -0.368F, 7.75F, 3.7F, 0.736F, 0.25F)
            .texOffs(93, 8)
            .addBox(-1.5F, -0.2984F, 8.0F, 3.0F, 0.5967F, 3.375F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 2.7489F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createOrlan10() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -5.0F, -11.525F, 4.0F, 4.0F, 13.0F)
            .texOffs(34, 0)
            .addBox(-1.5F, -4.5F, -14.5F, 3.0F, 3.0F, 3.0F)
            .texOffs(46, 0)
            .addBox(-1.0F, -4.0F, -16.25F, 2.0F, 2.0F, 2.0F)
            .texOffs(54, 0)
            .addBox(-1.0F, -4.0F, 1.475F, 2.0F, 2.0F, 10.0F)
            .texOffs(78, 0)
            .addBox(-1.0F, -4.0F, 11.5F, 2.0F, 2.0F, 3.0F)
            .texOffs(0, 17)
            .addBox(0.0F, -5.84F, -5.65F, 16.0F, 1.0F, 6.0F)
            .texOffs(44, 17)
            .addBox(-16.0F, -5.84F, -5.65F, 16.0F, 1.0F, 6.0F)
            .texOffs(88, 17)
            .addBox(16.0F, -5.84F, -5.15F, 6.0F, 1.0F, 5.0F)
            .texOffs(0, 24)
            .addBox(-22.0F, -5.84F, -5.15F, 6.0F, 1.0F, 5.0F)
            .texOffs(22, 24)
            .addBox(2.0F, -5.12F, -4.65F, 3.0F, 1.0F, 4.0F)
            .texOffs(36, 24)
            .addBox(-5.0F, -5.12F, -4.65F, 3.0F, 1.0F, 4.0F)
            .texOffs(50, 24)
            .addBox(7.38F, -4.9F, -3.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(54, 24)
            .addBox(-8.38F, -4.9F, -3.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(58, 24)
            .addBox(0.1F, -3.5F, 9.5F, 7.0F, 1.0F, 4.0F)
            .texOffs(80, 24)
            .addBox(-7.1F, -3.5F, 9.5F, 7.0F, 1.0F, 4.0F)
            .texOffs(102, 24)
            .addBox(7.2F, -3.5F, 9.5F, 1.0F, 1.0F, 4.0F)
            .texOffs(112, 24)
            .addBox(-8.2F, -3.5F, 9.5F, 1.0F, 1.0F, 4.0F)
            .texOffs(0, 30)
            .addBox(-0.5F, -9.4F, 9.0F, 1.0F, 6.0F, 5.0F)
            .texOffs(12, 30)
            .addBox(-0.5F, -9.15F, 9.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(24, 30)
            .addBox(-1.5F, -1.21F, -8.45F, 3.0F, 2.0F, 4.0F)
            .texOffs(38, 30)
            .addBox(-1.0F, 0.46F, -8.375F, 2.0F, 1.0F, 3.0F)
            .texOffs(48, 30)
            .addBox(2.7F, -1.44F, -3.48F, 1.0F, 3.0F, 1.0F)
            .texOffs(52, 30)
            .addBox(-3.7F, -1.44F, -3.48F, 1.0F, 3.0F, 1.0F)
            .texOffs(56, 30)
            .addBox(2.7F, -1.44F, 6.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(60, 30)
            .addBox(-3.7F, -1.44F, 6.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(64, 30)
            .addBox(-5.5F, -0.5F, 0.0F, 11.0F, 1.0F, 1.0F)
            .texOffs(88, 30)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(98, 30)
            .addBox(-0.5F, -3.5F, 0.0F, 1.0F, 7.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -3.0F, -16.5F, 0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createOrlan30() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.5F, -6.5F, -15.1F, 5.0F, 5.0F, 17.0F)
            .texOffs(44, 0)
            .addBox(-1.5F, -6.0F, -18.0F, 3.0F, 4.0F, 3.0F)
            .texOffs(56, 0)
            .addBox(-1.0F, -5.0F, -19.75F, 2.0F, 2.0F, 2.0F)
            .texOffs(64, 0)
            .addBox(-1.5F, -5.5F, 1.9F, 3.0F, 3.0F, 13.0F)
            .texOffs(96, 0)
            .addBox(-1.0F, -5.0F, 15.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(0, 22)
            .addBox(0.0F, -7.49F, -7.175F, 21.0F, 1.0F, 8.0F)
            .texOffs(58, 22)
            .addBox(-21.0F, -7.49F, -7.175F, 21.0F, 1.0F, 8.0F)
            .texOffs(0, 31)
            .addBox(21.0F, -7.49F, -6.675F, 6.0F, 1.0F, 7.0F)
            .texOffs(26, 31)
            .addBox(-27.0F, -7.49F, -6.675F, 6.0F, 1.0F, 7.0F)
            .texOffs(52, 31)
            .addBox(2.0F, -6.57F, -6.175F, 3.0F, 1.0F, 6.0F)
            .texOffs(70, 31)
            .addBox(-5.0F, -6.57F, -6.175F, 3.0F, 1.0F, 6.0F)
            .texOffs(88, 31)
            .addBox(9.08F, -6.15F, -4.7F, 1.0F, 2.0F, 1.0F)
            .texOffs(92, 31)
            .addBox(-10.08F, -6.15F, -4.7F, 1.0F, 2.0F, 1.0F)
            .texOffs(96, 31)
            .addBox(0.1F, -4.5F, 13.0F, 9.0F, 1.0F, 4.0F)
            .texOffs(0, 39)
            .addBox(-9.1F, -4.5F, 13.0F, 9.0F, 1.0F, 4.0F)
            .texOffs(26, 39)
            .addBox(9.2F, -4.5F, 13.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(36, 39)
            .addBox(-10.2F, -4.5F, 13.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(46, 39)
            .addBox(-0.5F, -12.275F, 12.5F, 1.0F, 8.0F, 5.0F)
            .texOffs(58, 39)
            .addBox(-0.5F, -12.025F, 12.5F, 1.0F, 3.0F, 5.0F)
            .texOffs(70, 39)
            .addBox(-2.0F, -1.935F, -10.925F, 4.0F, 3.0F, 6.0F)
            .texOffs(90, 39)
            .addBox(-1.5F, 0.56F, -10.5375F, 3.0F, 1.0F, 4.0F)
            .texOffs(104, 39)
            .addBox(2.7F, -1.715F, -4.32F, 1.0F, 2.0F, 1.0F)
            .texOffs(108, 39)
            .addBox(-3.7F, -1.715F, -4.32F, 1.0F, 2.0F, 1.0F)
            .texOffs(112, 39)
            .addBox(2.7F, -1.715F, 10.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(116, 39)
            .addBox(-3.7F, -1.715F, 10.0F, 1.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(0, 52)
            .addBox(-6.5F, -0.5F, 0.0F, 13.0F, 1.0F, 1.0F)
            .texOffs(28, 52)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(38, 52)
            .addBox(-0.5F, -4.0F, 0.0F, 1.0F, 8.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -4.0F, -20.0F, 0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createFuria() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.5F, -4.5F, -9.0F, 9.0F, 3.0F, 17.0F)
            .texOffs(52, 0)
            .addBox(-3.5F, -4.5F, -11.9F, 7.0F, 3.0F, 3.0F)
            .texOffs(72, 0)
            .addBox(-2.0F, -4.5F, -14.65F, 4.0F, 3.0F, 3.0F)
            .texOffs(86, 0)
            .addBox(-1.5F, -4.0F, -15.4F, 3.0F, 2.0F, 1.0F)
            .texOffs(94, 0)
            .addBox(-2.5F, -5.55F, -8.0F, 5.0F, 1.0F, 12.0F)
            .texOffs(0, 20)
            .addBox(-1.5F, -6.25F, -6.0F, 3.0F, 1.0F, 7.0F)
            .texOffs(20, 20)
            .addBox(-2.0F, -1.5F, -14.25F, 4.0F, 2.0F, 4.0F)
            .texOffs(36, 20)
            .addBox(-1.0F, -1.6F, -14.9F, 2.0F, 2.0F, 1.0F)
            .texOffs(42, 20)
            .addBox(-2.5F, -2.25F, -3.0F, 5.0F, 1.0F, 10.0F)
            .texOffs(72, 20)
            .addBox(-2.0F, -4.5F, 8.0F, 4.0F, 3.0F, 2.0F)
            .texOffs(84, 20)
            .addBox(7.4F, -7.45F, 3.0F, 1.0F, 3.0F, 7.0F)
            .texOffs(100, 20)
            .addBox(7.4F, -11.25F, 4.55F, 1.0F, 4.0F, 5.0F)
            .texOffs(112, 20)
            .addBox(7.4F, -11.9F, 5.6F, 1.0F, 1.0F, 4.0F)
            .texOffs(0, 31)
            .addBox(-8.4F, -7.45F, 3.0F, 1.0F, 3.0F, 7.0F)
            .texOffs(16, 31)
            .addBox(-8.4F, -11.25F, 4.55F, 1.0F, 4.0F, 5.0F)
            .texOffs(28, 31)
            .addBox(-8.4F, -11.9F, 5.6F, 1.0F, 1.0F, 4.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w0_1",
         CubeListBuilder.create().texOffs(38, 31).addBox(0.0F, -1.0F, 0.0F, 6.0F, 2.0F, 14.0F),
         PartPose.offsetAndRotation(4.3F, -3.0F, -7.0F, 0.0F, -0.14F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w1_1",
         CubeListBuilder.create().texOffs(78, 31).addBox(0.0F, -1.0F, 0.0F, 6.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(10.241296F, -3.0F, -6.162741F, 0.0F, -0.34F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w2_1",
         CubeListBuilder.create().texOffs(0, 47).addBox(0.0F, -0.5F, 0.0F, 6.0F, 1.0F, 10.0F),
         PartPose.offsetAndRotation(15.897824F, -3.0F, -4.161819F, 0.0F, -0.54F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w3_1",
         CubeListBuilder.create().texOffs(32, 47).addBox(0.0F, -0.5F, 0.0F, 5.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(21.044077F, -3.0F, -1.0770028F, 0.0F, -0.74F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w4_1",
         CubeListBuilder.create().texOffs(58, 47).addBox(0.0F, -0.5F, 0.0F, 4.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(24.73642F, -3.0F, 2.2944367F, 0.0F, -0.95F, 0.0F)
      );
      var2.addOrReplaceChild("fin1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var2.addOrReplaceChild(
         "w0_-1",
         CubeListBuilder.create().texOffs(76, 47).addBox(-6.0F, -1.0F, 0.0F, 6.0F, 2.0F, 14.0F),
         PartPose.offsetAndRotation(-4.3F, -3.0F, -7.0F, 0.0F, 0.14F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w1_-1",
         CubeListBuilder.create().texOffs(0, 63).addBox(-6.0F, -1.0F, 0.0F, 6.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(-10.241296F, -3.0F, -6.162741F, 0.0F, 0.34F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w2_-1",
         CubeListBuilder.create().texOffs(36, 63).addBox(-6.0F, -0.5F, 0.0F, 6.0F, 1.0F, 10.0F),
         PartPose.offsetAndRotation(-15.897824F, -3.0F, -4.161819F, 0.0F, 0.54F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w3_-1",
         CubeListBuilder.create().texOffs(68, 63).addBox(-5.0F, -0.5F, 0.0F, 5.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(-21.044077F, -3.0F, -1.0770028F, 0.0F, 0.74F, 0.0F)
      );
      var2.addOrReplaceChild(
         "w4_-1",
         CubeListBuilder.create().texOffs(94, 63).addBox(-4.0F, -0.5F, 0.0F, 4.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-24.73642F, -3.0F, 2.2944367F, 0.0F, 0.95F, 0.0F)
      );
      var2.addOrReplaceChild("fin-1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(0, 77)
            .addBox(-6.0F, -0.5F, 0.0F, 12.0F, 1.0F, 1.0F)
            .texOffs(26, 77)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(36, 77)
            .addBox(-0.5F, -3.5F, 0.0F, 1.0F, 7.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 10.8F, 0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createShahed129() {
      return Shahed129Model.create();
   }
}
