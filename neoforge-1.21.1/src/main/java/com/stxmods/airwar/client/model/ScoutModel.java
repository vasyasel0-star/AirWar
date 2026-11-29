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

/**
 * FPV scout: DJI Mavic 3 style camera quadcopter (streamlined lofted fuselage, swept arms, octagonal
 * motor pods, 3-lens gimbal, soft landing pads - no landing spikes).
 * GENERATED together with fpv_scout.png (2048x128 px, declared 128x8 units).
 * Part names rotor0..rotor3 are required by DroneModel (spin animation).
 */
public final class ScoutModel {
   private ScoutModel() {
   }

   public static LayerDefinition create() {
      return LayerDefinition.create(buildMesh(0F), 128, 8);
   }

   /** lift = how far the whole airframe is raised (used by VampireModel for legs/ordnance). */
   static MeshDefinition buildMesh(float lift) {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();

      CubeListBuilder cl_body = CubeListBuilder.create();
      cl_body.texOffs(56, 0).addBox(-1.05F, -0.6F, -2.3F, 2.1F, 1.1F, 0.55F);
      cl_body.texOffs(32, 5).addBox(-0.6F, -0.8F, -2.3F, 1.2F, 0.2F, 0.55F);
      cl_body.texOffs(36, 5).addBox(-0.6F, 0.5F, -2.3F, 1.2F, 0.22F, 0.55F);
      cl_body.texOffs(0, 0).addBox(-1.35F, -0.9F, -1.75F, 2.7F, 1.55F, 0.65F);
      cl_body.texOffs(40, 5).addBox(-0.9F, -1.2F, -1.75F, 1.8F, 0.3F, 0.65F);
      cl_body.texOffs(45, 5).addBox(-0.9F, 0.65F, -1.75F, 1.8F, 0.22F, 0.65F);
      cl_body.texOffs(7, 0).addBox(-1.55F, -1.05F, -1.1F, 3.1F, 1.77F, 0.8F);
      cl_body.texOffs(62, 0).addBox(-1.1F, -1.35F, -1.1F, 2.2F, 0.3F, 0.8F);
      cl_body.texOffs(69, 0).addBox(-1.1F, 0.72F, -1.1F, 2.2F, 0.22F, 0.8F);
      cl_body.texOffs(15, 0).addBox(-1.65F, -1.1F, -0.3F, 3.3F, 1.85F, 0.9F);
      cl_body.texOffs(76, 0).addBox(-1.2F, -1.4F, -0.3F, 2.4F, 0.3F, 0.9F);
      cl_body.texOffs(83, 0).addBox(-1.2F, 0.75F, -0.3F, 2.4F, 0.22F, 0.9F);
      cl_body.texOffs(24, 0).addBox(-1.65F, -1.1F, 0.6F, 3.3F, 1.85F, 0.9F);
      cl_body.texOffs(90, 0).addBox(-1.2F, -1.4F, 0.6F, 2.4F, 0.3F, 0.9F);
      cl_body.texOffs(97, 0).addBox(-1.2F, 0.75F, 0.6F, 2.4F, 0.22F, 0.9F);
      cl_body.texOffs(33, 0).addBox(-1.55F, -1.02F, 1.5F, 3.1F, 1.72F, 0.9F);
      cl_body.texOffs(104, 0).addBox(-1.1F, -1.32F, 1.5F, 2.2F, 0.3F, 0.9F);
      cl_body.texOffs(111, 0).addBox(-1.1F, 0.7F, 1.5F, 2.2F, 0.22F, 0.9F);
      cl_body.texOffs(42, 0).addBox(-1.35F, -0.9F, 2.4F, 2.7F, 1.5F, 0.8F);
      cl_body.texOffs(118, 0).addBox(-0.9F, -1.2F, 2.4F, 1.8F, 0.3F, 0.8F);
      cl_body.texOffs(0, 3).addBox(-0.9F, 0.6F, 2.4F, 1.8F, 0.22F, 0.8F);
      cl_body.texOffs(6, 3).addBox(-1.05F, -0.72F, 3.2F, 2.1F, 1.22F, 0.7F);
      cl_body.texOffs(50, 5).addBox(-0.6F, -0.92F, 3.2F, 1.2F, 0.2F, 0.7F);
      cl_body.texOffs(54, 5).addBox(-0.6F, 0.5F, 3.2F, 1.2F, 0.22F, 0.7F);
      cl_body.texOffs(12, 3).addBox(-0.6F, -1.54F, -0.3F, 1.2F, 0.14F, 1.8F);
      cl_body.texOffs(58, 5).addBox(-0.8F, -0.375F, 3.9F, 1.6F, 0.55F, 0.06F);
      cl_body.texOffs(62, 5).addBox(-0.85F, -0.37F, -2.38F, 1.7F, 0.5F, 0.08F);
      cl_body.texOffs(19, 3).addBox(-1.5F, 0.9F, -1.35F, 0.7F, 0.4F, 0.9F);
      cl_body.texOffs(23, 3).addBox(-1.5F, 0.9F, 1.65F, 0.7F, 0.4F, 0.9F);
      cl_body.texOffs(27, 3).addBox(0.8F, 0.9F, -1.35F, 0.7F, 0.4F, 0.9F);
      cl_body.texOffs(31, 3).addBox(0.8F, 0.9F, 1.65F, 0.7F, 0.4F, 0.9F);
      PartDefinition pd_body = root.addOrReplaceChild("body", cl_body, PartPose.offsetAndRotation(0F, -1.3F - lift, 0F, 0F, 0F, 0F));

      CubeListBuilder cl_gimbal = CubeListBuilder.create();
      cl_gimbal.texOffs(35, 3).addBox(-0.75F, -1F, -1.2F, 1.5F, 0.3F, 1.3F);
      cl_gimbal.texOffs(41, 3).addBox(-1.17F, -0.655F, -1.25F, 0.22F, 0.95F, 0.7F);
      cl_gimbal.texOffs(43, 3).addBox(0.95F, -0.655F, -1.25F, 0.22F, 0.95F, 0.7F);
      cl_gimbal.texOffs(50, 0).addBox(-0.95F, -0.6F, -1.3F, 1.9F, 1.2F, 0.9F);
      cl_gimbal.texOffs(45, 3).addBox(-0.85F, -0.55F, -1.5F, 1.7F, 1.1F, 0.2F);
      cl_gimbal.texOffs(66, 5).addBox(-0.75F, -0.75F, -1.25F, 1.5F, 0.15F, 0.8F);
      cl_gimbal.texOffs(71, 5).addBox(-0.75F, 0.6F, -1.25F, 1.5F, 0.15F, 0.8F);
      PartDefinition pd_gimbal = pd_body.addOrReplaceChild("gimbal", cl_gimbal, PartPose.offsetAndRotation(0F, 0.32F, -2.25F, 0F, 0F, 0F));

      CubeListBuilder cl_lensA = CubeListBuilder.create();
      cl_lensA.texOffs(76, 5).addBox(-0.45F, -0.27F, -0.14F, 0.9F, 0.54F, 0.14F);
      cl_lensA.texOffs(49, 3).addBox(-0.27F, -0.45F, -0.14F, 0.54F, 0.9F, 0.14F);
      cl_lensA.texOffs(79, 5).addBox(-0.378F, -0.378F, -0.14F, 0.756F, 0.756F, 0.14F);
      cl_lensA.texOffs(81, 5).addBox(-0.333F, -0.1998F, -0.21F, 0.666F, 0.3996F, 0.08F);
      cl_lensA.texOffs(83, 5).addBox(-0.1998F, -0.333F, -0.21F, 0.3996F, 0.666F, 0.08F);
      cl_lensA.texOffs(84, 5).addBox(-0.2797F, -0.2797F, -0.21F, 0.5594F, 0.5594F, 0.08F);
      cl_lensA.texOffs(86, 5).addBox(-0.207F, -0.225F, -0.224F, 0.108F, 0.108F, 0.02F);
      PartDefinition pd_lensA = pd_gimbal.addOrReplaceChild("lensA", cl_lensA, PartPose.offsetAndRotation(-0.35F, -0.05F, -1.5F, 0F, 0F, 0F));

      CubeListBuilder cl_lensB = CubeListBuilder.create();
      cl_lensB.texOffs(87, 5).addBox(-0.23F, -0.138F, -0.14F, 0.46F, 0.276F, 0.14F);
      cl_lensB.texOffs(89, 5).addBox(-0.138F, -0.23F, -0.14F, 0.276F, 0.46F, 0.14F);
      cl_lensB.texOffs(90, 5).addBox(-0.1932F, -0.1932F, -0.14F, 0.3864F, 0.3864F, 0.14F);
      cl_lensB.texOffs(92, 5).addBox(-0.1702F, -0.1021F, -0.21F, 0.3404F, 0.2042F, 0.08F);
      cl_lensB.texOffs(93, 5).addBox(-0.1021F, -0.1702F, -0.21F, 0.2042F, 0.3404F, 0.08F);
      cl_lensB.texOffs(94, 5).addBox(-0.143F, -0.143F, -0.21F, 0.2859F, 0.2859F, 0.08F);
      cl_lensB.texOffs(95, 5).addBox(-0.1058F, -0.115F, -0.224F, 0.0552F, 0.0552F, 0.02F);
      PartDefinition pd_lensB = pd_gimbal.addOrReplaceChild("lensB", cl_lensB, PartPose.offsetAndRotation(0.5F, -0.32F, -1.5F, 0F, 0F, 0F));

      CubeListBuilder cl_lensC = CubeListBuilder.create();
      cl_lensC.texOffs(96, 5).addBox(-0.23F, -0.138F, -0.14F, 0.46F, 0.276F, 0.14F);
      cl_lensC.texOffs(98, 5).addBox(-0.138F, -0.23F, -0.14F, 0.276F, 0.46F, 0.14F);
      cl_lensC.texOffs(99, 5).addBox(-0.1932F, -0.1932F, -0.14F, 0.3864F, 0.3864F, 0.14F);
      cl_lensC.texOffs(101, 5).addBox(-0.1702F, -0.1021F, -0.21F, 0.3404F, 0.2042F, 0.08F);
      cl_lensC.texOffs(102, 5).addBox(-0.1021F, -0.1702F, -0.21F, 0.2042F, 0.3404F, 0.08F);
      cl_lensC.texOffs(103, 5).addBox(-0.143F, -0.143F, -0.21F, 0.2859F, 0.2859F, 0.08F);
      cl_lensC.texOffs(104, 5).addBox(-0.1058F, -0.115F, -0.224F, 0.0552F, 0.0552F, 0.02F);
      PartDefinition pd_lensC = pd_gimbal.addOrReplaceChild("lensC", cl_lensC, PartPose.offsetAndRotation(0.5F, 0.22F, -1.5F, 0F, 0F, 0F));

      CubeListBuilder cl_arm0 = CubeListBuilder.create();
      cl_arm0.texOffs(51, 3).addBox(-0.2F, -0.7F, -0.45F, 1.5936F, 0.8F, 0.9F);
      cl_arm0.texOffs(56, 3).addBox(1.3936F, -0.65F, -0.39F, 0.14F, 0.62F, 0.78F);
      cl_arm0.texOffs(58, 3).addBox(1.4636F, -0.655F, -0.34F, 1.2469F, 0.55F, 0.68F);
      cl_arm0.texOffs(62, 3).addBox(2.6405F, -0.685F, -0.28F, 0.8269F, 0.45F, 0.56F);
      PartDefinition pd_arm0 = pd_body.addOrReplaceChild("arm0", cl_arm0, PartPose.offsetAndRotation(-1.2F, 0F, -1.3F, 0F, 2.6901F, 0F));

      CubeListBuilder cl_motor0 = CubeListBuilder.create();
      cl_motor0.texOffs(65, 3).addBox(-0.5F, -0.4F, -0.3F, 1F, 0.8F, 0.6F);
      cl_motor0.texOffs(69, 3).addBox(-0.3F, -0.4F, -0.5F, 0.6F, 0.8F, 1F);
      cl_motor0.texOffs(73, 3).addBox(-0.42F, -0.42F, -0.42F, 0.84F, 0.82F, 0.84F);
      PartDefinition pd_motor0 = pd_body.addOrReplaceChild("motor0", cl_motor0, PartPose.offsetAndRotation(-4.5F, -0.75F, -2.9F, 0F, 0F, 0F));

      CubeListBuilder cl_rotor0 = CubeListBuilder.create();
      cl_rotor0.texOffs(105, 5).addBox(-0.31F, -0.17F, -0.186F, 0.62F, 0.3F, 0.372F);
      cl_rotor0.texOffs(107, 5).addBox(-0.186F, -0.17F, -0.31F, 0.372F, 0.3F, 0.62F);
      cl_rotor0.texOffs(109, 5).addBox(-0.2604F, -0.19F, -0.2604F, 0.5208F, 0.32F, 0.5208F);
      PartDefinition pd_rotor0 = pd_body.addOrReplaceChild("rotor0", cl_rotor0, PartPose.offsetAndRotation(-4.5F, -1.2F, -2.9F, 0F, 0F, 0F));

      CubeListBuilder cl_bl0a = CubeListBuilder.create();
      cl_bl0a.texOffs(112, 5).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl0a.texOffs(116, 5).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl0a.texOffs(119, 5).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl0a.texOffs(122, 5).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl0a = pd_rotor0.addOrReplaceChild("bl0a", cl_bl0a, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0F));

      CubeListBuilder cl_bl0b = CubeListBuilder.create();
      cl_bl0b.texOffs(124, 5).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl0b.texOffs(0, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl0b.texOffs(3, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl0b.texOffs(6, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl0b = pd_rotor0.addOrReplaceChild("bl0b", cl_bl0b, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 3.1416F, 0F));

      CubeListBuilder cl_arm1 = CubeListBuilder.create();
      cl_arm1.texOffs(77, 3).addBox(-0.2F, -0.7F, -0.45F, 1.5936F, 0.8F, 0.9F);
      cl_arm1.texOffs(82, 3).addBox(1.3936F, -0.65F, -0.39F, 0.14F, 0.62F, 0.78F);
      cl_arm1.texOffs(84, 3).addBox(1.4636F, -0.655F, -0.34F, 1.2469F, 0.55F, 0.68F);
      cl_arm1.texOffs(88, 3).addBox(2.6405F, -0.685F, -0.28F, 0.8269F, 0.45F, 0.56F);
      PartDefinition pd_arm1 = pd_body.addOrReplaceChild("arm1", cl_arm1, PartPose.offsetAndRotation(1.2F, 0F, -1.3F, 0F, 0.4515F, 0F));

      CubeListBuilder cl_motor1 = CubeListBuilder.create();
      cl_motor1.texOffs(91, 3).addBox(-0.5F, -0.4F, -0.3F, 1F, 0.8F, 0.6F);
      cl_motor1.texOffs(95, 3).addBox(-0.3F, -0.4F, -0.5F, 0.6F, 0.8F, 1F);
      cl_motor1.texOffs(99, 3).addBox(-0.42F, -0.42F, -0.42F, 0.84F, 0.82F, 0.84F);
      PartDefinition pd_motor1 = pd_body.addOrReplaceChild("motor1", cl_motor1, PartPose.offsetAndRotation(4.5F, -0.75F, -2.9F, 0F, 0F, 0F));

      CubeListBuilder cl_rotor1 = CubeListBuilder.create();
      cl_rotor1.texOffs(8, 7).addBox(-0.31F, -0.17F, -0.186F, 0.62F, 0.3F, 0.372F);
      cl_rotor1.texOffs(10, 7).addBox(-0.186F, -0.17F, -0.31F, 0.372F, 0.3F, 0.62F);
      cl_rotor1.texOffs(12, 7).addBox(-0.2604F, -0.19F, -0.2604F, 0.5208F, 0.32F, 0.5208F);
      PartDefinition pd_rotor1 = pd_body.addOrReplaceChild("rotor1", cl_rotor1, PartPose.offsetAndRotation(4.5F, -1.2F, -2.9F, 0F, 0F, 0F));

      CubeListBuilder cl_bl1a = CubeListBuilder.create();
      cl_bl1a.texOffs(15, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl1a.texOffs(19, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl1a.texOffs(22, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl1a.texOffs(25, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl1a = pd_rotor1.addOrReplaceChild("bl1a", cl_bl1a, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0F));

      CubeListBuilder cl_bl1b = CubeListBuilder.create();
      cl_bl1b.texOffs(27, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl1b.texOffs(31, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl1b.texOffs(34, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl1b.texOffs(37, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl1b = pd_rotor1.addOrReplaceChild("bl1b", cl_bl1b, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 3.1416F, 0F));

      CubeListBuilder cl_arm2 = CubeListBuilder.create();
      cl_arm2.texOffs(103, 3).addBox(-0.2F, -0.7F, -0.45F, 1.7337F, 0.8F, 0.9F);
      cl_arm2.texOffs(109, 3).addBox(1.5337F, -0.65F, -0.39F, 0.14F, 0.62F, 0.78F);
      cl_arm2.texOffs(111, 3).addBox(1.6037F, -0.655F, -0.34F, 1.3723F, 0.55F, 0.68F);
      cl_arm2.texOffs(116, 3).addBox(2.906F, -0.685F, -0.28F, 0.9301F, 0.45F, 0.56F);
      PartDefinition pd_arm2 = pd_body.addOrReplaceChild("arm2", cl_arm2, PartPose.offsetAndRotation(1.2F, 0F, 2F, 0F, -0.7328F, 0F));

      CubeListBuilder cl_motor2 = CubeListBuilder.create();
      cl_motor2.texOffs(119, 3).addBox(-0.5F, -0.4F, -0.3F, 1F, 0.8F, 0.6F);
      cl_motor2.texOffs(123, 3).addBox(-0.3F, -0.4F, -0.5F, 0.6F, 0.8F, 1F);
      cl_motor2.texOffs(0, 5).addBox(-0.42F, -0.42F, -0.42F, 0.84F, 0.82F, 0.84F);
      PartDefinition pd_motor2 = pd_body.addOrReplaceChild("motor2", cl_motor2, PartPose.offsetAndRotation(4.2F, -0.7F, 4.7F, 0F, 0F, 0F));

      CubeListBuilder cl_rotor2 = CubeListBuilder.create();
      cl_rotor2.texOffs(39, 7).addBox(-0.31F, -0.17F, -0.186F, 0.62F, 0.3F, 0.372F);
      cl_rotor2.texOffs(41, 7).addBox(-0.186F, -0.17F, -0.31F, 0.372F, 0.3F, 0.62F);
      cl_rotor2.texOffs(43, 7).addBox(-0.2604F, -0.19F, -0.2604F, 0.5208F, 0.32F, 0.5208F);
      PartDefinition pd_rotor2 = pd_body.addOrReplaceChild("rotor2", cl_rotor2, PartPose.offsetAndRotation(4.2F, -1.15F, 4.7F, 0F, 0F, 0F));

      CubeListBuilder cl_bl2a = CubeListBuilder.create();
      cl_bl2a.texOffs(46, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl2a.texOffs(50, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl2a.texOffs(53, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl2a.texOffs(56, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl2a = pd_rotor2.addOrReplaceChild("bl2a", cl_bl2a, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0F));

      CubeListBuilder cl_bl2b = CubeListBuilder.create();
      cl_bl2b.texOffs(58, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl2b.texOffs(62, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl2b.texOffs(65, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl2b.texOffs(68, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl2b = pd_rotor2.addOrReplaceChild("bl2b", cl_bl2b, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 3.1416F, 0F));

      CubeListBuilder cl_arm3 = CubeListBuilder.create();
      cl_arm3.texOffs(4, 5).addBox(-0.2F, -0.7F, -0.45F, 1.7337F, 0.8F, 0.9F);
      cl_arm3.texOffs(10, 5).addBox(1.5337F, -0.65F, -0.39F, 0.14F, 0.62F, 0.78F);
      cl_arm3.texOffs(12, 5).addBox(1.6037F, -0.655F, -0.34F, 1.3723F, 0.55F, 0.68F);
      cl_arm3.texOffs(17, 5).addBox(2.906F, -0.685F, -0.28F, 0.9301F, 0.45F, 0.56F);
      PartDefinition pd_arm3 = pd_body.addOrReplaceChild("arm3", cl_arm3, PartPose.offsetAndRotation(-1.2F, 0F, 2F, 0F, -2.4088F, 0F));

      CubeListBuilder cl_motor3 = CubeListBuilder.create();
      cl_motor3.texOffs(20, 5).addBox(-0.5F, -0.4F, -0.3F, 1F, 0.8F, 0.6F);
      cl_motor3.texOffs(24, 5).addBox(-0.3F, -0.4F, -0.5F, 0.6F, 0.8F, 1F);
      cl_motor3.texOffs(28, 5).addBox(-0.42F, -0.42F, -0.42F, 0.84F, 0.82F, 0.84F);
      PartDefinition pd_motor3 = pd_body.addOrReplaceChild("motor3", cl_motor3, PartPose.offsetAndRotation(-4.2F, -0.7F, 4.7F, 0F, 0F, 0F));

      CubeListBuilder cl_rotor3 = CubeListBuilder.create();
      cl_rotor3.texOffs(70, 7).addBox(-0.31F, -0.17F, -0.186F, 0.62F, 0.3F, 0.372F);
      cl_rotor3.texOffs(72, 7).addBox(-0.186F, -0.17F, -0.31F, 0.372F, 0.3F, 0.62F);
      cl_rotor3.texOffs(74, 7).addBox(-0.2604F, -0.19F, -0.2604F, 0.5208F, 0.32F, 0.5208F);
      PartDefinition pd_rotor3 = pd_body.addOrReplaceChild("rotor3", cl_rotor3, PartPose.offsetAndRotation(-4.2F, -1.15F, 4.7F, 0F, 0F, 0F));

      CubeListBuilder cl_bl3a = CubeListBuilder.create();
      cl_bl3a.texOffs(77, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl3a.texOffs(81, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl3a.texOffs(84, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl3a.texOffs(87, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl3a = pd_rotor3.addOrReplaceChild("bl3a", cl_bl3a, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0F));

      CubeListBuilder cl_bl3b = CubeListBuilder.create();
      cl_bl3b.texOffs(89, 7).addBox(0.3F, -0.04F, -0.35F, 0.85F, 0.1F, 0.7F);
      cl_bl3b.texOffs(93, 7).addBox(1.15F, -0.04F, -0.29F, 0.8F, 0.1F, 0.64F);
      cl_bl3b.texOffs(96, 7).addBox(1.95F, -0.04F, -0.21F, 0.75F, 0.1F, 0.56F);
      cl_bl3b.texOffs(99, 7).addBox(2.7F, -0.04F, -0.09F, 0.45F, 0.1F, 0.4F);
      PartDefinition pd_bl3b = pd_rotor3.addOrReplaceChild("bl3b", cl_bl3b, PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 3.1416F, 0F));

      return mesh;
   }
}
