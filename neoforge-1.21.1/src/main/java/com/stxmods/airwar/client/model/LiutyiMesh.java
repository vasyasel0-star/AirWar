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

public final class LiutyiMesh {
   private static final float[][] REST = new float[][]{
      {0.0F, 0.0F, -2.5F, -2.0F, -25.0F, 5.0F, 5.0F, 5.0F},
      {0.0F, 128.0F, -1.5F, 3.0F, -24.0F, 3.0F, 1.5F, 3.0F},
      {60.0F, 17.0F, 5.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {60.0F, 17.0F, -6.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {61.0F, 17.0F, 6.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {61.0F, 17.0F, -7.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {62.0F, 17.0F, 7.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {62.0F, 17.0F, -8.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {63.0F, 17.0F, 8.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {63.0F, 17.0F, -9.0F, -12.0F, -13.0F, 1.0F, 3.0F, 15.0F},
      {65.0F, 17.0F, 9.0F, -12.0F, -13.0F, 1.0F, 3.0F, 14.0F},
      {65.0F, 17.0F, -10.0F, -12.0F, -13.0F, 1.0F, 3.0F, 14.0F},
      {66.0F, 17.0F, 10.0F, -12.0F, -13.0F, 1.0F, 3.0F, 14.0F},
      {66.0F, 17.0F, -11.0F, -12.0F, -13.0F, 1.0F, 3.0F, 14.0F},
      {68.0F, 18.0F, 11.0F, -12.0F, -12.0F, 1.0F, 3.0F, 13.0F},
      {68.0F, 18.0F, -12.0F, -12.0F, -12.0F, 1.0F, 3.0F, 13.0F},
      {69.0F, 18.0F, 12.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {69.0F, 18.0F, -13.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {70.0F, 18.0F, 13.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {70.0F, 18.0F, -14.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {71.0F, 18.0F, 14.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {71.0F, 18.0F, -15.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {72.0F, 18.0F, 15.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {72.0F, 18.0F, -16.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {73.0F, 18.0F, 16.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {73.0F, 18.0F, -17.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {74.0F, 18.0F, 17.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {74.0F, 18.0F, -18.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {75.0F, 18.0F, 18.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {75.0F, 18.0F, -19.0F, -11.0F, -12.0F, 1.0F, 2.0F, 13.0F},
      {77.0F, 19.0F, 19.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {77.0F, 19.0F, -20.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {78.0F, 19.0F, 20.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {78.0F, 19.0F, -21.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {79.0F, 19.0F, 21.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {79.0F, 19.0F, -22.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {80.0F, 19.0F, 22.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {80.0F, 19.0F, -23.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {81.0F, 19.0F, 23.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {81.0F, 19.0F, -24.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {82.0F, 19.0F, 24.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {82.0F, 19.0F, -25.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {83.0F, 19.0F, 25.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {83.0F, 19.0F, -26.0F, -11.0F, -11.0F, 1.0F, 2.0F, 12.0F},
      {85.0F, 20.0F, 26.0F, -11.0F, -10.0F, 1.0F, 2.0F, 11.0F},
      {85.0F, 20.0F, -27.0F, -11.0F, -10.0F, 1.0F, 2.0F, 11.0F},
      {86.0F, 20.0F, 27.0F, -11.0F, -10.0F, 1.0F, 2.0F, 11.0F},
      {86.0F, 20.0F, -28.0F, -11.0F, -10.0F, 1.0F, 2.0F, 11.0F},
      {88.0F, 20.0F, 28.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {88.0F, 20.0F, -29.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {89.0F, 20.0F, 29.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {89.0F, 20.0F, -30.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {90.0F, 20.0F, 30.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {90.0F, 20.0F, -31.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {91.0F, 20.0F, 31.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {91.0F, 20.0F, -32.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {92.0F, 20.0F, 32.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {92.0F, 20.0F, -33.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {93.0F, 20.0F, 33.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {93.0F, 20.0F, -34.0F, -11.0F, -10.0F, 1.0F, 2.0F, 10.0F},
      {128.0F, 128.0F, 16.5F, -9.2F, -8.0F, 1.0F, 0.9F, 40.0F},
      {128.0F, 128.0F, 16.5F, -6.4F, -8.0F, 1.0F, 0.9F, 40.0F},
      {128.0F, 128.0F, 16.6F, -8.3F, -6.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, -2.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 2.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 6.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 10.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 14.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 18.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 22.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 26.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.6F, -8.3F, 30.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, 16.4F, -4.0F, 24.0F, 1.2F, 1.0F, 9.0F},
      {128.0F, 128.0F, 16.4F, -5.0F, 24.0F, 1.2F, 1.0F, 9.0F},
      {128.0F, 128.0F, 16.4F, -6.0F, 25.0F, 1.2F, 1.0F, 8.0F},
      {128.0F, 128.0F, 16.4F, -7.0F, 25.0F, 1.2F, 1.0F, 8.0F},
      {128.0F, 128.0F, 16.4F, -8.0F, 26.0F, 1.2F, 1.0F, 7.0F},
      {128.0F, 128.0F, 16.4F, -9.0F, 26.0F, 1.2F, 1.0F, 7.0F},
      {128.0F, 128.0F, 16.4F, -10.0F, 27.0F, 1.2F, 1.0F, 6.0F},
      {128.0F, 128.0F, 16.4F, -11.0F, 27.0F, 1.2F, 1.0F, 6.0F},
      {128.0F, 128.0F, 16.4F, -12.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, 16.4F, -13.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, 16.4F, -14.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, 16.4F, -15.0F, 29.0F, 1.2F, 1.0F, 4.0F},
      {128.0F, 128.0F, 16.4F, -16.0F, 29.0F, 1.2F, 1.0F, 4.0F},
      {128.0F, 128.0F, 16.4F, -17.0F, 30.0F, 1.2F, 1.0F, 3.0F},
      {128.0F, 128.0F, 16.4F, -18.0F, 30.0F, 1.2F, 1.0F, 3.0F},
      {128.0F, 128.0F, 16.4F, -19.0F, 31.0F, 1.2F, 1.0F, 2.0F},
      {128.0F, 128.0F, 16.4F, -20.0F, 31.0F, 1.2F, 1.0F, 2.0F},
      {128.0F, 128.0F, -17.5F, -9.2F, -8.0F, 1.0F, 0.9F, 40.0F},
      {128.0F, 128.0F, -17.5F, -6.4F, -8.0F, 1.0F, 0.9F, 40.0F},
      {128.0F, 128.0F, -17.4F, -8.3F, -6.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, -2.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 2.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 6.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 10.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 14.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 18.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 22.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 26.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.4F, -8.3F, 30.0F, 0.8F, 1.9F, 0.7F},
      {128.0F, 128.0F, -17.6F, -4.0F, 24.0F, 1.2F, 1.0F, 9.0F},
      {128.0F, 128.0F, -17.6F, -5.0F, 24.0F, 1.2F, 1.0F, 9.0F},
      {128.0F, 128.0F, -17.6F, -6.0F, 25.0F, 1.2F, 1.0F, 8.0F},
      {128.0F, 128.0F, -17.6F, -7.0F, 25.0F, 1.2F, 1.0F, 8.0F},
      {128.0F, 128.0F, -17.6F, -8.0F, 26.0F, 1.2F, 1.0F, 7.0F},
      {128.0F, 128.0F, -17.6F, -9.0F, 26.0F, 1.2F, 1.0F, 7.0F},
      {128.0F, 128.0F, -17.6F, -10.0F, 27.0F, 1.2F, 1.0F, 6.0F},
      {128.0F, 128.0F, -17.6F, -11.0F, 27.0F, 1.2F, 1.0F, 6.0F},
      {128.0F, 128.0F, -17.6F, -12.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, -17.6F, -13.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, -17.6F, -14.0F, 28.0F, 1.2F, 1.0F, 5.0F},
      {128.0F, 128.0F, -17.6F, -15.0F, 29.0F, 1.2F, 1.0F, 4.0F},
      {128.0F, 128.0F, -17.6F, -16.0F, 29.0F, 1.2F, 1.0F, 4.0F},
      {128.0F, 128.0F, -17.6F, -17.0F, 30.0F, 1.2F, 1.0F, 3.0F},
      {128.0F, 128.0F, -17.6F, -18.0F, 30.0F, 1.2F, 1.0F, 3.0F},
      {128.0F, 128.0F, -17.6F, -19.0F, 31.0F, 1.2F, 1.0F, 2.0F},
      {128.0F, 128.0F, -17.6F, -20.0F, 31.0F, 1.2F, 1.0F, 2.0F},
      {128.0F, 128.0F, -17.0F, -14.5F, 28.5F, 34.0F, 1.5F, 5.0F}
   };
   private static final float[][] PROP = new float[][]{
      {128.0F, 128.0F, -3.5F, -1.0F, 0.0F, 7.0F, 2.0F, 1.0F},
      {128.0F, 128.0F, -9.0F, 0.0F, 0.0F, 18.0F, 1.0F, 1.0F},
      {128.0F, 128.0F, -1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F}
   };
   private static final float CY = -6.0F;
   private static final int STRIPS = 7;
   private static final float A = 5.5F;
   private static final float B = 6.0F;
   private static final float N = 2.4F;
   private static final int BASE_U = 80;
   private static final int BASE_V = 212;
   private static final int SEAM_U = 80;
   private static final int SEAM_V = 235;

   private LiutyiMesh() {
   }

   private static void slice(CubeListBuilder var0, float var1, float var2, float var3, float var4, boolean var5) {
      float var6 = 2.0F * var4 / 7.0F;

      for (int var7 = 0; var7 < 7; var7++) {
         float var8 = -var4 + (float)var7 * var6;
         float var9 = Math.abs((var8 + var6 * 0.5F) / var4);
         if (var8 + var6 * 0.5F > 0.0F) {
            var9 = (float)Math.pow((double)var9, 3.0);
         }

         float var10 = var3 * (float)Math.pow(Math.max(1.0E-4, 1.0 - Math.pow((double)var9, 2.4F)), 0.41666665010982157);
         var0.texOffs(var5 ? 80 : 80, var5 ? 235 : 212).addBox(-var10, -var4 + var8, var1, 2.0F * var10, var6, var2);
      }
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();

      for (int var3 = 0; var3 < 26; var3++) {
         float var4 = ((float)var3 + 0.5F) / 26.0F;
         float var5 = (float)Math.pow(1.0 - Math.pow(1.0 - (double)var4, 1.8), 0.5555555555555556);
         slice(var2, -40.0F + (float)var3 * 1.0F, 1.0F, 5.5F * var5, 6.0F * var5, var3 % 5 == 4);
      }

      float[] var11 = new float[]{-11.0F, -8.0F, -4.0F, 0.0F, 1.6F};
      float var12 = -14.0F;

      for (int var13 = 0; var13 < var11.length; var13++) {
         float var6 = var11[var13];
         if (var6 > var12 + 0.01F) {
            slice(var2, var12, var6 - var12, 5.5F, 6.0F, false);
            var12 = var6;
         }

         float var7 = Math.min(0.4F, 2.0F - var12);
         if (var7 > 0.01F) {
            slice(var2, var12, var7, 5.5F, 6.0F, true);
            var12 += var7;
         }
      }

      if (var12 < 1.99F) {
         slice(var2, var12, 2.0F - var12, 5.5F, 6.0F, false);
      }

      var2.texOffs(0, 0).addBox(-5.5F, -12.0F, -13.0F, 11.0F, 3.0F, 15.0F);

      for (int var14 = 0; var14 < 16; var14++) {
         float var17 = ((float)var14 + 0.5F) / 16.0F;
         float var20 = 0.45F * var17 + 0.55F * var17 * var17;
         sliceTail(var2, 2.0F + (float)var14 * 0.75F, 0.75F, 5.5F + -3.2F * var20, 6.0F + -3.3F * var20, var14 % 5 == 4);
      }

      for (float[] var8 : REST) {
         var2.texOffs((int)var8[0], (int)var8[1]).addBox(var8[2], var8[3], var8[4], var8[5], var8[6], var8[7]);
      }

      PartDefinition var16 = var1.addOrReplaceChild("body", var2, PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      CubeListBuilder var19 = CubeListBuilder.create();

      for (float[] var10 : PROP) {
         var19.texOffs((int)var10[0], (int)var10[1]).addBox(var10[2], var10[3], var10[4], var10[5], var10[6], var10[7]);
      }

      var16.addOrReplaceChild("propeller", var19, PartPose.offsetAndRotation(0.0F, -6.0F, 15.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(var0, 256, 256);
   }

   static {
      REST[0][2] = -1.8F;
      REST[0][3] = -1.0F;
      REST[0][4] = -25.0F;
      REST[0][5] = 3.6F;
      REST[0][6] = 3.6F;
      REST[0][7] = 3.6F;
      REST[1][2] = -1.0F;
      REST[1][3] = 0.0F;
      REST[1][4] = -24.0F;
      REST[1][5] = 2.0F;
      REST[1][6] = 1.0F;
      REST[1][7] = 2.0F;
   }

   private static void sliceTail(CubeListBuilder var0, float var1, float var2, float var3, float var4, boolean var5) {
      float var6 = 2.0F * var4 / 7.0F;

      for (int var7 = 0; var7 < 7; var7++) {
         float var8 = -var4 + (float)var7 * var6;
         float var9 = Math.abs((var8 + var6 * 0.5F) / var4);
         float var10 = var3 * (float)Math.pow(Math.max(1.0E-4, 1.0 - Math.pow((double)var9, 2.4F)), 0.41666665010982157);
         var0.texOffs(var5 ? 80 : 80, var5 ? 235 : 212).addBox(-var10, -6.0F + var8, var1, 2.0F * var10, var6, var2);
      }
   }
}
