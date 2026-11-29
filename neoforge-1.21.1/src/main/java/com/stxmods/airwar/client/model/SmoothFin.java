/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class SmoothFin {
   private SmoothFin() {
   }

   private static float chord(float var0) {
      float var1 = 0.47F;
      if (var0 < var1) {
         float var3 = var0 / var1;
         return 0.38F + 0.62F * (float)Math.sin((double)var3 * Math.PI / 2.0);
      } else {
         float var2 = (var0 - var1) / (1.0F - var1);
         return 0.6F + 0.4F * (float)Math.cos((double)var2 * Math.PI / 2.0);
      }
   }

   private static CubeListBuilder slices(CubeListBuilder var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
      int var9 = Math.max(12, Math.min(40, Math.round(var5 / 0.33F)));
      float var10 = var5 / (float)var9;

      for (int var11 = 0; var11 < var9; var11++) {
         float var12 = ((float)var11 + 0.5F) / (float)var9;
         float var13 = var3 + var6 * (1.0F - chord(var12));
         float var14 = Math.max(0.0F, (0.28F - var12) / 0.28F);
         float var15 = var3 + var6 - var6 * 0.14F * var14 * var14;
         float var16 = Math.max(0.3F, var15 - var13);
         float var17 = Math.min(var12, 1.0F - var12);
         float var18 = var4 * (0.5F + 0.5F * Math.min(1.0F, (float)Math.sqrt((double)(var17 / 0.1F))));
         var0.texOffs(var7, Math.max(0, var8 - Math.round(var16)));
         var0.addBox(var1 + (var4 - var18) / 2.0F, var2 + (float)var11 * var10, var13, var18, var10, var16);
      }

      return var0;
   }

   public static CubeListBuilder add(CubeListBuilder var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      return slices(var0, var1, var2, var3, var4, var5, var6, 200, 240);
   }

   public static void geran(PartDefinition var0, float var1) {
      CubeListBuilder var2 = slices(CubeListBuilder.create(), var1, -6.6F, 9.2F, 1.0F, 5.3F, 4.8F, 420, 490);
      var0.addOrReplaceChild("sfin_" + Float.floatToIntBits(var1), var2, PartPose.offset(0.0F, 0.0F, 0.0F));
   }
}
