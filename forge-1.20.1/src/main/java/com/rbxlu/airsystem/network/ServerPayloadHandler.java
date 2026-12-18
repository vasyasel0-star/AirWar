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
                case 5: {
                    ServerPayloadHandler.cycleGroup(serverPlayer, (DroneFlight)object, 1);
                    break;
                }
                case 6: {
                    ServerPayloadHandler.cycleGroup(serverPlayer, (DroneFlight)object, -1);
                    break;
                }
                case 7: {
                    ServerPayloadHandler.leadGroup(serverPlayer, (DroneFlight)object);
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
                        SelectDrone.run(serverPlayer, remoteActionPayload.label());
                        return;
                    }
                    ServerPayloadHandler.setRequireTarget(serverPlayer, "1".equals(remoteActionPayload.label()));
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
        if (!groupFlights.isEmpty()) {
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
        if (!list.isEmpty()) {
            ServerPayloadHandler.launchGroup(serverPlayer, itemStack, serverLevel, droneFlightManager, list, targetPoint);
            return;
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
        if (droneFlightManager.flights().size() >= AirSystemConfig.maxFlights()) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_too_many");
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

    private static void launchGroup(ServerPlayer serverPlayer, ItemStack itemStack, ServerLevel serverLevel, DroneFlightManager droneFlightManager, List<BlockPos> list, @Nullable ModDataComponents.TargetPoint targetPoint) {
        if (targetPoint == null) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.remote.error_no_target");
            return;
        }
        RandomSource randomSource = serverLevel.getRandom();
        ArrayList<UUID> arrayList = new ArrayList<UUID>();
        int n = 0;
        for (BlockPos blockPos : list) {
            Object object2;
            if (droneFlightManager.flights().size() >= AirSystemConfig.maxFlights() || !((object2 = serverLevel.getBlockEntity(blockPos)) instanceof DroneBlockEntity)) {
                ++n;
                continue;
            }
            DroneBlockEntity droneBlockEntity = (DroneBlockEntity)((Object)object2);
            object2 = droneBlockEntity.getFit();
            if (!((DroneFit)((Object)object2)).hasFuel() || !((DroneFit)((Object)object2)).guidance() || Math.sqrt(blockPos.distToCenterSqr((Position)serverPlayer.position())) > AirSystemConfig.controlRange()) {
                ++n;
                continue;
            }
            if (LauncherBlock.groundBlocked(droneBlockEntity.getKind()) && !LauncherBlock.isOnLauncher((BlockGetter)serverLevel, blockPos)) {
                LauncherBlock.misfire(serverLevel, blockPos, droneBlockEntity);
                ++n;
                continue;
            }
            BlockPos blockPos2 = Salvo.scatter(randomSource, targetPoint.pos(), Math.sqrt(blockPos.distSqr((Vec3i)targetPoint.pos())));
            DroneFlight droneFlight = droneFlightManager.launch(serverLevel, droneBlockEntity.getKind(), droneBlockEntity.launchPosition(), droneBlockEntity.launchYaw(blockPos2), blockPos2, blockPos, serverPlayer);
            droneFlight.setFit((DroneFit)((Object)object2));
            serverLevel.removeBlock(blockPos, false);
            ImpactEffects.launchFx(serverLevel, droneFlight, blockPos);
            serverLevel.playSound(null, blockPos, ModSounds.launch(droneBlockEntity.getKind()), SoundSource.NEUTRAL, 6.0f, 1.0f);
            arrayList.add(droneFlight.id());
        }
        com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.GROUP_PADS.get());
        if (arrayList.isEmpty()) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.none_launched");
            return;
        }
        com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), (Object)List.copyOf(arrayList));
        serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.group.launched", (Object[])new Object[]{arrayList.size(), targetPoint.x(), targetPoint.y(), targetPoint.z()}).withStyle(ChatFormatting.GREEN), true);
        if (n > 0) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.skipped");
        }
        DroneFlight first = ServerPayloadHandler.firstAlive(droneFlightManager, arrayList);
        if (first != null) {
            DroneFeedSessions.open(serverPlayer, first);
        }
    }

    private static void cycleGroup(ServerPlayer serverPlayer, DroneFlight droneFlight, int n) {
        List list;
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        List list2 = list = itemStack.isEmpty() ? List.of() : (List)com.rbxlu.airsystem.registry.ModDataComponents.getOrDefault(itemStack, (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), (Object)List.of());
        if (list.size() < 2) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.alone");
            return;
        }
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverPlayer.serverLevel());
        int n2 = list.indexOf(droneFlight.id());
        for (int i = 1; i <= list.size(); ++i) {
            UUID uUID = (UUID)list.get(Math.floorMod(n2 + n * i, list.size()));
            DroneFlight droneFlight2 = droneFlightManager.byId(uUID);
            if (droneFlight2 == null || !droneFlight2.isAlive() || droneFlight2.id().equals(droneFlight.id())) continue;
            if (!droneFlightManager.followersOf(droneFlight).isEmpty()) {
                ServerPayloadHandler.formUp(droneFlightManager, droneFlight2, list);
            }
            DroneFeedSessions.open(serverPlayer, droneFlight2);
            serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.group.watching", (Object[])new Object[]{list.indexOf(uUID) + 1, list.size(), Component.translatable((String)droneFlight2.kind().getTranslationKey())}), true);
            return;
        }
        ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.alone");
    }

    private static void leadGroup(ServerPlayer serverPlayer, DroneFlight droneFlight) {
        List list;
        ItemStack itemStack = ServerPayloadHandler.findHeld(serverPlayer, RemoteControlItem.class);
        List list2 = list = itemStack.isEmpty() ? List.of() : (List)com.rbxlu.airsystem.registry.ModDataComponents.getOrDefault(itemStack, (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), (Object)List.of());
        if (!list.contains(droneFlight.id())) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.alone");
            return;
        }
        ServerLevel serverLevel = serverPlayer.serverLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        List<DroneFlight> list3 = droneFlightManager.followersOf(droneFlight);
        if (!list3.isEmpty()) {
            for (DroneFlight droneFlight2 : list3) {
                droneFlight2.follow(null, 0);
            }
            serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.group.formation_off").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        int n = ServerPayloadHandler.formUp(droneFlightManager, droneFlight, list);
        if (n == 0) {
            ServerPayloadHandler.fail(serverPlayer, "message.airwar.group.alone");
            return;
        }
        serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.group.formation_on", (Object[])new Object[]{n}).withStyle(ChatFormatting.GREEN), true);
    }

    private static int formUp(DroneFlightManager droneFlightManager, DroneFlight droneFlight, List<UUID> list) {
        droneFlight.follow(null, 0);
        droneFlight.setManual(true);
        int n = 0;
        for (UUID uUID : list) {
            DroneFlight droneFlight2 = droneFlightManager.byId(uUID);
            if (droneFlight2 == null || droneFlight2 == droneFlight || !droneFlight2.isAlive() || droneFlight2.engineDead() || !droneFlight2.state().isControllable() || droneFlight2.state().isRecovering()) continue;
            droneFlight2.follow(droneFlight.id(), ++n);
        }
        return n;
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

