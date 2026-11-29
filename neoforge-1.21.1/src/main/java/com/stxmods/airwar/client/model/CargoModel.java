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

public final class CargoModel {
   private static final int[] BODY = new int[]{0, 0};
   private static final int[] CARGO = new int[]{64, 0};
   private static final int[] LIGHT = new int[]{128, 0};
   private static final int[] MID = new int[]{192, 0};
   private static final int[] DARKG = new int[]{0, 32};
   private static final int[] DARKER = new int[]{64, 32};
   private static final int[] BLACK = new int[]{128, 32};
   private static final int[] RUBBER = new int[]{192, 32};
   private static final int[] METAL = new int[]{0, 64};
   private static final int[] GLASS = new int[]{64, 64};
   private static final int[] LEDG = new int[]{128, 64};
   private static final int[] LEDR = new int[]{192, 64};
   private static final int[] ORANGE = new int[]{0, 96};
   private static final int[] WHITE = new int[]{64, 96};
   private static final float GROUND = 11.0F;
   private static final float ARM = 9.0F;
   private static final float PI = (float) Math.PI;
   private static int uid;

   private CargoModel() {
   }

   private static CubeListBuilder box(CubeListBuilder var0, int[] var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      return var0.texOffs(var1[0], var1[1]).addBox(var2, var3, var4, var5, var6, var7);
   }

   private static void octa(PartDefinition var0, int[] var1, float var2, float var3, float var4, float var5, float var6) {
      var0.addOrReplaceChild(
         "oa" + uid++, box(CubeListBuilder.create(), var1, -var5, var3, -var5, 2.0F * var5, var6, 2.0F * var5), PartPose.offset(var2, 0.0F, var4)
      );
      var0.addOrReplaceChild(
         "ob" + uid++,
         box(CubeListBuilder.create(), var1, -var5, var3 + 0.02F, -var5, 2.0F * var5, var6 - 0.04F, 2.0F * var5),
         PartPose.offsetAndRotation(var2, 0.0F, var4, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
   }

   private static void blade(PartDefinition var0, String var1, float var2) {
      CubeListBuilder var3 = CubeListBuilder.create();
      box(var3, BLACK, 0.7F, -0.12F, -0.5F, 1.2F, 0.24F, 1.0F);
      box(var3, BLACK, 1.9F, -0.11F, -0.45F, 1.5F, 0.22F, 0.9F);
      box(var3, BLACK, 3.4F, -0.1F, -0.38F, 1.2F, 0.2F, 0.76F);
      box(var3, WHITE, 4.5F, -0.105F, -0.39F, 0.35F, 0.21F, 0.78F);
      var0.addOrReplaceChild(var1, var3, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.17F, var2, 0.0F));
   }

   public static LayerDefinition create() {
      uid = 0;
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();
      box(var2, BODY, -3.5F, -2.2F, -5.5F, 7.0F, 4.4F, 11.0F);
      box(var2, MID, -2.8F, -3.4F, -4.6F, 5.6F, 1.3F, 9.2F);
      box(var2, DARKG, -3.1F, -2.25F, -4.9F, 6.2F, 0.28F, 9.8F);
      box(var2, DARKG, -2.8F, -1.4F, -6.5F, 5.6F, 2.8F, 1.0F);
      box(var2, BLACK, -2.0F, 0.1F, -7.4F, 4.0F, 2.6F, 1.0F);
      box(var2, GLASS, -1.1F, 0.7F, -8.0F, 2.2F, 1.4F, 0.6F);
      box(var2, METAL, -0.45F, 1.15F, -8.15F, 0.9F, 0.5F, 0.2F);
      box(var2, LEDR, -2.6F, -0.9F, -6.62F, 0.9F, 0.6F, 0.2F);
      box(var2, LEDG, 1.7F, -0.9F, -6.62F, 0.9F, 0.6F, 0.2F);

      for (float var6 : new float[]{-1.0F, 1.0F}) {
         float var7 = var6 < 0.0F ? -4.4F : 3.5F;
         box(var2, DARKG, var7, -2.0F, -4.2F, 0.9F, 4.0F, 8.4F);

         for (int var8 = 0; var8 < 4; var8++) {
            box(var2, BLACK, var6 < 0.0F ? var7 - 0.08F : var7 + 0.88F, -1.2F, -3.4F + (float)var8 * 1.9F, 0.2F, 2.4F, 0.7F);
         }

         box(var2, LIGHT, var7 + (var6 < 0.0F ? 0.15F : 0.0F), -2.35F, -4.6F, 0.75F, 0.35F, 9.2F);
      }

      box(var2, DARKG, -4.0F, 2.5F, -4.2F, 8.0F, 0.8F, 8.4F);
      box(var2, CARGO, -4.5F, 3.3F, -5.0F, 9.0F, 7.1F, 10.0F);
      box(var2, DARKG, -4.65F, 10.4F, -5.15F, 9.3F, 0.55F, 10.3F);

      for (float var24 : new float[]{-1.0F, 1.0F}) {
         float var27 = var24 * 6.0F;

         for (float var11 : new float[]{-4.3F, 3.5F}) {
            box(var2, DARKG, var27 - 0.5F, 3.0F, var11, 1.0F, 7.4F, 0.8F);
         }

         box(var2, DARKG, var27 - 0.5F, 2.6F, -4.6F, 1.0F, 0.9F, 9.6F);
         box(var2, METAL, var27 - 0.6F, 9.9F, -6.0F, 1.2F, 1.1F, 12.0F);
         box(var2, DARKER, var27 - 0.7F, 9.7F, -6.2F, 1.4F, 1.5F, 0.6F);
         box(var2, DARKER, var27 - 0.7F, 9.7F, 5.6F, 1.4F, 1.5F, 0.6F);
         box(var2, DARKG, var24 < 0.0F ? -5.5F : 4.5F, 6.4F, -2.0F, 1.0F, 1.0F, 4.0F);
         box(var2, DARKG, var24 < 0.0F ? -5.6F : 4.65F, 9.5F, -5.0F, 0.95F, 1.3F, 10.0F);
         box(var2, DARKG, var24 < 0.0F ? -5.5F : 4.5F, 2.6F, -1.0F, 1.0F, 0.7F, 2.0F);
      }

      PartDefinition var17 = var1.addOrReplaceChild("body", var2, PartPose.offset(0.0F, -11.0F, 0.0F));

      for (int var19 = 0; var19 < 2; var19++) {
         float var22 = var19 == 0 ? (float) (Math.PI / 4) : (float) (-Math.PI / 4);
         CubeListBuilder var25 = CubeListBuilder.create();
         box(var25, DARKG, -3.0F, -1.9F, -1.3F, 6.0F, 2.6F, 2.6F);
         box(var25, MID, -13.5F, -1.4F, -0.75F, 27.0F, 1.5F, 1.5F);
         box(var25, DARKER, -10.2F, -1.7F, -1.05F, 1.0F, 2.1F, 2.1F);
         box(var25, DARKER, 9.2F, -1.7F, -1.05F, 1.0F, 2.1F, 2.1F);
         var17.addOrReplaceChild("arm" + var19, var25, PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, var22, 0.0F));
      }

      int var20 = 0;

      for (float var30 : new float[]{-1.0F, 1.0F}) {
         for (float var12 : new float[]{-1.0F, 1.0F}) {
            float var13 = var30 * 9.0F;
            float var14 = var12 * 9.0F;
            octa(var17, DARKG, var13, -4.3F, var14, 1.5F, 2.2F);
            octa(var17, RUBBER, var13, -4.8F, var14, 1.2F, 0.5F);
            octa(var17, METAL, var13, -5.2F, var14, 0.7F, 0.4F);
            box_part(var17, "led" + var20, var12 < 0.0F ? (var30 < 0.0F ? LEDR : LEDG) : WHITE, var13 - 0.5F, -2.7F, var14 - 0.5F, 1.0F, 0.5F, 1.0F);
            PartDefinition var15 = var17.addOrReplaceChild(
               "rotor" + var20, box(CubeListBuilder.create(), BLACK, -0.6F, -0.35F, -0.6F, 1.2F, 0.7F, 1.2F), PartPose.offset(var13, -5.5F, var14)
            );
            blade(var15, "bl" + var20 + "a", 0.0F);
            blade(var15, "bl" + var20 + "b", (float) Math.PI);
            var20++;
         }
      }

      return LayerDefinition.create(var0, 256, 256);
   }

   private static void box_part(PartDefinition var0, String var1, int[] var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.addOrReplaceChild(var1, box(CubeListBuilder.create(), var2, var3, var4, var5, var6, var7, var8), PartPose.offset(0.0F, 0.0F, 0.0F));
   }
}
