/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network;

import com.stxmods.airwar.network.SelectDrone;

import com.stxmods.airwar.chuika.JamMod;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.content.drone.Munition;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.content.item.WorldMapItem;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.util.AcroNet;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import com.stxmods.airwar.util.DroneKill;
import com.stxmods.airwar.util.HornetGun;
import com.stxmods.airwar.util.RadarStation;
import com.stxmods.airwar.util.Salvo;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadHandler {
   private static final double SCREEN_REACH = 12.0;

   public static void handleRadarQuery(RadarQueryPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (!RadarStation.query(var1, var0)) {
            if (var1.player() instanceof ServerPlayer var2) {
               BlockPos var6 = var0.screen();
               if (!(var2.distanceToSqr((double)var6.getX() + 0.5, (double)var6.getY() + 0.5, (double)var6.getZ() + 0.5) > 144.0)) {
                  if (var2.level().getBlockEntity(var6) instanceof RadarScreenBlockEntity var4) {
                     var2.connection.send(new RadarContactsPayload(var4.origin(), AirSystemConfig.radarRange(), var4.stations().size(), var4.contacts()));
                  }
               }
            }
         }
      });
   }

   public static void handleDroneInput(DroneInputPayload var0, IPayloadContext var1) {
      if (!JamMod.viewOnly(var1)) {
         var1.enqueueWork(() -> {
            if (var1.player() instanceof ServerPlayer var2) {
               DroneFlight var4 = findFlight(var2, var0.entityId());
               if (var4 != null && var4.manual() && var4.isOperator(var2)) {
                  AcroNet.deliver(var4, var0);
               }
            }
         });
      }
   }

   public static void handleDroneCommand(DroneCommandPayload var0, IPayloadContext var1) {
      if (!JamMod.cmdBlocked(var0, var1)) {
         var1.enqueueWork(
            () -> {
               if (var1.player() instanceof ServerPlayer var2) {
                  DroneFlight var7 = findFlight(var2, var0.entityId());
                  if (var7 != null && var7.isOperator(var2)) {
                     ServerLevel var4 = var2.serverLevel();
                     switch (var0.command()) {
                        case 0:
                           boolean var8 = !var7.manual();
                           var7.setManual(var8);
                           var2.displayClientMessage(Component.translatable(var8 ? "message.airwar.drone.manual_on" : "message.airwar.drone.manual_off"), true);
                           break;
                        case 1:
                           if (com.stxmods.airwar.content.drone.CargoStore.dropCommand(var7, var2)) {
                              break;
                           }

                           if (var7.kind().getRole() == DroneKind.Role.STRIKE) {
                              if (!HornetGun.fire(var4, var7, var2)) {
                                 DroneFlightManager var5 = DroneFlightManager.get(var4);
                                 Munition var6 = var7.releaseMunition(var5.nextNetId());
                                 if (var6 == null) {
                                    fail(var2, "message.airwar.drone.no_munitions");
                                 } else {
                                    var5.addMunition(var6);
                                    var4.playSound(
                                       null,
                                       var7.position().x,
                                       var7.position().y,
                                       var7.position().z,
                                       (SoundEvent)ModSounds.DRONE_LAUNCH.get(),
                                       SoundSource.NEUTRAL,
                                       3.0F,
                                       1.4F
                                    );
                                 }
                              }
                           } else if (var7.kind().hasWarhead() && var7.state().isControllable() && var7.hasTarget()) {
                              var7.setState(DroneState.DIVE);
                           }
                           break;
                        case 2:
                           DroneFeedSessions.close(var2);
                           break;
                        case 3:
                           DroneKill.destroy(var7, var4);
                           break;
                        case 4:
                           if (var7.beginReturn(var4)) {
                              var2.displayClientMessage(Component.translatable("message.airwar.drone.landing").withStyle(ChatFormatting.GREEN), true);
                           } else {
                              fail(var2, var7.kind().canRecover() ? "message.airwar.drone.landing_impossible" : "message.airwar.drone.landing_one_way");
                           }
                           break;
                        case 8:
                           if (var7.kind() == DroneKind.BABA_YAGA) {
                              if (!var7.state().isAirborne()) {
                                 fail(var2, "message.airwar.drone.drop_ground");
                              } else {
                                 DroneFlightManager strikeMgr = DroneFlightManager.get(var4);
                                 Munition strikeMun = var7.releaseMunition(strikeMgr.nextNetId());
                                 if (strikeMun == null) {
                                    fail(var2, "message.airwar.drone.no_munitions");
                                 } else {
                                    strikeMgr.addMunition(strikeMun);
                                    var4.playSound(
                                       null,
                                       var7.position().x,
                                       var7.position().y,
                                       var7.position().z,
                                       (SoundEvent)ModSounds.DRONE_LAUNCH.get(),
                                       SoundSource.NEUTRAL,
                                       3.0F,
                                       1.4F
                                    );
                                 }
                              }
                           }
                     }
                  }
               }
            }
         );
      }
   }

   public static void handleRemoteAction(RemoteActionPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (!RadarStation.remote(var1, var0)) {
            if (var1.player() instanceof ServerPlayer var2) {
               switch (var0.action()) {
                  case 0:
                     setTarget(var2, var0.target(), var0.label());
                     break;
                  case 1:
                     SelectDrone.launch(var2);
                     break;
                  case 2:
                     markMap(var2, var0.target(), var0.label());
                     break;
                  case 3:
                  case 4:
                     if (var0.action() == 4) {
                        if (var0.label().startsWith("H")) {
                           sendHome(var2, var0.label().substring(1));
                        } else {
                           SelectDrone.run(var2, var0.label());
                        }
                        return;
                     }

                     setRequireTarget(var2, "1".equals(var0.label()));
                     break;
                  case RemoteActionPayload.SET_ROUTE:
                     setRoute(var2, var0.label());
                     break;
                  case RemoteActionPayload.SET_AUTOPILOT_CFG:
                     setAutopilotCfg(var2, var0.label());
                     break;
                  case RemoteActionPayload.FLIGHT_CMD:
                     flightCmd(var2, var0.target(), var0.label());
                     break;
               }
            }
         }
      });
   }

   private static void setTarget(ServerPlayer var0, BlockPos var1, String var2) {
      ItemStack var3 = findHeld(var0, RemoteControlItem.class);
      if (!var3.isEmpty()) {
         ModDataComponents.TargetPoint pt = new ModDataComponents.TargetPoint(var1.getX(), var1.getY(), var1.getZ(), var2);
         var3.set((DataComponentType)ModDataComponents.TARGET_POINT.get(), pt);
         ModDataComponents.addTargetHistory(var3, pt);
         BlockPos var4 = (BlockPos)var3.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
         if (var4 != null && var0.level().getBlockEntity(var4) instanceof DroneBlockEntity var5) {
            var5.setTarget(var1);
         }

         var0.playNotifySound((SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
         var0.displayClientMessage(
            Component.translatable("message.airwar.remote.target_set", new Object[]{var1.getX(), var1.getY(), var1.getZ()}).withStyle(ChatFormatting.GOLD),
            true
         );
      }
   }

   private static void markMap(ServerPlayer var0, BlockPos var1, String var2) {
      ItemStack var3 = findHeld(var0, WorldMapItem.class);
      if (!var3.isEmpty()) {
         var3.set((DataComponentType)ModDataComponents.MAP_MARK.get(), new ModDataComponents.TargetPoint(var1.getX(), var1.getY(), var1.getZ(), var2));
         var0.playNotifySound((SoundEvent)ModSounds.MAP_MARK.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
      }
   }

   private static void setRequireTarget(ServerPlayer var0, boolean var1) {
      ItemStack var2 = findHeld(var0, RemoteControlItem.class);
      if (!var2.isEmpty()) {
         var2.set((DataComponentType)ModDataComponents.REQUIRE_TARGET.get(), var1);
      }
   }

   private static void setRoute(ServerPlayer player, String encoded) {
      ItemStack stack = findHeld(player, RemoteControlItem.class);
      if (stack.isEmpty()) {
         return;
      }
      List<BlockPos> pts = com.stxmods.airwar.util.RouteStore.decodeWaypoints(encoded);
      com.stxmods.airwar.util.RouteStore.setWaypoints(stack, pts);
      if (!pts.isEmpty()) {
         BlockPos first = pts.get(0);
         stack.set((DataComponentType)ModDataComponents.TARGET_POINT.get(), new ModDataComponents.TargetPoint(first.getX(), first.getY(), first.getZ(), "WP1"));
         BlockPos pad = (BlockPos)stack.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
         if (pad != null && player.level().getBlockEntity(pad) instanceof DroneBlockEntity dbe) {
            dbe.setTarget(first);
         }
      }
      UUID flightId = (UUID)stack.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      if (flightId != null) {
         DroneFlight fl = DroneFlightManager.get(player.serverLevel()).byId(flightId);
         if (fl != null && fl.isAlive() && fl.isOperator(player)) {
            com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.getCfg(stack);
            fl.setRoute(pts, cfg.routeMode);
            if (!pts.isEmpty()) {
               fl.setManual(false);
            }
         }
      }
   }

   private static void setAutopilotCfg(ServerPlayer player, String encoded) {
      ItemStack stack = findHeld(player, RemoteControlItem.class);
      if (stack.isEmpty()) {
         return;
      }
      com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.AutopilotCfg.decode(encoded);
      com.stxmods.airwar.util.RouteStore.setCfg(stack, cfg);
      UUID flightId = (UUID)stack.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      if (flightId != null) {
         DroneFlight fl = DroneFlightManager.get(player.serverLevel()).byId(flightId);
         if (fl != null && fl.isAlive() && fl.isOperator(player)) {
            fl.setAutopilotCfg(cfg.cruiseAlt, cfg.speedPct, cfg.orbitRadius, cfg.routeMode, cfg.failsafe, cfg.rthAlt, null);
            fl.setTask(cfg.task);
            if (cfg.task == 1 && !DroneFlight.supportsRouteDrop(fl.kind())) {
               player.displayClientMessage(Component.translatable("message.airwar.ap.no_drop").withStyle(ChatFormatting.RED), true);
            }
         }
      }
   }

    /** "Home" button in the remote menu: recall a drone without opening its camera. */
    private static void sendHome(ServerPlayer player, String id) {
        if (findHeld(player, RemoteControlItem.class).isEmpty()) {
            return;
        }
        DroneFlight fl;
        try {
            fl = DroneFlightManager.get(player.serverLevel()).byId(java.util.UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            return;
        }
        if (fl == null || !fl.isAlive() || !fl.isOperator(player)) {
            return;
        }
        fl.setManual(false);
        if (fl.beginReturn(player.serverLevel())) {
            player.displayClientMessage(Component.translatable("message.airwar.drone.landing").withStyle(ChatFormatting.GREEN), true);
        } else {
            fail(player, fl.kind().canRecover() ? "message.airwar.drone.landing_impossible" : "message.airwar.drone.landing_one_way");
        }
    }

   private static void flightCmd(ServerPlayer player, BlockPos pos, String cmd) {
      ItemStack stack = findHeld(player, RemoteControlItem.class);
      if (stack.isEmpty()) {
         return;
      }
        if ("CONFIRM".equals(cmd)) {
            int count = com.stxmods.airwar.util.RouteStore.getWaypoints(stack).size();
            player.displayClientMessage(Component.translatable("message.airwar.ap.route_saved", count).withStyle(ChatFormatting.GREEN), true);
            return;
        }
      if ("HOME".equals(cmd)) {
         com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.getCfg(stack);
         cfg.home = pos;
         com.stxmods.airwar.util.RouteStore.setCfg(stack, cfg);
      }
      UUID flightId = (UUID)stack.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      if (flightId == null) {
         return;
      }
      DroneFlight fl = DroneFlightManager.get(player.serverLevel()).byId(flightId);
      if (fl == null || !fl.isAlive() || !fl.isOperator(player)) {
         return;
      }
      switch (cmd) {
         case "RTL" -> {
            if (fl.beginReturn(player.serverLevel())) {
               player.displayClientMessage(Component.translatable("message.airwar.drone.landing").withStyle(ChatFormatting.GREEN), true);
            } else {
               fail(player, fl.kind().canRecover() ? "message.airwar.drone.landing_impossible" : "message.airwar.drone.landing_one_way");
            }
         }
         case "ORBIT" -> fl.commandOrbitHere();
         case "NEXT" -> fl.advanceWaypoint(player.serverLevel());
         case "HOME" -> fl.setHome(pos);
         default -> {}
      }
   }

   private static boolean requireTarget(ItemStack var0, DroneKind var1) {
      Boolean var2 = (Boolean)var0.get((DataComponentType)ModDataComponents.REQUIRE_TARGET.get());
      return var2 != null ? var2 : var1.getRole() != DroneKind.Role.RECON;
   }

   public static void launch(ServerPlayer var0) {
      ItemStack var1 = findHeld(var0, RemoteControlItem.class);
      if (!var1.isEmpty()) {
         ServerLevel var2 = var0.serverLevel();
         DroneFlightManager var3 = DroneFlightManager.get(var2);
         UUID var4 = (UUID)var1.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
         if (var4 != null) {
            DroneFlight var5 = var3.byId(var4);
            if (var5 != null && var5.isAlive()) {
               DroneFeedSessions.open(var0, var5);
               return;
            }

            var1.remove((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
         }

         List var16 = (List)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), List.of());
         if (!var16.isEmpty() && var1.get((DataComponentType)ModDataComponents.LINKED_DRONE.get()) == null) {
            DroneFlight var6 = firstAlive(var3, var16);
            if (var6 != null) {
               DroneFeedSessions.open(var0, var6);
               return;
            }

            var1.remove((DataComponentType)ModDataComponents.GROUP_FLIGHTS.get());
         }

         BlockPos var17 = (BlockPos)var1.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
         ModDataComponents.TargetPoint var7 = (ModDataComponents.TargetPoint)var1.get((DataComponentType)ModDataComponents.TARGET_POINT.get());
         List var8 = (List)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of());
         if (var17 == null && !var8.isEmpty()) {
            var17 = (BlockPos)var8.get(0);
            var1.set((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.copyOf(var8.subList(1, var8.size())));
            var1.set((DataComponentType)ModDataComponents.LINKED_DRONE.get(), var17);
         }

         if (var17 == null) {
            fail(var0, "message.airwar.remote.error_no_drone");
         } else if (!(var2.getBlockEntity(var17) instanceof DroneBlockEntity var9)) {
            fail(var0, "message.airwar.remote.error_lost");
            var1.remove((DataComponentType)ModDataComponents.LINKED_DRONE.get());
         } else {
            DroneFit var18 = var9.getFit();
            if (!var18.hasFuel()) {
               fail(var0, "message.airwar.drone.dry");
            } else {
               boolean var11 = requireTarget(var1, var9.getKind());
               if (var11 && var7 == null) {
                  fail(var0, "message.airwar.remote.error_no_target");
               } else if (Math.sqrt(var17.distToCenterSqr(var0.position())) > AirSystemConfig.controlRange()) {
                  fail(var0, "message.airwar.remote.error_range");
               } else if (var3.countOf(var0.getUUID()) >= 8) {
                  fail(var0, "message.airwar.remote.error_player_limit");
               } else if (var3.flights().size() >= AirSystemConfig.maxFlights()) {
                  fail(var0, "message.airwar.remote.error_too_many");
               } else if (com.stxmods.airwar.chuika.JamMod.blocksLaunch(var2, var17)) {
                  fail(var0, "message.airwar.remote.error_jammed");
               } else if (com.stxmods.airwar.content.drone.LauncherBlock.groundBlocked(var9.getKind())
                  && !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(var2, var17)) {
                  com.stxmods.airwar.content.drone.LauncherBlock.misfire(var2, var17, var9);
                  var1.remove((DataComponentType)ModDataComponents.LINKED_DRONE.get());
                  fail(var0, "message.airwar.remote.misfire");
               } else {
                  boolean var12 = !var11 || var7 == null || !var18.guidance();
                  BlockPos var13 = var12 ? BlockPos.ZERO : var7.pos();
                  float var14 = var12 ? var9.launchYaw() : var9.launchYaw(var13);
                  DroneFlight var15 = var3.launch(var2, var9.getKind(), var9.launchPosition(), var14, var13, var17, var0);
                  var15.setFit(var18);
                  com.stxmods.airwar.util.RouteStore.AutopilotCfg apCfg = com.stxmods.airwar.util.RouteStore.getCfg(var1);
                  var15.setAutopilotCfg(apCfg.cruiseAlt, apCfg.speedPct, apCfg.orbitRadius, apCfg.routeMode, apCfg.failsafe, apCfg.rthAlt, null);
                  var15.setTask(apCfg.task);
                  List<BlockPos> savedWps = com.stxmods.airwar.util.RouteStore.getWaypoints(var1);
                  if (!savedWps.isEmpty() && !var12) {
                     var15.setRoute(savedWps, apCfg.routeMode);
                  } else if (savedWps.isEmpty() && !var12 && apCfg.task == 1) {
                     // one mark without a route is a one-point route, otherwise nothing is ever dropped
                     var15.setRoute(List.of(var13), apCfg.routeMode);
                  }
                  if (var12) {
                     var15.setManual(true);
                  }

                  var2.removeBlock(var17, false);
                  com.rbxlu.airsystem.util.ImpactEffects.launchFx(var2, var15, var17);
                  var1.set((DataComponentType)ModDataComponents.LINKED_FLIGHT.get(), var15.id());
                  var1.remove((DataComponentType)ModDataComponents.LINKED_DRONE.get());
                  var2.playSound(null, var17, ModSounds.launch(var9.getKind()), SoundSource.NEUTRAL, 6.0F, 1.0F);
                  var0.displayClientMessage(
                     var12
                        ? Component.translatable("message.airwar.remote.launched_free").withStyle(ChatFormatting.AQUA)
                        : Component.translatable("message.airwar.remote.launched", new Object[]{var7.x(), var7.y(), var7.z()}).withStyle(ChatFormatting.GREEN),
                     true
                  );
                  if (!var18.guidance() && var11 && var7 != null) {
                     fail(var0, "message.airwar.drone.no_guidance");
                  }

                  if (!(var1.getItem() instanceof com.stxmods.airwar.content.item.TargetDesignatorItem)) {
                     if (var18.camera()) {
                        DroneFeedSessions.open(var0, var15);
                     } else {
                        fail(var0, "message.airwar.drone.no_camera");
                     }
                  }
               }
            }
         }
      }
   }

   @Nullable
   private static DroneFlight firstAlive(DroneFlightManager var0, List<UUID> var1) {
      for (UUID var3 : var1) {
         DroneFlight var4 = var0.byId(var3);
         if (var4 != null && var4.isAlive()) {
            return var4;
         }
      }

      return null;
   }





   private static void fail(ServerPlayer var0, String var1) {
      var0.displayClientMessage(Component.translatable(var1).withStyle(ChatFormatting.RED), true);
      var0.playNotifySound((SoundEvent)ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
   }

   private static ItemStack findHeld(ServerPlayer var0, Class<?> var1) {
      for (InteractionHand var5 : InteractionHand.values()) {
         ItemStack var6 = var0.getItemInHand(var5);
         if (var1.isInstance(var6.getItem())) {
            return var6;
         }
      }

      return ItemStack.EMPTY;
   }

   @Nullable
   private static DroneFlight findFlight(ServerPlayer var0, int var1) {
      return DroneFlightManager.get(var0.serverLevel()).byNetId(var1 & 1073741823);
   }

   private ServerPayloadHandler() {
   }
}
