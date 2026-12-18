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
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.properties.Property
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
import com.rbxlu.airsystem.client.model.AerialBombModel;
import com.rbxlu.airsystem.client.model.DroneModel;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.model.MeshModel;
import com.stxmods.airwar.client.model.ShahedScale;
import com.stxmods.airwar.client.renderer.ParachuteRenderer;
import com.stxmods.airwar.content.drone.LauncherBlock;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class DroneFlightRenderer {
    private static final ResourceLocation BOMB_TEXTURE = new ResourceLocation("airwar", "textures/entity/drone/aerial_bomb.png");
    private static final Map<DroneKind, DroneModel> MODELS = new EnumMap<DroneKind, DroneModel>(DroneKind.class);
    private static AerialBombModel bombModel;
    // ---- LOD adapts to the video setting "Render Distance": drones vanish at (renderDistance - 1) chunks ----
    private static double cullSq = 16384.0;   // squared max draw distance in blocks
    private static double lodK2 = 1.0;        // squared scale for the other LOD tiers (1.0 == old 8-chunk tuning)
    private static java.lang.reflect.Field optionsField;
    private static java.lang.reflect.Method rdMethod;
    private static java.lang.reflect.Method getMethod;
    private static boolean rdTried;
    private static int lodTick;

    private static int renderDistanceChunks(Minecraft mc) {
        try {
            if (!rdTried) {
                rdTried = true;
                for (String n : new String[]{"f_91066_", "options"}) {
                    try { optionsField = Minecraft.class.getField(n); break; } catch (Throwable ignored) { }
                }
                if (optionsField != null) {
                    Object opts = optionsField.get(mc);
                    for (String n : new String[]{"m_193772_", "renderDistance"}) {
                        try { rdMethod = opts.getClass().getMethod(n); break; } catch (Throwable ignored) { }
                    }
                    if (rdMethod != null) {
                        Object oi = rdMethod.invoke(opts);
                        getMethod = oi.getClass().getMethod("m_231551_");
                    }
                }
            }
            if (optionsField != null && rdMethod != null && getMethod != null) {
                Object oi = rdMethod.invoke(optionsField.get(mc));
                return ((Number)getMethod.invoke(oi)).intValue();
            }
        } catch (Throwable ignored) { }
        return 9;   // fallback == old fixed 128 blocks
    }

    private static void updateLod(Minecraft mc) {
        if ((lodTick++ & 15) != 0) {
            return;
        }
        double maxD = Math.max(32.0, (double)(renderDistanceChunks(mc) - 1) * 16.0);
        cullSq = maxD * maxD;
        double k = Math.min(2.0, Math.max(0.5, maxD / 128.0));
        lodK2 = k * k;
    }

    public static void invalidate() {
        MODELS.clear();
        bombModel = null;
    }

    private static DroneModel model(DroneKind droneKind2) {
        return MODELS.computeIfAbsent(droneKind2, droneKind -> new DroneModel(Minecraft.m_91087_().m_167973_().m_171103_(ModModelLayers.drone(droneKind)), (DroneKind)((Object)droneKind)));
    }

    private static AerialBombModel bombModel() {
        if (bombModel == null) {
            bombModel = new AerialBombModel(Minecraft.m_91087_().m_167973_().m_171103_(ModModelLayers.AERIAL_BOMB));
        }
        return bombModel;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void renderBlocks(Level level, PoseStack ps, MultiBufferSource buf, Vec3 cam, Frustum frustum) {
        Iterator<DroneBlockEntity> it = DroneBlockEntity.CLIENT.iterator();
        while (it.hasNext()) {
            double dz;
            double dy;
            BlockPos pos;
            double dx;
            DroneBlockEntity be = it.next();
            if (be.m_58901_()) {
                it.remove();
                continue;
            }
            if (be.m_58904_() != level || !be.kindKnown || (dx = (double)(pos = be.m_58899_()).m_123341_() + 0.5 - cam.f_82479_) * dx + (dy = (double)pos.m_123342_() + 0.5 - cam.f_82480_) * dy + (dz = (double)pos.m_123343_() + 0.5 - cam.f_82481_) * dz > cullSq || !frustum.m_113029_(new AABB(pos).m_82400_(1.5))) continue;
            ps.m_85836_();
            try {
                ps.m_85837_((double)pos.m_123341_() - cam.f_82479_, (double)pos.m_123342_() - cam.f_82480_, (double)pos.m_123343_() - cam.f_82481_);
                ps.m_85837_(0.5, 0.05, 0.5);
                if (be.getKind() == DroneKind.STRIZH) {
                    ps.m_85837_(0.0, 0.26, 0.0);
                }
                if (be.getKind() == DroneKind.PALIANYTSIA && !LauncherBlock.isOnLauncher((BlockGetter)level, pos)) {
                    ps.m_85837_(0.0, -0.045 - 3.8 * (double)ShahedScale.of("palianytsia") / 16.0, 0.0);
                }
                float yaw = ((Direction)be.m_58900_().m_61143_((Property)DroneBlock.FACING)).m_122435_();
                ps.m_252781_(Axis.f_252436_.m_252977_(180.0f - yaw));
                if (LauncherBlock.isOnLauncher((BlockGetter)level, pos)) {
                    ps.m_85837_(0.0, 0.0125, 0.0);
                    ps.m_252781_(Axis.f_252529_.m_252977_(22.5f));
                }
                ps.m_85841_(-1.0f, -1.0f, 1.0f);
                DroneModel m = DroneFlightRenderer.model(be.getKind());
                m.setup(DroneState.IDLE, false, 0.0f, 0.0f);
                int light = LevelRenderer.m_109541_((BlockAndTintGetter)level, (BlockPos)pos);
                double distSq = dx * dx + dy * dy + dz * dz;
                MeshModel.far = true;
                MeshModel.lodBox = distSq > 2304.0 * lodK2;
                m.render(ps, buf.m_6299_(RenderType.m_110458_((ResourceLocation)be.getKind().texture())), light, OverlayTexture.f_118083_, -1);
                MeshModel.far = false;
                MeshModel.lodBox = false;
            }
            catch (Throwable t) {
                System.err.println("[AirWar] block drone render failed: " + String.valueOf(t));
            }
            finally {
                ps.m_85849_();
            }
        }
    }

    public static void render(RenderLevelStageEvent renderLevelStageEvent) {
        Vec3 vec3;
        if (renderLevelStageEvent.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        if (ClientDroneStore.drones().isEmpty() && ClientDroneStore.munitions().isEmpty() && DroneBlockEntity.CLIENT.isEmpty()) {
            return;
        }
        DroneFlightRenderer.updateLod(minecraft);
        float f = renderLevelStageEvent.getPartialTick();
        Vec3 vec32 = renderLevelStageEvent.getCamera().m_90583_();
        Frustum frustum = renderLevelStageEvent.getFrustum();
        PoseStack poseStack = renderLevelStageEvent.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.m_91269_().m_110104_();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int totalDrones = ClientDroneStore.drones().size();
        int farCount = 0;
        for (ClientDroneStore.ClientDrone object : ClientDroneStore.drones()) {
            double lodD;
            vec3 = object.lerpPosition(f);
            double d = Math.max(object.kind().getLength(), object.kind().getWingspan());
            if (!FlightMode.keepDrone(frustum.m_113029_(new AABB(vec3.f_82479_ - d, vec3.f_82480_ - d, vec3.f_82481_ - d, vec3.f_82479_ + d, vec3.f_82480_ + d, vec3.f_82481_ + d)), object) || (lodD = vec3.m_82557_(vec32)) > cullSq) continue;
            if (object.chute() && lodD < 4096.0 * lodK2) {
                mutableBlockPos.m_122178_(Mth.m_14107_((double)vec3.f_82479_), Mth.m_14107_((double)(vec3.f_82480_ + 2.0)), Mth.m_14107_((double)vec3.f_82481_));
                poseStack.m_85836_();
                poseStack.m_85837_(vec3.f_82479_ - vec32.f_82479_, vec3.f_82480_ - vec32.f_82480_, vec3.f_82481_ - vec32.f_82481_);
                ParachuteRenderer.render(poseStack, (MultiBufferSource)bufferSource, object, f, LevelRenderer.m_109541_((BlockAndTintGetter)minecraft.f_91073_, (BlockPos)mutableBlockPos));
                poseStack.m_85849_();
            }
            poseStack.m_85836_();
            poseStack.m_85837_(vec3.f_82479_ - vec32.f_82479_, vec3.f_82480_ - vec32.f_82480_, vec3.f_82481_ - vec32.f_82481_);
            poseStack.m_252781_(Axis.f_252436_.m_252977_(180.0f - FlightMode.rYaw(FeedCamFix.sy(object, f), object)));
            poseStack.m_252781_(Axis.f_252529_.m_252977_(-FlightMode.rPitch(FeedCamFix.sp(object, f), object)));
            poseStack.m_252781_(Axis.f_252403_.m_252977_(FlightMode.rRoll(FeedCamFix.sr(object, f), object)));
            poseStack.m_85841_(-1.0f, -1.0f, 1.0f);
            DroneModel droneModel = DroneFlightRenderer.model(object.kind());
            droneModel.setup(object.state(), object.engineDead(), object.propellerSpin(), (float)object.age() + f);
            mutableBlockPos.m_122178_(Mth.m_14107_((double)vec3.f_82479_), Mth.m_14107_((double)vec3.f_82480_), Mth.m_14107_((double)vec3.f_82481_));
            int n = LevelRenderer.m_109541_((BlockAndTintGetter)minecraft.f_91073_, (BlockPos)mutableBlockPos);
            VertexConsumer vertexConsumer = bufferSource.m_6299_(RenderType.m_110458_((ResourceLocation)object.kind().texture()));
            MeshModel.far = lodD > (totalDrones > 16 ? 400.0 : 900.0) * lodK2;
            boolean bl = MeshModel.lodBox = lodD > (totalDrones > 20 ? 1600.0 : 4096.0) * lodK2;
            if (!(lodD > 9216.0 * lodK2) || ++farCount <= 24) {
                droneModel.render(poseStack, vertexConsumer, n, OverlayTexture.f_118083_, -1);
            }
            MeshModel.far = false;
            MeshModel.lodBox = false;
            poseStack.m_85849_();
        }
        DroneFlightRenderer.renderBlocks((Level)minecraft.f_91073_, poseStack, (MultiBufferSource)bufferSource, vec32, frustum);
        for (ClientDroneStore.ClientMunition clientMunition : ClientDroneStore.munitions()) {
            vec3 = clientMunition.lerpPosition(f);
            if (!frustum.m_113029_(new AABB(vec3.f_82479_ - 2.0, vec3.f_82480_ - 2.0, vec3.f_82481_ - 2.0, vec3.f_82479_ + 2.0, vec3.f_82480_ + 2.0, vec3.f_82481_ + 2.0))) continue;
            poseStack.m_85836_();
            poseStack.m_85837_(vec3.f_82479_ - vec32.f_82479_, vec3.f_82480_ - vec32.f_82480_, vec3.f_82481_ - vec32.f_82481_);
            poseStack.m_252781_(Axis.f_252436_.m_252977_(180.0f - clientMunition.yaw()));
            poseStack.m_252781_(Axis.f_252529_.m_252977_(-clientMunition.pitch()));
            poseStack.m_85841_(-1.0f, -1.0f, 1.0f);
            AerialBombModel aerialBombModel = DroneFlightRenderer.bombModel();
            aerialBombModel.setup((float)clientMunition.age() + f);
            mutableBlockPos.m_122178_(Mth.m_14107_((double)vec3.f_82479_), Mth.m_14107_((double)vec3.f_82480_), Mth.m_14107_((double)vec3.f_82481_));
            int n = LevelRenderer.m_109541_((BlockAndTintGetter)minecraft.f_91073_, (BlockPos)mutableBlockPos);
            aerialBombModel.render(poseStack, bufferSource.m_6299_(RenderType.m_110458_((ResourceLocation)BOMB_TEXTURE)), n, OverlayTexture.f_118083_, -1);
            poseStack.m_85849_();
        }
        bufferSource.m_109911_();
    }

    private DroneFlightRenderer() {
    }
}

