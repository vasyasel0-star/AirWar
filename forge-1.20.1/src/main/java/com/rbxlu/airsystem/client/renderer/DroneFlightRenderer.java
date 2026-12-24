/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 */
package com.rbxlu.airsystem.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.FlightMode;
import com.rbxlu.airsystem.client.model.AerialBombModel;
import com.rbxlu.airsystem.client.model.DroneModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.stxmods.airwar.client.renderer.ParachuteRenderer;
import com.rbxlu.airsystem.content.drone.DroneKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class DroneFlightRenderer {
    private static final ResourceLocation BOMB_TEXTURE = new ResourceLocation((String)"airwar", (String)"textures/entity/drone/aerial_bomb.png");
    private static final Map<DroneKind, DroneModel> MODELS = new EnumMap<DroneKind, DroneModel>(DroneKind.class);
    private static AerialBombModel bombModel;

    public static void invalidate() {
        MODELS.clear();
        bombModel = null;
    }

    private static DroneModel model(DroneKind droneKind2) {
        return MODELS.computeIfAbsent(droneKind2, droneKind -> new DroneModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.drone(droneKind)), (DroneKind)((Object)droneKind)));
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
            double distSq = dx * dx + dy * dy + dz * dz;
            com.stxmods.airwar.client.model.MeshModel.far = true;
            com.stxmods.airwar.client.model.MeshModel.lod = distSq > com.stxmods.airwar.client.model.MeshModel.LOD_DISTANCE_SQ;
            com.stxmods.airwar.client.model.MeshModel.lodBox = false;
            m.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(be.getKind().texture())), light, OverlayTexture.NO_OVERLAY, -1);
            com.stxmods.airwar.client.model.MeshModel.far = false;
            com.stxmods.airwar.client.model.MeshModel.lod = false;
            com.stxmods.airwar.client.model.MeshModel.lodBox = false;
         } catch (Throwable t) {
            System.err.println("[AirWar] block drone render failed: " + t);
         } finally {
            ps.popPose();
         }
      }
   }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        Vec3 vec3;
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (ClientDroneStore.drones().isEmpty() && ClientDroneStore.munitions().isEmpty() && com.rbxlu.airsystem.content.drone.DroneBlockEntity.CLIENT.isEmpty()) {
            return;
        }
        float f = renderLevelStageEvent.getPartialTick();
        Vec3 vec32 = renderLevelStageEvent.getCamera().getPosition();
        Frustum frustum = renderLevelStageEvent.getFrustum();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int totalDrones = ClientDroneStore.drones().size();
        int farCount = 0;
        float airwarFogS = com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart();
        float airwarFogE = com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(Float.MAX_VALUE);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        for (ClientDroneStore.ClientDrone object : ClientDroneStore.drones()) {
            vec3 = object.lerpPosition(f);
            double d = Math.max(object.kind().getLength(), object.kind().getWingspan());
            if (!FlightMode.keepDrone(frustum.isVisible(new AABB(vec3.x - d, vec3.y - d, vec3.z - d, vec3.x + d, vec3.y + d, vec3.z + d)), object)) continue;
            double lodD = vec3.distanceToSqr(vec32);
            if (lodD > MAX_DRAW_SQ) continue;
            if (object.chute() && lodD < 4096.0) {
                mutableBlockPos.set(Mth.floor((double)vec3.x), Mth.floor((double)(vec3.y + 2.0)), Mth.floor((double)vec3.z));
                poseStack.pushPose();
                poseStack.translate(vec3.x - vec32.x, vec3.y - vec32.y, vec3.z - vec32.z);
                ParachuteRenderer.render(poseStack, (MultiBufferSource)bufferSource, object, f, LevelRenderer.getLightColor((BlockAndTintGetter)minecraft.level, (BlockPos)mutableBlockPos));
                poseStack.popPose();
            }
            poseStack.pushPose();
            poseStack.translate(vec3.x - vec32.x, vec3.y - vec32.y, vec3.z - vec32.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - FlightMode.rYaw(FeedCamFix.sy(object, f), object)));
            poseStack.mulPose(Axis.XP.rotationDegrees(-FlightMode.rPitch(FeedCamFix.sp(object, f), object)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(FlightMode.rRoll(FeedCamFix.sr(object, f), object)));
            poseStack.scale(-1.0f, -1.0f, 1.0f);
            DroneModel droneModel = DroneFlightRenderer.model(object.kind());
            droneModel.setup(object.state(), object.engineDead(), object.propellerSpin(f), (float)object.age() + f);
            mutableBlockPos.set(Mth.floor((double)vec3.x), Mth.floor((double)vec3.y), Mth.floor((double)vec3.z));
            int n = LevelRenderer.getLightColor((BlockAndTintGetter)minecraft.level, (BlockPos)mutableBlockPos);
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)object.kind().texture()));
            com.stxmods.airwar.client.model.MeshModel.lod = lodD > com.stxmods.airwar.client.model.MeshModel.LOD_DISTANCE_SQ;
            com.stxmods.airwar.client.model.MeshModel.far = false; // props keep spinning up close
            com.stxmods.airwar.client.model.MeshModel.lodBox = false; // never a box
            if (true) { // no cap on the number of far drones
                droneModel.render(poseStack, vertexConsumer, n, OverlayTexture.NO_OVERLAY, -1);
            }
            com.stxmods.airwar.client.model.MeshModel.far = false;
            com.stxmods.airwar.client.model.MeshModel.lod = false;
            com.stxmods.airwar.client.model.MeshModel.lodBox = false;
            poseStack.popPose();
        }
        DroneFlightRenderer.renderBlocks((net.minecraft.world.level.Level)minecraft.level, poseStack, (MultiBufferSource)bufferSource, vec32, frustum);
        for (ClientDroneStore.ClientMunition clientMunition : ClientDroneStore.munitions()) {
            vec3 = clientMunition.lerpPosition(f);
            if (!frustum.isVisible(new AABB(vec3.x - 2.0, vec3.y - 2.0, vec3.z - 2.0, vec3.x + 2.0, vec3.y + 2.0, vec3.z + 2.0))) continue;
            poseStack.pushPose();
            poseStack.translate(vec3.x - vec32.x, vec3.y - vec32.y, vec3.z - vec32.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - clientMunition.yaw()));
            poseStack.mulPose(Axis.XP.rotationDegrees(-clientMunition.pitch()));
            poseStack.scale(-1.0f, -1.0f, 1.0f);
            AerialBombModel aerialBombModel = DroneFlightRenderer.bombModel();
            aerialBombModel.setup((float)clientMunition.age() + f);
            mutableBlockPos.set(Mth.floor((double)vec3.x), Mth.floor((double)vec3.y), Mth.floor((double)vec3.z));
            int n = LevelRenderer.getLightColor((BlockAndTintGetter)minecraft.level, (BlockPos)mutableBlockPos);
            aerialBombModel.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)BOMB_TEXTURE)), n, OverlayTexture.NO_OVERLAY, -1);
            poseStack.popPose();
        }
        bufferSource.endBatch();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(airwarFogS);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(airwarFogE);
    }

    /** Drones are drawn up to this distance (blocks, squared): 600 blocks. Nothing is simplified before that. */
    private static final double MAX_DRAW_SQ = 600.0 * 600.0;

    private DroneFlightRenderer() {
    }
}

