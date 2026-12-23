/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public final class ParachuteRenderer {
   private static final ResourceLocation CANOPY = ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/canopy.png");
   private static final int GORES = 12;
   private static final int RINGS = 4;
   private static final double SKIRT = Math.toRadians(72.0);

   public static void render(PoseStack var0, MultiBufferSource var1, ClientDroneStore.ClientDrone var2, float var3, int var4) {
      float var5 = Math.max(1.1F, var2.kind().getWingspan() * 0.6F);
      if (var2.kind() == com.rbxlu.airsystem.content.drone.DroneKind.TU_141) {
         var5 = 2.8F; // long, heavy airframe: bigger canopy
      }
      float var6 = var5 * 1.7F;
      float var7 = (float)var2.age() + var3;
      var0.pushPose();
      var0.mulPose(Axis.XP.rotationDegrees(Mth.sin(var7 * 0.09F) * 6.0F));
      var0.mulPose(Axis.ZP.rotationDegrees(Mth.cos(var7 * 0.07F) * 5.0F));
      Pose var8 = var0.last();
      VertexConsumer var9 = var1.getBuffer(RenderType.entityCutoutNoCull(CANOPY));

      for (int var10 = 0; var10 < 4; var10++) {
         double var11 = SKIRT * (double)var10 / 4.0;
         double var13 = SKIRT * (double)(var10 + 1) / 4.0;

         for (int var15 = 0; var15 < 12; var15++) {
            double var16 = (Math.PI * 2) * (double)var15 / 12.0;
            double var18 = (Math.PI * 2) * (double)(var15 + 1) / 12.0;
            int var20 = var15 % 2 == 0 ? -2070998 : -1184797;
            Vector3f var21 = dome(var5, var6, var11, var16);
            Vector3f var22 = dome(var5, var6, var11, var18);
            Vector3f var23 = dome(var5, var6, var13, var18);
            Vector3f var24 = dome(var5, var6, var13, var16);
            quad(var9, var8, var21, var22, var23, var24, var20, var4);
         }
      }

      float var25 = 0.025F;

      for (byte var26 = 0; var26 < 12; var26 += 2) {
         Vector3f var12 = dome(var5, var6, SKIRT, (Math.PI * 2) * (double)var26 / 12.0);
         Vector3f var27 = new Vector3f(0.0F, 0.3F, 0.0F);
         quad(
            var9,
            var8,
            new Vector3f(var12).add(-var25, 0.0F, 0.0F),
            new Vector3f(var12).add(var25, 0.0F, 0.0F),
            new Vector3f(var27).add(var25, 0.0F, 0.0F),
            new Vector3f(var27).add(-var25, 0.0F, 0.0F),
            -12961226,
            var4
         );
         quad(
            var9,
            var8,
            new Vector3f(var12).add(0.0F, 0.0F, -var25),
            new Vector3f(var12).add(0.0F, 0.0F, var25),
            new Vector3f(var27).add(0.0F, 0.0F, var25),
            new Vector3f(var27).add(0.0F, 0.0F, -var25),
            -12961226,
            var4
         );
      }

      var0.popPose();
   }

   private static Vector3f dome(float var0, float var1, double var2, double var4) {
      float var6 = (float)((double)var0 * Math.sin(var2));
      float var7 = (float)((double)var1 + (double)var0 * 0.55 * Math.cos(var2));
      return new Vector3f(var6 * (float)Math.cos(var4), var7, var6 * (float)Math.sin(var4));
   }

   private static void quad(VertexConsumer var0, Pose var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, int var6, int var7) {
      Vector3f var8 = new Vector3f(var4).sub(var2).cross(new Vector3f(var5).sub(var3)).normalize();
      vertex(var0, var1, var2, 0.0F, 0.0F, var6, var7, var8);
      vertex(var0, var1, var3, 1.0F, 0.0F, var6, var7, var8);
      vertex(var0, var1, var4, 1.0F, 1.0F, var6, var7, var8);
      vertex(var0, var1, var5, 0.0F, 1.0F, var6, var7, var8);
   }

   private static void vertex(VertexConsumer var0, Pose var1, Vector3f var2, float var3, float var4, int var5, int var6, Vector3f var7) {
      var0.addVertex(var1, var2.x, var2.y, var2.z)
         .setColor(var5)
         .setUv(var3, var4)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(var6)
         .setNormal(var1, var7.x, var7.y, var7.z);
   }

   private ParachuteRenderer() {
   }
}
