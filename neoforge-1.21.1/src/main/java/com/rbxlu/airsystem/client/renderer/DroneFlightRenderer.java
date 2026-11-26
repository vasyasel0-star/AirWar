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
 *  net.neoforged.neoforge.client.event.RenderLevelStageEvent
 *  net.neoforged.neoforge.client.event.RenderLevelStageEvent$Stage
 */
package com.rbxlu.airsystem.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.FeedCamFix;
import com.rbxlu.airsystem.client.FlightMode;
import com.rbxlu.airsystem.client.model.AerialBombModel;
import com.rbxlu.airsystem.client.model.DroneModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.client.renderer.ParachuteRenderer;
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
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class DroneFlightRenderer {
    private static final ResourceLocation BOMB_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"textures/entity/drone/aerial_bomb.png");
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

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        Vec3 vec3;
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (ClientDroneStore.drones().isEmpty() && ClientDroneStore.munitions().isEmpty()) {
            return;
        }
        float f = renderLevelStageEvent.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 vec32 = renderLevelStageEvent.getCamera().getPosition();
        Frustum frustum = renderLevelStageEvent.getFrustum();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (ClientDroneStore.ClientDrone object : ClientDroneStore.drones()) {
            vec3 = object.lerpPosition(f);
            double d = Math.max(object.kind().getLength(), object.kind().getWingspan());
            if (!FlightMode.keepDrone(frustum.isVisible(new AABB(vec3.x - d, vec3.y - d, vec3.z - d, vec3.x + d, vec3.y + d, vec3.z + d)), object)) continue;
            if (object.chute()) {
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
            droneModel.setup(object.state(), object.engineDead(), object.propellerSpin(), (float)object.age() + f);
            mutableBlockPos.set(Mth.floor((double)vec3.x), Mth.floor((double)vec3.y), Mth.floor((double)vec3.z));
            int n = LevelRenderer.getLightColor((BlockAndTintGetter)minecraft.level, (BlockPos)mutableBlockPos);
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)object.kind().texture()));
            droneModel.render(poseStack, vertexConsumer, n, OverlayTexture.NO_OVERLAY, -1);
            poseStack.popPose();
        }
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
    }

    private DroneFlightRenderer() {
    }
}

