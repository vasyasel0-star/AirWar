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
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  com.stxmods.airwar.network.IPayloadContext
 */
package com.rbxlu.airsystem.network;

import com.stxmods.airwar.chuika.JamMod;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.content.drone.LauncherBlock;
import net.minecraft.world.level.BlockGetter;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.content.drone.Munition;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.content.item.WorldMapItem;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.stxmods.airwar.network.SelectDrone;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.util.AcroNet;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ImpactEffects;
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
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.stxmods.airwar.network.IPayloadContext;

public final class ServerPayloadHandler {
    private static final double SCREEN_REACH = 12.0;

    public static void handleRadarQuery(RadarQueryPayload radarQueryPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            if (RadarStation.query(iPayloadContext, radarQueryPayload)) {
                return;
            }
            Player player = iPayloadContext.player();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer serverPlayer = (ServerPlayer)player;
            BlockPos screenPos = radarQueryPayload.screen();
            if (serverPlayer.distanceToSqr((double)screenPos.getX() + 0.5, (double)screenPos.getY() + 0.5, (double)screenPos.getZ() + 0.5) > 144.0) {
                return;
            }
            BlockEntity blockEntity = serverPlayer.level().getBlockEntity(screenPos);
            if (!(blockEntity instanceof RadarScreenBlockEntity)) {
                return;
            }
            RadarScreenBlockEntity radarScreenBlockEntity = (RadarScreenBlockEntity)blockEntity;
            ModNetwork.sendToPlayer(serverPlayer, new RadarContactsPayload(radarScreenBlockEntity.origin(), AirSystemConfig.radarRange(), radarScreenBlockEntity.stations().size(), radarScreenBlockEntity.contacts()));
        });
    }

    public static void handleDroneInput(DroneInputPayload droneInputPayload, IPayloadContext iPayloadContext) {
        if (JamMod.viewOnly(iPayloadContext)) {
            return;
        }
        iPayloadContext.enqueueWork(() -> {
            Object object = iPayloadContext.player();
            if (!(object instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer serverPlayer = (ServerPlayer)object;
            object = ServerPayloadHandler.findFlight(serverPlayer, droneInputPayload.entityId());
            if (object != null && ((DroneFlight)object).manual() && ((DroneFlight)object).isOperator(serverPlayer)) {
                AcroNet.deliver((DroneFlight)object, droneInputPayload);
            }
        });
    }

    public static void handleDroneCommand(DroneCommandPayload droneCommandPayload, IPayloadContext iPayloadContext) {
        if (JamMod.cmdBlocked(droneCommandPayload, iPayloadContext)) {
            return;
        }
        iPayloadContext.enqueueWork(() -> {
            Object object = iPayloadContext.player();
            if (!(object instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer serverPlayer = (ServerPlayer)object;
            object = ServerPayloadHandler.findFlight(serverPlayer, droneCommandPayload.entityId());
            if (object == null || !((DroneFlight)object).isOperator(serverPlayer)) {
                return;
            }
            ServerLevel serverLevel = serverPlayer.serverLevel();
            switch (droneCommandPayload.command()) {
                case 0: {
                    boolean bl = !((DroneFlight)object).manual();
                    ((DroneFlight)object).setManual(bl);
                    serverPlayer.displayClientMessage((Component)Component.translatable((String)(bl ? "message.airwar.drone.manual_on" : "message.airwar.drone.manual_off")), true);
                    break;
                }
                case 1: {
                    if (com.stxmods.airwar.content.drone.CargoStore.dropCommand((DroneFlight)object, serverPlayer)) {
                        break;
                    }
                    if (((DroneFlight)object).kind().getRole() == DroneKind.Role.STRIKE) {
                        if (HornetGun.fire(serverLevel, (DroneFlight)object, serverPlayer)) break;
                        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
                        Munition munition = ((DroneFlight)object).releaseMunition(droneFlightManager.nextNetId());
                        if (munition == null) {
                            ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.no_munitions");
                            break;
                        }
                        droneFlightManager.addMunition(munition);
                        serverLevel.playSound(null, ((DroneFlight)object).position().x, ((DroneFlight)object).position().y, ((DroneFlight)object).position().z, (SoundEvent)ModSounds.DRONE_LAUNCH.get(), SoundSource.NEUTRAL, 3.0f, 1.4f);
                        break;
                    }
                    if (!((DroneFlight)object).kind().hasWarhead() || !((DroneFlight)object).state().isControllable() || !((DroneFlight)object).hasTarget()) break;
                    ((DroneFlight)object).setState(DroneState.DIVE);
                    break;
                }
                case 4: {
                    if (((DroneFlight)object).beginReturn(serverLevel)) {
                        serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.drone.landing").withStyle(ChatFormatting.GREEN), true);
                        break;
                    }
                    ServerPayloadHandler.fail(serverPlayer, ((DroneFlight)object).kind().canRecover() ? "message.airwar.drone.landing_impossible" : "message.airwar.drone.landing_one_way");
                    break;
                }
                case 8: {
                    if (((DroneFlight)object).kind() != DroneKind.BABA_YAGA) {
                        break;
                    }
                    if (!((DroneFlight)object).state().isAirborne()) {
                        ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.drop_ground");
                        break;
                    }
                    DroneFlightManager strikeMgr = DroneFlightManager.get(serverLevel);
                    Munition strikeMun = ((DroneFlight)object).releaseMunition(strikeMgr.nextNetId());
                    if (strikeMun == null) {
                        ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.no_munitions");
                        break;
                    }
                    strikeMgr.addMunition(strikeMun);
                    serverLevel.playSound(null, ((DroneFlight)object).position().x, ((DroneFlight)object).position().y, ((DroneFlight)object).position().z, (SoundEvent)ModSounds.DRONE_LAUNCH.get(), SoundSource.NEUTRAL, 3.0f, 1.4f);
                    break;
                }
                case 2: {
                    DroneFeedSessions.close(serverPlayer);
                    break;
                }
                case 3: {
                    DroneKill.destroy((DroneFlight)object, serverLevel);
                    break;
                }
            }
        });
    }

    public static void handleRemoteAction(RemoteActionPayload remoteActionPayload, IPayloadContext iPayloadContext) {
        iPayloadContext.enqueueWork(() -> {
            if (RadarStation.remote(iPayloadContext, remoteActionPayload)) {
                return;
            }
            Player player = iPayloadContext.player();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer serverPlayer = (ServerPlayer)player;
            switch (remoteActionPayload.action()) {
                case 0: {
                    ServerPayloadHandler.setTarget(serverPlayer, remoteActionPayload.target(), remoteActionPayload.label());
                    break;
                }
                case 1: {
                    SelectDrone.launch(serverPlayer);
                    break;
                }
                case 2: {
                    ServerPayloadHandler.markMap(serverPlayer, remoteActionPayload.target(), remoteActionPayload.label());
                    break;
                }
                case 3: 
                case 4: {
                    if (remoteActionPayload.action() == 4) {
                        if (remoteActionPayload.label().startsWith("H")) {
                           sendHome(serverPlayer, remoteActionPayload.label().substring(1));
                        } else {
                           SelectDrone.run(serverPlayer, remoteActionPayload.label());
                        }
                        return;
                    }
                    ServerPayloadHandler.setRequireTarget(serverPlayer, "1".equals(remoteActionPayload.label()));
                    break;
                }
                case RemoteActionPayload.SET_ROUTE: {
                    ServerPayloadHandler.setRoute(serverPlayer, remoteActionPayload.label());
                    break;
                }
                case RemoteActionPayload.SET_AUTOPILOT_CFG: {
                    ServerPayloadHandler.setAutopilotCfg(serverPlayer, remoteActionPayload.label());
                    break;
                }
                case RemoteActionPayload.FLIGHT_CMD: {
                    ServerPayloadHandler.flightCmd(serverPlayer, remoteActionPayload.target(), remoteActionPayload.label());
                    break;
                }
            }
        });
    }

    private static void setTarget(ServerPlayer serverPlayer, BlockPos blockPos, String string) {
        BlockEntity blockEntity;
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        ModDataComponents.TargetPoint pt = new ModDataComponents.TargetPoint(blockPos.getX(), blockPos.getY(), blockPos.getZ(), string);
        ModDataComponents.set(itemStack, ModDataComponents.TARGET_POINT, pt);
        ModDataComponents.addTargetHistory(itemStack, pt);
        BlockPos blockPos2 = ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE);
        if (blockPos2 != null && (blockEntity = serverPlayer.level().getBlockEntity(blockPos2)) instanceof DroneBlockEntity) {
            DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
            droneBlockEntity.setTarget(blockPos);
        }
        serverPlayer.playNotifySound((SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.PLAYERS, 0.7f, 1.0f);
        serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.remote.target_set", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.GOLD), true);
    }

    private static void markMap(ServerPlayer serverPlayer, BlockPos blockPos, String string) {
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, WorldMapItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        ModDataComponents.set(itemStack, ModDataComponents.MAP_MARK, new ModDataComponents.TargetPoint(blockPos.getX(), blockPos.getY(), blockPos.getZ(), string));
        serverPlayer.playNotifySound((SoundEvent)ModSounds.MAP_MARK.get(), SoundSource.PLAYERS, 0.7f, 1.0f);
    }

    private static void setRequireTarget(ServerPlayer serverPlayer, boolean bl) {
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        ModDataComponents.set(itemStack, ModDataComponents.REQUIRE_TARGET, bl);
    }

    private static void setRoute(ServerPlayer serverPlayer, String encoded) {
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        List<BlockPos> pts = com.stxmods.airwar.util.RouteStore.decodeWaypoints(encoded);
        com.stxmods.airwar.util.RouteStore.setWaypoints(itemStack, pts);
        if (!pts.isEmpty()) {
            BlockPos first = pts.get(0);
            ModDataComponents.set(itemStack, ModDataComponents.TARGET_POINT, new ModDataComponents.TargetPoint(first.getX(), first.getY(), first.getZ(), "WP1"));
            BlockPos pad = ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE);
            if (pad != null && serverPlayer.level().getBlockEntity(pad) instanceof DroneBlockEntity dbe) {
                dbe.setTarget(first);
            }
        }
        UUID flightId = ModDataComponents.get(itemStack, ModDataComponents.LINKED_FLIGHT);
        if (flightId != null) {
            DroneFlight fl = DroneFlightManager.get(serverPlayer.serverLevel()).byId(flightId);
            if (fl != null && fl.isAlive() && fl.isOperator(serverPlayer)) {
                com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.getCfg(itemStack);
                fl.setRoute(pts, cfg.routeMode);
                if (!pts.isEmpty()) {
                    fl.setManual(false);
                }
            }
        }
    }

    private static void setAutopilotCfg(ServerPlayer serverPlayer, String encoded) {
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.AutopilotCfg.decode(encoded);
        com.stxmods.airwar.util.RouteStore.setCfg(itemStack, cfg);
        UUID flightId = ModDataComponents.get(itemStack, ModDataComponents.LINKED_FLIGHT);
        if (flightId != null) {
            DroneFlight fl = DroneFlightManager.get(serverPlayer.serverLevel()).byId(flightId);
            if (fl != null && fl.isAlive() && fl.isOperator(serverPlayer)) {
                fl.setAutopilotCfg(cfg.cruiseAlt, cfg.speedPct, cfg.orbitRadius, cfg.routeMode, cfg.failsafe, cfg.rthAlt, null);
            fl.setTask(cfg.task);
            if (cfg.task == 1 && !DroneFlight.supportsRouteDrop(fl.kind())) {
               serverPlayer.displayClientMessage(Component.translatable("message.airwar.ap.no_drop").withStyle(ChatFormatting.RED), true);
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

    private static void flightCmd(ServerPlayer serverPlayer, BlockPos pos, String cmd) {
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        if ("CONFIRM".equals(cmd)) {
            int count = com.stxmods.airwar.util.RouteStore.getWaypoints(itemStack).size();
            serverPlayer.displayClientMessage(Component.translatable("message.airwar.ap.route_saved", count).withStyle(ChatFormatting.GREEN), true);
            return;
        }
        if ("HOME".equals(cmd)) {
            com.stxmods.airwar.util.RouteStore.AutopilotCfg cfg = com.stxmods.airwar.util.RouteStore.getCfg(itemStack);
            cfg.home = pos;
            com.stxmods.airwar.util.RouteStore.setCfg(itemStack, cfg);
        }
        UUID flightId = ModDataComponents.get(itemStack, ModDataComponents.LINKED_FLIGHT);
        if (flightId == null) {
            return;
        }
        DroneFlight fl = DroneFlightManager.get(serverPlayer.serverLevel()).byId(flightId);
        if (fl == null || !fl.isAlive() || !fl.isOperator(serverPlayer)) {
            return;
        }
        switch (cmd) {
            case "RTL" -> {
                if (fl.beginReturn(serverPlayer.serverLevel())) {
                    serverPlayer.displayClientMessage(Component.translatable("message.airwar.drone.landing").withStyle(ChatFormatting.GREEN), true);
                } else {
                    fail(serverPlayer, fl.kind().canRecover() ? "message.airwar.drone.landing_impossible" : "message.airwar.drone.landing_one_way");
                }
            }
            case "ORBIT" -> fl.commandOrbitHere();
            case "NEXT" -> fl.advanceWaypoint(serverPlayer.serverLevel());
            case "HOME" -> fl.setHome(pos);
            default -> {}
        }
    }

    private static boolean requireTarget(ItemStack itemStack, DroneKind droneKind) {
        Boolean bl = ModDataComponents.get(itemStack, ModDataComponents.REQUIRE_TARGET);
        if (bl != null) {
            return bl;
        }
        return droneKind.getRole() != DroneKind.Role.RECON;
    }

    public static void launch(ServerPlayer serverPlayer) {
        DroneFlight droneFlight;
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        if (itemStack.isEmpty()) {
            return;
        }
        ServerLevel serverLevel = serverPlayer.serverLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        UUID uUID = ModDataComponents.get(itemStack, ModDataComponents.LINKED_FLIGHT);
        if (uUID != null) {
            DroneFlight fl = droneFlightManager.byId(uUID);
            if (fl != null && fl.isAlive()) {
                DroneFeedSessions.open(serverPlayer, fl);
                return;
            }
            ModDataComponents.remove(itemStack, ModDataComponents.LINKED_FLIGHT);
        }
        List<UUID> groupFlights = ModDataComponents.getOrDefault(itemStack, ModDataComponents.GROUP_FLIGHTS, List.of());
        if (!groupFlights.isEmpty() && ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE) == null) {
            droneFlight = ServerPayloadHandler.firstAlive(droneFlightManager, groupFlights);
            if (droneFlight != null) {
                DroneFeedSessions.open(serverPlayer, droneFlight);
                return;
            }
            ModDataComponents.remove(itemStack, ModDataComponents.GROUP_FLIGHTS);
        }
        BlockPos linkedPad = ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE);
        ModDataComponents.TargetPoint targetPoint = ModDataComponents.get(itemStack, ModDataComponents.TARGET_POINT);
        List<BlockPos> list = ModDataComponents.getOrDefault(itemStack, ModDataComponents.GROUP_PADS, List.of());
        if (linkedPad == null && !list.isEmpty()) {
            linkedPad = list.get(0);
            ModDataComponents.set(itemStack, ModDataComponents.GROUP_PADS, List.copyOf(list.subList(1, list.size())));
            ModDataComponents.set(itemStack, ModDataComponents.LINKED_DRONE, linkedPad);
        }
        if (linkedPad == null) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_no_drone");
            return;
        }
        Object object2 = serverLevel.getBlockEntity(linkedPad);
        if (!(object2 instanceof DroneBlockEntity)) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_lost");
            com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.LINKED_DRONE.get());
            return;
        }
        DroneBlockEntity droneBlockEntity = (DroneBlockEntity)((Object)object2);
        object2 = droneBlockEntity.getFit();
        if (!((DroneFit)((Object)object2)).hasFuel()) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.dry");
            return;
        }
        boolean bl = ServerPayloadHandler.requireTarget(itemStack, droneBlockEntity.getKind());
        if (bl && targetPoint == null) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_no_target");
            return;
        }
        if (Math.sqrt(linkedPad.distToCenterSqr((Position)serverPlayer.position())) > AirSystemConfig.controlRange()) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_range");
            return;
        }
        if (droneFlightManager.countOf(serverPlayer.getUUID()) >= 8) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_player_limit");
            return;
        }
        if (droneFlightManager.flights().size() >= AirSystemConfig.maxFlights()) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_too_many");
            return;
        }
        if (com.stxmods.airwar.chuika.JamMod.blocksLaunch(serverLevel, linkedPad)) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_jammed");
            return;
        }
        if (LauncherBlock.groundBlocked(droneBlockEntity.getKind()) && !LauncherBlock.isOnLauncher((BlockGetter)serverLevel, (BlockPos)linkedPad)) {
            LauncherBlock.misfire(serverLevel, (BlockPos)linkedPad, droneBlockEntity);
            com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.LINKED_DRONE.get());
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.misfire");
            return;
        }
        boolean bl2 = !bl || targetPoint == null || !((DroneFit)((Object)object2)).guidance();
        BlockPos blockPos = bl2 ? BlockPos.ZERO : targetPoint.pos();
        float f = bl2 ? droneBlockEntity.launchYaw() : droneBlockEntity.launchYaw(blockPos);
        DroneFlight droneFlight2 = droneFlightManager.launch(serverLevel, droneBlockEntity.getKind(), droneBlockEntity.launchPosition(), f, blockPos, linkedPad, serverPlayer);
        droneFlight2.setFit((DroneFit)((Object)object2));
        com.stxmods.airwar.util.RouteStore.AutopilotCfg apCfg = com.stxmods.airwar.util.RouteStore.getCfg(itemStack);
        droneFlight2.setAutopilotCfg(apCfg.cruiseAlt, apCfg.speedPct, apCfg.orbitRadius, apCfg.routeMode, apCfg.failsafe, apCfg.rthAlt, null);
                  droneFlight2.setTask(apCfg.task);
        List<BlockPos> savedWps = com.stxmods.airwar.util.RouteStore.getWaypoints(itemStack);
        if (!savedWps.isEmpty() && !bl2) {
            droneFlight2.setRoute(savedWps, apCfg.routeMode);
        } else if (savedWps.isEmpty() && !bl2 && apCfg.task == 1) {
            // one mark without a route is a one-point route, otherwise nothing is ever dropped
            droneFlight2.setRoute(List.of(blockPos), apCfg.routeMode);
        }
        if (bl2) {
            droneFlight2.setManual(true);
        }
        serverLevel.removeBlock(linkedPad, false);
        ImpactEffects.launchFx(serverLevel, droneFlight2, linkedPad);
        com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.LINKED_FLIGHT.get(), (Object)droneFlight2.id());
        com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.LINKED_DRONE.get());
        serverLevel.playSound(null, linkedPad, ModSounds.launch(droneBlockEntity.getKind()), SoundSource.NEUTRAL, 6.0f, 1.0f);
        serverPlayer.displayClientMessage((Component)(bl2 ? Component.translatable((String)"message.airwar.remote.launched_free").withStyle(ChatFormatting.AQUA) : Component.translatable((String)"message.airwar.remote.launched", (Object[])new Object[]{targetPoint.x(), targetPoint.y(), targetPoint.z()}).withStyle(ChatFormatting.GREEN)), true);
        if (!((DroneFit)((Object)object2)).guidance() && bl && targetPoint != null) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.no_guidance");
        }
        if (!(itemStack.getItem() instanceof com.stxmods.airwar.content.item.TargetDesignatorItem)) {
            if (((DroneFit)((Object)object2)).camera()) {
                DroneFeedSessions.open(serverPlayer, droneFlight2);
            } else {
                ServerPayloadHandler.fail(serverPlayer, "message.airwar.drone.no_camera");
            }
        }
    }

    @Nullable
    private static DroneFlight firstAlive(DroneFlightManager droneFlightManager, List<UUID> list) {
        for (UUID uUID : list) {
            DroneFlight droneFlight = droneFlightManager.byId(uUID);
            if (droneFlight == null || !droneFlight.isAlive()) continue;
            return droneFlight;
        }
        return null;
    }





    private static void fail(ServerPlayer serverPlayer, String string) {
        serverPlayer.displayClientMessage((Component)Component.translatable((String)string).withStyle(ChatFormatting.RED), true);
        serverPlayer.playNotifySound((SoundEvent)ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    private static ItemStack findHeld(ServerPlayer serverPlayer, Class<?> clazz) {
        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack = serverPlayer.getItemInHand(interactionHand);
            if (!clazz.isInstance(itemStack.getItem())) continue;
            return itemStack;
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private static DroneFlight findFlight(ServerPlayer serverPlayer, int n) {
        return DroneFlightManager.get(serverPlayer.serverLevel()).byNetId(n & 0x3FFFFFFF);
    }

    private ServerPayloadHandler() {
    }
}

