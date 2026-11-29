/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stxmods.airwar.client.model.DebrisModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.network.payload.DebrisPayload;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

public final class DebrisField {
   private static final int MAX_PIECES = 400;
   private static final double GRAVITY = 0.045;
   private static final int RESTING_TICKS = 600;
   private static final int SINKING_TICKS = 40;
   private static final List<DebrisField.Piece> PIECES = new ArrayList<>();
   @Nullable
   private static DebrisModel model;

   public static void spawn(DebrisPayload var0) {
      ClientLevel var1 = Minecraft.getInstance().level;
      if (var1 != null && var0.kind() >= 0 && var0.kind() < DroneKind.values().length) {
         DroneKind var2 = DroneKind.values()[var0.kind()];
         RandomSource var3 = var1.getRandom();
         Vec3 var4 = new Vec3(var0.x(), var0.y(), var0.z());
         Vec3 var5 = new Vec3((double)var0.velocity().x(), (double)var0.velocity().y(), (double)var0.velocity().z());
         float var6 = Mth.clamp(var2.getLength() / 3.5F, 0.45F, 1.6F);
         int var7 = Mth.clamp(Math.round(6.0F + var2.getLength() * 3.0F), 8, 26);
         if (!var0.airburst()) {
            var7 = Math.max(5, var7 / 2);
         }

         DebrisField.Burst var8 = new DebrisField.Burst();

         for (int var9 = 0; var9 < var7; var9++) {
            Vec3 var10 = new Vec3(var3.nextGaussian(), var3.nextGaussian(), var3.nextGaussian()).normalize().scale(0.12 + var3.nextDouble() * 0.35);
            Vec3 var11 = var0.airburst()
               ? var5.scale(0.55 + var3.nextDouble() * 0.3).add(var10).add(0.0, 0.08, 0.0)
               : new Vec3(var10.x * 1.3, 0.2 + var3.nextDouble() * 0.35, var10.z * 1.3);
            int var12 = var3.nextInt(DebrisModel.shapes());
            float var13 = var6 * (0.6F + var3.nextFloat() * 0.8F);
            boolean var14 = var3.nextFloat() < (var0.airburst() ? 0.3F : 0.45F);
            Vec3 var15 = var4.add(
               (var3.nextDouble() - 0.5) * (double)var2.getWingspan() * 0.5,
               (var3.nextDouble() - 0.5) * 0.4,
               (var3.nextDouble() - 0.5) * (double)var2.getLength() * 0.5
            );
            PIECES.add(new DebrisField.Piece(var2, var12, var13, var14, var8, var15, var11, var3));
         }

         while (PIECES.size() > 400) {
            PIECES.remove(0);
         }
      }
   }

   public static void tick() {
      ClientLevel var0 = Minecraft.getInstance().level;
      if (var0 == null) {
         PIECES.clear();
      } else if (!PIECES.isEmpty()) {
         RandomSource var1 = var0.getRandom();
         Iterator var2 = PIECES.iterator();

         while (var2.hasNext()) {
            DebrisField.Piece var3 = (DebrisField.Piece)var2.next();
            var3.age++;
            var3.previous = var3.position;
            if (var3.resting()) {
               var3.rested++;
               if (var3.burning && var3.rested < 300 && var1.nextInt(4) == 0) {
                  var0.addParticle(ParticleTypes.SMOKE, var3.position.x, var3.position.y + 0.1, var3.position.z, 0.0, 0.04, 0.0);
               }

               if (var3.rested > 60) {
                  var3.position = var3.position.subtract(0.0, 0.02, 0.0);
               }

               if (var3.rested > 70) {
                  var2.remove();
               }
            } else {
               fly(var0, var3, var1);
               trail(var0, var3, var1);
               if (var3.age > 1200 || var3.position.y < (double)(var0.getMinBuildHeight() - 16)) {
                  var2.remove();
               }
            }
         }
      }
   }

   private static void fly(ClientLevel var0, DebrisField.Piece var1, RandomSource var2) {
      boolean var3 = DebrisModel.isSheet(var1.shape);
      double var4 = var3 ? 0.94 : 0.985;
      Vec3 var6 = var1.velocity.scale(var4).add(0.0, -0.045 * (var3 ? 0.6 : 1.0), 0.0);
      if (var3) {
         var6 = var6.add((var2.nextDouble() - 0.5) * 0.03, 0.0, (var2.nextDouble() - 0.5) * 0.03);
      }

      Vec3 var7 = var1.position.add(var6);
      BlockPos var8 = BlockPos.containing(var7);
      if (!var0.getBlockState(var8).getCollisionShape(var0, var8).isEmpty()) {
         float var9 = DebrisModel.halfHeight(var1.shape) * var1.scale;
         double var10 = (double)var8.getY() + var0.getBlockState(var8).getCollisionShape(var0, var8).max(Axis.Y);
         var7 = new Vec3(var7.x, var10 + (double)var9, var7.z);
         if (Math.abs(var6.y) < 0.12) {
            var1.rested = 0;
            var1.velocity = Vec3.ZERO;
            var1.pitch = (float)Math.round(var1.pitch / 180.0F) * 180.0F;
            var1.roll = (float)Math.round(var1.roll / 180.0F) * 180.0F;
            land(var0, var1);
         } else {
            var6 = new Vec3(var6.x * 0.55, -var6.y * 0.3, var6.z * 0.55);
            var1.spinYaw *= 0.5F;
            var1.spinPitch *= 0.5F;
            var1.spinRoll *= 0.5F;
            land(var0, var1);
         }
      }

      var1.position = var7;
      var1.velocity = var6;
      var1.yaw = var1.yaw + var1.spinYaw;
      var1.pitch = var1.pitch + var1.spinPitch;
      var1.roll = var1.roll + var1.spinRoll;
   }

   private static void land(ClientLevel var0, DebrisField.Piece var1) {
      if (!var1.burst.heard) {
         var1.burst.heard = true;
         var0.playLocalSound(
            var1.position.x,
            var1.position.y,
            var1.position.z,
            (SoundEvent)ModSounds.DEBRIS_FALL.get(),
            SoundSource.BLOCKS,
            1.4F,
            0.85F + var0.getRandom().nextFloat() * 0.3F,
            true
         );
      }
   }

   private static void trail(ClientLevel var0, DebrisField.Piece var1, RandomSource var2) {
      Vec3 var3 = var1.position;
      if (var1.burning) {
         var0.addParticle(ParticleTypes.FLAME, var3.x, var3.y, var3.z, 0.0, 0.01, 0.0);
         var0.addParticle(ParticleTypes.LARGE_SMOKE, var3.x, var3.y, var3.z, 0.0, 0.02, 0.0);
      } else if (var1.age < 60 && var2.nextInt(3) == 0) {
         var0.addParticle(ParticleTypes.SMOKE, var3.x, var3.y, var3.z, 0.0, 0.01, 0.0);
      }
   }

   public static void render(RenderLevelStageEvent var0) {
      if (var0.getStage() == Stage.AFTER_ENTITIES && !PIECES.isEmpty()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null) {
            if (model == null) {
               model = new DebrisModel(var1.getEntityModels().bakeLayer(ModModelLayers.DEBRIS));
            }

            float var2 = var0.getPartialTick().getGameTimeDeltaPartialTick(false);
            Vec3 var3 = var0.getCamera().getPosition();
            PoseStack var4 = var0.getPoseStack();
            BufferSource var5 = var1.renderBuffers().bufferSource();
            MutableBlockPos var6 = new MutableBlockPos();

            for (DebrisField.Piece var8 : PIECES) {
               Vec3 var9 = var8.previous.lerp(var8.position, (double)var2);
               if (!(var9.distanceToSqr(var3) > 65536.0)) {
                  float var10 = var8.resting() ? 0.0F : var2;
                  var4.pushPose();
                  var4.translate(var9.x - var3.x, var9.y - var3.y, var9.z - var3.z);
                  var4.mulPose(com.mojang.math.Axis.YP.rotationDegrees(var8.yaw + var8.spinYaw * var10));
                  var4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(var8.pitch + var8.spinPitch * var10));
                  var4.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(var8.roll + var8.spinRoll * var10));
                  var4.scale(var8.scale, var8.scale, var8.scale);
                  var6.set(Mth.floor(var9.x), Mth.floor(var9.y + 0.5), Mth.floor(var9.z));
                  int var11 = var8.burning ? -9805222 : -1;
                  model.piece(var8.shape)
                     .render(
                        var4,
                        var5.getBuffer(RenderType.entityCutoutNoCull(var8.kind.texture())),
                        LevelRenderer.getLightColor(var1.level, var6),
                        OverlayTexture.NO_OVERLAY,
                        var11
                     );
                  var4.popPose();
               }
            }

            var5.endBatch();
         }
      }
   }

   public static void clear() {
      PIECES.clear();
      model = null;
   }

   private DebrisField() {
   }

   private static final class Burst {
      boolean heard;
   }

   private static final class Piece {
      final DroneKind kind;
      final int shape;
      final float scale;
      final boolean burning;
      final DebrisField.Burst burst;
      Vec3 position;
      Vec3 previous;
      Vec3 velocity;
      float yaw;
      float pitch;
      float roll;
      float spinYaw;
      float spinPitch;
      float spinRoll;
      int age;
      int rested = -1;

      Piece(DroneKind var1, int var2, float var3, boolean var4, DebrisField.Burst var5, Vec3 var6, Vec3 var7, RandomSource var8) {
         this.kind = var1;
         this.shape = var2;
         this.scale = var3;
         this.burning = var4;
         this.burst = var5;
         this.position = var6;
         this.previous = var6;
         this.velocity = var7;
         this.yaw = var8.nextFloat() * 360.0F;
         this.pitch = var8.nextFloat() * 360.0F;
         this.roll = var8.nextFloat() * 360.0F;
         this.spinYaw = (var8.nextFloat() - 0.5F) * 40.0F;
         this.spinPitch = (var8.nextFloat() - 0.5F) * 40.0F;
         this.spinRoll = (var8.nextFloat() - 0.5F) * 40.0F;
      }

      boolean resting() {
         return this.rested >= 0;
      }
   }
}
