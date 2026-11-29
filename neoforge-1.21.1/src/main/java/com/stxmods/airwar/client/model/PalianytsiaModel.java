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

public final class PalianytsiaModel {
   private static float radius(float var0) {
      if (var0 < -5.0F) {
         float var1 = (var0 + 19.0F) / 14.0F;
         if (var1 < 0.0F) {
            var1 = 0.0F;
         }

         return Math.max(1.0F, 2.7F * (float)Math.sqrt((double)Math.max(0.0F, 1.0F - (1.0F - var1) * (1.0F - var1))));
      } else {
         return var0 < 6.0F ? 2.7F : 2.7F - (var0 - 6.0F) / 11.0F * 0.5F;
      }
   }

   private static void ring(CubeListBuilder var0, float var1, float var2, float var3, int var4, int var5) {
      float var6 = var1 * 0.414F;
      float var7 = var1 - var6;
      var0.texOffs(var4, var5)
         .addBox(-var1, -var7, var2, 2.0F * var1, 2.0F * var7, var3)
         .texOffs(var4, var5)
         .addBox(-var7, -var1, var2, 2.0F * var7, var6, var3)
         .texOffs(var4, var5)
         .addBox(-var7, var7, var2, 2.0F * var7, var6, var3);
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();
      int var3 = 0;

      for (float var4 = -19.0F; var4 < -13.0F; var3++) {
         ring(var2, radius(var4 + 0.5F), var4, 1.0F, var3 % 2 * 22, var3 / 2 % 2 * 12);
         var4++;
      }

      for (float var10 = -13.0F; var10 < 17.0F; var3++) {
         ring(var2, radius(var10 + 1.0F), var10, 2.0F, var3 % 2 * 22, var3 / 2 % 2 * 12);
         var10 += 2.0F;
      }

      ring(var2, 1.9F, 17.0F, 1.0F, 0, 64);
      ring(var2, 1.4F, 18.0F, 0.5F, 0, 64);
      var2.texOffs(0, 30).addBox(-0.35F, -7.2F, 9.5F, 0.7F, 5.0F, 5.5F).texOffs(0, 30).addBox(-0.35F, -9.4F, 12.0F, 0.7F, 2.4F, 3.0F);
      PartDefinition var11 = var1.addOrReplaceChild("body", var2, PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.0F, 0.0F, 0.0F));

      for (byte var5 = -1; var5 <= 1; var5 += 2) {
         CubeListBuilder var6 = CubeListBuilder.create();
         CubeListBuilder var7 = CubeListBuilder.create();
         CubeListBuilder var8 = CubeListBuilder.create();
         if (var5 > 0) {
            var6.texOffs(0, 30).addBox(0.0F, -0.25F, -2.8F, 6.0F, 0.5F, 5.6F).texOffs(0, 30).addBox(6.0F, -0.22F, -2.3F, 5.0F, 0.44F, 4.6F);
            var7.texOffs(0, 30).addBox(0.0F, -0.3F, -1.5F, 3.5F, 0.6F, 3.0F).texOffs(0, 30).addBox(3.5F, -0.25F, -1.2F, 2.0F, 0.5F, 2.4F);
            var8.texOffs(0, 30).addBox(0.0F, -0.2F, -1.9F, 3.0F, 0.4F, 3.8F);
         } else {
            var6.texOffs(0, 30).addBox(-6.0F, -0.25F, -2.8F, 6.0F, 0.5F, 5.6F).texOffs(0, 30).addBox(-11.0F, -0.22F, -2.3F, 5.0F, 0.44F, 4.6F);
            var7.texOffs(0, 30).addBox(-3.5F, -0.3F, -1.5F, 3.5F, 0.6F, 3.0F).texOffs(0, 30).addBox(-5.5F, -0.25F, -1.2F, 2.0F, 0.5F, 2.4F);
            var8.texOffs(0, 30).addBox(-3.0F, -0.2F, -1.9F, 3.0F, 0.4F, 3.8F);
         }

         PartDefinition var9 = var11.addOrReplaceChild(
            var5 > 0 ? "wingR" : "wingL", var6, PartPose.offsetAndRotation((float)var5 * 2.2F, 0.3F, -3.0F, 0.0F, 0.0F, 0.0F)
         );
         var9.addOrReplaceChild(
            "tip" + (var5 > 0 ? "R" : "L"), var8, PartPose.offsetAndRotation((float)var5 * 11.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float)(-var5) * 0.6F)
         );
         var11.addOrReplaceChild(var5 > 0 ? "tailR" : "tailL", var7, PartPose.offsetAndRotation((float)var5 * 2.1F, 0.0F, 13.5F, 0.0F, 0.0F, 0.0F));
      }

      return LayerDefinition.create(var0, 128, 128);
   }
}
