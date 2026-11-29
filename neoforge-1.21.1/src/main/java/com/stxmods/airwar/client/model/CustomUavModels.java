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

public class CustomUavModels {
   public static LayerDefinition createEleron3() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(0.0F, -0.73846155F, -7.4615383F, 1.5384616F, 1.2769231F, 15.7384615F)
            .texOffs(108, 0)
            .addBox(1.5384616F, -0.7153846F, -6.3846154F, 1.5384616F, 1.2307693F, 14.815385F)
            .texOffs(176, 0)
            .addBox(3.0769231F, -0.6923077F, -5.3076925F, 1.5384616F, 1.1846154F, 13.892307F)
            .texOffs(0, 19)
            .addBox(4.6153846F, -0.66923076F, -4.230769F, 1.5384616F, 1.1384616F, 12.969231F)
            .texOffs(62, 19)
            .addBox(6.1538463F, -0.64615387F, -3.1538463F, 1.5384616F, 1.0923077F, 12.046154F)
            .texOffs(120, 19)
            .addBox(7.6923075F, -0.6230769F, -2.0769231F, 1.5384616F, 1.0461539F, 11.123077F)
            .texOffs(174, 19)
            .addBox(9.230769F, -0.6F, -1.0F, 1.5384616F, 1.0F, 10.2F)
            .texOffs(224, 19)
            .addBox(10.769231F, -0.5F, 0.07692308F, 1.5384616F, 0.95384616F, 9.276923F)
            .texOffs(28, 35)
            .addBox(12.307693F, -0.4F, 1.1538461F, 1.5384616F, 0.9076923F, 8.353847F)
            .texOffs(132, 35)
            .addBox(13.846154F, -0.3F, 2.2307692F, 1.5384616F, 0.86153847F, 7.4307694F)
            .texOffs(170, 35)
            .addBox(15.384615F, -0.2F, 3.3076923F, 1.5384616F, 0.8153846F, 6.5076923F)
            .texOffs(206, 35)
            .addBox(16.923077F, -0.1F, 4.3846154F, 1.5384616F, 0.7692308F, 5.584615F)
            .texOffs(18, 47)
            .addBox(18.461538F, 1.6653345E-16F, 5.4615383F, 1.5384616F, 0.72307694F, 4.6615386F)
            .texOffs(36, 0)
            .addBox(-1.5384616F, -0.73846155F, -7.4615383F, 1.5384616F, 1.2769231F, 15.7384615F)
            .texOffs(142, 0)
            .addBox(-3.0769231F, -0.7153846F, -6.3846154F, 1.5384616F, 1.2307693F, 14.815385F)
            .texOffs(208, 0)
            .addBox(-4.6153846F, -0.6923077F, -5.3076925F, 1.5384616F, 1.1846154F, 13.892307F)
            .texOffs(31, 19)
            .addBox(-6.1538463F, -0.66923076F, -4.230769F, 1.5384616F, 1.1384616F, 12.969231F)
            .texOffs(91, 19)
            .addBox(-7.6923075F, -0.64615387F, -3.1538463F, 1.5384616F, 1.0923077F, 12.046154F)
            .texOffs(147, 19)
            .addBox(-9.230769F, -0.6230769F, -2.0769231F, 1.5384616F, 1.0461539F, 11.123077F)
            .texOffs(199, 19)
            .addBox(-10.769231F, -0.6F, -1.0F, 1.5384616F, 1.0F, 10.2F)
            .texOffs(0, 35)
            .addBox(-12.307693F, -0.5F, 0.07692308F, 1.5384616F, 0.95384616F, 9.276923F)
            .texOffs(49, 35)
            .addBox(-13.846154F, -0.4F, 1.1538461F, 1.5384616F, 0.9076923F, 8.353847F)
            .texOffs(151, 35)
            .addBox(-15.384615F, -0.3F, 2.2307692F, 1.5384616F, 0.86153847F, 7.4307694F)
            .texOffs(188, 35)
            .addBox(-16.923077F, -0.2F, 3.3076923F, 1.5384616F, 0.8153846F, 6.5076923F)
            .texOffs(222, 35)
            .addBox(-18.461538F, -0.1F, 4.3846154F, 1.5384616F, 0.7692308F, 5.584615F)
            .texOffs(32, 47)
            .addBox(-20.0F, 1.6653345E-16F, 5.4615383F, 1.5384616F, 0.72307694F, 4.6615386F)
            .texOffs(238, 35)
            .addBox(-2.2F, -2.0F, -11.0F, 4.4F, 4.0F, 2.8F)
            .texOffs(72, 0)
            .addBox(-2.5F, -3.4F, -8.2F, 5.0F, 4.9F, 12.4F)
            .texOffs(112, 35)
            .addBox(-1.9F, -2.8F, 4.2F, 3.8F, 3.9F, 5.4F)
            .texOffs(46, 47)
            .addBox(-1.1F, -1.9F, 9.6F, 2.2F, 2.2F, 1.6F)
            .texOffs(70, 35)
            .addBox(8.0F, 0.5F, -0.5F, 2.2F, 2.0F, 7.5F)
            .texOffs(0, 47)
            .addBox(8.9F, -3.6F, 2.0F, 0.6F, 3.2F, 3.4F)
            .texOffs(91, 35)
            .addBox(-10.2F, 0.5F, -0.5F, 2.2F, 2.0F, 7.5F)
            .texOffs(9, 47)
            .addBox(-9.5F, -3.6F, 2.0F, 0.6F, 3.2F, 3.4F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(64, 47)
            .addBox(-5.0F, -0.65F, -0.3F, 10.0F, 1.3F, 0.5F)
            .texOffs(23, 35)
            .addBox(-0.65F, -5.0F, -0.2F, 1.3F, 10.0F, 0.5F)
            .texOffs(55, 47)
            .addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -0.8F, 11.9F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createGranat4() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 57)
            .addBox(-1.0F, -4.2F, -15.6F, 2.0F, 2.6F, 1.6F)
            .texOffs(156, 47)
            .addBox(-2.0F, -5.2F, -14.2F, 4.0F, 4.8F, 3.2F)
            .texOffs(154, 0)
            .addBox(-2.8F, -6.3F, -11.2F, 5.6F, 6.6F, 5.2F)
            .texOffs(94, 0)
            .addBox(-3.1F, -6.7F, -6.0F, 6.2F, 7.1F, 8.0F)
            .texOffs(124, 0)
            .addBox(-2.4F, -5.8F, 2.0F, 4.8F, 5.8F, 7.0F)
            .texOffs(172, 47)
            .addBox(-1.5F, -4.6F, 9.0F, 3.0F, 3.6F, 4.0F)
            .texOffs(187, 47)
            .addBox(-1.6F, 0.2F, -10.5F, 3.2F, 3.0F, 3.4F)
            .texOffs(205, 0)
            .addBox(2.8F, -6.328753F, -4.7521176F, 1.482353F, 1.457506F, 9.060894F)
            .texOffs(0, 24)
            .addBox(4.282353F, -6.319859F, -4.648353F, 1.482353F, 1.4397177F, 8.877083F)
            .texOffs(22, 24)
            .addBox(5.7647057F, -6.3109646F, -4.544588F, 1.482353F, 1.4219294F, 8.693271F)
            .texOffs(88, 24)
            .addBox(7.247059F, -6.3020706F, -4.4408236F, 1.482353F, 1.4041412F, 8.509459F)
            .texOffs(109, 24)
            .addBox(8.729412F, -6.2931767F, -4.337059F, 1.482353F, 1.3863529F, 8.325647F)
            .texOffs(130, 24)
            .addBox(10.211764F, -6.284282F, -4.233294F, 1.482353F, 1.3685647F, 8.141835F)
            .texOffs(214, 24)
            .addBox(11.694118F, -6.2753882F, -4.1295295F, 1.482353F, 1.3507764F, 7.9580235F)
            .texOffs(234, 24)
            .addBox(13.176471F, -6.2664943F, -4.025765F, 1.482353F, 1.3329883F, 7.774212F)
            .texOffs(72, 36)
            .addBox(14.658824F, -6.2576F, -3.922F, 1.482353F, 1.3152F, 7.5904F)
            .texOffs(112, 36)
            .addBox(16.141176F, -6.248706F, -3.8182354F, 1.482353F, 1.2974118F, 7.406588F)
            .texOffs(131, 36)
            .addBox(17.62353F, -6.239812F, -3.7144706F, 1.482353F, 1.2796235F, 7.2227764F)
            .texOffs(150, 36)
            .addBox(19.105883F, -6.2309175F, -3.6107059F, 1.482353F, 1.2618353F, 7.0389647F)
            .texOffs(226, 36)
            .addBox(20.588236F, -6.2220235F, -3.506941F, 1.482353F, 1.244047F, 6.855153F)
            .texOffs(18, 47)
            .addBox(22.07059F, -6.2131295F, -3.4031765F, 1.482353F, 1.2262589F, 6.671341F)
            .texOffs(54, 47)
            .addBox(23.55294F, -6.204235F, -3.2994118F, 1.482353F, 1.2084706F, 6.4875293F)
            .texOffs(71, 47)
            .addBox(25.035294F, -6.195341F, -3.195647F, 1.482353F, 1.1906824F, 6.3037176F)
            .texOffs(88, 47)
            .addBox(26.517647F, -6.186447F, -3.0918825F, 1.482353F, 1.1728941F, 6.119906F)
            .texOffs(228, 0)
            .addBox(-4.282353F, -6.328753F, -4.7521176F, 1.482353F, 1.457506F, 9.060894F)
            .texOffs(44, 24)
            .addBox(-5.7647057F, -6.319859F, -4.648353F, 1.482353F, 1.4397177F, 8.877083F)
            .texOffs(66, 24)
            .addBox(-7.247059F, -6.3109646F, -4.544588F, 1.482353F, 1.4219294F, 8.693271F)
            .texOffs(151, 24)
            .addBox(-8.729412F, -6.3020706F, -4.4408236F, 1.482353F, 1.4041412F, 8.509459F)
            .texOffs(172, 24)
            .addBox(-10.211764F, -6.2931767F, -4.337059F, 1.482353F, 1.3863529F, 8.325647F)
            .texOffs(193, 24)
            .addBox(-11.694118F, -6.284282F, -4.233294F, 1.482353F, 1.3685647F, 8.141835F)
            .texOffs(0, 36)
            .addBox(-13.176471F, -6.2753882F, -4.1295295F, 1.482353F, 1.3507764F, 7.9580235F)
            .texOffs(20, 36)
            .addBox(-14.658824F, -6.2664943F, -4.025765F, 1.482353F, 1.3329883F, 7.774212F)
            .texOffs(92, 36)
            .addBox(-16.141176F, -6.2576F, -3.922F, 1.482353F, 1.3152F, 7.5904F)
            .texOffs(169, 36)
            .addBox(-17.62353F, -6.248706F, -3.8182354F, 1.482353F, 1.2974118F, 7.406588F)
            .texOffs(188, 36)
            .addBox(-19.105883F, -6.239812F, -3.7144706F, 1.482353F, 1.2796235F, 7.2227764F)
            .texOffs(207, 36)
            .addBox(-20.588236F, -6.2309175F, -3.6107059F, 1.482353F, 1.2618353F, 7.0389647F)
            .texOffs(0, 47)
            .addBox(-22.07059F, -6.2220235F, -3.506941F, 1.482353F, 1.244047F, 6.855153F)
            .texOffs(36, 47)
            .addBox(-23.55294F, -6.2131295F, -3.4031765F, 1.482353F, 1.2262589F, 6.671341F)
            .texOffs(105, 47)
            .addBox(-25.035294F, -6.204235F, -3.2994118F, 1.482353F, 1.2084706F, 6.4875293F)
            .texOffs(122, 47)
            .addBox(-26.517647F, -6.195341F, -3.195647F, 1.482353F, 1.1906824F, 6.3037176F)
            .texOffs(139, 47)
            .addBox(-28.0F, -6.186447F, -3.0918825F, 1.482353F, 1.1728941F, 6.119906F)
            .texOffs(0, 0)
            .addBox(-0.8F, 4.2F, 3.0F, 1.6F, 1.6F, 21.0F)
            .texOffs(0, 100)
            .addBox(-0.6F, -0.2F, 3.0F, 1.2F, 4.6F, 2.4F)
            .texOffs(12, 100)
            .addBox(-0.6F, -0.2F, 7.5F, 1.2F, 4.6F, 1.5F)
            .texOffs(177, 0)
            .addBox(9.1F, -0.2F, 19.0F, 0.8F, 6.0F, 5.6F)
            .texOffs(191, 0)
            .addBox(-9.9F, -0.2F, 19.0F, 0.8F, 6.0F, 5.6F)
            .texOffs(202, 47)
            .addBox(-9.5F, 4.6F, 19.4F, 19.0F, 0.8F, 4.4F),
         PartPose.offset(0.0F, -6.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(18, 57)
            .addBox(-6.2F, -0.65F, -0.3F, 12.4F, 1.3F, 0.5F)
            .texOffs(149, 0)
            .addBox(-0.65F, -6.2F, -0.2F, 1.3F, 12.4F, 0.5F)
            .texOffs(9, 57)
            .addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -2.8F, 14.4F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createKubBla() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(0.0F, -0.628F, -9.56F, 1.4666667F, 1.2853333F, 19.56F)
            .texOffs(88, 0)
            .addBox(1.4666667F, -0.584F, -8.68F, 1.4666667F, 1.256F, 18.68F)
            .texOffs(172, 0)
            .addBox(2.9333334F, -0.54F, -7.8F, 1.4666667F, 1.2266667F, 17.8F)
            .texOffs(0, 22)
            .addBox(4.4F, -0.496F, -6.92F, 1.4666667F, 1.1973333F, 16.92F)
            .texOffs(116, 22)
            .addBox(5.866667F, -0.452F, -6.04F, 1.4666667F, 1.168F, 16.04F)
            .texOffs(190, 22)
            .addBox(7.3333335F, -0.408F, -5.16F, 1.4666667F, 1.1386666F, 15.16F)
            .texOffs(35, 42)
            .addBox(8.8F, -0.364F, -4.28F, 1.4666667F, 1.1093333F, 14.28F)
            .texOffs(101, 42)
            .addBox(10.266666F, -0.32F, -3.4F, 1.4666667F, 1.08F, 13.4F)
            .texOffs(163, 42)
            .addBox(11.733334F, -0.276F, -2.52F, 1.4666667F, 1.0506667F, 12.52F)
            .texOffs(221, 42)
            .addBox(13.2F, -0.232F, -1.64F, 1.4666667F, 1.0213333F, 11.64F)
            .texOffs(55, 60)
            .addBox(14.666667F, -0.188F, -0.76F, 1.4666667F, 0.992F, 10.76F)
            .texOffs(137, 60)
            .addBox(16.133333F, -0.144F, 0.12F, 1.4666667F, 0.9626667F, 9.88F)
            .texOffs(0, 74)
            .addBox(17.6F, -0.1F, 1.0F, 1.4666667F, 0.93333334F, 9.0F)
            .texOffs(44, 74)
            .addBox(19.066668F, -0.056F, 1.88F, 1.4666667F, 0.904F, 8.12F)
            .texOffs(86, 74)
            .addBox(20.533333F, -0.012F, 2.76F, 1.4666667F, 0.8746667F, 7.24F)
            .texOffs(44, 0)
            .addBox(-1.4666667F, -0.628F, -9.56F, 1.4666667F, 1.2853333F, 19.56F)
            .texOffs(130, 0)
            .addBox(-2.9333334F, -0.584F, -8.68F, 1.4666667F, 1.256F, 18.68F)
            .texOffs(212, 0)
            .addBox(-4.4F, -0.54F, -7.8F, 1.4666667F, 1.2266667F, 17.8F)
            .texOffs(38, 22)
            .addBox(-5.866667F, -0.496F, -6.92F, 1.4666667F, 1.1973333F, 16.92F)
            .texOffs(153, 22)
            .addBox(-7.3333335F, -0.452F, -6.04F, 1.4666667F, 1.168F, 16.04F)
            .texOffs(0, 42)
            .addBox(-8.8F, -0.408F, -5.16F, 1.4666667F, 1.1386666F, 15.16F)
            .texOffs(68, 42)
            .addBox(-10.266666F, -0.364F, -4.28F, 1.4666667F, 1.1093333F, 14.28F)
            .texOffs(132, 42)
            .addBox(-11.733334F, -0.32F, -3.4F, 1.4666667F, 1.08F, 13.4F)
            .texOffs(192, 42)
            .addBox(-13.2F, -0.276F, -2.52F, 1.4666667F, 1.0506667F, 12.52F)
            .texOffs(0, 60)
            .addBox(-14.666667F, -0.232F, -1.64F, 1.4666667F, 1.0213333F, 11.64F)
            .texOffs(81, 60)
            .addBox(-16.133333F, -0.188F, -0.76F, 1.4666667F, 0.992F, 10.76F)
            .texOffs(161, 60)
            .addBox(-17.6F, -0.144F, 0.12F, 1.4666667F, 0.9626667F, 9.88F)
            .texOffs(22, 74)
            .addBox(-19.066668F, -0.1F, 1.0F, 1.4666667F, 0.93333334F, 9.0F)
            .texOffs(65, 74)
            .addBox(-20.533333F, -0.056F, 1.88F, 1.4666667F, 0.904F, 8.12F)
            .texOffs(105, 74)
            .addBox(-22.0F, -0.012F, 2.76F, 1.4666667F, 0.8746667F, 7.24F)
            .texOffs(124, 74)
            .addBox(-2.0F, -3.3F, -13.2F, 4.0F, 4.3F, 3.2F)
            .texOffs(185, 60)
            .addBox(-3.2F, -4.7F, -10.2F, 6.4F, 6.0F, 4.4F)
            .texOffs(76, 22)
            .addBox(-3.6F, -5.0F, -5.8F, 7.2F, 6.0F, 12.0F)
            .texOffs(213, 60)
            .addBox(-2.8F, -4.4F, 6.2F, 5.6F, 5.0F, 5.0F)
            .texOffs(28, 60)
            .addBox(-1.4F, -5.9F, -1.5F, 2.8F, 1.2F, 10.0F)
            .texOffs(162, 74)
            .addBox(-1.3F, -3.6F, 11.2F, 2.6F, 3.0F, 1.6F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "winglet_a0",
         CubeListBuilder.create().texOffs(107, 60).addBox(-0.35F, -5.5F, -0.5F, 0.7F, 5.5F, 6.0F),
         PartPose.offsetAndRotation(21.4F, 0.4F, 3.0F, 0.0F, 0.0F, 0.28F)
      );
      var2.addOrReplaceChild(
         "winglet_b0",
         CubeListBuilder.create().texOffs(140, 74).addBox(-0.35F, -3.8F, 0.8F, 0.7F, 3.8F, 4.2F),
         PartPose.offsetAndRotation(22.8F, -4.8F, 3.0F, 0.0F, 0.0F, 0.28F)
      );
      var2.addOrReplaceChild(
         "winglet_a1",
         CubeListBuilder.create().texOffs(122, 60).addBox(-0.35F, -5.5F, -0.5F, 0.7F, 5.5F, 6.0F),
         PartPose.offsetAndRotation(-21.4F, 0.4F, 3.0F, 0.0F, 0.0F, -0.28F)
      );
      var2.addOrReplaceChild(
         "winglet_b1",
         CubeListBuilder.create().texOffs(151, 74).addBox(-0.35F, -3.8F, 0.8F, 0.7F, 3.8F, 4.2F),
         PartPose.offsetAndRotation(-22.8F, -4.8F, 3.0F, 0.0F, 0.0F, -0.28F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(181, 74)
            .addBox(-4.8F, -0.65F, -0.3F, 9.6F, 1.3F, 0.5F)
            .texOffs(208, 60)
            .addBox(-0.65F, -4.8F, -0.2F, 1.3F, 9.6F, 0.5F)
            .texOffs(172, 74)
            .addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -2.0F, 13.1F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createLeleka100() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(13, 36)
            .addBox(-1.3F, -3.3F, -13.0F, 2.6F, 3.4F, 2.6F)
            .texOffs(192, 19)
            .addBox(-1.7F, -3.9F, -10.4F, 3.4F, 4.0F, 3.2F)
            .texOffs(0, 0)
            .addBox(-1.9F, -4.2F, -7.2F, 3.8F, 4.4F, 13.0F)
            .texOffs(86, 0)
            .addBox(-1.4F, -3.6F, 5.8F, 2.8F, 3.2F, 6.0F)
            .texOffs(35, 0)
            .addBox(-0.9F, -3.0F, 11.8F, 1.8F, 2.2F, 11.0F)
            .texOffs(0, 36)
            .addBox(-1.3F, 0.0F, -11.5F, 2.6F, 2.5F, 3.2F)
            .texOffs(36, 36)
            .addBox(-0.6F, -3.0F, 20.0F, 1.2F, 2.2F, 2.4F)
            .texOffs(25, 36)
            .addBox(-1.0F, -3.1F, 21.0F, 2.0F, 2.2F, 3.0F)
            .texOffs(110, 0)
            .addBox(1.8F, -4.2864165F, -5.672917F, 1.4833333F, 0.9695F, 7.122083F)
            .texOffs(148, 0)
            .addBox(3.2833333F, -4.33685F, -5.59875F, 1.4833333F, 0.9517F, 7.01825F)
            .texOffs(186, 0)
            .addBox(4.766667F, -4.3872833F, -5.5245833F, 1.4833333F, 0.9339F, 6.914417F)
            .texOffs(204, 0)
            .addBox(6.25F, -4.4377165F, -5.4504166F, 1.4833333F, 0.9161F, 6.810583F)
            .texOffs(222, 0)
            .addBox(7.733333F, -4.48815F, -5.37625F, 1.4833333F, 0.8983F, 6.70675F)
            .texOffs(0, 19)
            .addBox(9.216666F, -4.5385833F, -5.3020835F, 1.4833333F, 0.8805F, 6.6029167F)
            .texOffs(90, 19)
            .addBox(10.7F, -4.5890164F, -5.2279167F, 1.4833333F, 0.8627F, 6.4990835F)
            .texOffs(107, 19)
            .addBox(12.183333F, -4.63945F, -5.15375F, 1.4833333F, 0.8449F, 6.39525F)
            .texOffs(124, 19)
            .addBox(13.666667F, -4.689883F, -5.079583F, 1.4833333F, 0.8271F, 6.2914166F)
            .texOffs(207, 19)
            .addBox(15.15F, -4.740317F, -5.005417F, 1.4833333F, 0.8093F, 6.1875834F)
            .texOffs(224, 19)
            .addBox(16.633333F, -4.79075F, -4.93125F, 1.4833333F, 0.7915F, 6.08375F)
            .texOffs(34, 28)
            .addBox(18.116667F, -4.841183F, -4.8570833F, 1.4833333F, 0.7737F, 5.9799166F)
            .texOffs(50, 28)
            .addBox(19.6F, -4.891617F, -4.7829165F, 1.4833333F, 0.7559F, 5.8760834F)
            .texOffs(66, 28)
            .addBox(21.083334F, -4.94205F, -4.70875F, 1.4833333F, 0.7381F, 5.77225F)
            .texOffs(82, 28)
            .addBox(22.566668F, -4.992483F, -4.6345835F, 1.4833333F, 0.7203F, 5.6684165F)
            .texOffs(98, 28)
            .addBox(24.05F, -5.042917F, -4.5604167F, 1.4833333F, 0.7025F, 5.5645833F)
            .texOffs(194, 28)
            .addBox(25.533333F, -5.09335F, -4.48625F, 1.4833333F, 0.6847F, 5.46075F)
            .texOffs(209, 28)
            .addBox(27.016666F, -5.1437836F, -4.412083F, 1.4833333F, 0.6669F, 5.356917F)
            .texOffs(129, 0)
            .addBox(-3.2833333F, -4.2864165F, -5.672917F, 1.4833333F, 0.9695F, 7.122083F)
            .texOffs(167, 0)
            .addBox(-4.766667F, -4.33685F, -5.59875F, 1.4833333F, 0.9517F, 7.01825F)
            .texOffs(18, 19)
            .addBox(-6.25F, -4.3872833F, -5.5245833F, 1.4833333F, 0.9339F, 6.914417F)
            .texOffs(36, 19)
            .addBox(-7.733333F, -4.4377165F, -5.4504166F, 1.4833333F, 0.9161F, 6.810583F)
            .texOffs(54, 19)
            .addBox(-9.216666F, -4.48815F, -5.37625F, 1.4833333F, 0.8983F, 6.70675F)
            .texOffs(72, 19)
            .addBox(-10.7F, -4.5385833F, -5.3020835F, 1.4833333F, 0.8805F, 6.6029167F)
            .texOffs(141, 19)
            .addBox(-12.183333F, -4.5890164F, -5.2279167F, 1.4833333F, 0.8627F, 6.4990835F)
            .texOffs(158, 19)
            .addBox(-13.666667F, -4.63945F, -5.15375F, 1.4833333F, 0.8449F, 6.39525F)
            .texOffs(175, 19)
            .addBox(-15.15F, -4.689883F, -5.079583F, 1.4833333F, 0.8271F, 6.2914166F)
            .texOffs(0, 28)
            .addBox(-16.633333F, -4.740317F, -5.005417F, 1.4833333F, 0.8093F, 6.1875834F)
            .texOffs(17, 28)
            .addBox(-18.116667F, -4.79075F, -4.93125F, 1.4833333F, 0.7915F, 6.08375F)
            .texOffs(114, 28)
            .addBox(-19.6F, -4.841183F, -4.8570833F, 1.4833333F, 0.7737F, 5.9799166F)
            .texOffs(130, 28)
            .addBox(-21.083334F, -4.891617F, -4.7829165F, 1.4833333F, 0.7559F, 5.8760834F)
            .texOffs(146, 28)
            .addBox(-22.566668F, -4.94205F, -4.70875F, 1.4833333F, 0.7381F, 5.77225F)
            .texOffs(162, 28)
            .addBox(-24.05F, -4.992483F, -4.6345835F, 1.4833333F, 0.7203F, 5.6684165F)
            .texOffs(178, 28)
            .addBox(-25.533333F, -5.042917F, -4.5604167F, 1.4833333F, 0.7025F, 5.5645833F)
            .texOffs(224, 28)
            .addBox(-27.016666F, -5.09335F, -4.48625F, 1.4833333F, 0.6847F, 5.46075F)
            .texOffs(239, 28)
            .addBox(-28.5F, -5.1437836F, -4.412083F, 1.4833333F, 0.6669F, 5.356917F)
            .texOffs(45, 36)
            .addBox(27.8F, -9.0F, -1.5F, 0.5F, 5.0F, 0.5F)
            .texOffs(48, 36)
            .addBox(-28.3F, -9.0F, -1.5F, 0.5F, 5.0F, 0.5F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "vtail0",
         CubeListBuilder.create().texOffs(62, 0).addBox(-0.3F, -7.4F, -4.4F, 0.6F, 7.4F, 4.8F),
         PartPose.offsetAndRotation(0.0F, -2.4F, 20.6F, 0.0F, 0.0F, 0.72F)
      );
      var2.addOrReplaceChild(
         "vtail1",
         CubeListBuilder.create().texOffs(74, 0).addBox(-0.3F, -7.4F, -4.4F, 0.6F, 7.4F, 4.8F),
         PartPose.offsetAndRotation(0.0F, -2.4F, 20.6F, 0.0F, 0.0F, -0.72F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(60, 36)
            .addBox(-4.5F, -0.65F, -0.3F, 9.0F, 1.3F, 0.5F)
            .texOffs(105, 0)
            .addBox(-0.65F, -4.5F, -0.2F, 1.3F, 9.0F, 0.5F)
            .texOffs(51, 36)
            .addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -2.0F, 24.9F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createShark() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.7F, -6.1F, -15.5F, 5.4F, 6.4F, 12.5F)
            .texOffs(37, 0)
            .addBox(-2.9F, -6.5F, -3.0F, 5.8F, 6.7F, 9.0F)
            .texOffs(68, 0)
            .addBox(-2.1F, -5.3F, 6.0F, 4.2F, 4.5F, 7.2F)
            .texOffs(92, 0)
            .addBox(-1.1F, -3.9F, 13.2F, 2.2F, 2.2F, 8.0F)
            .texOffs(168, 31)
            .addBox(-1.7F, 0.3F, -12.4F, 3.4F, 3.4F, 3.4F)
            .texOffs(183, 31)
            .addBox(-0.8F, -7.4F, -5.5F, 1.6F, 1.2F, 5.0F)
            .texOffs(119, 0)
            .addBox(2.4F, -3.7786374F, -5.401875F, 1.475F, 1.243525F, 8.529375F)
            .texOffs(163, 0)
            .addBox(3.875F, -3.8391125F, -4.885625F, 1.475F, 1.216975F, 8.308125F)
            .texOffs(184, 0)
            .addBox(5.35F, -3.8995874F, -4.369375F, 1.475F, 1.190425F, 8.086875F)
            .texOffs(0, 20)
            .addBox(6.825F, -3.9600625F, -3.853125F, 1.475F, 1.163875F, 7.865625F)
            .texOffs(66, 20)
            .addBox(8.3F, -4.0205374F, -3.336875F, 1.475F, 1.137325F, 7.644375F)
            .texOffs(106, 20)
            .addBox(9.775F, -4.0810127F, -2.820625F, 1.475F, 1.110775F, 7.423125F)
            .texOffs(125, 20)
            .addBox(11.25F, -4.1414876F, -2.304375F, 1.475F, 1.084225F, 7.201875F)
            .texOffs(182, 20)
            .addBox(12.725F, -4.2019625F, -1.788125F, 1.475F, 1.057675F, 6.980625F)
            .texOffs(218, 20)
            .addBox(14.2F, -4.2624373F, -1.271875F, 1.475F, 1.031125F, 6.759375F)
            .texOffs(236, 20)
            .addBox(15.675F, -4.3229127F, -0.755625F, 1.475F, 1.004575F, 6.538125F)
            .texOffs(36, 31)
            .addBox(17.15F, -4.3833876F, -0.239375F, 1.475F, 0.978025F, 6.316875F)
            .texOffs(53, 31)
            .addBox(18.625F, -4.4438624F, 0.276875F, 1.475F, 0.951475F, 6.095625F)
            .texOffs(104, 31)
            .addBox(20.1F, -4.5043373F, 0.793125F, 1.475F, 0.924925F, 5.874375F)
            .texOffs(120, 31)
            .addBox(21.575F, -4.5648127F, 1.309375F, 1.475F, 0.898375F, 5.653125F)
            .texOffs(198, 31)
            .addBox(23.05F, -4.6252875F, 1.825625F, 1.475F, 0.871825F, 5.431875F)
            .texOffs(213, 31)
            .addBox(24.525F, -4.6857624F, 2.341875F, 1.475F, 0.845275F, 5.210625F)
            .texOffs(141, 0)
            .addBox(-3.875F, -3.7786374F, -5.401875F, 1.475F, 1.243525F, 8.529375F)
            .texOffs(205, 0)
            .addBox(-5.35F, -3.8391125F, -4.885625F, 1.475F, 1.216975F, 8.308125F)
            .texOffs(226, 0)
            .addBox(-6.825F, -3.8995874F, -4.369375F, 1.475F, 1.190425F, 8.086875F)
            .texOffs(20, 20)
            .addBox(-8.3F, -3.9600625F, -3.853125F, 1.475F, 1.163875F, 7.865625F)
            .texOffs(86, 20)
            .addBox(-9.775F, -4.0205374F, -3.336875F, 1.475F, 1.137325F, 7.644375F)
            .texOffs(144, 20)
            .addBox(-11.25F, -4.0810127F, -2.820625F, 1.475F, 1.110775F, 7.423125F)
            .texOffs(163, 20)
            .addBox(-12.725F, -4.1414876F, -2.304375F, 1.475F, 1.084225F, 7.201875F)
            .texOffs(200, 20)
            .addBox(-14.2F, -4.2019625F, -1.788125F, 1.475F, 1.057675F, 6.980625F)
            .texOffs(0, 31)
            .addBox(-15.675F, -4.2624373F, -1.271875F, 1.475F, 1.031125F, 6.759375F)
            .texOffs(18, 31)
            .addBox(-17.15F, -4.3229127F, -0.755625F, 1.475F, 1.004575F, 6.538125F)
            .texOffs(70, 31)
            .addBox(-18.625F, -4.3833876F, -0.239375F, 1.475F, 0.978025F, 6.316875F)
            .texOffs(87, 31)
            .addBox(-20.1F, -4.4438624F, 0.276875F, 1.475F, 0.951475F, 6.095625F)
            .texOffs(136, 31)
            .addBox(-21.575F, -4.5043373F, 0.793125F, 1.475F, 0.924925F, 5.874375F)
            .texOffs(152, 31)
            .addBox(-23.05F, -4.5648127F, 1.309375F, 1.475F, 0.898375F, 5.653125F)
            .texOffs(228, 31)
            .addBox(-24.525F, -4.6252875F, 1.825625F, 1.475F, 0.871825F, 5.431875F)
            .texOffs(0, 40)
            .addBox(-26.0F, -4.6857624F, 2.341875F, 1.475F, 0.845275F, 5.210625F)
            .texOffs(0, 100)
            .addBox(-0.3F, -0.9F, 6.0F, 0.6F, 1.6F, 3.0F)
            .texOffs(10, 100)
            .addBox(-0.3F, -0.9F, 8.6F, 0.6F, 2.8F, 3.0F)
            .texOffs(20, 100)
            .addBox(-0.3F, -0.9F, 11.2F, 0.6F, 3.8F, 2.4F),
         PartPose.offset(0.0F, -3.8F, 0.0F)
      );
      var2.addOrReplaceChild(
         "vtail0",
         CubeListBuilder.create().texOffs(40, 20).addBox(-0.3F, 0.0F, -2.6F, 0.6F, 4.2F, 5.4F).texOffs(15, 40).addBox(-0.3F, 4.2F, -0.8F, 0.6F, 3.4F, 3.6F),
         PartPose.offsetAndRotation(0.0F, -2.9F, 18.0F, 0.0F, 0.0F, -0.7F)
      );
      var2.addOrReplaceChild(
         "vtail1",
         CubeListBuilder.create().texOffs(53, 20).addBox(-0.3F, 0.0F, -2.6F, 0.6F, 4.2F, 5.4F).texOffs(25, 40).addBox(-0.3F, 4.2F, -0.8F, 0.6F, 3.4F, 3.6F),
         PartPose.offsetAndRotation(0.0F, -2.9F, 18.0F, 0.0F, 0.0F, 0.7F)
      );
      var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(44, 40)
            .addBox(-5.0F, -0.65F, -0.3F, 10.0F, 1.3F, 0.5F)
            .texOffs(114, 0)
            .addBox(-0.65F, -5.0F, -0.2F, 1.3F, 10.0F, 0.5F)
            .texOffs(35, 40)
            .addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -2.9F, 21.8F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }
}
