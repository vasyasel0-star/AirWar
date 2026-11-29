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

public final class GarpiyaModel {
   private static final int SK_V = 60;
   private static final int STEEL_U = 0;
   private static final int STEEL_V = 132;
   private static final int BLACK_U = 0;
   private static final int BLACK_V = 144;
   private static int counter;

   private GarpiyaModel() {
   }

   private static int skinV(float var0) {
      return (int)(60.0F + var0 + 27.0F);
   }

   private static void prism(PartDefinition var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
      float var9 = (float)(2.0 * (double)var5 * Math.tan(Math.PI / (2.0 * (double)var6))) + 0.03F;

      for (int var10 = 0; var10 < var6; var10++) {
         CubeListBuilder var11 = CubeListBuilder.create().texOffs(var7, var8).addBox(-var9 / 2.0F, -var5, var3, var9, 2.0F * var5, var4);
         var0.addOrReplaceChild(
            "g" + counter++, var11, PartPose.offsetAndRotation(var1, var2, 0.0F, 0.0F, 0.0F, (float)(Math.PI * (double)var10 / (double)var6))
         );
      }
   }

   private static void skin(PartDefinition var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      prism(var0, var1, var2, var3, var4, var5, var6, 0, skinV(var3));
   }

   private static int sides(float var0) {
      return var0 >= 1.6F ? 8 : (var0 >= 1.0F ? 5 : 3);
   }

   private static void rings(PartDefinition var0, float var1, float var2, float[][] var3) {
      for (float[] var7 : var3) {
         skin(var0, var1, var2, var7[0], var7[1], var7[2], sides(var7[2]));
      }
   }

   private static CubeListBuilder wing() {
      CubeListBuilder var0 = CubeListBuilder.create();

      for (int var1 = 0; var1 < 2; var1++) {
         for (int var2 = 0; var2 < 84; var2++) {
            float var3 = 2.0F + (float)var2 * 0.25F;
            float var4 = var3 + 0.125F;
            float var5 = -10.0F + 1.55F * (var4 - 2.5F);
            float var6 = 3.0F - 1.8F * Math.min(1.0F, Math.max(0.0F, (var4 - 5.0F) / 18.0F));
            float var7 = var1 == 0 ? var3 : -var3 - 0.25F;
            var0.texOffs(0, skinV(var5)).addBox(var7, -1.0F - var6, var5, 0.25F, var6, 22.0F - var5);
         }
      }

      return var0;
   }

   public static LayerDefinition createGarpiyaA1() {
      counter = 0;
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild("body", wing(), PartPose.offset(0.0F, -3.0F, 0.0F));
      skin(var2, 0.0F, -3.5F, -20.0F, 48.0F, 2.5F, 8);
      rings(var2, 0.0F, -3.5F, new float[][]{{-21.5F, 1.5F, 2.4F}, {-23.0F, 1.5F, 2.1F}, {-24.4F, 1.4F, 1.7F}, {-25.6F, 1.2F, 1.2F}, {-26.5F, 0.9F, 0.75F}});
      float var3 = -7.0F;
      skin(var2, 0.0F, var3, 15.0F, 11.0F, 2.0F, 6);
      rings(var2, 0.0F, var3, new float[][]{{13.6F, 0.7F, 0.9F}, {14.3F, 0.7F, 1.6F}, {26.0F, 1.0F, 1.5F}, {27.0F, 0.8F, 1.0F}});
      rings(var2, 0.0F, -3.5F, new float[][]{{28.0F, 1.4F, 2.3F}, {29.4F, 1.2F, 1.8F}, {30.6F, 0.9F, 1.2F}});
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(147, 155).addBox(-1.2F, -3.0F, 0.0F, 1.0F, 3.0F, 4.5F),
         PartPose.offsetAndRotation(22.2F, -1.0F, 17.5F, 0.0F, 0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(57, 171).addBox(-1.2F, -5.0F, 1.0F, 1.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(22.2F, -1.0F, 17.5F, 0.0F, 0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(166, 155).addBox(-0.8F, -3.0F, 0.0F, 1.0F, 3.0F, 4.5F),
         PartPose.offsetAndRotation(-22.2F, -1.0F, 17.5F, 0.0F, 0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(72, 171).addBox(-0.8F, -5.0F, 1.0F, 1.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-22.2F, -1.0F, 17.5F, 0.0F, 0.0F, -0.3142F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(141, 181).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 2.0F, 1.0F).texOffs(160, 181).addBox(-8.0F, 0.0F, 0.0F, 16.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -3.5F, 32.8F)
      );
      prism(var4, 0.0F, 0.0F, -1.0F, 2.0F, 1.5F, 4, 0, 132);
      prism(var4, 0.0F, 0.0F, 1.0F, 0.8F, 0.9F, 3, 0, 132);
      prism(var4, 0.0F, 0.0F, -1.7F, 0.7F, 1.0F, 3, 0, 132);
      return LayerDefinition.create(var0, 256, 256);
   }
}
