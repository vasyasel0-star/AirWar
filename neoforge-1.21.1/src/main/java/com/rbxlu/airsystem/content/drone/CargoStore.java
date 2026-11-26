/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.NonNullList
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.Container
 *  net.minecraft.world.ContainerHelper
 *  net.minecraft.world.Containers
 *  net.minecraft.world.MenuProvider
 *  net.minecraft.world.SimpleContainer
 *  net.minecraft.world.SimpleMenuProvider
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.inventory.ChestMenu
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 */
package com.rbxlu.airsystem.content.drone;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public final class CargoStore {
    private static final int SIZE = 27;
    private static final String KEY = "AirwarCargo";
    private static final String FLIGHTS = "AirwarCargoFlights";
    private static final Map<DroneBlockEntity, SimpleContainer> BOXES = new WeakHashMap<DroneBlockEntity, SimpleContainer>();
    private static final Map<UUID, NonNullList<ItemStack>> IN_FLIGHT = new HashMap<UUID, NonNullList<ItemStack>>();
    private static final List<Pend> PENDING = new ArrayList<Pend>();
    private static final List<Recent> RECENT = new ArrayList<Recent>();
    private static final Map<DroneFlight, Boolean> AIRBORNE = new WeakHashMap<DroneFlight, Boolean>();

    private CargoStore() {
    }

    private static void log(String string) {
        System.out.println("AIRWAR-CARGO " + string);
    }

    private static int count(List<ItemStack> list) {
        int n = 0;
        for (ItemStack itemStack : list) {
            if (itemStack.isEmpty()) continue;
            ++n;
        }
        return n;
    }

    private static boolean isCargo(DroneBlockEntity droneBlockEntity) {
        return droneBlockEntity.getKind() == DroneKind.CARGO;
    }

    private static SimpleContainer box(DroneBlockEntity droneBlockEntity) {
        SimpleContainer simpleContainer = BOXES.get((Object)droneBlockEntity);
        if (simpleContainer == null) {
            simpleContainer = new SimpleContainer(27);
            WeakReference<DroneBlockEntity> weakReference = new WeakReference<DroneBlockEntity>(droneBlockEntity);
            simpleContainer.addListener(container -> {
                DroneBlockEntity droneBlockEntity = (DroneBlockEntity)((Object)((Object)weakReference.get()));
                if (droneBlockEntity != null) {
                    droneBlockEntity.setChanged();
                }
            });
            BOXES.put(droneBlockEntity, simpleContainer);
        }
        return simpleContainer;
    }

    private static NonNullList<ItemStack> snapshot(SimpleContainer simpleContainer) {
        NonNullList nonNullList = NonNullList.withSize((int)27, (Object)ItemStack.EMPTY);
        for (int i = 0; i < 27; ++i) {
            nonNullList.set(i, (Object)simpleContainer.getItem(i));
        }
        return nonNullList;
    }

    public static void saveBE(DroneBlockEntity droneBlockEntity, CompoundTag compoundTag, HolderLookup.Provider provider) {
        if (!CargoStore.isCargo(droneBlockEntity)) {
            return;
        }
        CompoundTag compoundTag2 = new CompoundTag();
        ContainerHelper.saveAllItems((CompoundTag)compoundTag2, CargoStore.snapshot(CargoStore.box(droneBlockEntity)), (HolderLookup.Provider)provider);
        compoundTag.put(KEY, (Tag)compoundTag2);
    }

    public static void loadBE(DroneBlockEntity droneBlockEntity, CompoundTag compoundTag, HolderLookup.Provider provider) {
        if (!compoundTag.contains(KEY)) {
            return;
        }
        NonNullList nonNullList = NonNullList.withSize((int)27, (Object)ItemStack.EMPTY);
        ContainerHelper.loadAllItems((CompoundTag)compoundTag.getCompound(KEY), (NonNullList)nonNullList, (HolderLookup.Provider)provider);
        SimpleContainer simpleContainer = CargoStore.box(droneBlockEntity);
        for (int i = 0; i < 27; ++i) {
            simpleContainer.setItem(i, (ItemStack)nonNullList.get(i));
        }
    }

    public static boolean open(Level level, BlockPos blockPos, Player player2) {
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (!(blockEntity instanceof DroneBlockEntity)) {
            return false;
        }
        DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
        if (!CargoStore.isCargo(droneBlockEntity)) {
            return false;
        }
        if (!player2.isShiftKeyDown()) {
            return false;
        }
        if (!level.isClientSide()) {
            player2.openMenu((MenuProvider)new SimpleMenuProvider((n, inventory, player) -> ChestMenu.threeRows((int)n, (Inventory)inventory, (Container)CargoStore.box(droneBlockEntity)), (Component)Component.translatable((String)"container.airwar.cargo_drone")));
        }
        return true;
    }

    public static void dropAt(Level level, BlockPos blockPos) {
        if (level.isClientSide()) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (!(blockEntity instanceof DroneBlockEntity)) {
            return;
        }
        DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
        if (!CargoStore.isCargo(droneBlockEntity)) {
            return;
        }
        SimpleContainer simpleContainer = CargoStore.box(droneBlockEntity);
        for (int i = 0; i < 27; ++i) {
            ItemStack itemStack = simpleContainer.getItem(i);
            if (itemStack.isEmpty()) continue;
            Containers.dropItemStack((Level)level, (double)((double)blockPos.getX() + 0.5), (double)((double)blockPos.getY() + 0.5), (double)((double)blockPos.getZ() + 0.5), (ItemStack)itemStack);
            simpleContainer.setItem(i, ItemStack.EMPTY);
            simpleContainer.setItem(i, ItemStack.EMPTY);
        }
    }

    public static void onRemoved(DroneBlockEntity droneBlockEntity) {
        if (!CargoStore.isCargo(droneBlockEntity)) {
            return;
        }
        Level level = droneBlockEntity.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        SimpleContainer simpleContainer = BOXES.get((Object)droneBlockEntity);
        if (simpleContainer == null) {
            return;
        }
        boolean bl = false;
        for (int i = 0; i < 27; ++i) {
            if (simpleContainer.getItem(i).isEmpty()) continue;
            bl = true;
        }
        if (!bl) {
            return;
        }
        long l = System.currentTimeMillis();
        PENDING.removeIf(pend -> l - pend.t > 5000L);
        BlockPos blockPos = droneBlockEntity.getBlockPos();
        Pend pend2 = new Pend();
        pend2.x = (double)blockPos.getX() + 0.5;
        pend2.y = (double)blockPos.getY() + 0.5;
        pend2.z = (double)blockPos.getZ() + 0.5;
        pend2.t = l;
        pend2.items = CargoStore.snapshot(simpleContainer);
        pend2.owner = droneBlockEntity;
        RECENT.removeIf(recent -> l - recent.t > 5000L);
        Recent recent2 = null;
        double d = 64.0;
        for (Recent recent3 : RECENT) {
            double d2 = recent3.x - pend2.x;
            double d3 = recent3.y - pend2.y;
            double d4 = recent3.z - pend2.z;
            double d5 = d2 * d2 + d3 * d3 + d4 * d4;
            if (!(d5 < d)) continue;
            d = d5;
            recent2 = recent3;
        }
        if (recent2 != null) {
            RECENT.remove(recent2);
            IN_FLIGHT.put(recent2.id, pend2.items);
            CargoStore.log("removal gave cargo to flight items=" + CargoStore.count(pend2.items));
            return;
        }
        CargoStore.log("removal stored PENDING items=" + CargoStore.count(pend2.items));
        PENDING.add(pend2);
    }

    public static void onFlightCreated(DroneFlight droneFlight) {
        double d;
        double d2;
        double d3;
        if (droneFlight.kind() != DroneKind.CARGO) {
            return;
        }
        Vec3 vec3 = droneFlight.position();
        CargoStore.log("flight created id=" + String.valueOf(droneFlight.id()) + " boxes=" + BOXES.size() + " pending=" + PENDING.size());
        double d4 = 4.0;
        DroneBlockEntity droneBlockEntity = null;
        Pend object = null;
        long l = System.currentTimeMillis();
        for (DroneBlockEntity droneBlockEntity2 : new ArrayList<DroneBlockEntity>(BOXES.keySet())) {
            BlockPos blockPos;
            double d5;
            if (!CargoStore.isCargo(droneBlockEntity2) || droneBlockEntity2.isRemoved()) continue;
            boolean bl = false;
            for (Pend pend : PENDING) {
                if (pend.owner != droneBlockEntity2) continue;
                bl = true;
            }
            if (bl || !((d3 = (d5 = (double)(blockPos = droneBlockEntity2.getBlockPos()).getX() + 0.5 - vec3.x) * d5 + (d2 = (double)blockPos.getY() + 0.5 - vec3.y) * d2 + (d = (double)blockPos.getZ() + 0.5 - vec3.z) * d) < d4)) continue;
            d4 = d3;
            droneBlockEntity = droneBlockEntity2;
            object = null;
        }
        double d6 = 64.0;
        for (Pend pend : PENDING) {
            double d7;
            if (l - pend.t > 5000L || !((d3 = (d7 = pend.x - vec3.x) * d7 + (d2 = pend.y - vec3.y) * d2 + (d = pend.z - vec3.z) * d) < d6)) continue;
            d6 = d3;
            object = pend;
        }
        if (object != null) {
            droneBlockEntity = null;
        }
        if (object != null) {
            PENDING.remove(object);
            IN_FLIGHT.put(droneFlight.id(), object.items);
            CargoStore.log("took cargo from PENDING items=" + CargoStore.count(object.items));
            return;
        }
        CargoStore.log("no box near, waiting for removal");
        RECENT.removeIf(recent -> l - recent.t > 5000L);
        Recent recent2 = new Recent();
        recent2.id = droneFlight.id();
        recent2.x = vec3.x;
        recent2.y = vec3.y;
        recent2.z = vec3.z;
        recent2.t = l;
        RECENT.add(recent2);
    }

    public static void onLanded(DroneFlight droneFlight, DroneBlockEntity droneBlockEntity) {
        NonNullList<ItemStack> nonNullList = IN_FLIGHT.remove(droneFlight.id());
        CargoStore.log("landed id=" + String.valueOf(droneFlight.id()) + " list=" + String.valueOf(nonNullList == null ? "null" : Integer.valueOf(CargoStore.count(nonNullList))) + " isCargo=" + CargoStore.isCargo(droneBlockEntity));
        if (nonNullList == null || !CargoStore.isCargo(droneBlockEntity)) {
            return;
        }
        SimpleContainer simpleContainer = CargoStore.box(droneBlockEntity);
        for (int i = 0; i < 27; ++i) {
            simpleContainer.setItem(i, (ItemStack)nonNullList.get(i));
        }
    }

    public static void saveFlights(CompoundTag compoundTag, HolderLookup.Provider provider) {
        ListTag listTag;
        if (IN_FLIGHT.isEmpty()) {
            return;
        }
        ListTag listTag2 = listTag = new ListTag();
        for (Map.Entry<UUID, NonNullList<ItemStack>> entry : IN_FLIGHT.entrySet()) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.putUUID("id", entry.getKey());
            compoundTag2.put("items", (Tag)ContainerHelper.saveAllItems((CompoundTag)new CompoundTag(), entry.getValue(), (HolderLookup.Provider)provider));
            listTag2.add(compoundTag2);
        }
        compoundTag.put(FLIGHTS, (Tag)listTag);
    }

    public static void loadFlights(CompoundTag compoundTag, HolderLookup.Provider provider) {
        if (!compoundTag.contains(FLIGHTS)) {
            return;
        }
        ListTag listTag = compoundTag.getList(FLIGHTS, 10);
        for (int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag2 = listTag.getCompound(i);
            NonNullList nonNullList = NonNullList.withSize((int)27, (Object)ItemStack.EMPTY);
            ContainerHelper.loadAllItems((CompoundTag)compoundTag2.getCompound("items"), (NonNullList)nonNullList, (HolderLookup.Provider)provider);
            IN_FLIGHT.putIfAbsent(compoundTag2.getUUID("id"), (NonNullList<ItemStack>)nonNullList);
        }
    }

    public static boolean autoLand(DroneFlight droneFlight, ServerLevel serverLevel) {
        if (droneFlight.kind() != DroneKind.CARGO || droneFlight.manual() || droneFlight.recovering() || !droneFlight.hasTarget()) {
            return false;
        }
        droneFlight.setHome(droneFlight.target());
        droneFlight.setState(DroneState.LANDING);
        return true;
    }

    public static String alias(String string) {
        return "CARGO".equals(string) ? "FPV_SCOUT" : string;
    }

    public static String feedKey(String string, ClientDroneStore.ClientDrone clientDrone) {
        if (clientDrone != null && clientDrone.kind() == DroneKind.CARGO && clientDrone.state() == DroneState.LANDING) {
            return "screen.airwar.feed.landing";
        }
        return string;
    }

    public static boolean relaxedTouch(DroneFlight droneFlight, ServerLevel serverLevel) {
        try {
            if (droneFlight.kind() != DroneKind.CARGO || !droneFlight.manual()) {
                return false;
            }
            if (droneFlight.throttle() > 0.6f) {
                return false;
            }
            Vec3 vec3 = droneFlight.velocity();
            Vec3 vec32 = droneFlight.position();
            if (vec3 == null || vec32 == null) {
                return false;
            }
            double d = Math.sqrt(vec3.x * vec3.x + vec3.y * vec3.y + vec3.z * vec3.z);
            if (vec3.y < -0.6 || d > 0.9) {
                return false;
            }
            BlockPos blockPos = BlockPos.containing((double)vec32.x, (double)(vec32.y + 0.05), (double)vec32.z);
            if (!serverLevel.getBlockState(blockPos.below()).isSolid()) {
                return false;
            }
            droneFlight.touchDown(serverLevel, blockPos);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static boolean groundCheck(DroneFlight droneFlight, ServerLevel serverLevel) {
        try {
            if (droneFlight.kind() != DroneKind.CARGO || !droneFlight.manual()) {
                return false;
            }
            Vec3 vec3 = droneFlight.velocity();
            Vec3 vec32 = droneFlight.position();
            if (vec3 == null || vec32 == null) {
                return false;
            }
            if (!serverLevel.getBlockState(BlockPos.containing((double)vec32.x, (double)(vec32.y - 1.5), (double)vec32.z)).isSolid()) {
                AIRBORNE.put(droneFlight, Boolean.TRUE);
            }
            if (AIRBORNE.get(droneFlight) == null) {
                return false;
            }
            double d = Math.sqrt(vec3.x * vec3.x + vec3.y * vec3.y + vec3.z * vec3.z);
            if (d > 0.4 || vec3.y > 0.08) {
                return false;
            }
            if (!serverLevel.getBlockState(BlockPos.containing((double)vec32.x, (double)(vec32.y - 0.3), (double)vec32.z)).isSolid()) {
                return false;
            }
            AIRBORNE.remove(droneFlight);
            droneFlight.touchDown(serverLevel, BlockPos.containing((double)vec32.x, (double)(vec32.y + 0.05), (double)vec32.z));
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static final class Pend {
        double x;
        double y;
        double z;
        long t;
        NonNullList<ItemStack> items;
        DroneBlockEntity owner;

        private Pend() {
        }
    }

    private static final class Recent {
        UUID id;
        double x;
        double y;
        double z;
        long t;

        private Recent() {
        }
    }
}

