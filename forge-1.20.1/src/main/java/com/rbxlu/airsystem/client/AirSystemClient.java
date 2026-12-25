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
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.neoforged.fml.ModContainer
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.config.ModConfigEvent$Loading
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.client.event.RegisterClientReloadListenersEvent
 *  net.minecraftforge.client.event.RegisterGuiLayersEvent
 *  net.minecraftforge.client.event.RegisterMenuScreensEvent
 *  net.minecraftforge.client.event.RenderFrameEvent$Pre
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.tick.PlayerTickEvent$Post
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.rbxlu.airsystem.client;

import com.stxmods.airwar.client.AirWarHub;
import com.stxmods.airwar.client.CamClear;

import com.mojang.math.Axis;
import com.stxmods.airwar.client.AirSystemClientConfig;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
import com.stxmods.airwar.client.ConfigScreenHook;
import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.FreeLook;
import com.rbxlu.airsystem.client.handler.AlarmHud;
import com.rbxlu.airsystem.client.handler.BlastOverlay;
import com.stxmods.airwar.client.handler.DebrisField;
import com.stxmods.airwar.client.handler.Fireballs;
import com.rbxlu.airsystem.client.handler.ImpactVisuals;
import com.rbxlu.airsystem.client.handler.PendingFeed;
import com.rbxlu.airsystem.client.handler.ScreenShakeHandler;
import com.rbxlu.airsystem.client.handler.TracerRenderer;
import com.stxmods.airwar.client.model.DebrisModel;
import com.rbxlu.airsystem.client.model.DroneLayers;
import com.rbxlu.airsystem.client.model.ModModelLayers;
import com.rbxlu.airsystem.client.model.RadarLayers;
import com.rbxlu.airsystem.client.renderer.DroneBlockRenderer;
import com.rbxlu.airsystem.client.renderer.DroneFlightRenderer;
import com.stxmods.airwar.client.renderer.OperatorRenderer;
import com.rbxlu.airsystem.client.renderer.RadarRenderer;
import com.stxmods.airwar.client.screen.AssemblyScreen;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.client.sound.SoundGroups;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModEntities;
import com.stxmods.airwar.registry.ModMenus;
import com.stxmods.airwar.util.AcroQuat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ViewportEvent;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public class AirSystemClient {
    @SubscribeEvent
    public static void onConstruct(FMLConstructModEvent event) {
        new AirSystemClient();
    }

    public AirSystemClient() {
        IEventBus iEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, (IConfigSpec)AirSystemClientConfig.SPEC);
        ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class, () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new AirWarHub(parent)));
        iEventBus.addListener(AirSystemClient::onConfigLoad);
        iEventBus.addListener(AirSystemClient::registerLayerDefinitions);
        iEventBus.addListener(AirSystemClient::registerScreens);
        iEventBus.addListener(AirSystemClient::registerRenderers);
        iEventBus.addListener(com.stxmods.airwar.chuika.ThermalLayers::onAddLayers);
        iEventBus.addListener(AirSystemClient::registerGuiLayers);
        iEventBus.addListener(AirSystemClient::registerReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(AirSystemClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AirSystemClient::onFeedCameraAngles);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.stxmods.airwar.client.FeedWeather::camera);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AirSystemClient::lockFeedCamera);
        MinecraftForge.EVENT_BUS.addListener(ScreenShakeHandler::onCameraAngles);
        MinecraftForge.EVENT_BUS.addListener(AirSystemClient::onCameraSetup);
        MinecraftForge.EVENT_BUS.addListener(BlastOverlay::onComputeFov);
        MinecraftForge.EVENT_BUS.addListener(TracerRenderer::render);
        MinecraftForge.EVENT_BUS.addListener(DroneFlightRenderer::render);
        MinecraftForge.EVENT_BUS.addListener(DebrisField::render);
        MinecraftForge.EVENT_BUS.addListener(Fireballs::render);
        MinecraftForge.EVENT_BUS.addListener(AirSystemClient::onLoggingOut);
        MinecraftForge.EVENT_BUS.addListener(SoundGroups::onPlaySound);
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

    private static void registerScreens(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register((MenuType)ModMenus.ASSEMBLY.get(), AssemblyScreen::new));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers registerRenderers) {
        registerRenderers.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.DRONE.get(), DroneBlockRenderer::new);
        registerRenderers.registerEntityRenderer((EntityType)ModEntities.OPERATOR.get(), OperatorRenderer::new);
        registerRenderers.registerEntityRenderer((EntityType)ModEntities.PROXY.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        registerRenderers.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.RADAR.get(), RadarRenderer::new);
    }

    private static void registerGuiLayers(RegisterGuiOverlaysEvent registerGuiOverlaysEvent) {
        registerGuiOverlaysEvent.registerAboveAll("air_raid_alarm", AlarmHud.INSTANCE);
        registerGuiOverlaysEvent.registerAboveAll("blast_flash", BlastOverlay.INSTANCE);
        registerGuiOverlaysEvent.registerAboveAll("signal_lost", (gui, g, partial, w, h) -> com.stxmods.airwar.client.ui.SignalLost.renderHud(g));
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent registerClientReloadListenersEvent) {
        registerClientReloadListenersEvent.registerReloadListener((PreparableReloadListener)((ResourceManagerReloadListener)resourceManager -> DroneFlightRenderer.invalidate()));
    }

    private static void onClientTick(TickEvent.PlayerTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (post.player != minecraft.player) {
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

    private static Vec3 feedCamPos;

    private static void onCameraSetup(TickEvent.RenderTickEvent pre) {
        if (pre.phase != TickEvent.Phase.START) {
            return;
        }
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
        float f = pre.renderTickTime;
        Vec3 center = ((ClientDroneStore.ClientDrone)object).lerpPosition(f);
        Vec3 vec3 = center.add(AirSystemClient.cameraMount((ClientDroneStore.ClientDrone)object, f));
        vec3 = CamClear.push((net.minecraft.world.level.Level)minecraft.level, center, vec3, minecraft.player);
        feedCamPos = vec3;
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
        if (com.stxmods.airwar.client.GimbalCam.active()) {
            com.stxmods.airwar.client.GimbalCam.apply(computeCameraAngles);
            return;
        }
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

    /** Crouching / crawling poses change the player's eye height under ledges, so quad cameras are set directly. */
    private static void lockFeedCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (feedCamPos == null || !(mc.screen instanceof DroneFeedScreen screen) || screen.freeLook()
                || com.stxmods.airwar.client.GimbalCam.active() || !mc.options.getCameraType().isFirstPerson()
                || screen.drone() == null || QuadSpec.of(screen.drone().kind()) == null) {
            return;
        }
        com.stxmods.airwar.client.FeedCamFix.setCameraPos(event.getCamera(), feedCamPos.x, feedCamPos.y, feedCamPos.z);
    }
}
