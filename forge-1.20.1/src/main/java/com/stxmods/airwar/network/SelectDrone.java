/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 */
package com.stxmods.airwar.network;

import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.network.ServerPayloadHandler;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class SelectDrone {
    static DataComponentType<UUID> lf() {
        return ModDataComponents.LINKED_FLIGHT;
    }

    static DataComponentType<List<UUID>> gf() {
        return ModDataComponents.GROUP_FLIGHTS;
    }

    static DataComponentType<BlockPos> ld() {
        return ModDataComponents.LINKED_DRONE;
    }

    static DataComponentType<List<BlockPos>> gp() {
        return ModDataComponents.GROUP_PADS;
    }

    static boolean aliveF(DroneFlightManager droneFlightManager, UUID uUID) {
        DroneFlight droneFlight = droneFlightManager.byId(uUID);
        return droneFlight != null && droneFlight.isAlive();
    }

    static boolean pad(ServerLevel serverLevel, BlockPos blockPos) {
        return serverLevel.getBlockEntity(blockPos) instanceof DroneBlockEntity;
    }

    static ItemStack held(ServerPlayer serverPlayer) {
        ItemStack itemStack = serverPlayer.getMainHandItem();
        if (!(itemStack.getItem() instanceof RemoteControlItem)) {
            itemStack = serverPlayer.getOffhandItem();
        }
        if (itemStack.isEmpty() || !(itemStack.getItem() instanceof RemoteControlItem)) {
            return null;
        }
        return itemStack;
    }

    static void addPad(ItemStack itemStack, BlockPos blockPos) {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(ModDataComponents.getOrDefault(itemStack, SelectDrone.gp(), List.of()));
        if (!arrayList.contains(blockPos)) {
            arrayList.add(blockPos);
        }
        ModDataComponents.set(itemStack, SelectDrone.gp(), List.copyOf(arrayList));
    }

    static void delPad(ItemStack itemStack, BlockPos blockPos) {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(ModDataComponents.getOrDefault(itemStack, SelectDrone.gp(), List.of()));
        arrayList.remove(blockPos);
        if (arrayList.isEmpty()) {
            ModDataComponents.remove(itemStack, SelectDrone.gp());
        } else {
            ModDataComponents.set(itemStack, SelectDrone.gp(), List.copyOf(arrayList));
        }
    }

    static void addFlight(ItemStack itemStack, UUID uUID) {
        ArrayList<UUID> arrayList = new ArrayList<UUID>(ModDataComponents.getOrDefault(itemStack, SelectDrone.gf(), List.of()));
        if (!arrayList.contains(uUID)) {
            arrayList.add(uUID);
        }
        ModDataComponents.set(itemStack, SelectDrone.gf(), List.copyOf(arrayList));
    }

    public static void onLink(ItemStack itemStack, BlockPos blockPos) {
        BlockPos blockPos2 = ModDataComponents.get(itemStack, SelectDrone.ld());
        if (blockPos2 != null && !blockPos2.equals(blockPos)) {
            SelectDrone.addPad(itemStack, blockPos2);
        }
        SelectDrone.delPad(itemStack, blockPos);
    }

    public static Object noop(ItemStack itemStack, Object object) {
        return null;
    }

    static void prune(ServerPlayer serverPlayer, ItemStack itemStack) {
        ServerLevel serverLevel = serverPlayer.serverLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        UUID uUID = ModDataComponents.get(itemStack, SelectDrone.lf());
        if (uUID != null && !SelectDrone.aliveF(droneFlightManager, uUID)) {
            ModDataComponents.remove(itemStack, SelectDrone.lf());
            uUID = null;
        }
        List<UUID> list = ModDataComponents.getOrDefault(itemStack, SelectDrone.gf(), List.of());
        ArrayList<UUID> arrayList = new ArrayList<UUID>();
        for (UUID u : list) {
            if (!SelectDrone.aliveF(droneFlightManager, u)) continue;
            arrayList.add(u);
        }
        if (arrayList.size() != list.size()) {
            if (arrayList.isEmpty()) {
                ModDataComponents.remove(itemStack, SelectDrone.gf());
            } else {
                ModDataComponents.set(itemStack, SelectDrone.gf(), List.copyOf(arrayList));
            }
        }
        BlockPos curPad = ModDataComponents.get(itemStack, SelectDrone.ld());
        if (curPad != null && !SelectDrone.pad(serverLevel, curPad)) {
            ModDataComponents.remove(itemStack, SelectDrone.ld());
        }
        List<BlockPos> pads = ModDataComponents.getOrDefault(itemStack, SelectDrone.gp(), List.of());
        ArrayList<BlockPos> arrayList2 = new ArrayList<BlockPos>();
        for (BlockPos blockPos : pads) {
            if (!SelectDrone.pad(serverLevel, blockPos)) continue;
            arrayList2.add(blockPos);
        }
        if (arrayList2.size() != pads.size()) {
            if (arrayList2.isEmpty()) {
                ModDataComponents.remove(itemStack, SelectDrone.gp());
            } else {
                ModDataComponents.set(itemStack, SelectDrone.gp(), List.copyOf(arrayList2));
            }
        }
        CompoundTag customTag = itemStack.getOrCreateTag();
        ArrayList<UUID> arrayList3 = new ArrayList<UUID>(arrayList);
        if (uUID != null && !arrayList3.contains(uUID)) {
            arrayList3.add(uUID);
        }
        for (UUID uUID2 : arrayList3) {
            String string = "air_" + String.valueOf(uUID2);
            DroneFlight droneFlight = droneFlightManager.byId(uUID2);
            if (droneFlight == null || customTag.contains(string)) continue;
            customTag.putString(string, droneFlight.kind().getTranslationKey());
        }
    }

    public static void run(ServerPlayer serverPlayer, String string) {
        ItemStack itemStack = SelectDrone.held(serverPlayer);
        if (itemStack == null) {
            return;
        }
        SelectDrone.prune(serverPlayer, itemStack);
        if (string == null || string.length() < 2) {
            return;
        }
        char c = string.charAt(0);
        String string2 = string.substring(1);
        ServerLevel serverLevel = serverPlayer.serverLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        try {
            String[] stringArray;
            BlockPos blockPos;
            if (c == 'F') {
                UUID uUID = UUID.fromString(string2);
                if (SelectDrone.aliveF(droneFlightManager, uUID)) {
                    UUID uUID2;
                    BlockPos blockPos2 = ModDataComponents.get(itemStack, SelectDrone.ld());
                    if (blockPos2 != null) {
                        SelectDrone.addPad(itemStack, blockPos2);
                        ModDataComponents.remove(itemStack, SelectDrone.ld());
                    }
                    if ((uUID2 = ModDataComponents.get(itemStack, SelectDrone.lf())) != null && !uUID2.equals(uUID)) {
                        SelectDrone.addFlight(itemStack, uUID2);
                    }
                    ModDataComponents.set(itemStack, SelectDrone.lf(), uUID);
                    serverPlayer.displayClientMessage((Component)Component.literal((String)"\u0412\u044b\u0431\u0440\u0430\u043d \u0434\u0440\u043e\u043d \u0432 \u043f\u043e\u043b\u0451\u0442\u0435"), true);
                }
            } else if (c == 'P' && SelectDrone.pad(serverLevel, blockPos = new BlockPos(Integer.parseInt((stringArray = string2.split(" "))[0]), Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2])))) {
                BlockPos blockPos3 = ModDataComponents.get(itemStack, SelectDrone.ld());
                if (blockPos3 != null && !blockPos3.equals(blockPos)) {
                    SelectDrone.addPad(itemStack, blockPos3);
                }
                SelectDrone.delPad(itemStack, blockPos);
                UUID uUID = ModDataComponents.get(itemStack, SelectDrone.lf());
                if (uUID != null) {
                    if (SelectDrone.aliveF(droneFlightManager, uUID)) {
                        SelectDrone.addFlight(itemStack, uUID);
                    }
                    ModDataComponents.remove(itemStack, SelectDrone.lf());
                }
                ModDataComponents.set(itemStack, SelectDrone.ld(), blockPos);
                serverPlayer.displayClientMessage((Component)Component.literal((String)("\u0412\u044b\u0431\u0440\u0430\u043d \u0434\u0440\u043e\u043d \u043d\u0430 \u043f\u043b\u043e\u0449\u0430\u0434\u043a\u0435 " + stringArray[0] + " " + stringArray[1] + " " + stringArray[2])), true);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static void launch(ServerPlayer serverPlayer) {
        ItemStack itemStack = SelectDrone.held(serverPlayer);
        if (itemStack == null) {
            ServerPayloadHandler.launch(serverPlayer);
            return;
        }
        SelectDrone.prune(serverPlayer, itemStack);
        UUID uUID = ModDataComponents.get(itemStack, SelectDrone.lf());
        BlockPos blockPos = ModDataComponents.get(itemStack, SelectDrone.ld());
        if (uUID != null || blockPos == null) {
            ServerPayloadHandler.launch(serverPlayer);
            return;
        }
        List<UUID> object = ModDataComponents.get(itemStack, SelectDrone.gf());
        List<BlockPos> object2 = ModDataComponents.get(itemStack, SelectDrone.gp());
        ModDataComponents.remove(itemStack, SelectDrone.gf());
        ModDataComponents.remove(itemStack, SelectDrone.gp());
        ServerPayloadHandler.launch(serverPlayer);
        UUID uUID2 = ModDataComponents.get(itemStack, SelectDrone.lf());
        if (uUID2 != null) {
            ArrayList<UUID> arrayList = new ArrayList<UUID>(object == null ? List.of() : object);
            if (!arrayList.contains(uUID2)) {
                arrayList.add(uUID2);
            }
            ModDataComponents.set(itemStack, SelectDrone.gf(), List.copyOf(arrayList));
            if (object2 != null) {
                ModDataComponents.set(itemStack, SelectDrone.gp(), object2);
            }
        } else {
            if (object != null) {
                ModDataComponents.set(itemStack, SelectDrone.gf(), object);
            }
            if (object2 != null) {
                ModDataComponents.set(itemStack, SelectDrone.gp(), object2);
            }
        }
        SelectDrone.prune(serverPlayer, itemStack);
    }
}

