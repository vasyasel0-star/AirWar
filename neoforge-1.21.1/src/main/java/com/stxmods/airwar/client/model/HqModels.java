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

public final class HqModels {
   private HqModels() {
   }

   private static void oct(CubeListBuilder var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7) {
      var0.texOffs(var1, var2).addBox(-var5 / 2.0F, var7 - 0.31F * var6, var3, var5, 0.62F * var6, var4);
      var0.texOffs(var1, var2).addBox(-0.31F * var5, var7 - var6 / 2.0F, var3, 0.62F * var5, var6, var4);
   }

   private static void bx(CubeListBuilder var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.texOffs(var1, var2).addBox(var3, var4, var5, var6, var7, var8);
   }

   public static LayerDefinition gerbera() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();
      float var3 = -27.0F;
      float var4 = -14.0F;

      for (float var5 = var3; var5 < var4 - 0.01F; var5++) {
         float var6 = (var5 + 0.5F - var3) / (var4 - var3);
         float var7 = (float)Math.sqrt(1.0 - Math.pow(1.0 - (double)var6, 2.2));
         float var8 = Math.max(1.4F, 6.0F * var7);
         float var9 = Math.max(1.4F, 5.0F * var7);
         float var10 = -3.5F - 0.3F * (1.0F - var6);
         boolean var11 = var5 < -23.9F;
         oct(var2, var11 ? 0 : 0, var11 ? 200 : 0, var5, 1.0F, var8, var9, var10);
      }

      float[][] var17 = new float[][]{{-14.0F, -9.0F, 0.0F}, {-9.0F, -7.8F, 1.0F}, {-7.8F, 2.0F, 0.0F}, {2.0F, 3.4F, 1.0F}, {3.4F, 14.0F, 0.0F}};

      for (float[] var35 : var17) {
         oct(var2, (int)var35[2] == 1 ? 50 : 0, (int)var35[2] == 1 ? 200 : 0, var35[0], var35[1] - var35[0], 6.0F, 5.0F, -3.5F);
      }

      for (float var19 = 14.0F; var19 < 18.99F; var19++) {
         float var23 = (var19 + 0.5F - 14.0F) / 5.0F;
         float var28 = (float)Math.sqrt(Math.max(0.0, 1.0 - (double)(var23 * var23)));
         float var36 = 2.4F + 3.6F * var28;
         float var41 = 2.4F + 2.6F * var28;
         float var46 = -3.5F - 1.1F * var23;
         oct(var2, 0, 0, var19, 1.0F, var36, var41, var46);
      }

      oct(var2, 0, 200, 19.0F, 2.3F, 2.2F, 2.2F, -4.6F);

      for (byte var20 = -1; var20 <= 1; var20 += 2) {
         for (float var24 = 0.5F; var24 < 18.99F; var24 += 0.5F) {
            float var29 = var24 + 0.25F;
            float var37 = -10.0F + 1.0F * var29;
            float var42 = 16.0F - 0.1F * var29;
            float var47 = 1.2F;
            float var12 = 19.0F - var47;
            if (var29 > var12) {
               float var13 = (float)(1.0 - Math.sqrt(Math.max(0.0, 1.0 - Math.pow((double)((var29 - var12) / var47), 2.0))));
               var37 += var47 * var13;
               var42 -= var47 * var13;
            }

            if (!(var42 - var37 < 0.8F)) {
               float var53 = var42 - var37;
               int var14 = Math.round(65.0F - var53);
               int var15 = Math.round(70.0F - var53);
               float var16 = var20 > 0 ? var24 : -(var24 + 0.5F);
               var2.texOffs(var14, var15).addBox(var16, -2.6F, var37, 0.5F, 1.2F, var53);
            }
         }
      }

      float[] var21 = new float[]{-13.0F, -9.5F, -6.0F, -2.5F, 1.0F, 4.5F};

      for (byte var25 = -1; var25 <= 1; var25 += 2) {
         for (float var48 : var21) {
            bx(var2, 0, 200, (float)var25 * 1.6F - 0.25F, -6.15F, var48, 0.5F, 0.15F, 2.4F);
         }
      }

      float[][] var26 = new float[][]{{-6.0F, 3.0F}, {-1.0F, 3.0F}, {4.0F, 3.0F}, {9.0F, 3.0F}};

      for (byte var31 = -1; var31 <= 1; var31 += 2) {
         for (float[] var51 : var26) {
            bx(var2, 0, 200, (float)var31 * 3.5F - 0.25F, -2.75F, var51[0], 0.5F, 0.15F, var51[1]);
         }
      }

      for (byte var32 = -1; var32 <= 1; var32 += 2) {
         bx(var2, 0, 200, (float)var32 * 9.0F - 0.8F, -2.75F, 9.5F, 1.6F, 0.15F, 2.2F);
         bx(var2, 0, 200, (float)var32 * 14.0F - 0.8F, -2.75F, 9.0F, 1.6F, 0.15F, 2.2F);
      }

      for (int var33 = 0; var33 < 22; var33++) {
         float var40 = (float)var33 / 21.0F;
         float var45 = -5.6F - 0.5F * (float)var33;
         float var50 = 3.5F + 7.2F * var40;
         float var52 = 14.0F - 0.4F * var40;
         boolean var54 = var33 >= 20;
         var2.texOffs(var54 ? 100 : 0, var54 ? 200 : 0).addBox(-0.4F, var45 - 0.5F, var50, 0.8F, 0.5F, var52 - var50);
      }

      PartDefinition gerberaBody = var1.addOrReplaceChild("body", var2, PartPose.offset(0.0F, -3.0F, 0.0F));
      CubeListBuilder var34 = CubeListBuilder.create();
      bx(var34, 150, 200, -3.5F, -0.6F, -0.3F, 7.0F, 1.2F, 0.5F);
      bx(var34, 0, 200, -0.9F, -0.9F, -1.0F, 1.8F, 1.8F, 2.0F);
      gerberaBody.addOrReplaceChild("propeller", var34, PartPose.offset(0.0F, -4.6F, 21.9F));
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition bayraktar() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();
      float var3 = -43.0F;
      float var4 = -18.0F;

      for (float var5 = var3; var5 < var4 - 0.01F; var5++) {
         float var6 = (var5 + 0.5F - var3) / (var4 - var3);
         float var7 = (float)Math.pow((double)var6, 0.5);
         var7 = var7 * 0.75F + 0.25F;
         float var8 = Math.max(1.6F, 8.8F * var7);
         float var9 = Math.max(1.6F, 10.8F * var7);
         float var10 = -5.0F - var9 * 0.5F;
         boolean var11 = (int)(var5 + 43.0F) % 6 == 5;
         oct(var2, var11 ? 70 : 0, var11 ? 130 : 130, var5, 1.0F, var8, var9, var10);
      }

      bx(var2, 204, 0, -4.5F, -16.0F, -18.0F, 9.0F, 11.0F, 16.0F);
      bx(var2, 44, 51, -3.5F, -15.0F, -2.0F, 7.0F, 10.0F, 14.0F);
      bx(var2, 214, 51, -2.5F, -14.0F, 12.0F, 5.0F, 7.0F, 8.0F);
      bx(var2, 52, 89, -2.0F, -14.0F, -20.0F, 4.0F, 2.0F, 2.0F);
      bx(var2, 146, 75, -1.0F, -9.0F, -30.0F, 2.0F, 1.0F, 2.0F);
      bx(var2, 208, 101, -1.0F, -6.0F, -31.0F, 2.0F, 1.0F, 2.0F);
      bx(var2, 81, 90, -1.25F, -5.5F, -33.0F, 2.5F, 2.5F, 2.5F);
      bx(var2, 86, 51, 4.0F, -15.5F, -17.0F, 18.0F, 2.0F, 14.0F);
      bx(var2, 26, 75, 22.0F, -15.5F, -17.0F, 18.0F, 2.0F, 12.0F);
      bx(var2, 178, 75, 40.0F, -15.5F, -17.0F, 16.0F, 2.0F, 10.0F);
      bx(var2, 96, 89, 56.0F, -15.5F, -17.0F, 12.0F, 2.0F, 8.0F);
      bx(var2, 150, 51, -22.0F, -15.5F, -17.0F, 18.0F, 2.0F, 14.0F);
      bx(var2, 86, 75, -40.0F, -15.5F, -17.0F, 18.0F, 2.0F, 12.0F);
      bx(var2, 0, 89, -56.0F, -15.5F, -17.0F, 16.0F, 2.0F, 10.0F);
      bx(var2, 136, 89, -68.0F, -15.5F, -17.0F, 12.0F, 2.0F, 8.0F);
      bx(var2, 84, 101, 25.0F, -13.5F, -13.0F, 2.0F, 3.0F, 6.0F);
      bx(var2, 100, 101, 36.0F, -13.5F, -12.0F, 2.0F, 3.0F, 6.0F);
      bx(var2, 116, 101, -27.0F, -13.5F, -13.0F, 2.0F, 3.0F, 6.0F);
      bx(var2, 132, 101, -38.0F, -13.5F, -12.0F, 2.0F, 3.0F, 6.0F);
      bx(var2, 0, 0, 16.5F, -13.5F, -16.0F, 3.0F, 3.0F, 48.0F);
      bx(var2, 102, 0, -19.5F, -13.5F, -16.0F, 3.0F, 3.0F, 48.0F);
      PartDefinition var12 = var1.addOrReplaceChild("body", var2, PartPose.offset(0.0F, -3.0F, 0.0F));
      gear(var12, "gear_nose", 0.0F, -22.0F, 0.0F, 140, 130, 210, 130);
      gear(var12, "gear_r", 4.6F, -7.5F, -0.13F, 140, 130, 210, 130);
      gear(var12, "gear_l", -4.6F, -7.5F, 0.13F, 140, 130, 210, 130);
      CubeListBuilder var13 = CubeListBuilder.create();
      bx(var13, 216, 101, -8.0F, -1.0F, 0.0F, 16.0F, 2.0F, 1.0F);
      bx(var13, 188, 101, -1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 3.0F);
      var12.addOrReplaceChild("propeller", var13, PartPose.offset(0.0F, -10.0F, 22.0F));
      CubeListBuilder var15 = CubeListBuilder.create();
      bx(var15, 176, 89, -21.0F, -0.5F, -4.5F, 24.0F, 1.0F, 9.0F);
      var1.addOrReplaceChild("tail_r", var15, PartPose.offsetAndRotation(18.0F, -12.0F, 29.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
      CubeListBuilder var16 = CubeListBuilder.create();
      bx(var16, 0, 101, -3.0F, -0.5F, -4.5F, 24.0F, 1.0F, 9.0F);
      var1.addOrReplaceChild("tail_l", var16, PartPose.offsetAndRotation(-18.0F, -12.0F, 29.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
      return LayerDefinition.create(var0, 256, 256);
   }

   private static void gear(PartDefinition var0, String var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8) {
      float var9 = var2 >= 0.0F ? 1.0F : -1.0F;
      CubeListBuilder var10 = CubeListBuilder.create();
      var10.texOffs(var7, var8).addBox(-1.3F, -1.0F, -2.0F, 2.6F, 1.4F, 4.0F);
      var0.addOrReplaceChild(var1 + "_fair", var10, PartPose.offset(var2 * 0.75F, -5.2F, var3));
      CubeListBuilder var11 = CubeListBuilder.create();
      var11.texOffs(var7, var8).addBox(-0.45F, 0.0F, -0.45F, 0.9F, 4.0F, 0.9F);
      var0.addOrReplaceChild(var1 + "_strut", var11, PartPose.offsetAndRotation(var2 * 0.75F, -5.2F, var3, 0.0F, 0.0F, var4));
      float var12 = var2 * 0.75F + (float)Math.sin((double)(-var4)) * 0.0F + (var2 == 0.0F ? 0.0F : var9 * 0.45F * 0.0F);
      float var13 = var2 * 0.75F - (float)Math.sin((double)var4) * 4.0F;
      float var14 = -5.2F + (float)Math.cos((double)var4) * 4.0F;
      CubeListBuilder var15 = CubeListBuilder.create();
      var15.texOffs(var5, var6).addBox(-0.8F, -1.45F, -1.45F, 1.6F, 2.9F, 2.9F);
      var0.addOrReplaceChild(var1 + "_w1", var15, PartPose.offset(var13, var14 - 0.2F, var3));
      CubeListBuilder var16 = CubeListBuilder.create();
      var16.texOffs(var5, var6).addBox(-0.8F, -1.45F, -1.45F, 1.6F, 2.9F, 2.9F);
      var0.addOrReplaceChild(var1 + "_w2", var16, PartPose.offsetAndRotation(var13, var14 - 0.2F, var3, (float) (Math.PI / 4), 0.0F, 0.0F));
      CubeListBuilder var17 = CubeListBuilder.create();
      var17.texOffs(var7, var8).addBox(-0.95F, -0.5F, -0.5F, 1.9F, 1.0F, 1.0F);
      var0.addOrReplaceChild(var1 + "_hub", var17, PartPose.offset(var13, var14 - 0.2F, var3));
   }
}
