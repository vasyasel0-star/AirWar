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

public final class Shahed238Model {
   static final float FY = -4.0F;
   static final float S = 21.0F;
   static final int DARK_U = 0;
   static final int DARK_V = 0;
   static final int GOLD_U = 100;
   static final int GOLD_V = 0;
   static final int BLACK_U = 0;
   static final int BLACK_V = 12;
   static final int WING_U = 0;
   static final int WING_V = 40;
   static final int FIN_U = 0;
   static final int FIN_V = 110;
   static final float NOSE_END = -22.0F;
   static final float ZA = -9.0F;
   static final float XA = 10.5F;
   static final float NOSE_L = 18.0F;
   static final float NOSE_RW = 5.0F;

   private Shahed238Model() {
   }

   static float sm(float var0) {
      var0 = Math.min(1.0F, Math.max(0.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   static float noseR(float var0) {
      float var1 = Math.min(1.0F, Math.max(0.0F, (var0 + 36.0F) / 14.0F));
      double var2 = 1.0 - Math.pow(1.0 - (double)var1, 2.2);
      return Math.max(0.35F, (float)(3.3 * Math.pow(var2, 0.6)));
   }

   static float plan(float var0) {
      if (var0 <= -36.0F) {
         return 0.35F;
      } else if (var0 < -18.0F) {
         float var11 = (var0 + 36.0F) / 18.0F;
         return Math.max(0.35F, (float)(5.0 * Math.pow((double)var11, 0.85)));
      } else {
         float var1 = (var0 + 22.0F) * 21.0F / 26.0F;
         if (var0 >= -9.0F) {
            return var1;
         } else {
            float var2 = -18.0F;
            float var3 = -9.0F - var2;
            float var4 = (var0 - var2) / var3;
            float var5 = 0.2361111F;
            float var6 = 0.8076923F;
            float var7 = 2.0F * var4 * var4 * var4 - 3.0F * var4 * var4 + 1.0F;
            float var8 = var4 * var4 * var4 - 2.0F * var4 * var4 + var4;
            float var9 = -2.0F * var4 * var4 * var4 + 3.0F * var4 * var4;
            float var10 = var4 * var4 * var4 - var4 * var4;
            return var7 * 5.0F + var8 * var3 * var5 + var9 * 10.5F + var10 * var3 * var6;
         }
      }
   }

   static float planLead(float var0) {
      float var1 = -36.0F;

      while (var1 < -9.0F && plan(var1) < var0) {
         var1 += 0.1F;
      }

      return var1;
   }

   static float halfW(float var0) {
      if (var0 < -22.0F) {
         float var1 = Math.min(1.0F, Math.max(0.0F, (var0 + 36.0F) / 14.0F));
         return noseR(var0) * (0.82F + 0.18F * var1);
      } else if (var0 < -12.0F) {
         return 3.3F - 0.2F * sm((var0 + 22.0F) / 10.0F);
      } else {
         return var0 < -4.0F ? 3.1F - 0.6F * sm((var0 + 12.0F) / 8.0F) : 2.5F - 0.9F * sm((var0 + 4.0F) / 16.0F);
      }
   }

   static float up(float var0) {
      if (var0 < -22.0F) {
         return 0.5F * noseR(var0);
      } else {
         return var0 < -4.0F ? 1.65F - 0.15F * sm((var0 + 22.0F) / 18.0F) : 1.5F - 0.3F * sm((var0 + 4.0F) / 16.0F);
      }
   }

   static float down(float var0) {
      return var0 < -22.0F ? 0.38F * noseR(var0) : 1.25F - 0.35F * sm((var0 + 22.0F) / 12.0F) - 0.05F * sm((var0 + 10.0F) / 22.0F);
   }

   static void fuselage(CubeListBuilder var0) {
      for (float var1 = -36.0F; var1 < 12.0F; var1 += 0.4F) {
         float var2 = var1 + 0.2F;
         float var3 = halfW(var2);
         float var4 = up(var2);
         float var5 = down(var2);
         int var6 = Math.max(3, (int)Math.ceil((double)((var4 + var5) / 0.35F)));
         float var7 = (var4 + var5) / (float)var6;

         for (int var8 = 0; var8 < var6; var8++) {
            float var9 = -var4 + ((float)var8 + 0.5F) * var7;
            float var10 = var9 < 0.0F ? var4 : var5;
            float var11 = var9 / var10;
            float var12 = var3 * (float)Math.sqrt((double)Math.max(0.0F, 1.0F - var11 * var11));
            if (!(var12 < 0.05F)) {
               float var13 = var2 + 0.5F * (var9 / 1.65F);
               boolean var14 = var13 >= -18.9F && var13 < -17.1F;
               if (var14) {
                  var12 += 0.03F;
               }

               var0.texOffs(var14 ? 100 : 0, 0).addBox(-var12, -4.0F + var9 - var7 / 2.0F, var1, 2.0F * var12, var7, 0.42F);
            }
         }
      }
   }

   static float yc(float var0) {
      return -7.3F + 2.4F * sm((var0 - 4.0F) / 9.0F);
   }

   static float nacR(float var0) {
      float var1;
      if (var0 < 0.0F) {
         var1 = 1.7F + 0.8F * sm((var0 + 4.0F) / 4.0F);
      } else if (var0 < 9.0F) {
         var1 = 2.5F;
      } else {
         var1 = 2.5F - 0.6F * sm((var0 - 9.0F) / 4.0F);
      }

      return var1 * 0.9F;
   }

   static void nacelle(CubeListBuilder var0) {
      for (float var1 = -8.0F; var1 < 10.0F; var1 += 0.5F) {
         float var2;
         float var3;
         if (var1 < -3.0F) {
            var2 = -5.6F - 1.7F * sm((var1 + 8.0F) / 5.0F);
            var3 = 1.5F + 0.1F * (var1 + 8.0F) / 5.0F;
         } else {
            var2 = yc(var1);
            var3 = 1.6F;
         }

         var0.texOffs(0, 0).addBox(-var3, var2, var1, 2.0F * var3, -4.4F - var2, 0.52F);
      }

      for (float var13 = -4.0F; var13 < 13.0F; var13 += 0.5F) {
         float var15 = nacR(var13 + 0.25F);
         boolean var17 = var13 < -1.0F;
         boolean var4 = var13 >= 11.0F;
         float var5 = var4 ? 1.2F : var15 - 0.45F;
         int var6 = (int)Math.ceil((double)(2.0F * var15 / 0.5F));
         float var7 = 2.0F * var15 / (float)var6;

         for (int var8 = 0; var8 < var6; var8++) {
            float var9 = -var15 + ((float)var8 + 0.5F) * var7;
            float var10 = (float)Math.sqrt((double)Math.max(0.0F, var15 * var15 - var9 * var9));
            if (!(var10 < 0.05F)) {
               float var11 = yc(var13 + 0.25F) + var9 - var7 / 2.0F;
               if (!var17 || !(var9 > 0.3F)) {
                  if ((var17 || var4) && Math.abs(var9) < var5) {
                     float var12 = (float)Math.sqrt((double)(var5 * var5 - var9 * var9));
                     if (!(var10 <= var12)) {
                        var0.texOffs(0, 0).addBox(-var10, var11, var13, var10 - var12, var7, 0.52F);
                        var0.texOffs(0, 0).addBox(var12, var11, var13, var10 - var12, var7, 0.52F);
                     }
                  } else {
                     var0.texOffs(0, 0).addBox(-var10, var11, var13, 2.0F * var10, var7, 0.52F);
                  }
               }
            }
         }
      }

      float[] var14 = new float[]{-1.0F, 11.0F};
      float[] var16 = new float[]{1.9F, 1.2F};

      for (int var18 = 0; var18 < 2; var18++) {
         float var19 = var16[var18];
         byte var20 = 8;
         float var21 = 2.0F * var19 / (float)var20;

         for (int var22 = 0; var22 < var20; var22++) {
            float var23 = -var19 + ((float)var22 + 0.5F) * var21;
            float var24 = (float)Math.sqrt((double)Math.max(0.0F, var19 * var19 - var23 * var23));
            if (!(var24 < 0.05F)) {
               var0.texOffs(0, 12)
                  .addBox(-var24, yc(var14[var18]) + (var18 == 1 ? 0.3F : 0.0F) + var23 - var21 / 2.0F, var14[var18], 2.0F * var24, var21, 0.4F);
            }
         }
      }
   }

   static void wing(CubeListBuilder var0) {
      float[] var1 = new float[]{4.5F, 8.0F, 11.5F, 15.0F, 18.0F};

      for (int var2 = -84; var2 < 84; var2++) {
         float var3 = ((float)var2 + 0.5F) * 0.25F;
         float var4 = Math.abs(var3);
         float var5 = var4 / 21.0F;
         float var6 = -22.0F + 26.0F * var5;
         float var7 = 11.0F - 1.5F * var5;
         float var8 = 1.5F - 0.9F * var5;
         if (var5 > 0.9F) {
            var8 -= 0.35F * sm((var5 - 0.9F) / 0.1F);
         }

         float var9 = -4.0F - var8 / 2.0F;
         if (var4 >= 10.5F) {
            var0.texOffs(0, 40).addBox(var3 - 0.126F, var9, var6, 0.252F, var8, var7 - var6);
         } else {
            float var10 = planLead(var4);

            for (float var11 = var10; var11 < -9.0F; var11 += 0.5F) {
               float var12 = var11 + 0.25F;
               float var13 = var8 * (0.3F + 0.7F * sm((var12 + 34.0F) / 25.0F));
               boolean var14 = var12 >= -18.9F && var12 < -17.1F;
               float var15 = Math.min(0.5F, -9.0F - var11);
               var0.texOffs(var14 ? 100 : 0, var14 ? 0 : 40)
                  .addBox(var3 - 0.126F, -4.0F - var13 / 2.0F - (var14 ? 0.03F : 0.0F), var11, 0.252F, var13 + (var14 ? 0.06F : 0.0F), var15 + 0.02F);
            }

            var0.texOffs(0, 40).addBox(var3 - 0.126F, var9, -9.0F, 0.252F, var8, var7 + 9.0F);
         }

         for (float var19 : var1) {
            if (Math.abs(var4 - var19) < 0.2F) {
               var0.texOffs(100, 0).addBox(var3 - 0.126F, var9 - 0.03F, var7 - 7.0F, 0.252F, 0.06F, 5.0F);
            }
         }
      }
   }

   static CubeListBuilder winglet() {
      return CubeListBuilder.create().texOffs(0, 110).addBox(-0.3F, -4.5F, 3.7F, 0.6F, 6.0F, 5.8F);
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      CubeListBuilder var2 = CubeListBuilder.create();
      fuselage(var2);
      wing(var2);
      nacelle(var2);
      PartDefinition var3 = var1.addOrReplaceChild("body", var2, PartPose.offset(0.0F, -3.0F, 0.0F));
      var3.addOrReplaceChild("wl", winglet(), PartPose.offsetAndRotation(-21.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.1F));
      var3.addOrReplaceChild("wr", winglet(), PartPose.offsetAndRotation(21.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1F));
      return LayerDefinition.create(var0, 512, 512);
   }
}
