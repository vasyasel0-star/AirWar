/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.LayeredDraw$Layer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.PreparableReloadListener
 *  net.minecraft.server.packs.resources.ResourceManagerReloadListener
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.inventory.MenuType
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.EventPriority
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.fml.ModContainer
 *  net.neoforged.fml.common.Mod
 *  net.neoforged.fml.config.IConfigSpec
 *  net.neoforged.fml.config.ModConfig$Type
 *  net.neoforged.fml.event.config.ModConfigEvent$Loading
 *  net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
 *  net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
 *  net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
 *  net.neoforged.neoforge.client.event.RenderFrameEvent$Pre
 *  net.neoforged.neoforge.client.event.ViewportEvent$ComputeCameraAngles
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.tick.PlayerTickEvent$Post
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.rbxlu.airsystem.client;

import com.mojang.math.Axis;
import com.rbxlu.airsystem.client.AirSystemClientConfig;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
import com.rbxlu.airsystem.client.ConfigScreenHook;
import com.rbxlu.airsystem.client.FeedCamFix;
import com.rbxlu.airsystem.client.FlightMode;
import com.rbxlu.airsystem.client.FreeLook;
import com.rbxlu.airsystem.client.handler.AlarmHud;
import com.rbxlu.airsystem.client.handler.BlastOverlay;
import com.rbxlu.airsystem.client.handler.DebrisField;
import com.rbxlu.airsystem.client.handler.Fireballs;
import com.rbxlu.airsystem.client.handler.ImpactVisuals;
import com.rbxlu.airsystem.client.handler.PendingFeed;
import com.rbxlu.airsystem.client.handler.ScreenShakeHandler;
import com.rbxlu.airsystem.client.handler.TracerRenderer;
import com.rbxlu.airsystem.client.model.DebrisModel;
import com.rbxlu.airsystem.client.model.DroneLayers;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.client.model.RadarLayers;
import com.rbxlu.airsystem.client.renderer.DroneBlockRenderer;
import com.rbxlu.airsystem.client.renderer.DroneFlightRenderer;
import com.rbxlu.airsystem.client.renderer.OperatorRenderer;
import com.rbxlu.airsystem.client.renderer.RadarRenderer;
import com.rbxlu.airsystem.client.screen.AssemblyScreen;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.client.sound.SoundGroups;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.QuadSpec;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModEntities;
import com.rbxlu.airsystem.registry.ModMenus;
import com.rbxlu.airsystem.util.AcroQuat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

@Mod(value="airwar", dist={Dist.CLIENT})
public class AirSystemClient {
    public AirSystemClient(IEventBus iEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, (IConfigSpec)AirSystemClientConfig.SPEC);
        iEventBus.addListener(AirSystemClient::onConfigLoad);
        iEventBus.addListener(AirSystemClient::registerLayerDefinitions);
        iEventBus.addListener(AirSystemClient::registerScreens);
        iEventBus.addListener(AirSystemClient::registerRenderers);
        iEventBus.addListener(AirSystemClient::registerGuiLayers);
        iEventBus.addListener(AirSystemClient::registerReloadListeners);
        NeoForge.EVENT_BUS.addListener(AirSystemClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AirSystemClient::onFeedCameraAngles);
        NeoForge.EVENT_BUS.addListener(ScreenShakeHandler::onCameraAngles);
        NeoForge.EVENT_BUS.addListener(AirSystemClient::onCameraSetup);
        NeoForge.EVENT_BUS.addListener(BlastOverlay::onComputeFov);
        NeoForge.EVENT_BUS.addListener(TracerRenderer::render);
        NeoForge.EVENT_BUS.addListener(DroneFlightRenderer::render);
        NeoForge.EVENT_BUS.addListener(DebrisField::render);
        NeoForge.EVENT_BUS.addListener(Fireballs::render);
        NeoForge.EVENT_BUS.addListener(AirSystemClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(SoundGroups::onPlaySound);
        ConfigScreenHook.register(modContainer);
    }

    private static void onConfigLoad(ModConfigEvent.Loading loading) {
        if (loading.getConfig().getSpec() == AirSystemClientConfig.SPEC) {
            AirSystemClientConfig.markLoaded();
        }
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions registerLayerDefinitions) {
        for (DroneKind droneKind : DroneKind.values()) {
            registerLayerDefinitions.registerLayerDefinition(ModModelLayers.drone(droneKind), () -> DroneLayers.create(droneKind));
        }
        registerLayerDefinitions.registerLayerDefinition(ModModelLayers.AERIAL_BOMB, DroneLayers::createAerialBomb);
        registerLayerDefinitions.registerLayerDefinition(ModModelLayers.RADAR, RadarLayers::createRadar);
        registerLayerDefinitions.registerLayerDefinition(ModModelLayers.DEBRIS, DebrisModel::createLayer);
    }

    private static void registerScreens(RegisterMenuScreensEvent registerMenuScreensEvent) {
        registerMenuScreensEvent.register((MenuType)ModMenus.ASSEMBLY.get(), AssemblyScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers registerRenderers) {
        registerRenderers.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.DRONE.get(), DroneBlockRenderer::new);
        registerRenderers.registerEntityRenderer((EntityType)ModEntities.OPERATOR.get(), OperatorRenderer::new);
        registerRenderers.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.RADAR.get(), RadarRenderer::new);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent registerGuiLayersEvent) {
        registerGuiLayersEvent.registerAboveAll(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"air_raid_alarm"), (LayeredDraw.Layer)AlarmHud.INSTANCE);
        registerGuiLayersEvent.registerAboveAll(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"blast_flash"), (LayeredDraw.Layer)BlastOverlay.INSTANCE);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent registerClientReloadListenersEvent) {
        registerClientReloadListenersEvent.registerReloadListener((PreparableReloadListener)((ResourceManagerReloadListener)resourceManager -> DroneFlightRenderer.invalidate()));
    }

    private static void onClientTick(PlayerTickEvent.Post post) {
        Minecraft minecraft = Minecraft.getInstance();
        if (post.getEntity() != minecraft.player) {
            return;
        }
        ScreenShakeHandler.tick();
        ImpactVisuals.tick();
        Fireballs.tick();
        TracerRenderer.tick();
        AlarmHud.tick();
        BlastOverlay.tick();
        DebrisField.tick();
        PendingFeed.tick();
        ClientDroneStore.tick();
        AirSystemClient.tickFeedCamera(minecraft);
    }

    private static void tickFeedCamera(Minecraft minecraft) {
        Object object;
        if (minecraft.player == null || !((object = minecraft.screen) instanceof DroneFeedScreen)) {
            return;
        }
        DroneFeedScreen droneFeedScreen = (DroneFeedScreen)((Object)object);
        object = droneFeedScreen.drone();
        if (object == null) {
            return;
        }
        minecraft.player.setDeltaMovement(Vec3.ZERO);
        if (!droneFeedScreen.freeLook()) {
            minecraft.player.yRotO = ((ClientDroneStore.ClientDrone)object).lerpYaw(0.0f);
            minecraft.player.xRotO = ((ClientDroneStore.ClientDrone)object).lerpPitch(0.0f);
            minecraft.player.setYRot(((ClientDroneStore.ClientDrone)object).lerpYaw(1.0f));
            minecraft.player.setXRot(((ClientDroneStore.ClientDrone)object).lerpPitch(1.0f));
        }
    }

    private static void onCameraSetup(RenderFrameEvent.Pre pre) {
        Object object;
        FeedCamFix.frame();
        FreeLook.frame();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !((object = minecraft.screen) instanceof DroneFeedScreen)) {
            return;
        }
        DroneFeedScreen droneFeedScreen = (DroneFeedScreen)((Object)object);
        object = droneFeedScreen.drone();
        if (object == null) {
            return;
        }
        float f = pre.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 vec3 = AcroQuat.fixCam(((ClientDroneStore.ClientDrone)object).lerpPosition(f).add(AirSystemClient.cameraMount((ClientDroneStore.ClientDrone)object, f)));
        vec3 = new Vec3(vec3.x, vec3.y - (double)minecraft.player.getEyeHeight(), vec3.z);
        minecraft.player.setPos(vec3.x, vec3.y, vec3.z);
        minecraft.player.xOld = vec3.x;
        minecraft.player.yOld = vec3.y;
        minecraft.player.zOld = vec3.z;
        minecraft.player.xo = vec3.x;
        minecraft.player.yo = vec3.y;
        minecraft.player.zo = vec3.z;
    }

    private static void onFeedCameraAngles(ViewportEvent.ComputeCameraAngles computeCameraAngles) {
        QuadSpec quadSpec;
        DroneFeedScreen droneFeedScreen;
        Minecraft minecraft = Minecraft.getInstance();
        Object object = minecraft.screen;
        if (!(object instanceof DroneFeedScreen) || (droneFeedScreen = (DroneFeedScreen)((Object)object)).freeLook()) {
            FlightMode.cameraPost(computeCameraAngles);
            return;
        }
        object = droneFeedScreen.drone();
        QuadSpec quadSpec2 = quadSpec = object != null ? QuadSpec.of(((ClientDroneStore.ClientDrone)object).kind()) : null;
        if (quadSpec != null) {
            float f = (float)computeCameraAngles.getPartialTick();
            Quaternionf quaternionf = new Quaternionf().rotationYXZ((float)Math.toRadians(-((ClientDroneStore.ClientDrone)object).lerpYaw(f)), (float)Math.toRadians(((ClientDroneStore.ClientDrone)object).lerpPitch(f)), (float)Math.toRadians(((ClientDroneStore.ClientDrone)object).lerpRoll(f))).rotateX((float)Math.toRadians(-(FreeLook.tilt() * (float)(2 >> 1))));
            Vector3f vector3f = quaternionf.getEulerAnglesYXZ(new Vector3f());
            computeCameraAngles.setYaw((float)(-Math.toDegrees(vector3f.y)));
            computeCameraAngles.setPitch((float)Math.toDegrees(vector3f.x));
            computeCameraAngles.setRoll((float)Math.toDegrees(vector3f.z));
            FlightMode.cameraPost(computeCameraAngles);
            return;
        }
        if (object == null) {
            FlightMode.cameraPost(computeCameraAngles);
            return;
        }
        computeCameraAngles.setYaw(FeedCamFix.sy((ClientDroneStore.ClientDrone)object, (float)computeCameraAngles.getPartialTick()));
        computeCameraAngles.setPitch(FeedCamFix.sp((ClientDroneStore.ClientDrone)object, (float)computeCameraAngles.getPartialTick()));
        FlightMode.cameraPost(computeCameraAngles);
    }

    private static Vec3 cameraMount(ClientDroneStore.ClientDrone clientDrone, float f) {
        Vector3f vector3f = DroneLayers.cameraMount(clientDrone.kind());
        if (vector3f.x == 0.0f && vector3f.y == 0.0f && vector3f.z == 0.0f) {
            return Vec3.ZERO;
        }
        Quaternionf quaternionf = Axis.YP.rotationDegrees(180.0f - FlightMode.rYaw(clientDrone.lerpYaw(f), clientDrone));
        quaternionf.mul((Quaternionfc)Axis.XP.rotationDegrees(-FlightMode.rPitch(clientDrone.lerpPitch(f), clientDrone)));
        quaternionf.mul((Quaternionfc)Axis.ZP.rotationDegrees(FlightMode.rRoll(clientDrone.lerpRoll(f), clientDrone)));
        vector3f.rotate((Quaternionfc)quaternionf);
        return new Vec3((double)vector3f.x / 16.0, (double)vector3f.y / 16.0, (double)vector3f.z / 16.0);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut loggingOut) {
        AirSystemClient.resetEffects();
    }

    public static void resetEffects() {
        ScreenShakeHandler.clear();
        ImpactVisuals.clear();
        Fireballs.clear();
        DebrisField.clear();
        TracerRenderer.clear();
        AlarmHud.clear();
        ClientDroneStore.clear();
        ClientTelemetry.clear();
        PendingFeed.cancel();
    }
}

