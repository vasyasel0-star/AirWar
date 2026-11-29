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

public final class WheelSwap {
   private static final float OCT = (float) (Math.PI / 4);

   private WheelSwap() {
   }

   private static void blank(PartDefinition var0, String var1) {
      var0.addOrReplaceChild(var1, CubeListBuilder.create(), PartPose.ZERO);
   }

   private static void wheel(
      PartDefinition var0, String var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9, int var10
   ) {
      float var11 = var5 / 2.0F;
      var0.addOrReplaceChild(
         var1 + "_w1", CubeListBuilder.create().texOffs(var7, var8).addBox(-var6 / 2.0F, -var11, -var11, var6, var5, var5), PartPose.offset(var2, var3, var4)
      );
      var0.addOrReplaceChild(
         var1 + "_w2",
         CubeListBuilder.create().texOffs(var7, var8).addBox(-var6 / 2.0F, -var11, -var11, var6, var5, var5),
         PartPose.offsetAndRotation(var2, var3, var4, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      float var12 = Math.max(0.8F, var5 * 0.34F);
      float var13 = var6 + 0.3F;
      var0.addOrReplaceChild(
         var1 + "_hub",
         CubeListBuilder.create().texOffs(var9, var10).addBox(-var13 / 2.0F, -var12 / 2.0F, -var12 / 2.0F, var13, var12, var12),
         PartPose.offset(var2, var3, var4)
      );
   }

   public static LayerDefinition orion(MeshDefinition var0, int var1, int var2) {
      PartDefinition var3 = var0.getRoot().getChild("body");
      if (var3 != null) {
         for (int var4 = 0; var4 < 4; var4++) {
            blank(var3, "podr8_" + var4);
            blank(var3, "podl8_" + var4);
            blank(var3, "turret8_" + var4);
         }

         wheel(var3, "gear_r", 2.5F, 1.9F, -3.5F, 3.2F, 1.5F, 165, 21, 248, 20);
         wheel(var3, "gear_l", -2.5F, 1.9F, -3.5F, 3.2F, 1.5F, 165, 21, 248, 20);
         wheel(var3, "gear_n", 0.0F, 0.9F, -26.5F, 3.2F, 1.5F, 165, 21, 248, 20);
      }

      return LayerDefinition.create(var0, var1, var2);
   }

   private static void s70Leg(PartDefinition var0, String var1, float var2, float var3) {
      PartDefinition var4 = var0.addOrReplaceChild(
         var1, CubeListBuilder.create().texOffs(300, 160).addBox(-0.75F, -2.0F, -0.75F, 1.5F, 10.95F, 1.5F), PartPose.offset(var2, 0.0F, var3)
      );
      wheel(var4, var1, 0.0F, 8.7F, 0.0F, 5.6F, 3.0F, 432, 1, 452, 1);
   }

   public static LayerDefinition s70(MeshDefinition var0, int var1, int var2) {
      PartDefinition var3 = var0.getRoot().getChild("body");
      if (var3 != null) {
         s70Leg(var3, "gear_r", 18.0F, 14.0F);
         s70Leg(var3, "gear_l", -18.0F, 14.0F);
         s70Leg(var3, "gear_n", 0.0F, -26.0F);
      }

      return LayerDefinition.create(var0, var1, var2);
   }

   private static void uj(PartDefinition var0, String var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var5 / 2.0F;
      var0.addOrReplaceChild(
         var1,
         CubeListBuilder.create().texOffs(1, 136).addBox(-var6 / 2.0F, -var7, -var7, var6, var5, var5),
         PartPose.offsetAndRotation(var2, var3, var4, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      float var8 = Math.max(0.8F, var5 * 0.34F);
      float var9 = var6 + 0.6F;
      var0.addOrReplaceChild(
         var1 + "_hub",
         CubeListBuilder.create().texOffs(12, 136).addBox(-var9 / 2.0F, -var8 / 2.0F, -var8 / 2.0F, var9, var8, var8),
         PartPose.offset(var2, var3, var4)
      );
   }

   public static LayerDefinition uj22(MeshDefinition var0, int var1, int var2) {
      PartDefinition var3 = var0.getRoot().getChild("body");
      if (var3 != null) {
         uj(var3, "x17", 5.15F, 1.7F, -2.3F, 3.2F, 1.1F);
         uj(var3, "x21", -5.15F, 1.7F, -2.3F, 3.2F, 1.1F);
         uj(var3, "x22", 0.0F, 1.7F, -15.0F, 2.8F, 1.1F);
      }

      return LayerDefinition.create(var0, var1, var2);
   }

   public static LayerDefinition sh129(MeshDefinition var0, int var1, int var2) {
      PartDefinition var3 = var0.getRoot().getChild("body");
      if (var3 != null) {
         blank(var3, "wheel1");
         blank(var3, "wheel-1");
         wheel(var3, "wheel1", 12.52F, 1.5F, 6.0F, 7.0F, 4.0F, 203, 95, 489, 70);
         wheel(var3, "wheel-1", -12.52F, 1.5F, 6.0F, 7.0F, 4.0F, 203, 95, 489, 70);
         wheel(var3, "nosew", 0.0F, 2.2F, -40.0F, 6.0F, 3.0F, 203, 95, 489, 70);
      }

      return LayerDefinition.create(var0, var1, var2);
   }

   private static void boberLeg(PartDefinition var0, String var1, int var2, int var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      PartDefinition var10 = var0.addOrReplaceChild(
         var1,
         CubeListBuilder.create().texOffs(var2, var3).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 3.8F, 0.8F),
         PartPose.offsetAndRotation(var4, 0.0F, var5, 0.0F, 0.0F, var6)
      );
      wheel(var10, var1, 0.0F, var7, 0.0F, var8, var9, 1, 1, 29, 1);
   }

   public static LayerDefinition bober(MeshDefinition var0, int var1, int var2) {
      PartDefinition var3 = var0.getRoot().getChild("body");
      if (var3 != null) {
         boberLeg(var3, "gear_n", 91, 58, 0.0F, -9.0F, 0.0F, 2.1F, 2.4F, 1.2F);
         boberLeg(var3, "gear_r", 95, 58, 3.0F, 4.0F, -0.28F, 2.0F, 2.6F, 1.5F);
         boberLeg(var3, "gear_l", 99, 58, -3.0F, 4.0F, 0.28F, 2.0F, 2.6F, 1.5F);
      }

      return LayerDefinition.create(var0, var1, var2);
   }
}
