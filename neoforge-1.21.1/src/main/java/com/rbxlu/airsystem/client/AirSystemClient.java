/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.CamClear;
import com.stxmods.airwar.client.ConfigScreenHook;
import com.stxmods.airwar.client.FeedCamFix;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.FreeLook;

import com.mojang.math.Axis;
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
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Mod(
   value = "airwar",
   dist = {Dist.CLIENT}
)
public class AirSystemClient {
   public AirSystemClient(IEventBus var1, ModContainer var2) {
      var2.registerConfig(Type.CLIENT, AirSystemClientConfig.SPEC);
      var1.addListener(AirSystemClient::onConfigLoad);
      var1.addListener(AirSystemClient::registerLayerDefinitions);
      var1.addListener(AirSystemClient::registerScreens);
      var1.addListener(AirSystemClient::registerRenderers);
      var1.addListener(com.stxmods.airwar.chuika.ThermalLayers::onAddLayers);
      var1.addListener(AirSystemClient::registerGuiLayers);
      var1.addListener(AirSystemClient::registerReloadListeners);
      NeoForge.EVENT_BUS.addListener(AirSystemClient::onClientTick);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AirSystemClient::onFeedCameraAngles);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.stxmods.airwar.client.FeedWeather::camera);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AirSystemClient::lockFeedCamera);
      NeoForge.EVENT_BUS.addListener(ScreenShakeHandler::onCameraAngles);
      NeoForge.EVENT_BUS.addListener(AirSystemClient::onCameraSetup);
      NeoForge.EVENT_BUS.addListener(BlastOverlay::onComputeFov);
      NeoForge.EVENT_BUS.addListener(TracerRenderer::render);
      NeoForge.EVENT_BUS.addListener(DroneFlightRenderer::render);
      NeoForge.EVENT_BUS.addListener(DebrisField::render);
      NeoForge.EVENT_BUS.addListener(Fireballs::render);
      NeoForge.EVENT_BUS.addListener(AirSystemClient::onLoggingOut);
      NeoForge.EVENT_BUS.addListener(SoundGroups::onPlaySound);
      ConfigScreenHook.register(var2);
   }

   private static void onConfigLoad(Loading var0) {
      if (var0.getConfig().getSpec() == AirSystemClientConfig.SPEC) {
         AirSystemClientConfig.markLoaded();
      }
   }

   private static void registerLayerDefinitions(RegisterLayerDefinitions var0) {
      for (DroneKind var4 : DroneKind.values()) {
         var0.registerLayerDefinition(ModModelLayers.drone(var4), () -> DroneLayers.create(var4));
      }

      var0.registerLayerDefinition(ModModelLayers.AERIAL_BOMB, DroneLayers::createAerialBomb);
      var0.registerLayerDefinition(ModModelLayers.RADAR, RadarLayers::createRadar);
      var0.registerLayerDefinition(ModModelLayers.DEBRIS, DebrisModel::createLayer);
   }

   private static void registerScreens(RegisterMenuScreensEvent var0) {
      var0.register((MenuType)ModMenus.ASSEMBLY.get(), AssemblyScreen::new);
   }

   private static void registerRenderers(RegisterRenderers var0) {
      var0.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.DRONE.get(), DroneBlockRenderer::new);
      var0.registerEntityRenderer((EntityType)ModEntities.OPERATOR.get(), OperatorRenderer::new);
      var0.registerEntityRenderer((EntityType)ModEntities.PROXY.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
      var0.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.RADAR.get(), RadarRenderer::new);
   }

   private static void registerGuiLayers(RegisterGuiLayersEvent var0) {
      var0.registerAboveAll(ResourceLocation.fromNamespaceAndPath("airwar", "air_raid_alarm"), AlarmHud.INSTANCE);
      var0.registerAboveAll(ResourceLocation.fromNamespaceAndPath("airwar", "blast_flash"), BlastOverlay.INSTANCE);
      var0.registerAboveAll(ResourceLocation.fromNamespaceAndPath("airwar", "signal_lost"), (g, delta) -> com.stxmods.airwar.client.ui.SignalLost.renderHud(g));
   }

   private static void registerReloadListeners(RegisterClientReloadListenersEvent var0) {
      var0.registerReloadListener((ResourceManagerReloadListener)var0x -> DroneFlightRenderer.invalidate());
   }

   private static void onClientTick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var0.getEntity() == var1.player) {
         ScreenShakeHandler.tick();
         ImpactVisuals.tick();
         Fireballs.tick();
         TracerRenderer.tick();
         AlarmHud.tick();
         BlastOverlay.tick();
         DebrisField.tick();
         PendingFeed.tick();
         ClientDroneStore.tick();
         tickFeedCamera(var1);
      }
   }

   private static void tickFeedCamera(Minecraft var0) {
      if (var0.player != null && var0.screen instanceof DroneFeedScreen var1) {
         ClientDroneStore.ClientDrone var3 = var1.drone();
         if (var3 != null) {
            var0.player.setDeltaMovement(Vec3.ZERO);
            if (!var1.freeLook()) {
               var0.player.yRotO = var3.lerpYaw(0.0F);
               var0.player.xRotO = var3.lerpPitch(0.0F);
               var0.player.setYRot(var3.lerpYaw(1.0F));
               var0.player.setXRot(var3.lerpPitch(1.0F));
            }
         }
      }
   }

   private static Vec3 feedCamPos;

   private static void onCameraSetup(Pre var0) {
      FeedCamFix.frame();
      FreeLook.frame();
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.screen instanceof DroneFeedScreen var2) {
         ClientDroneStore.ClientDrone var6 = var2.drone();
         if (var6 != null) {
            float var4 = var0.getPartialTick().getGameTimeDeltaPartialTick(false);
            Vec3 center = var6.lerpPosition(var4);
            Vec3 var5 = center.add(cameraMount(var6, var4));
            var5 = CamClear.push(var1.level, center, var5, var1.player);
        feedCamPos = var5;
            var5 = new Vec3(var5.x, var5.y - (double)var1.player.getEyeHeight(), var5.z);
            var1.player.setPos(var5.x, var5.y, var5.z);
            var1.player.xOld = var5.x;
            var1.player.yOld = var5.y;
            var1.player.zOld = var5.z;
            var1.player.xo = var5.x;
            var1.player.yo = var5.y;
            var1.player.zo = var5.z;
         }
      }
   }

   private static void onFeedCameraAngles(ComputeCameraAngles var0) {
        if (com.stxmods.airwar.client.GimbalCam.active()) {
            com.stxmods.airwar.client.GimbalCam.apply(var0);
            return;
        }
      Minecraft var1 = Minecraft.getInstance();
      if (var1.screen instanceof DroneFeedScreen var2 && !var2.freeLook()) {
         ClientDroneStore.ClientDrone var8 = var2.drone();
         QuadSpec var4 = var8 != null ? QuadSpec.of(var8.kind()) : null;
         if (var4 != null) {
            float var5 = (float)var0.getPartialTick();
            Quaternionf var6 = new Quaternionf()
               .rotationYXZ(
                  (float)Math.toRadians((double)(-var8.lerpYaw(var5))),
                  (float)Math.toRadians((double)var8.lerpPitch(var5)),
                  (float)Math.toRadians((double)var8.lerpRoll(var5))
               )
               .rotateX((float)Math.toRadians((double)(-(FreeLook.tilt() * (float)(2 >> 1)))));
            Vector3f var7 = var6.getEulerAnglesYXZ(new Vector3f());
            var0.setYaw((float)(-Math.toDegrees((double)var7.y)));
            var0.setPitch((float)Math.toDegrees((double)var7.x));
            var0.setRoll((float)Math.toDegrees((double)var7.z));
            FlightMode.cameraPost(var0);
            return;
         }

         if (var8 == null) {
            FlightMode.cameraPost(var0);
            return;
         }

         var0.setYaw(FeedCamFix.sy(var8, (float)var0.getPartialTick()));
         var0.setPitch(FeedCamFix.sp(var8, (float)var0.getPartialTick()));
         FlightMode.cameraPost(var0);
         return;
      }

      FlightMode.cameraPost(var0);
   }

   private static Vec3 cameraMount(ClientDroneStore.ClientDrone var0, float var1) {
      Vector3f var2 = DroneLayers.cameraMount(var0.kind());
      if (var2.x == 0.0F && var2.y == 0.0F && var2.z == 0.0F) {
         return Vec3.ZERO;
      } else {
         Quaternionf var3 = Axis.YP.rotationDegrees(180.0F - FlightMode.rYaw(var0.lerpYaw(var1), var0));
         var3.mul(Axis.XP.rotationDegrees(-FlightMode.rPitch(var0.lerpPitch(var1), var0)));
         var3.mul(Axis.ZP.rotationDegrees(FlightMode.rRoll(var0.lerpRoll(var1), var0)));
         var2.rotate(var3);
         return new Vec3((double)var2.x / 16.0, (double)var2.y / 16.0, (double)var2.z / 16.0);
      }
   }

   private static void onLoggingOut(LoggingOut var0) {
      resetEffects();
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
    private static void lockFeedCamera(ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (feedCamPos == null || !(mc.screen instanceof DroneFeedScreen screen) || screen.freeLook()
                || com.stxmods.airwar.client.GimbalCam.active() || !mc.options.getCameraType().isFirstPerson()
                || screen.drone() == null || QuadSpec.of(screen.drone().kind()) == null) {
            return;
        }
        com.stxmods.airwar.client.FeedCamFix.setCameraPos(event.getCamera(), feedCamPos.x, feedCamPos.y, feedCamPos.z);
    }
}
