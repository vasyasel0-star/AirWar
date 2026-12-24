/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.renderer;

import com.stxmods.airwar.client.renderer.ParachuteRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.FlightMode;
import com.rbxlu.airsystem.client.model.AerialBombModel;
import com.rbxlu.airsystem.client.model.DroneModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

public final class DroneFlightRenderer {
   private static final ResourceLocation BOMB_TEXTURE = ResourceLocation.fromNamespaceAndPath("airwar", "textures/entity/drone/aerial_bomb.png");
   private static final Map<DroneKind, DroneModel> MODELS = new EnumMap<>(DroneKind.class);
   private static AerialBombModel bombModel;

   public static void invalidate() {
      MODELS.clear();
      bombModel = null;
   }

   private static DroneModel model(DroneKind var0) {
      return MODELS.computeIfAbsent(var0, var0x -> new DroneModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.drone(var0x)), var0x));
   }

   private static AerialBombModel bombModel() {
      if (bombModel == null) {
         bombModel = new AerialBombModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.AERIAL_BOMB));
      }

      return bombModel;
   }

      private static void renderBlocks(
      net.minecraft.world.level.Level level, PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, Vec3 cam, Frustum frustum
   ) {
      java.util.Iterator<com.rbxlu.airsystem.content.drone.DroneBlockEntity> it = com.rbxlu.airsystem.content.drone.DroneBlockEntity.CLIENT.iterator();

      while (it.hasNext()) {
         com.rbxlu.airsystem.content.drone.DroneBlockEntity be = it.next();
         if (be.isRemoved()) {
            it.remove();
            continue;
         }

         if (be.getLevel() != level) {
            continue;
         }

         if (!be.kindKnown) {
            continue;
         }

         net.minecraft.core.BlockPos pos = be.getBlockPos();
         double dx = (double)pos.getX() + 0.5 - cam.x;
         double dy = (double)pos.getY() + 0.5 - cam.y;
         double dz = (double)pos.getZ() + 0.5 - cam.z;
         if (dx * dx + dy * dy + dz * dz > MAX_DRAW_SQ || !frustum.isVisible(new AABB(pos).inflate(be.getKind() == DroneKind.TU_141 || be.getKind() == DroneKind.FP_5 ? 4.5 : 1.5))) {
            continue;
         }

         ps.pushPose();

         try {
            ps.translate((double)pos.getX() - cam.x, (double)pos.getY() - cam.y, (double)pos.getZ() - cam.z);
            ps.translate(0.5, 0.05, 0.5);
            if (be.getKind() == DroneKind.STRIZH) {
               ps.translate(0.0, 0.26, 0.0);
            }
            if (be.getKind() == DroneKind.PALIANYTSIA && !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(level, pos)) {
               // lower the fuselage so it rests on the ground instead of hovering
               ps.translate(0.0, -0.045 - 3.8 * com.stxmods.airwar.client.model.ShahedScale.of("palianytsia") / 16.0, 0.0);
            }

            float yaw = ((net.minecraft.core.Direction)be.getBlockState().getValue((net.minecraft.world.level.block.state.properties.Property)com.rbxlu.airsystem.content.drone.DroneBlock.FACING)).toYRot();
            ps.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            if (com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(level, pos)) {
               ps.translate(0.0, 0.0125, 0.0);
               if (level.getBlockState(pos.below()).getBlock() instanceof com.stxmods.airwar.content.drone.HeavyLauncherBlock) {
                  // per-model belly height, so every missile rests on the rails
                  ps.translate(0.0, be.getKind() == DroneKind.PALIANYTSIA ? -0.17 : be.getKind() == DroneKind.GERAN_5 ? 0.21 : 0.25, 0.0);
               }
               ps.mulPose(Axis.XP.rotationDegrees(level.getBlockState(pos.below()).getBlock() instanceof com.stxmods.airwar.content.drone.HeavyLauncherBlock ? 14.0F : 22.5F));
               if (be.getKind() == com.rbxlu.airsystem.content.drone.DroneKind.MOLNIYA) {
                  ps.translate(0.0, 0.23, 0.0); // booms rest on top of the launcher rails
               }
            }

            ps.scale(-1.0F, -1.0F, 1.0F);
            DroneModel m = model(be.getKind());
            m.setup(com.rbxlu.airsystem.content.drone.DroneState.IDLE, false, 0.0F, 0.0F);
            int light = LevelRenderer.getLightColor(level, pos);
            com.stxmods.airwar.client.model.MeshModel.lod = dx * dx + dy * dy + dz * dz > com.stxmods.airwar.client.model.MeshModel.LOD_DISTANCE_SQ;
            m.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(be.getKind().texture())), light, OverlayTexture.NO_OVERLAY, -1);
            com.stxmods.airwar.client.model.MeshModel.lod = false;
         } catch (Throwable t) {
            System.err.println("[AirWar] block drone render failed: " + t);
         } finally {
            ps.popPose();
         }
      }
   }

   public static void render(RenderLevelStageEvent var0) {
      if (var0.getStage() == Stage.AFTER_ENTITIES) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null) {
            if (!ClientDroneStore.drones().isEmpty() || !ClientDroneStore.munitions().isEmpty() || !com.rbxlu.airsystem.content.drone.DroneBlockEntity.CLIENT.isEmpty()) {
               float var2 = var0.getPartialTick().getGameTimeDeltaPartialTick(false);
               Vec3 var3 = var0.getCamera().getPosition();
               Frustum var4 = var0.getFrustum();
               PoseStack var5 = var0.getPoseStack();
               BufferSource var6 = var1.renderBuffers().bufferSource();
               MutableBlockPos var7 = new MutableBlockPos();

               int totalDrones = ClientDroneStore.drones().size();
               int farCount = 0;
               float airwarFogS = com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart();
               float airwarFogE = com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd();
               com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(Float.MAX_VALUE);
               com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
               for (ClientDroneStore.ClientDrone var9 : ClientDroneStore.drones()) {
                  Vec3 var10 = var9.lerpPosition(var2);
                  double var11 = (double)Math.max(var9.kind().getLength(), var9.kind().getWingspan());
                  if (FlightMode.keepDrone(
                     var4.isVisible(new AABB(var10.x - var11, var10.y - var11, var10.z - var11, var10.x + var11, var10.y + var11, var10.z + var11)), var9
                  )) {
                     double lodD = var10.distanceToSqr(var3);
                     if (lodD > MAX_DRAW_SQ) continue;
                     if (var9.chute() && lodD < 4096.0) {
                        var7.set(Mth.floor(var10.x), Mth.floor(var10.y + 2.0), Mth.floor(var10.z));
                        var5.pushPose();
                        var5.translate(var10.x - var3.x, var10.y - var3.y, var10.z - var3.z);
                        ParachuteRenderer.render(var5, var6, var9, var2, LevelRenderer.getLightColor(var1.level, var7));
                        var5.popPose();
                     }

                     var5.pushPose();
                     var5.translate(var10.x - var3.x, var10.y - var3.y, var10.z - var3.z);
                     var5.mulPose(Axis.YP.rotationDegrees(180.0F - FlightMode.rYaw(FeedCamFix.sy(var9, var2), var9)));
                     var5.mulPose(Axis.XP.rotationDegrees(-FlightMode.rPitch(FeedCamFix.sp(var9, var2), var9)));
                     var5.mulPose(Axis.ZP.rotationDegrees(FlightMode.rRoll(FeedCamFix.sr(var9, var2), var9)));
                     var5.scale(-1.0F, -1.0F, 1.0F);
                     DroneModel var13 = model(var9.kind());
                     var13.setup(var9.state(), var9.engineDead(), var9.propellerSpin(var2), (float)var9.age() + var2);
                     var7.set(Mth.floor(var10.x), Mth.floor(var10.y), Mth.floor(var10.z));
                     int var14 = LevelRenderer.getLightColor(var1.level, var7);
                     VertexConsumer var15 = var6.getBuffer(RenderType.entityCutoutNoCull(var9.kind().texture()));
                     com.stxmods.airwar.client.model.MeshModel.lod = lodD > com.stxmods.airwar.client.model.MeshModel.LOD_DISTANCE_SQ;
                     com.stxmods.airwar.client.model.MeshModel.far = false; // props keep spinning up close
                     com.stxmods.airwar.client.model.MeshModel.lodBox = false; // never a box
                     if (true) { // no cap on the number of far drones
                        var13.render(var5, var15, var14, OverlayTexture.NO_OVERLAY, -1);
                     }
                     com.stxmods.airwar.client.model.MeshModel.far = false;
                     com.stxmods.airwar.client.model.MeshModel.lod = false;
                     com.stxmods.airwar.client.model.MeshModel.lodBox = false;
                     var5.popPose();
                  }
               }

               renderBlocks(var1.level, var5, var6, var3, var4);

               for (ClientDroneStore.ClientMunition var17 : ClientDroneStore.munitions()) {
                  Vec3 var18 = var17.lerpPosition(var2);
                  if (var4.isVisible(new AABB(var18.x - 2.0, var18.y - 2.0, var18.z - 2.0, var18.x + 2.0, var18.y + 2.0, var18.z + 2.0))) {
                     var5.pushPose();
                     var5.translate(var18.x - var3.x, var18.y - var3.y, var18.z - var3.z);
                     var5.mulPose(Axis.YP.rotationDegrees(180.0F - var17.yaw()));
                     var5.mulPose(Axis.XP.rotationDegrees(-var17.pitch()));
                     var5.scale(-1.0F, -1.0F, 1.0F);
                     AerialBombModel var19 = bombModel();
                     var19.setup((float)var17.age() + var2);
                     var7.set(Mth.floor(var18.x), Mth.floor(var18.y), Mth.floor(var18.z));
                     int var12 = LevelRenderer.getLightColor(var1.level, var7);
                     var19.render(var5, var6.getBuffer(RenderType.entityCutoutNoCull(BOMB_TEXTURE)), var12, OverlayTexture.NO_OVERLAY, -1);
                     var5.popPose();
                  }
               }

               var6.endBatch();
               com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(airwarFogS);
               com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(airwarFogE);
            }
         }
      }
   }

   /** Drones are drawn up to this distance (blocks, squared): 600 blocks. Nothing is simplified before that. */
   private static final double MAX_DRAW_SQ = 600.0 * 600.0;

   private DroneFlightRenderer() {
   }
}
