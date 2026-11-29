/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class MavicModel {
   private static final float S = 0.75F;

   private MavicModel() {
   }

   public static LayerDefinition create(float var0) {
      MavicFix.reset();
      MeshDefinition var1 = new MeshDefinition();
      PartDefinition var2 = var1.getRoot();
      buildBody(var2);
      return LayerDefinition.create(var1, 256, 256);
   }

   private static void c(CubeListBuilder var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float[] var20 = MavicFix.xf(MavicFix.next(), var3, var4, var5, var6, var7, var8);
      var3 = var20[0];
      var4 = var20[1];
      var5 = var20[2];
      var6 = var20[3];
      var7 = var20[4];
      var8 = var20[5];
      float var9 = -0.25F * var6 / 2.0F;
      float var10 = -0.25F * var7 / 2.0F;
      float var11 = -0.25F * var8 / 2.0F;
      var0.texOffs(var1, var2)
         .addBox(0.75F * var3 + var9, 0.75F * var4 + var10, 0.75F * var5 + var11, var6, var7, var8, new CubeDeformation(var9, var10, var11));
   }

   private static void buildBody(PartDefinition var0) {
      CubeListBuilder var1 = CubeListBuilder.create();
      c(var1, 0, 0, -4.0F, -3.2F, -4.5F, 8.0F, 5.2F, 12.5F);
      c(var1, 42, 0, -3.6F, 2.0F, -3.2F, 7.2F, 0.7F, 10.5F);
      c(var1, 115, 0, -3.5F, -2.8F, -7.6F, 7.0F, 3.9F, 3.2F);
      c(var1, 37, 27, -3.1F, -2.25F, -7.78F, 6.2F, 1.3F, 0.2F);
      c(var1, 112, 19, -3.2F, -3.4F, -6.9F, 6.4F, 0.7F, 2.6F);
      c(var1, 84, 0, -3.7F, -3.9F, 0.5F, 7.4F, 0.9F, 7.3F);
      c(var1, 51, 27, -1.2F, -4.05F, 6.2F, 2.4F, 0.25F, 1.2F);
      c(var1, 131, 19, -1.0F, -3.55F, -3.8F, 2.0F, 0.3F, 3.6F);
      c(var1, 212, 19, -2.6F, -1.6F, 8.0F, 5.2F, 2.6F, 0.25F);
      c(var1, 60, 27, -3.0F, 2.72F, -3.2F, 6.0F, 0.12F, 1.3F);
      c(var1, 76, 27, -3.3F, -3.45F, -2.2F, 0.5F, 0.15F, 1.6F);
      c(var1, 76, 27, 2.8F, -3.45F, -2.2F, 0.5F, 0.15F, 1.6F);
      c(var1, 42, 19, -5.8F, -2.3F, -4.7F, 1.8F, 2.8F, 2.6F);
      c(var1, 52, 19, -5.8F, -2.3F, 3.4F, 1.8F, 2.8F, 2.9F);
      c(var1, 42, 19, 4.0F, -2.3F, -4.7F, 1.8F, 2.8F, 2.6F);
      c(var1, 52, 19, 4.0F, -2.3F, 3.4F, 1.8F, 2.8F, 2.9F);
      c(var1, 137, 0, -3.0F, -6.6F, -0.5F, 6.0F, 2.7F, 5.2F);
      c(var1, 144, 19, -1.6F, -7.3F, 0.8F, 3.2F, 0.7F, 2.4F);
      c(var1, 82, 27, -0.4F, -7.9F, 1.6F, 0.8F, 0.6F, 0.8F);
      c(var1, 87, 27, -3.4F, -6.9F, 0.2F, 6.8F, 0.55F, 1.1F);
      c(var1, 79, 0, -4.6F, -6.7F, 0.2F, 0.6F, 9.9F, 1.1F);
      c(var1, 79, 0, 4.0F, -6.7F, 0.2F, 0.6F, 9.9F, 1.1F);
      c(var1, 104, 27, -4.6F, 2.7F, 0.2F, 9.2F, 0.5F, 1.1F);
      c(var1, 87, 27, -3.4F, -6.9F, 3.6F, 6.8F, 0.55F, 1.1F);
      c(var1, 79, 0, -4.6F, -6.7F, 3.6F, 0.6F, 9.9F, 1.1F);
      c(var1, 79, 0, 4.0F, -6.7F, 3.6F, 0.6F, 9.9F, 1.1F);
      c(var1, 104, 27, -4.6F, 2.7F, 3.6F, 9.2F, 0.5F, 1.1F);
      c(var1, 224, 19, -1.0F, 1.1F, -6.6F, 2.0F, 1.2F, 1.8F);
      c(var1, 178, 0, -3.1F, 0.7F, -8.6F, 0.7F, 3.4F, 3.6F);
      c(var1, 178, 0, 2.4F, 0.7F, -8.6F, 0.7F, 3.4F, 3.6F);
      c(var1, 188, 0, -2.4F, 0.9F, -9.0F, 4.8F, 3.0F, 3.6F);
      c(var1, 233, 19, -3.35F, 1.7F, -7.6F, 0.4F, 1.4F, 1.4F);
      c(var1, 233, 19, 2.95F, 1.7F, -7.6F, 0.4F, 1.4F, 1.4F);
      c(var1, 238, 19, -1.4F, 1.4F, -9.5F, 2.8F, 2.0F, 0.5F);
      c(var1, 157, 19, -1.0F, 1.0F, -9.5F, 2.0F, 2.8F, 0.5F);
      c(var1, 246, 19, -1.0F, 1.5F, -9.8F, 2.0F, 1.8F, 0.3F);
      c(var1, 0, 27, -0.7F, 1.2F, -9.78F, 1.4F, 2.4F, 0.28F);
      c(var1, 126, 27, 1.45F, 1.0F, -9.3F, 0.9F, 0.9F, 0.3F);
      c(var1, 206, 0, -8.8F, 2.7F, -1.8F, 17.6F, 0.8F, 5.4F);
      c(var1, 163, 19, -2.1F, 3.5F, -1.5F, 1.6F, 1.3F, 2.6F);
      c(var1, 189, 27, -1.8F, 4.8F, -0.9F, 1.0F, 0.3F, 0.6F);
      c(var1, 194, 27, -1.6F, 2.9F, -1.7F, 0.3F, 0.7F, 0.3F);
      c(var1, 197, 27, -1.15F, 2.9F, -1.7F, 0.3F, 0.7F, 0.3F);
      c(var1, 163, 19, 0.5F, 3.5F, -1.5F, 1.6F, 1.3F, 2.6F);
      c(var1, 189, 27, 0.8F, 4.8F, -0.9F, 1.0F, 0.3F, 0.6F);
      c(var1, 194, 27, 1.0F, 2.9F, -1.7F, 0.3F, 0.7F, 0.3F);
      c(var1, 197, 27, 1.45F, 2.9F, -1.7F, 0.3F, 0.7F, 0.3F);
      c(var1, 94, 19, -10.9F, -3.1F, -8.9F, 2.8F, 2.6F, 2.8F);
      c(var1, 173, 19, -11.1F, -1.9F, -9.1F, 3.2F, 0.4F, 3.2F);
      c(var1, 156, 27, -10.3F, -3.5F, -8.3F, 1.6F, 0.4F, 1.6F);
      c(var1, 200, 27, -10.0F, -1.2F, -9.1F, 1.0F, 0.5F, 0.2F);
      c(var1, 94, 19, 8.1F, -3.1F, -8.9F, 2.8F, 2.6F, 2.8F);
      c(var1, 173, 19, 7.9F, -1.9F, -9.1F, 3.2F, 0.4F, 3.2F);
      c(var1, 156, 27, 8.7F, -3.5F, -8.3F, 1.6F, 0.4F, 1.6F);
      c(var1, 200, 27, 9.0F, -1.2F, -9.1F, 1.0F, 0.5F, 0.2F);
      c(var1, 94, 19, 8.1F, -3.1F, 7.1F, 2.8F, 2.6F, 2.8F);
      c(var1, 173, 19, 7.9F, -1.9F, 6.9F, 3.2F, 0.4F, 3.2F);
      c(var1, 156, 27, 8.7F, -3.5F, 7.7F, 1.6F, 0.4F, 1.6F);
      c(var1, 204, 27, 9.0F, -1.2F, 9.95F, 1.0F, 0.5F, 0.2F);
      c(var1, 94, 19, -10.9F, -3.1F, 7.1F, 2.8F, 2.6F, 2.8F);
      c(var1, 173, 19, -11.1F, -1.9F, 6.9F, 3.2F, 0.4F, 3.2F);
      c(var1, 156, 27, -10.3F, -3.5F, 7.7F, 1.6F, 0.4F, 1.6F);
      c(var1, 204, 27, -10.0F, -1.2F, 9.95F, 1.0F, 0.5F, 0.2F);
      PartDefinition var2 = var0.addOrReplaceChild("body", var1, MavicFix.off(0.0F, -7.0499997F, 0.0F));
      CubeListBuilder var3 = CubeListBuilder.create();
      c(var3, 63, 19, -2.9F, 7.0F, -2.4F, 5.8F, 0.5F, 4.8F);
      c(var3, 130, 27, -2.9F, 6.0F, -2.4F, 5.8F, 1.5F, 0.5F);
      c(var3, 130, 27, -2.9F, 6.0F, 1.9F, 5.8F, 1.5F, 0.5F);
      c(var3, 0, 19, -3.4F, 6.2F, -2.4F, 0.5F, 1.3F, 4.8F);
      c(var3, 0, 19, 2.9F, 6.2F, -2.4F, 0.5F, 1.3F, 4.8F);
      c(var3, 107, 19, -3.4F, 3.4F, -0.7F, 0.5F, 3.2F, 1.4F);
      c(var3, 161, 0, -3.0F, 3.9F, -1.6F, 6.0F, 3.2F, 3.2F);
      c(var3, 12, 19, 3.0F, 4.3F, -1.1F, 1.2F, 2.4F, 2.2F);
      c(var3, 25, 19, -0.6F, 3.7F, -1.8F, 1.2F, 3.6F, 3.6F);
      c(var3, 86, 19, -2.7F, 3.9F, -1.4F, 0.7F, 2.8F, 2.8F);
      c(var3, 86, 19, 2.0F, 3.9F, -1.4F, 0.7F, 2.8F, 2.8F);
      c(var3, 5, 27, 1.0F, 2.4F, -0.6F, 1.2F, 1.1F, 1.2F);
      c(var3, 144, 27, -1.6F, 2.95F, -0.4F, 2.8F, 0.35F, 0.8F);
      c(var3, 11, 27, -2.05F, 1.7F, -0.9F, 0.3F, 0.3F, 1.8F);
      c(var3, 153, 27, -2.05F, 1.7F, -0.9F, 0.3F, 1.3F, 0.3F);
      c(var3, 153, 27, -2.05F, 1.7F, 0.6F, 0.3F, 1.3F, 0.3F);
      c(var3, 11, 27, -2.05F, 2.7F, -0.9F, 0.3F, 0.3F, 1.8F);
      var2.addOrReplaceChild("gren_l_p", var3, MavicFix.offRot(-3.8999999F, 0.0F, 0.67499995F, 0.0F, 1.5708F, 0.0F));
      CubeListBuilder var4 = CubeListBuilder.create();
      c(var4, 63, 19, -2.9F, 7.0F, -2.4F, 5.8F, 0.5F, 4.8F);
      c(var4, 130, 27, -2.9F, 6.0F, -2.4F, 5.8F, 1.5F, 0.5F);
      c(var4, 130, 27, -2.9F, 6.0F, 1.9F, 5.8F, 1.5F, 0.5F);
      c(var4, 0, 19, 2.9F, 6.2F, -2.4F, 0.5F, 1.3F, 4.8F);
      c(var4, 0, 19, -3.4F, 6.2F, -2.4F, 0.5F, 1.3F, 4.8F);
      c(var4, 107, 19, 2.9F, 3.4F, -0.7F, 0.5F, 3.2F, 1.4F);
      c(var4, 161, 0, -3.0F, 3.9F, -1.6F, 6.0F, 3.2F, 3.2F);
      c(var4, 12, 19, 3.0F, 4.3F, -1.1F, 1.2F, 2.4F, 2.2F);
      c(var4, 25, 19, -0.6F, 3.7F, -1.8F, 1.2F, 3.6F, 3.6F);
      c(var4, 86, 19, -2.7F, 3.9F, -1.4F, 0.7F, 2.8F, 2.8F);
      c(var4, 86, 19, 2.0F, 3.9F, -1.4F, 0.7F, 2.8F, 2.8F);
      c(var4, 5, 27, -2.2F, 2.4F, -0.6F, 1.2F, 1.1F, 1.2F);
      c(var4, 144, 27, -1.2F, 2.95F, -0.4F, 2.8F, 0.35F, 0.8F);
      c(var4, 11, 27, 1.75F, 1.7F, -0.9F, 0.3F, 0.3F, 1.8F);
      c(var4, 153, 27, 1.75F, 1.7F, -0.9F, 0.3F, 1.3F, 0.3F);
      c(var4, 153, 27, 1.75F, 1.7F, 0.6F, 0.3F, 1.3F, 0.3F);
      c(var4, 11, 27, 1.75F, 2.7F, -0.9F, 0.3F, 0.3F, 1.8F);
      var2.addOrReplaceChild("gren_r_p", var4, MavicFix.offRot(3.8999999F, 0.0F, 0.67499995F, 0.0F, -1.5708F, 0.0F));
      CubeListBuilder var5 = CubeListBuilder.create();
      c(var5, 187, 19, -0.5F, -0.8F, -1.0F, 2.6F, 1.7F, 2.0F);
      c(var5, 198, 19, 2.0F, -0.7F, -0.9F, 4.3891F, 1.4F, 1.8F);
      c(var5, 164, 27, 3.9891F, -0.6F, -0.8F, 1.6F, 0.15F, 1.6F);
      var2.addOrReplaceChild("arm_fl", var5, MavicFix.offRot(-3.4499998F, -0.97499996F, -2.5500002F, 0.0F, 2.4449F, 0.0F));
      CubeListBuilder var6 = CubeListBuilder.create();
      c(var6, 17, 27, -0.9F, -0.55F, -0.9F, 1.8F, 0.6F, 1.8F);
      PartDefinition var7 = var2.addOrReplaceChild("rotor0", var6, MavicFix.off(-7.125F, -2.775F, -5.625F));
      CubeListBuilder var8 = CubeListBuilder.create();
      c(var8, 172, 27, 0.8F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var8, 26, 27, 3.0F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var8, 181, 27, 5.6F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var7.addOrReplaceChild("blade_a", var8, MavicFix.offRot(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
      CubeListBuilder var9 = CubeListBuilder.create();
      c(var9, 172, 27, -3.0F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var9, 26, 27, -5.6F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var9, 181, 27, -7.4F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var7.addOrReplaceChild("blade_b", var9, MavicFix.offRot(0.0F, 0.0F, 0.0F, -0.22F, 0.0F, 0.0F));
      CubeListBuilder var10 = CubeListBuilder.create();
      c(var10, 187, 19, -0.5F, -0.8F, -1.0F, 2.6F, 1.7F, 2.0F);
      c(var10, 198, 19, 2.0F, -0.7F, -0.9F, 4.3891F, 1.4F, 1.8F);
      c(var10, 164, 27, 3.9891F, -0.6F, -0.8F, 1.6F, 0.15F, 1.6F);
      var2.addOrReplaceChild("arm_fr", var10, MavicFix.offRot(3.4499998F, -0.97499996F, -2.5500002F, 0.0F, 0.6967F, 0.0F));
      CubeListBuilder var11 = CubeListBuilder.create();
      c(var11, 17, 27, -0.9F, -0.55F, -0.9F, 1.8F, 0.6F, 1.8F);
      PartDefinition var12 = var2.addOrReplaceChild("rotor1", var11, MavicFix.off(7.125F, -2.775F, -5.625F));
      CubeListBuilder var13 = CubeListBuilder.create();
      c(var13, 172, 27, 0.8F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var13, 26, 27, 3.0F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var13, 181, 27, 5.6F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var12.addOrReplaceChild("blade_a", var13, MavicFix.offRot(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
      CubeListBuilder var14 = CubeListBuilder.create();
      c(var14, 172, 27, -3.0F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var14, 26, 27, -5.6F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var14, 181, 27, -7.4F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var12.addOrReplaceChild("blade_b", var14, MavicFix.offRot(0.0F, 0.0F, 0.0F, -0.22F, 0.0F, 0.0F));
      CubeListBuilder var15 = CubeListBuilder.create();
      c(var15, 187, 19, -0.5F, -0.8F, -1.0F, 2.6F, 1.7F, 2.0F);
      c(var15, 198, 19, 2.0F, -0.7F, -0.9F, 4.3891F, 1.4F, 1.8F);
      c(var15, 164, 27, 3.9891F, -0.6F, -0.8F, 1.6F, 0.15F, 1.6F);
      var2.addOrReplaceChild("arm_rr", var15, MavicFix.offRot(3.4499998F, -0.97499996F, 3.3000002F, 0.0F, -0.6967F, 0.0F));
      CubeListBuilder var16 = CubeListBuilder.create();
      c(var16, 17, 27, -0.9F, -0.55F, -0.9F, 1.8F, 0.6F, 1.8F);
      PartDefinition var17 = var2.addOrReplaceChild("rotor2", var16, MavicFix.off(7.125F, -2.775F, 6.375F));
      CubeListBuilder var18 = CubeListBuilder.create();
      c(var18, 172, 27, 0.8F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var18, 26, 27, 3.0F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var18, 181, 27, 5.6F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var17.addOrReplaceChild("blade_a", var18, MavicFix.offRot(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
      CubeListBuilder var19 = CubeListBuilder.create();
      c(var19, 172, 27, -3.0F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var19, 26, 27, -5.6F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var19, 181, 27, -7.4F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var17.addOrReplaceChild("blade_b", var19, MavicFix.offRot(0.0F, 0.0F, 0.0F, -0.22F, 0.0F, 0.0F));
      CubeListBuilder var20 = CubeListBuilder.create();
      c(var20, 187, 19, -0.5F, -0.8F, -1.0F, 2.6F, 1.7F, 2.0F);
      c(var20, 198, 19, 2.0F, -0.7F, -0.9F, 4.3891F, 1.4F, 1.8F);
      c(var20, 164, 27, 3.9891F, -0.6F, -0.8F, 1.6F, 0.15F, 1.6F);
      var2.addOrReplaceChild("arm_rl", var20, MavicFix.offRot(-3.4499998F, -0.97499996F, 3.3000002F, 0.0F, -2.4449F, 0.0F));
      CubeListBuilder var21 = CubeListBuilder.create();
      c(var21, 17, 27, -0.9F, -0.55F, -0.9F, 1.8F, 0.6F, 1.8F);
      PartDefinition var22 = var2.addOrReplaceChild("rotor3", var21, MavicFix.off(-7.125F, -2.775F, 6.375F));
      CubeListBuilder var23 = CubeListBuilder.create();
      c(var23, 172, 27, 0.8F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var23, 26, 27, 3.0F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var23, 181, 27, 5.6F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var22.addOrReplaceChild("blade_a", var23, MavicFix.offRot(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
      CubeListBuilder var24 = CubeListBuilder.create();
      c(var24, 172, 27, -3.0F, -0.15F, -0.7F, 2.2F, 0.3F, 1.4F);
      c(var24, 26, 27, -5.6F, -0.15F, -1.0F, 2.6F, 0.3F, 2.0F);
      c(var24, 181, 27, -7.4F, -0.15F, -0.75F, 1.8F, 0.3F, 1.5F);
      var22.addOrReplaceChild("blade_b", var24, MavicFix.offRot(0.0F, 0.0F, 0.0F, -0.22F, 0.0F, 0.0F));
   }
}
