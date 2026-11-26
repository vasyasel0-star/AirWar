/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 */
package com.rbxlu.airsystem.network;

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
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class SelectDrone {
    static DataComponentType lf() {
        return (DataComponentType)ModDataComponents.LINKED_FLIGHT.get();
    }

    static DataComponentType gf() {
        return (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get();
    }

    static DataComponentType ld() {
        return (DataComponentType)ModDataComponents.LINKED_DRONE.get();
    }

    static DataComponentType gp() {
        return (DataComponentType)ModDataComponents.GROUP_PADS.get();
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
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>((List)itemStack.getOrDefault(SelectDrone.gp(), List.of()));
        if (!arrayList.contains(blockPos)) {
            arrayList.add(blockPos);
        }
        itemStack.set(SelectDrone.gp(), List.copyOf(arrayList));
    }

    static void delPad(ItemStack itemStack, BlockPos blockPos) {
        ArrayList arrayList = new ArrayList((List)itemStack.getOrDefault(SelectDrone.gp(), List.of()));
        arrayList.remove(blockPos);
        if (arrayList.isEmpty()) {
            itemStack.remove(SelectDrone.gp());
        } else {
            itemStack.set(SelectDrone.gp(), List.copyOf(arrayList));
        }
    }

    static void addFlight(ItemStack itemStack, UUID uUID) {
        ArrayList<UUID> arrayList = new ArrayList<UUID>((List)itemStack.getOrDefault(SelectDrone.gf(), List.of()));
        if (!arrayList.contains(uUID)) {
            arrayList.add(uUID);
        }
        itemStack.set(SelectDrone.gf(), List.copyOf(arrayList));
    }

    public static void onLink(ItemStack itemStack, BlockPos blockPos) {
        BlockPos blockPos2 = (BlockPos)itemStack.get(SelectDrone.ld());
        if (blockPos2 != null && !blockPos2.equals(blockPos)) {
            SelectDrone.addPad(itemStack, blockPos2);
        }
        SelectDrone.delPad(itemStack, blockPos);
    }

    public static Object noop(ItemStack itemStack, Object object) {
        return null;
    }

    static void prune(ServerPlayer serverPlayer, ItemStack itemStack) {
        BlockPos blockPos;
        Object object;
        ServerLevel serverLevel = serverPlayer.serverLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        UUID uUID = (UUID)itemStack.get(SelectDrone.lf());
        if (uUID != null && !SelectDrone.aliveF(droneFlightManager, uUID)) {
            itemStack.remove(SelectDrone.lf());
            uUID = null;
        }
        List list = (List)itemStack.getOrDefault(SelectDrone.gf(), List.of());
        ArrayList<UUID> arrayList = new ArrayList<UUID>();
        BlockPos blockPos2 = list.iterator();
        while (blockPos2.hasNext()) {
            object = (UUID)blockPos2.next();
            if (!SelectDrone.aliveF(droneFlightManager, (UUID)object)) continue;
            arrayList.add((UUID)object);
        }
        if (arrayList.size() != list.size()) {
            if (arrayList.isEmpty()) {
                itemStack.remove(SelectDrone.gf());
            } else {
                itemStack.set(SelectDrone.gf(), List.copyOf(arrayList));
            }
        }
        if ((blockPos2 = (BlockPos)itemStack.get(SelectDrone.ld())) != null && !SelectDrone.pad(serverLevel, blockPos2)) {
            itemStack.remove(SelectDrone.ld());
        }
        object = (List)itemStack.getOrDefault(SelectDrone.gp(), List.of());
        ArrayList<BlockPos> arrayList2 = new ArrayList<BlockPos>();
        CustomData customData = object.iterator();
        while (customData.hasNext()) {
            blockPos = (BlockPos)customData.next();
            if (!SelectDrone.pad(serverLevel, blockPos)) continue;
            arrayList2.add(blockPos);
        }
        if (arrayList2.size() != object.size()) {
            if (arrayList2.isEmpty()) {
                itemStack.remove(SelectDrone.gp());
            } else {
                itemStack.set(SelectDrone.gp(), List.copyOf(arrayList2));
            }
        }
        blockPos = (customData = (CustomData)itemStack.get(DataComponents.CUSTOM_DATA)) == null ? new CompoundTag() : customData.copyTag();
        boolean bl = false;
        ArrayList<UUID> arrayList3 = new ArrayList<UUID>(arrayList);
        if (uUID != null && !arrayList3.contains(uUID)) {
            arrayList3.add(uUID);
        }
        for (UUID uUID2 : arrayList3) {
            String string = "air_" + String.valueOf(uUID2);
            DroneFlight droneFlight = droneFlightManager.byId(uUID2);
            if (droneFlight == null || blockPos.contains(string)) continue;
            blockPos.putString(string, droneFlight.kind().getTranslationKey());
            bl = true;
        }
        if (bl) {
            itemStack.set(DataComponents.CUSTOM_DATA, (Object)CustomData.of((CompoundTag)blockPos));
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
                    BlockPos blockPos2 = (BlockPos)itemStack.get(SelectDrone.ld());
                    if (blockPos2 != null) {
                        SelectDrone.addPad(itemStack, blockPos2);
                        itemStack.remove(SelectDrone.ld());
                    }
                    if ((uUID2 = (UUID)itemStack.get(SelectDrone.lf())) != null && !uUID2.equals(uUID)) {
                        SelectDrone.addFlight(itemStack, uUID2);
                    }
                    itemStack.set(SelectDrone.lf(), (Object)uUID);
                    serverPlayer.displayClientMessage((Component)Component.literal((String)"\u0412\u044b\u0431\u0440\u0430\u043d \u0434\u0440\u043e\u043d \u0432 \u043f\u043e\u043b\u0451\u0442\u0435"), true);
                }
            } else if (c == 'P' && SelectDrone.pad(serverLevel, blockPos = new BlockPos(Integer.parseInt((stringArray = string2.split(" "))[0]), Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2])))) {
                BlockPos blockPos3 = (BlockPos)itemStack.get(SelectDrone.ld());
                if (blockPos3 != null && !blockPos3.equals(blockPos)) {
                    SelectDrone.addPad(itemStack, blockPos3);
                }
                SelectDrone.delPad(itemStack, blockPos);
                UUID uUID = (UUID)itemStack.get(SelectDrone.lf());
                if (uUID != null) {
                    if (SelectDrone.aliveF(droneFlightManager, uUID)) {
                        SelectDrone.addFlight(itemStack, uUID);
                    }
                    itemStack.remove(SelectDrone.lf());
                }
                itemStack.set(SelectDrone.ld(), (Object)blockPos);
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
        UUID uUID = (UUID)itemStack.get(SelectDrone.lf());
        BlockPos blockPos = (BlockPos)itemStack.get(SelectDrone.ld());
        if (uUID != null || blockPos == null) {
            ServerPayloadHandler.launch(serverPlayer);
            return;
        }
        Object object = itemStack.get(SelectDrone.gf());
        Object object2 = itemStack.get(SelectDrone.gp());
        itemStack.remove(SelectDrone.gf());
        itemStack.remove(SelectDrone.gp());
        ServerPayloadHandler.launch(serverPlayer);
        UUID uUID2 = (UUID)itemStack.get(SelectDrone.lf());
        if (uUID2 != null) {
            ArrayList<UUID> arrayList = new ArrayList<UUID>(object == null ? List.of() : (List)object);
            if (!arrayList.contains(uUID2)) {
                arrayList.add(uUID2);
            }
            itemStack.set(SelectDrone.gf(), List.copyOf(arrayList));
            if (object2 != null) {
                itemStack.set(SelectDrone.gp(), object2);
            }
        } else {
            if (object != null) {
                itemStack.set(SelectDrone.gf(), object);
            }
            if (object2 != null) {
                itemStack.set(SelectDrone.gp(), object2);
            }
        }
        SelectDrone.prune(serverPlayer, itemStack);
    }
}

