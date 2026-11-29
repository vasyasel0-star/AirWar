/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

public final class Fireballs {
   private static final ResourceLocation FLASH = texture("flash");
   private static final ResourceLocation[] FIRE = new ResourceLocation[]{texture("fire_0"), texture("fire_1"), texture("fire_2"), texture("fire_3")};
   private static final int FLASH_TICKS = 7;
   private static final double FLASH_REACH = 640.0;
   private static final double FIRE_REACH = 260.0;
   private static final int MAX_BALLS = 48;
   private static final List<Fireballs.Ball> BALLS = new ArrayList<>();

   public static void spawn(Vec3 var0, float var1, boolean var2, boolean var3, RandomSource var4) {
      float var5 = 0.9F + var1 * (var3 ? 0.35F : 0.5F);
      int var6 = Mth.clamp(Math.round(5.0F + var1 * (var2 ? 4.0F : 3.0F)), 6, 34);
      int var7 = 0;
      ArrayList var8 = new ArrayList();

      for (int var9 = 0; var9 < var6; var9++) {
         Vec3 var10 = new Vec3(var4.nextGaussian(), var4.nextGaussian() * 0.7 + 0.25, var4.nextGaussian()).normalize();
         double var11 = (double)var5 * 0.45 * Math.sqrt(var4.nextDouble());
         int var13 = 12 + var4.nextInt(10) + (var2 ? 10 : 0);
         int var14 = var4.nextInt(4);
         var8.add(
            new Fireballs.Puff(
               var10.scale(var11),
               var10.scale((double)var5 * 0.05).add(0.0, 0.035 + var4.nextDouble() * 0.03, 0.0),
               var5 * (0.55F + var4.nextFloat() * 0.6F),
               var4.nextFloat() * 360.0F,
               (var4.nextFloat() - 0.5F) * 8.0F,
               var4.nextInt(FIRE.length),
               var14,
               var13
            )
         );
         var7 = Math.max(var7, var14 + var13);
      }

      Fireballs.Ball var15 = new Fireballs.Ball(var0, var1 * (var3 ? 0.6F : 1.0F), Math.max(var7, 7));
      var15.puffs.addAll(var8);
      BALLS.add(var15);

      while (BALLS.size() > 48) {
         BALLS.remove(0);
      }
   }

   public static void tick() {
      Iterator var0 = BALLS.iterator();

      while (var0.hasNext()) {
         Fireballs.Ball var1 = (Fireballs.Ball)var0.next();
         if (++var1.age > var1.lifetime) {
            var0.remove();
         }
      }
   }

   public static void render(RenderLevelStageEvent var0) {
      if (var0.getStage() == Stage.AFTER_PARTICLES && !BALLS.isEmpty()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null) {
            float var2 = var0.getPartialTick().getGameTimeDeltaPartialTick(false);
            Camera var3 = var0.getCamera();
            Vec3 var4 = var3.getPosition();
            PoseStack var5 = var0.getPoseStack();
            BufferSource var6 = var1.renderBuffers().bufferSource();

            for (Fireballs.Ball var8 : BALLS) {
               double var9 = var8.at.distanceTo(var4);
               float var11 = (float)var8.age + var2;
               if (var9 < 260.0) {
                  for (Fireballs.Puff var13 : var8.puffs) {
                     fire(var5, var6, var3, var4, var8, var13, var11);
                  }
               }

               if (var9 < 640.0 && var11 < 7.0F) {
                  flash(var5, var6, var3, var4, var8, var11, var9);
               }
            }

            var6.endBatch();
         }
      }
   }

   private static void flash(PoseStack var0, MultiBufferSource var1, Camera var2, Vec3 var3, Fireballs.Ball var4, float var5, double var6) {
      float var8 = var5 / 7.0F;
      float var9 = (1.0F - var8) * (1.0F - var8);
      float var10 = (2.5F + var4.power * 2.2F) * (0.55F + 0.45F * Mth.sqrt(var8)) + (float)var6 * 0.012F;
      billboard(var0, var1.getBuffer(RenderType.eyes(FLASH)), var2, var3, var4.at, var10, 0.0F, var9, var9 * 0.96F, var9 * 0.85F);
   }

   private static void fire(PoseStack var0, MultiBufferSource var1, Camera var2, Vec3 var3, Fireballs.Ball var4, Fireballs.Puff var5, float var6) {
      float var7 = var6 - (float)var5.delay;
      if (!(var7 <= 0.0F) && !(var7 >= (float)var5.life)) {
         float var8 = var7 / (float)var5.life;
         float var9;
         float var10;
         float var11;
         if (var8 < 0.18F) {
            float var12 = var8 / 0.18F;
            var9 = 1.0F;
            var10 = Mth.lerp(var12, 0.95F, 0.62F);
            var11 = Mth.lerp(var12, 0.75F, 0.18F);
         } else if (var8 < 0.55F) {
            float var15 = (var8 - 0.18F) / 0.37F;
            var9 = Mth.lerp(var15, 1.0F, 0.78F);
            var10 = Mth.lerp(var15, 0.62F, 0.22F);
            var11 = Mth.lerp(var15, 0.18F, 0.04F);
         } else {
            float var16 = (var8 - 0.55F) / 0.45F;
            var9 = Mth.lerp(var16, 0.78F, 0.18F);
            var10 = Mth.lerp(var16, 0.22F, 0.03F);
            var11 = Mth.lerp(var16, 0.04F, 0.01F);
         }

         float var17 = 1.0F - var8 * var8;
         Vec3 var13 = var4.at.add(var5.offset.scale(1.0 + (double)var8 * 1.4)).add(var5.drift.scale((double)var7));
         float var14 = var5.size * (0.45F + 0.75F * Mth.sqrt(var8));
         billboard(
            var0,
            var1.getBuffer(RenderType.eyes(FIRE[var5.texture])),
            var2,
            var3,
            var13,
            var14,
            var5.roll + var5.spin * var7,
            var9 * var17,
            var10 * var17,
            var11 * var17
         );
      }
   }

   private static void billboard(
      PoseStack var0, VertexConsumer var1, Camera var2, Vec3 var3, Vec3 var4, float var5, float var6, float var7, float var8, float var9
   ) {
      var0.pushPose();
      var0.translate(var4.x - var3.x, var4.y - var3.y, var4.z - var3.z);
      var0.mulPose(var2.rotation());
      var0.mulPose(Axis.ZP.rotationDegrees(var6));
      var0.scale(var5, var5, var5);
      Pose var10 = var0.last();
      vertex(var1, var10, 1.0F, -1.0F, 1.0F, 1.0F, var7, var8, var9);
      vertex(var1, var10, 1.0F, 1.0F, 1.0F, 0.0F, var7, var8, var9);
      vertex(var1, var10, -1.0F, 1.0F, 0.0F, 0.0F, var7, var8, var9);
      vertex(var1, var10, -1.0F, -1.0F, 0.0F, 1.0F, var7, var8, var9);
      var0.popPose();
   }

   private static void vertex(VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.addVertex(var1, var2, var3, 0.0F)
         .setColor(var6, var7, var8, 1.0F)
         .setUv(var4, var5)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, 0.0F, 0.0F, 1.0F);
   }

   public static void clear() {
      BALLS.clear();
   }

   private static ResourceLocation texture(String var0) {
      return ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/" + var0 + ".png");
   }

   private Fireballs() {
   }

   private static final class Ball {
      final Vec3 at;
      final float power;
      final List<Fireballs.Puff> puffs = new ArrayList<>();
      final int lifetime;
      int age;

      Ball(Vec3 var1, float var2, int var3) {
         this.at = var1;
         this.power = var2;
         this.lifetime = var3;
      }
   }

   private static final class Puff {
      final Vec3 offset;
      final Vec3 drift;
      final float size;
      final float roll;
      final float spin;
      final int texture;
      final int delay;
      final int life;

      Puff(Vec3 var1, Vec3 var2, float var3, float var4, float var5, int var6, int var7, int var8) {
         this.offset = var1;
         this.drift = var2;
         this.size = var3;
         this.roll = var4;
         this.spin = var5;
         this.texture = var6;
         this.delay = var7;
         this.life = var8;
      }
   }
}
