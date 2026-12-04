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

public final class GeranModels {
   private static final int STEEL_U = 0;
   private static final int STEEL_V = 400;
   private static final int BLACK_U = 0;
   private static final int BLACK_V = 420;
   private static int counter;

   private GeranModels() {
   }

   private static CubeListBuilder cubes(float[][] var0, int var1, int var2) {
      CubeListBuilder var3 = CubeListBuilder.create();

      for (int var4 = var1; var4 < var2; var4++) {
         float[] var5 = var0[var4];
         var3.texOffs((int)var5[0], (int)var5[1]).addBox(var5[2], var5[3], var5[4], var5[5], var5[6], var5[7]);
      }

      return var3;
   }

   private static CubeListBuilder cubes(float[][] var0) {
      return cubes(var0, 0, var0.length);
   }

   private static void plain(
      PartDefinition var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int var11
   ) {
      CubeListBuilder var12 = CubeListBuilder.create().texOffs(var10, var11).addBox(var1, var2, var3, var4, var5, var6);
      var0.addOrReplaceChild("r" + counter++, var12, PartPose.offsetAndRotation(var7, var8, 0.0F, 0.0F, 0.0F, var9));
   }

   private static void prism(PartDefinition var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      prism(var0, var1, var2, var3, var4, var5, var6, 0, (int)(300.0F + var3 + 33.0F));
   }

   private static void prism(PartDefinition var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
      float var9 = (float)(2.0 * (double)var5 * Math.tan(Math.PI / (2.0 * (double)var6))) + 0.03F;

      for (int var10 = 0; var10 < var6; var10++) {
         plain(var0, -var9 / 2.0F, -var5, var3, var9, 2.0F * var5, var4, var1, var2, (float)(Math.PI * (double)var10 / (double)var6), var7, var8);
      }
   }

   private static int sides(float var0) {
      return var0 >= 2.5F ? 8 : (var0 >= 1.5F ? 5 : (var0 >= 0.9F ? 4 : 2));
   }

   private static void rings(PartDefinition var0, float var1, float[][] var2) {
      for (float[] var6 : var2) {
         prism(var0, 0.0F, var1, var6[0], var6[1] + 0.02F, var6[2], sides(var6[2])); // +0.02 depth: avoids coplanar faces (z-fighting gray/black seams)
      }
   }

   // Each wing slice owns its own group of atlas columns (8 px = 2 UV units per slice), so the wing
   // texture is painted in real wing coordinates: see tools/gen_geran_textures.py
   // (WING_V / WING_U0 there must match these constants).
   static final int WING_V = 353;
   static final int WING_U0 = 40;

   private static CubeListBuilder wing() {
      CubeListBuilder var0 = CubeListBuilder.create();

      for (int var1 = -96; var1 < 96; var1++) {
         float var2 = (float)var1 * 0.25F;
         float var3 = Math.abs(var2 + 0.125F);
         float var4 = -26.0F + 1.57F * var3;
         float var5 = 2.0F - Math.min(1.0F, Math.max(0.0F, (var3 - 6.0F) / 18.0F));
         float depth = 14.0F - var4;
         int u = WING_U0 + 2 * (var1 + 96) - (int)Math.floor(depth);
         var0.texOffs(u, WING_V).addBox(var2, -4.0F - var5 / 2.0F, var4, 0.25F, var5, depth);
         // solid cap on the trailing edge: the back face of a slice otherwise samples other slices' top texels (glitchy rim)
         var0.texOffs(1, 1).addBox(var2, -4.0F - var5 / 2.0F, 14.0F, 0.25F, var5, 0.03F);
      }

      return var0;
   }

   private static void fin(PartDefinition var0, float var1) {
      SmoothFin.geran(var0, var1);
   }

   public static LayerDefinition create(boolean var0) {
      counter = 0;
      MeshDefinition var1 = new MeshDefinition();
      PartDefinition var2 = var1.getRoot();
      float[][] var3 = var0 ? GeranData.G3_BODY : GeranData.G2_BODY;
      PartDefinition var4 = var2.addOrReplaceChild("body", wing(), PartPose.offset(0.0F, -3.0F, 0.0F));
      prism(var4, 0.0F, -4.0F, -26.0F, 40.02F, 3.0F, 8);
      rings(
         var4,
         -4.0F,
         new float[][]{{-27.5F, 1.5F, 2.92F}, {-29.0F, 1.5F, 2.65F}, {-30.2F, 1.2F, 2.25F}, {-31.3F, 1.1F, 1.75F}, {-32.2F, 0.9F, 1.15F}, {-32.8F, 0.6F, 0.6F}}
      );
      if (!var0) {
         rings(var4, -4.0F, new float[][]{{14.0F, 1.6F, 2.9F}, {15.6F, 1.3F, 2.5F}});
      }
      if (var0) {
      } else {
         rings(var4, -4.0F, new float[][]{{16.9F, 1.0F, 1.9F}, {17.9F, 0.7F, 1.2F}});
      }

      fin(var4, 24.0F);
      fin(var4, -25.0F);
      if (var0) {
         // Geran-3: smooth snorkel intake (tall at the front opening, sloping down into the engine), engine continues the fuselage tube
         float var5 = -4.7F;
         prism(var4, 0.0F, -7.7F, 1.9F, 0.35F, 2.1F, 16);
         prism(var4, 0.0F, -7.7F, 1.88F, 0.5F, 1.7F, 16, 0, 420);
         prism(var4, 0.0F, -7.7F, 2.2F, 0.85F, 2.1F, 16);
         prism(var4, 0.0F, -7.63F, 3.0F, 0.85F, 2.11F, 16);
         prism(var4, 0.0F, -7.49F, 3.8F, 0.85F, 2.12F, 16);
         prism(var4, 0.0F, -7.32F, 4.6F, 0.85F, 2.15F, 16);
         prism(var4, 0.0F, -7.11F, 5.4F, 0.85F, 2.19F, 16);
         prism(var4, 0.0F, -6.87F, 6.2F, 0.85F, 2.23F, 16);
         prism(var4, 0.0F, -6.61F, 7.0F, 0.85F, 2.29F, 16);
         prism(var4, 0.0F, -6.33F, 7.8F, 0.85F, 2.36F, 16);
         prism(var4, 0.0F, -6.03F, 8.6F, 0.85F, 2.44F, 16);
         prism(var4, 0.0F, -5.7F, 9.4F, 0.85F, 2.54F, 16);
         prism(var4, 0.0F, -5.36F, 10.2F, 0.85F, 2.64F, 16);
         prism(var4, 0.0F, var5, 11.0F, 3.02F, 2.8F, 16, 0, 440);
         prism(var4, 0.0F, var5, 14.0F, 0.52F, 3.05F, 16, 0, 400);
         prism(var4, 0.0F, var5, 14.5F, 2.42F, 2.8F, 16, 0, 440);
         prism(var4, 0.0F, var5, 16.9F, 1.32F, 2.5F, 16, 0, 400);
         prism(var4, 0.0F, var5, 18.2F, 1.12F, 2.15F, 16, 0, 400);
         prism(var4, 0.0F, var5, 19.3F, 0.92F, 1.8F, 16, 0, 400);
         prism(var4, 0.0F, var5, 20.2F, 0.42F, 1.5F, 16, 0, 400);
         prism(var4, 0.0F, var5, 20.6F, 0.3F, 1.15F, 12, 0, 420);
      } else {
         PartDefinition var6 = var4.addOrReplaceChild("propeller", cubes(GeranData.G2_PROP, 0, 2), PartPose.offset(0.0F, -4.0F, 20.0F));
         prism(var6, 0.0F, 0.0F, -1.0F, 1.4F, 1.5F, 4, 0, 400);
         prism(var6, 0.0F, 0.0F, 0.7F, 1.0F, 0.9F, 3, 0, 400);
         prism(var6, 0.0F, 0.0F, -1.7F, 0.7F, 1.0F, 3, 0, 400);
      }

      return LayerDefinition.create(var1, 512, 512);
   }
}
