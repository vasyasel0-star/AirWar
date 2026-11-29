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

public final class QuadModels {
   private static final int[] WHITE = new int[]{0, 0};
   private static final int[] DARK = new int[]{128, 0};
   private static final int[] BLACK = new int[]{0, 128};
   private static final int[] ACCENT = new int[]{128, 128};
   private static final int[] LIGHT = new int[]{192, 192};

   private QuadModels() {
   }

   private static CubeListBuilder box(int[] var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      return CubeListBuilder.create().texOffs(var0[0], var0[1]).addBox(var2 * var1, var3 * var1, var4 * var1, var5 * var1, var6 * var1, var7 * var1);
   }

   private static CubeListBuilder add(CubeListBuilder var0, int[] var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      return var0.texOffs(var1[0], var1[1]).addBox(var3 * var2, var4 * var2, var5 * var2, var6 * var2, var7 * var2, var8 * var2);
   }

   public static LayerDefinition create(float var0) {
      return build(var0, false);
   }

   public static LayerDefinition createWarhead(float var0) {
      return build(var0, true);
   }

   private static void warhead(CubeListBuilder var0, float var1) {
      add(var0, ACCENT, var1, -1.5F, 0.7F, -6.0F, 3.0F, 3.0F, 11.7F);
      add(var0, ACCENT, var1, -1.25F, 0.95F, -7.4F, 2.5F, 2.5F, 1.4F);
      add(var0, ACCENT, var1, -0.9F, 1.3F, -8.5F, 1.8F, 1.8F, 1.1F);
      add(var0, BLACK, var1, -0.45F, 1.65F, -9.3F, 0.9F, 1.1F, 0.8F);
      add(var0, DARK, var1, -1.58F, 0.62F, -3.6F, 3.16F, 3.16F, 0.45F);
      add(var0, DARK, var1, -1.58F, 0.62F, 0.0F, 3.16F, 3.16F, 0.45F);
      add(var0, DARK, var1, -1.1F, 1.1F, 5.7F, 2.2F, 2.2F, 1.0F);
      add(var0, ACCENT, var1, -2.8F, 2.1F, 4.9F, 5.6F, 0.2F, 1.7F);
      add(var0, ACCENT, var1, -0.1F, 0.3F, 4.9F, 0.2F, 3.8F, 1.7F);
      add(var0, BLACK, var1, -0.6F, 0.2F, -2.2F, 1.2F, 0.6F, 0.9F);
      add(var0, BLACK, var1, -0.6F, 0.2F, 1.2F, 1.2F, 0.6F, 0.9F);
   }

   private static LayerDefinition build(float var0, boolean var1) {
      MeshDefinition var2 = new MeshDefinition();
      PartDefinition var3 = var2.getRoot();
      CubeListBuilder var4 = CubeListBuilder.create();
      add(var4, WHITE, var0, -2.6F, -1.6F, -4.2F, 5.2F, 3.0F, 8.4F);
      add(var4, WHITE, var0, -2.0F, -2.6F, -3.0F, 4.0F, 1.0F, 5.0F);
      add(var4, LIGHT, var0, -0.6F, -2.85F, -3.2F, 1.2F, 0.25F, 6.4F);
      add(var4, DARK, var0, -1.4F, -1.2F, -5.4F, 2.8F, 2.0F, 1.4F);
      add(var4, BLACK, var0, -0.8F, -0.8F, -5.75F, 1.6F, 1.2F, 0.4F);
      add(var4, DARK, var0, -1.6F, -2.0F, 1.5F, 3.2F, 1.2F, 2.6F);
      add(var4, DARK, var0, -1.2F, 1.4F, -3.5F, 2.4F, 0.8F, 3.0F);
      add(var4, LIGHT, var0, -0.2F, -4.4F, 3.4F, 0.4F, 2.0F, 0.4F);
      if (var1) {
         warhead(var4, var0);
      }

      PartDefinition var5 = var3.addOrReplaceChild("body", var4, PartPose.offset(0.0F, -3.0F * var0, 0.0F));
      float var6 = 4.8F * var0;
      float var7 = 6.8F;
      float[] var8 = new float[]{(float) (Math.PI / 4), (float) (Math.PI * 3.0 / 4.0), (float) Math.PI * 5.0F / 4.0F, (float) (Math.PI * 7.0 / 4.0)};
      float[] var9 = new float[]{var6, -var6, -var6, var6};
      float[] var10 = new float[]{var6, var6, -var6, -var6};

      for (int var11 = 0; var11 < 4; var11++) {
         var5.addOrReplaceChild(
            "arm" + var11,
            box(DARK, var0, -0.6F, -0.4F, -var7, 1.2F, 0.8F, var7),
            PartPose.offsetAndRotation(0.0F, -0.2F * var0, 0.0F, 0.0F, var8[var11], 0.0F)
         );
         var5.addOrReplaceChild("motor" + var11, box(BLACK, var0, -1.1F, -1.5F, -1.1F, 2.2F, 1.6F, 2.2F), PartPose.offset(var9[var11], 0.0F, var10[var11]));
         CubeListBuilder var12 = CubeListBuilder.create();
         add(var12, DARK, var0, -0.5F, -0.45F, -0.5F, 1.0F, 0.45F, 1.0F);
         add(var12, DARK, var0, -3.6F, -0.1F, -0.45F, 7.2F, 0.2F, 0.9F);
         add(var12, DARK, var0, -0.45F, -0.1F, -3.6F, 0.9F, 0.2F, 7.2F);
         var5.addOrReplaceChild("rotor" + var11, var12, PartPose.offset(var9[var11], -1.6F * var0, var10[var11]));
         var5.addOrReplaceChild(
            "leg" + var11, box(DARK, var0, -0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F), PartPose.offset(var9[var11] * 0.6F, 1.4F * var0, var10[var11] * 0.72F)
         );
      }

      return LayerDefinition.create(var2, 256, 256);
   }
}
