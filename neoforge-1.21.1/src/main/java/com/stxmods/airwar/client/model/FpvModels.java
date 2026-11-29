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

public final class FpvModels {
   private FpvModels() {
   }

   public static LayerDefinition createFpv7() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.95F, -0.9F, -4.3F, 1.9F, 0.5F, 0.8F)
            .texOffs(0, 0)
            .addBox(-0.65F, -1.2F, -4.298F, 1.3F, 1.1F, 0.796F)
            .texOffs(0, 0)
            .addBox(-1.35F, -1.05F, -3.5F, 2.7F, 0.8F, 1.0F)
            .texOffs(0, 0)
            .addBox(-0.95F, -1.45F, -3.498F, 1.9F, 1.6F, 0.996F)
            .texOffs(0, 0)
            .addBox(-1.62F, -1.13F, -2.5F, 3.24F, 0.96F, 5.0F)
            .texOffs(0, 0)
            .addBox(-1.12F, -1.63F, -2.498F, 2.24F, 1.96F, 4.996F)
            .texOffs(0, 0)
            .addBox(-1.35F, -1.05F, 2.5F, 2.7F, 0.8F, 1.0F)
            .texOffs(0, 0)
            .addBox(-0.95F, -1.45F, 2.502F, 1.9F, 1.6F, 0.996F)
            .texOffs(0, 0)
            .addBox(-0.95F, -0.9F, 3.5F, 1.9F, 0.5F, 0.8F)
            .texOffs(0, 0)
            .addBox(-0.65F, -1.2F, 3.502F, 1.3F, 1.1F, 0.796F)
            .texOffs(0, 0)
            .addBox(-1.0F, -1.79F, -1.8F, 2.0F, 0.48F, 3.6F)
            .texOffs(0, 0)
            .addBox(-0.82F, -1.97F, -1.798F, 1.64F, 0.84F, 3.596F)
            .texOffs(64, 0)
            .addBox(-1.2F, 0.364F, -3.6F, 2.4F, 0.032F, 7.4F)
            .texOffs(64, 0)
            .addBox(-1.056F, 0.22F, -3.598F, 2.112F, 0.32F, 7.396F)
            .texOffs(0, 64)
            .addBox(-1.72F, -1.23F, -2.2F, 3.44F, 1.16F, 0.5F)
            .texOffs(0, 64)
            .addBox(-1.22F, -1.73F, -2.198F, 2.44F, 2.16F, 0.496F)
            .texOffs(0, 64)
            .addBox(-1.72F, -1.23F, 1.6F, 3.44F, 1.16F, 0.5F)
            .texOffs(0, 64)
            .addBox(-1.22F, -1.73F, 1.602F, 2.44F, 2.16F, 0.496F)
            .texOffs(96, 96)
            .addBox(-0.14F, -4.3F, 3.2F, 0.28F, 2.9F, 0.28F)
            .texOffs(0, 64)
            .addBox(-0.22F, -4.55F, 3.12F, 0.44F, 0.45F, 0.44F)
            .texOffs(64, 64)
            .addBox(-1.18F, 0.97F, -5.2F, 2.36F, 2.36F, 10.5F)
            .texOffs(64, 64)
            .addBox(-1.05F, 1.1F, -6.5F, 2.1F, 2.1F, 1.3F)
            .texOffs(64, 64)
            .addBox(-0.82F, 1.33F, -7.5F, 1.64F, 1.64F, 1.0F)
            .texOffs(64, 64)
            .addBox(-0.58F, 1.57F, -8.3F, 1.16F, 1.16F, 0.8F)
            .texOffs(64, 64)
            .addBox(-0.34F, 1.81F, -8.8F, 0.68F, 0.68F, 0.5F)
            .texOffs(0, 64)
            .addBox(-0.16F, 1.99F, -9.35F, 0.32F, 0.32F, 0.55F)
            .texOffs(64, 0)
            .addBox(-1.3F, 0.85F, -2.8F, 2.6F, 2.6F, 0.6F)
            .texOffs(64, 0)
            .addBox(-1.3F, 0.85F, 1.1F, 2.6F, 2.6F, 0.6F)
            .texOffs(64, 0)
            .addBox(-0.85F, 1.3F, 5.3F, 1.7F, 1.7F, 0.8F)
            .texOffs(0, 64)
            .addBox(-0.55F, 1.6F, 6.1F, 1.1F, 1.1F, 0.4F)
            .texOffs(64, 0)
            .addBox(-0.5F, 0.4F, -2.7F, 1.0F, 0.8F, 0.8F)
            .texOffs(64, 0)
            .addBox(-0.5F, 0.4F, 1.2F, 1.0F, 0.8F, 0.8F)
            .texOffs(64, 64)
            .addBox(-2.6F, 2.07F, 4.4F, 5.2F, 0.16F, 1.3F)
            .texOffs(64, 64)
            .addBox(-1.8F, 2.07F, 5.7F, 3.6F, 0.16F, 0.7F)
            .texOffs(64, 64)
            .addBox(-0.08F, 0.15F, 4.4F, 0.16F, 4.0F, 1.3F)
            .texOffs(64, 64)
            .addBox(-0.08F, 0.75F, 5.7F, 0.16F, 2.8F, 0.7F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "cam",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-0.75F, -0.35F, -1.1F, 1.5F, 0.7F, 1.3F)
            .texOffs(0, 64)
            .addBox(-0.5F, -0.6F, -1.098F, 1.0F, 1.2F, 1.296F)
            .texOffs(96, 96)
            .addBox(-0.42F, -0.42F, -1.45F, 0.84F, 0.84F, 0.35F)
            .texOffs(0, 64)
            .addBox(-0.28F, -0.28F, -1.55F, 0.56F, 0.56F, 0.11F),
         PartPose.offsetAndRotation(0.0F, -0.55F, -4.0F, -0.3F, 0.0F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "t1",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.336F, -0.336F, -0.172F, 0.672F, 0.672F, 0.344F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -1.275F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var5 = var3.addOrReplaceChild(
         "t2",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.224F, -0.224F, -0.052F, 0.448F, 0.448F, 0.104F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -1.495F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "t3",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.944F, -0.944F, -5.247F, 1.888F, 1.888F, 10.494F),
         PartPose.offsetAndRotation(0.0F, 2.15F, 0.05F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "t4",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.84F, -0.84F, -0.647F, 1.68F, 1.68F, 1.294F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -5.85F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var8 = var2.addOrReplaceChild(
         "t5",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.656F, -0.656F, -0.497F, 1.312F, 1.312F, 0.994F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -7.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "t6",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.464F, -0.464F, -0.397F, 0.928F, 0.928F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -7.9F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var10 = var2.addOrReplaceChild(
         "t7",
         CubeListBuilder.create().texOffs(64, 64).addBox(-0.272F, -0.272F, -0.247F, 0.544F, 0.544F, 0.494F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -8.55F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var11 = var2.addOrReplaceChild(
         "t8",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.128F, -0.128F, -0.272F, 0.256F, 0.256F, 0.544F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -9.075F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var12 = var2.addOrReplaceChild(
         "t9",
         CubeListBuilder.create().texOffs(64, 0).addBox(-1.04F, -1.04F, -0.297F, 2.08F, 2.08F, 0.594F),
         PartPose.offsetAndRotation(0.0F, 2.15F, -2.5F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var13 = var2.addOrReplaceChild(
         "t10",
         CubeListBuilder.create().texOffs(64, 0).addBox(-1.04F, -1.04F, -0.297F, 2.08F, 2.08F, 0.594F),
         PartPose.offsetAndRotation(0.0F, 2.15F, 1.4F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var14 = var2.addOrReplaceChild(
         "t11",
         CubeListBuilder.create().texOffs(64, 0).addBox(-0.68F, -0.68F, -0.397F, 1.36F, 1.36F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 2.15F, 5.7F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var15 = var2.addOrReplaceChild(
         "t12",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.44F, -0.44F, -0.197F, 0.88F, 0.88F, 0.394F),
         PartPose.offsetAndRotation(0.0F, 2.15F, 6.3F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var16 = var2.addOrReplaceChild(
         "arm0",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.45F, -0.25F, -3.74F, 0.9F, 0.5F, 3.74F)
            .texOffs(64, 0)
            .addBox(-0.342F, -0.225F, -6.8F, 0.684F, 0.45F, 3.062F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var17 = var2.addOrReplaceChild(
         "motor0",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-0.95F, -1.25F, -0.95F, 1.9F, 1.35F, 1.9F)
            .texOffs(96, 96)
            .addBox(-0.589F, -1.43F, -0.589F, 1.178F, 0.19F, 1.178F),
         PartPose.offsetAndRotation(4.8F, 0.0F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var18 = var17.addOrReplaceChild(
         "v13",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.76F, -0.672F, -0.76F, 1.52F, 1.344F, 1.52F),
         PartPose.offsetAndRotation(0.0F, -0.575F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var19 = var17.addOrReplaceChild(
         "v14",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.4712F, -0.092F, -0.4712F, 0.9424F, 0.184F, 0.9424F),
         PartPose.offsetAndRotation(0.0F, -1.335F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var20 = var2.addOrReplaceChild(
         "rotor0",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(4.8F, -1.85F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var21 = var20.addOrReplaceChild(
         "v15",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var22 = var20.addOrReplaceChild(
         "bl16",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var23 = var20.addOrReplaceChild(
         "bl17",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F)
      );
      PartDefinition var24 = var20.addOrReplaceChild(
         "bl18",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.1888F, 0.0F)
      );
      PartDefinition var25 = var2.addOrReplaceChild(
         "arm1",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.45F, -0.25F, -3.74F, 0.9F, 0.5F, 3.74F)
            .texOffs(64, 0)
            .addBox(-0.342F, -0.225F, -6.8F, 0.684F, 0.45F, 3.062F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 2.3562F, 0.0F)
      );
      PartDefinition var26 = var2.addOrReplaceChild(
         "motor1",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-0.95F, -1.25F, -0.95F, 1.9F, 1.35F, 1.9F)
            .texOffs(96, 96)
            .addBox(-0.589F, -1.43F, -0.589F, 1.178F, 0.19F, 1.178F),
         PartPose.offsetAndRotation(-4.8F, 0.0F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var27 = var26.addOrReplaceChild(
         "v19",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.76F, -0.672F, -0.76F, 1.52F, 1.344F, 1.52F),
         PartPose.offsetAndRotation(0.0F, -0.575F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var28 = var26.addOrReplaceChild(
         "v20",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.4712F, -0.092F, -0.4712F, 0.9424F, 0.184F, 0.9424F),
         PartPose.offsetAndRotation(0.0F, -1.335F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var29 = var2.addOrReplaceChild(
         "rotor1",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(-4.8F, -1.85F, 4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var30 = var29.addOrReplaceChild(
         "v21",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var31 = var29.addOrReplaceChild(
         "bl22",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F)
      );
      PartDefinition var32 = var29.addOrReplaceChild(
         "bl23",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition var33 = var29.addOrReplaceChild(
         "bl24",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.236F, 0.0F)
      );
      PartDefinition var34 = var2.addOrReplaceChild(
         "arm2",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.45F, -0.25F, -3.74F, 0.9F, 0.5F, 3.74F)
            .texOffs(64, 0)
            .addBox(-0.342F, -0.225F, -6.8F, 0.684F, 0.45F, 3.062F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 3.927F, 0.0F)
      );
      PartDefinition var35 = var2.addOrReplaceChild(
         "motor2",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-0.95F, -1.25F, -0.95F, 1.9F, 1.35F, 1.9F)
            .texOffs(96, 96)
            .addBox(-0.589F, -1.43F, -0.589F, 1.178F, 0.19F, 1.178F),
         PartPose.offsetAndRotation(-4.8F, 0.0F, -4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var36 = var35.addOrReplaceChild(
         "v25",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.76F, -0.672F, -0.76F, 1.52F, 1.344F, 1.52F),
         PartPose.offsetAndRotation(0.0F, -0.575F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var37 = var35.addOrReplaceChild(
         "v26",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.4712F, -0.092F, -0.4712F, 0.9424F, 0.184F, 0.9424F),
         PartPose.offsetAndRotation(0.0F, -1.335F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var38 = var2.addOrReplaceChild(
         "rotor2",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(-4.8F, -1.85F, -4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var39 = var38.addOrReplaceChild(
         "v27",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var40 = var38.addOrReplaceChild(
         "bl28",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var41 = var38.addOrReplaceChild(
         "bl29",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F)
      );
      PartDefinition var42 = var38.addOrReplaceChild(
         "bl30",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.1888F, 0.0F)
      );
      PartDefinition var43 = var2.addOrReplaceChild(
         "arm3",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.45F, -0.25F, -3.74F, 0.9F, 0.5F, 3.74F)
            .texOffs(64, 0)
            .addBox(-0.342F, -0.225F, -6.8F, 0.684F, 0.45F, 3.062F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 5.4978F, 0.0F)
      );
      PartDefinition var44 = var2.addOrReplaceChild(
         "motor3",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-0.95F, -1.25F, -0.95F, 1.9F, 1.35F, 1.9F)
            .texOffs(96, 96)
            .addBox(-0.589F, -1.43F, -0.589F, 1.178F, 0.19F, 1.178F),
         PartPose.offsetAndRotation(4.8F, 0.0F, -4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var45 = var44.addOrReplaceChild(
         "v31",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.76F, -0.672F, -0.76F, 1.52F, 1.344F, 1.52F),
         PartPose.offsetAndRotation(0.0F, -0.575F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var46 = var44.addOrReplaceChild(
         "v32",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.4712F, -0.092F, -0.4712F, 0.9424F, 0.184F, 0.9424F),
         PartPose.offsetAndRotation(0.0F, -1.335F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var47 = var2.addOrReplaceChild(
         "rotor3",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(4.8F, -1.85F, -4.8F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var48 = var47.addOrReplaceChild(
         "v33",
         CubeListBuilder.create().texOffs(96, 96).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var49 = var47.addOrReplaceChild(
         "bl34",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F)
      );
      PartDefinition var50 = var47.addOrReplaceChild(
         "bl35",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition var51 = var47.addOrReplaceChild(
         "bl36",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.475F, -0.055F, -1.3667F, 0.95F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.35F, -0.055F, -2.3833F, 0.7F, 0.11F, 1.0187F)
            .texOffs(64, 0)
            .addBox(-0.225F, -0.055F, -3.4F, 0.45F, 0.11F, 1.0187F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.236F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createFpv10() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-1.45F, -0.837F, -3.4F, 2.9F, 0.034F, 6.8F)
            .texOffs(0, 0)
            .addBox(-1.297F, -0.99F, -3.398F, 2.594F, 0.34F, 6.796F)
            .texOffs(0, 0)
            .addBox(-1.45F, 0.323F, -3.4F, 2.9F, 0.034F, 6.8F)
            .texOffs(0, 0)
            .addBox(-1.297F, 0.17F, -3.398F, 2.594F, 0.34F, 6.796F)
            .texOffs(32, 32)
            .addBox(-1.32F, -0.66F, -2.84F, 0.28F, 1.0F, 0.28F)
            .texOffs(32, 32)
            .addBox(-1.32F, -0.66F, 2.56F, 0.28F, 1.0F, 0.28F)
            .texOffs(32, 32)
            .addBox(1.04F, -0.66F, -2.84F, 0.28F, 1.0F, 0.28F)
            .texOffs(32, 32)
            .addBox(1.04F, -0.66F, 2.56F, 0.28F, 1.0F, 0.28F)
            .texOffs(32, 0)
            .addBox(-1.05F, -0.59F, -2.0F, 2.1F, 0.38F, 3.9F)
            .texOffs(32, 0)
            .addBox(-0.9F, -0.74F, -1.998F, 1.8F, 0.68F, 3.896F)
            .texOffs(64, 0)
            .addBox(-1.2F, -3.0F, -2.4F, 2.4F, 1.9F, 4.7F)
            .texOffs(32, 0)
            .addBox(-1.26F, -3.06F, -1.9F, 2.52F, 2.02F, 0.34F)
            .texOffs(32, 0)
            .addBox(-1.26F, -3.06F, -0.3F, 2.52F, 2.02F, 0.34F)
            .texOffs(96, 32)
            .addBox(-0.9F, -2.75F, -2.55F, 1.8F, 1.4F, 0.15F)
            .texOffs(96, 32)
            .addBox(-0.9F, -2.75F, 2.3F, 1.8F, 1.4F, 0.15F)
            .texOffs(32, 32)
            .addBox(-0.1F, -4.45F, 1.6F, 0.2F, 2.0F, 0.2F)
            .texOffs(64, 32)
            .addBox(-0.28F, -4.88F, 1.5F, 0.56F, 0.36F, 0.4F)
            .texOffs(64, 32)
            .addBox(-0.18F, -4.98F, 1.502F, 0.36F, 0.56F, 0.396F)
            .texOffs(96, 0)
            .addBox(-0.28F, 1.47F, -5.5F, 0.56F, 0.56F, 0.7F)
            .texOffs(96, 0)
            .addBox(-0.5F, 1.25F, -4.8F, 1.0F, 1.0F, 0.8F)
            .texOffs(96, 0)
            .addBox(-0.75F, 1.0F, -4.0F, 1.5F, 1.5F, 0.8F)
            .texOffs(96, 0)
            .addBox(-0.95F, 0.8F, -3.2F, 1.9F, 1.9F, 0.8F)
            .texOffs(96, 0)
            .addBox(-1.05F, 0.7F, -2.4F, 2.1F, 2.1F, 0.8F)
            .texOffs(96, 0)
            .addBox(-1.1F, 0.65F, -1.6F, 2.2F, 2.2F, 2.0F)
            .texOffs(96, 0)
            .addBox(-0.9F, 0.85F, 0.4F, 1.8F, 1.8F, 0.8F)
            .texOffs(96, 0)
            .addBox(-0.58F, 1.17F, 1.2F, 1.16F, 1.16F, 2.2F)
            .texOffs(96, 32)
            .addBox(-1.2F, 0.55F, -1.55F, 2.4F, 2.4F, 0.55F)
            .texOffs(96, 32)
            .addBox(-1.2F, 0.55F, 0.2F, 2.4F, 2.4F, 0.55F)
            .texOffs(0, 32)
            .addBox(-0.42F, 1.33F, 3.4F, 0.84F, 0.84F, 0.6F)
            .texOffs(32, 0)
            .addBox(-0.28F, 1.47F, 4.0F, 0.56F, 0.56F, 0.35F)
            .texOffs(96, 32)
            .addBox(-0.4F, 0.3F, -1.5F, 0.8F, 0.6F, 0.7F)
            .texOffs(96, 32)
            .addBox(-0.4F, 0.3F, 0.3F, 0.8F, 0.6F, 0.7F)
            .texOffs(0, 32)
            .addBox(-1.5F, 1.675F, 2.7F, 3.0F, 0.15F, 1.3F)
            .texOffs(0, 32)
            .addBox(-1.0F, 1.675F, 4.0F, 2.0F, 0.15F, 0.5F)
            .texOffs(0, 32)
            .addBox(-0.075F, 0.25F, 2.7F, 0.15F, 3.0F, 1.3F)
            .texOffs(0, 32)
            .addBox(-0.075F, 0.75F, 4.0F, 0.15F, 2.0F, 0.5F),
         PartPose.offsetAndRotation(0.0F, -2.73F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "cam",
         CubeListBuilder.create()
            .texOffs(96, 32)
            .addBox(-0.72F, -0.33F, -0.9F, 1.44F, 0.66F, 1.35F)
            .texOffs(96, 32)
            .addBox(-0.5F, -0.55F, -0.898F, 1.0F, 1.1F, 1.346F)
            .texOffs(0, 64)
            .addBox(-0.34F, -0.34F, -1.1F, 0.68F, 0.68F, 0.2F)
            .texOffs(32, 0)
            .addBox(-0.24F, -0.24F, -1.18F, 0.48F, 0.48F, 0.09F),
         PartPose.offsetAndRotation(0.0F, -0.7F, -3.55F, -0.28F, 0.0F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "t37",
         CubeListBuilder.create().texOffs(0, 64).addBox(-0.272F, -0.272F, -0.097F, 0.544F, 0.544F, 0.194F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var5 = var3.addOrReplaceChild(
         "t38",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.192F, -0.192F, -0.042F, 0.384F, 0.384F, 0.084F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -1.135F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "t39",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.224F, -0.224F, -0.347F, 0.448F, 0.448F, 0.694F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -5.15F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "t40",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.4F, -0.4F, -0.397F, 0.8F, 0.8F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -4.4F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var8 = var2.addOrReplaceChild(
         "t41",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.6F, -0.6F, -0.397F, 1.2F, 1.2F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -3.6F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "t42",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.76F, -0.76F, -0.397F, 1.52F, 1.52F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -2.8F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var10 = var2.addOrReplaceChild(
         "t43",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.84F, -0.84F, -0.397F, 1.68F, 1.68F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -2.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var11 = var2.addOrReplaceChild(
         "t44",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.88F, -0.88F, -0.997F, 1.76F, 1.76F, 1.994F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -0.6F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var12 = var2.addOrReplaceChild(
         "t45",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.72F, -0.72F, -0.397F, 1.44F, 1.44F, 0.794F),
         PartPose.offsetAndRotation(0.0F, 1.75F, 0.8F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var13 = var2.addOrReplaceChild(
         "t46",
         CubeListBuilder.create().texOffs(96, 0).addBox(-0.464F, -0.464F, -1.097F, 0.928F, 0.928F, 2.194F),
         PartPose.offsetAndRotation(0.0F, 1.75F, 2.3F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var14 = var2.addOrReplaceChild(
         "t47",
         CubeListBuilder.create().texOffs(96, 32).addBox(-0.96F, -0.96F, -0.272F, 1.92F, 1.92F, 0.544F),
         PartPose.offsetAndRotation(0.0F, 1.75F, -1.275F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var15 = var2.addOrReplaceChild(
         "t48",
         CubeListBuilder.create().texOffs(96, 32).addBox(-0.96F, -0.96F, -0.272F, 1.92F, 1.92F, 0.544F),
         PartPose.offsetAndRotation(0.0F, 1.75F, 0.475F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var16 = var2.addOrReplaceChild(
         "t49",
         CubeListBuilder.create().texOffs(0, 32).addBox(-0.336F, -0.336F, -0.297F, 0.672F, 0.672F, 0.594F),
         PartPose.offsetAndRotation(0.0F, 1.75F, 3.7F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var17 = var2.addOrReplaceChild(
         "t50",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.224F, -0.224F, -0.172F, 0.448F, 0.448F, 0.344F),
         PartPose.offsetAndRotation(0.0F, 1.75F, 4.175F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var18 = var2.addOrReplaceChild(
         "arm0",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.4F, -0.225F, -3.41F, 0.8F, 0.45F, 3.41F)
            .texOffs(0, 0)
            .addBox(-0.304F, -0.2025F, -6.2F, 0.608F, 0.405F, 2.792F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var19 = var2.addOrReplaceChild(
         "motor0",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-0.85F, -1.15F, -0.85F, 1.7F, 1.25F, 1.7F)
            .texOffs(32, 0)
            .addBox(-0.527F, -1.33F, -0.527F, 1.054F, 0.19F, 1.054F),
         PartPose.offsetAndRotation(4.37F, 0.0F, 4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var20 = var19.addOrReplaceChild(
         "v51",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.68F, -0.622F, -0.68F, 1.36F, 1.244F, 1.36F),
         PartPose.offsetAndRotation(0.0F, -0.525F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var21 = var19.addOrReplaceChild(
         "v52",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.4216F, -0.092F, -0.4216F, 0.8432F, 0.184F, 0.8432F),
         PartPose.offsetAndRotation(0.0F, -1.235F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var22 = var2.addOrReplaceChild(
         "rotor0",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(4.37F, -1.75F, 4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var23 = var22.addOrReplaceChild(
         "v53",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var24 = var22.addOrReplaceChild(
         "bl54",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var25 = var22.addOrReplaceChild(
         "bl55",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F)
      );
      PartDefinition var26 = var22.addOrReplaceChild(
         "bl56",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.1888F, 0.0F)
      );
      PartDefinition var27 = var2.addOrReplaceChild(
         "arm1",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.4F, -0.225F, -3.41F, 0.8F, 0.45F, 3.41F)
            .texOffs(0, 0)
            .addBox(-0.304F, -0.2025F, -6.2F, 0.608F, 0.405F, 2.792F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 2.3562F, 0.0F)
      );
      PartDefinition var28 = var2.addOrReplaceChild(
         "motor1",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-0.85F, -1.15F, -0.85F, 1.7F, 1.25F, 1.7F)
            .texOffs(32, 0)
            .addBox(-0.527F, -1.33F, -0.527F, 1.054F, 0.19F, 1.054F),
         PartPose.offsetAndRotation(-4.37F, 0.0F, 4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var29 = var28.addOrReplaceChild(
         "v57",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.68F, -0.622F, -0.68F, 1.36F, 1.244F, 1.36F),
         PartPose.offsetAndRotation(0.0F, -0.525F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var30 = var28.addOrReplaceChild(
         "v58",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.4216F, -0.092F, -0.4216F, 0.8432F, 0.184F, 0.8432F),
         PartPose.offsetAndRotation(0.0F, -1.235F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var31 = var2.addOrReplaceChild(
         "rotor1",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(-4.37F, -1.75F, 4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var32 = var31.addOrReplaceChild(
         "v59",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var33 = var31.addOrReplaceChild(
         "bl60",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F)
      );
      PartDefinition var34 = var31.addOrReplaceChild(
         "bl61",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition var35 = var31.addOrReplaceChild(
         "bl62",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.236F, 0.0F)
      );
      PartDefinition var36 = var2.addOrReplaceChild(
         "arm2",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.4F, -0.225F, -3.41F, 0.8F, 0.45F, 3.41F)
            .texOffs(0, 0)
            .addBox(-0.304F, -0.2025F, -6.2F, 0.608F, 0.405F, 2.792F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 3.927F, 0.0F)
      );
      PartDefinition var37 = var2.addOrReplaceChild(
         "motor2",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-0.85F, -1.15F, -0.85F, 1.7F, 1.25F, 1.7F)
            .texOffs(32, 0)
            .addBox(-0.527F, -1.33F, -0.527F, 1.054F, 0.19F, 1.054F),
         PartPose.offsetAndRotation(-4.37F, 0.0F, -4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var38 = var37.addOrReplaceChild(
         "v63",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.68F, -0.622F, -0.68F, 1.36F, 1.244F, 1.36F),
         PartPose.offsetAndRotation(0.0F, -0.525F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var39 = var37.addOrReplaceChild(
         "v64",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.4216F, -0.092F, -0.4216F, 0.8432F, 0.184F, 0.8432F),
         PartPose.offsetAndRotation(0.0F, -1.235F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var40 = var2.addOrReplaceChild(
         "rotor2",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(-4.37F, -1.75F, -4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var41 = var40.addOrReplaceChild(
         "v65",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var42 = var40.addOrReplaceChild(
         "bl66",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var43 = var40.addOrReplaceChild(
         "bl67",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F)
      );
      PartDefinition var44 = var40.addOrReplaceChild(
         "bl68",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.1888F, 0.0F)
      );
      PartDefinition var45 = var2.addOrReplaceChild(
         "arm3",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.4F, -0.225F, -3.41F, 0.8F, 0.45F, 3.41F)
            .texOffs(0, 0)
            .addBox(-0.304F, -0.2025F, -6.2F, 0.608F, 0.405F, 2.792F),
         PartPose.offsetAndRotation(0.0F, -0.2F, 0.0F, 0.0F, 5.4978F, 0.0F)
      );
      PartDefinition var46 = var2.addOrReplaceChild(
         "motor3",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-0.85F, -1.15F, -0.85F, 1.7F, 1.25F, 1.7F)
            .texOffs(32, 0)
            .addBox(-0.527F, -1.33F, -0.527F, 1.054F, 0.19F, 1.054F),
         PartPose.offsetAndRotation(4.37F, 0.0F, -4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var47 = var46.addOrReplaceChild(
         "v69",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.68F, -0.622F, -0.68F, 1.36F, 1.244F, 1.36F),
         PartPose.offsetAndRotation(0.0F, -0.525F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var48 = var46.addOrReplaceChild(
         "v70",
         CubeListBuilder.create().texOffs(32, 0).addBox(-0.4216F, -0.092F, -0.4216F, 0.8432F, 0.184F, 0.8432F),
         PartPose.offsetAndRotation(0.0F, -1.235F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var49 = var2.addOrReplaceChild(
         "rotor3",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.42F, -0.28F, -0.42F, 0.84F, 0.6F, 0.84F),
         PartPose.offsetAndRotation(4.37F, -1.75F, -4.37F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var50 = var49.addOrReplaceChild(
         "v71",
         CubeListBuilder.create().texOffs(32, 32).addBox(-0.336F, -0.297F, -0.336F, 0.672F, 0.594F, 0.672F),
         PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition var51 = var49.addOrReplaceChild(
         "bl72",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F)
      );
      PartDefinition var52 = var49.addOrReplaceChild(
         "bl73",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition var53 = var49.addOrReplaceChild(
         "bl74",
         CubeListBuilder.create()
            .texOffs(32, 64)
            .addBox(-0.475F, -0.055F, -1.3F, 0.95F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.35F, -0.055F, -2.25F, 0.7F, 0.11F, 0.952F)
            .texOffs(32, 64)
            .addBox(-0.225F, -0.055F, -3.2F, 0.45F, 0.11F, 0.952F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.236F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }
}
