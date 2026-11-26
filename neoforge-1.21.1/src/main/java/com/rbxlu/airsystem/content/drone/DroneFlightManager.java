/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Position
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraft.world.level.saveddata.SavedData$Factory
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.content.drone;

import com.rbxlu.airsystem.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.content.drone.Munition;
import com.rbxlu.airsystem.network.payload.DroneRemovePayload;
import com.rbxlu.airsystem.network.payload.DroneSyncPayload;
import com.rbxlu.airsystem.network.payload.DroneTelemetryPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ChunkForcing;
import com.rbxlu.airsystem.util.DroneKill;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class DroneFlightManager
extends SavedData {
    private static final String NAME = "airwar_flights";
    private static final double PROJECTILE_WATCH = 160.0;
    private static final int SYNC_INTERVAL = 2;
    private final Map<UUID, DroneFlight> flights = new HashMap<UUID, DroneFlight>();
    private int syncCounter;
    private final List<Munition> munitions = new ArrayList<Munition>();
    private int nextNetId = 1;

    public static SavedData.Factory<DroneFlightManager> factory() {
        return new SavedData.Factory(DroneFlightManager::new, DroneFlightManager::load, null);
    }

    public static DroneFlightManager get(ServerLevel serverLevel) {
        return (DroneFlightManager)serverLevel.getDataStorage().computeIfAbsent(DroneFlightManager.factory(), NAME);
    }

    public Collection<DroneFlight> flights() {
        return this.flights.values();
    }

    @Nullable
    public DroneFlight byId(UUID uUID) {
        return this.flights.get(uUID);
    }

    @Nullable
    public DroneFlight byNetId(int n) {
        for (DroneFlight droneFlight : this.flights.values()) {
            if (droneFlight.netId() != n) continue;
            return droneFlight;
        }
        return null;
    }

    @Nullable
    public DroneFlight nearestAirborne(Vec3 vec3, double d) {
        DroneFlight droneFlight = null;
        double d2 = d * d;
        for (DroneFlight droneFlight2 : this.flights.values()) {
            double d3;
            if (!droneFlight2.state().isAirborne() || !((d3 = droneFlight2.position().distanceToSqr(vec3)) < d2)) continue;
            d2 = d3;
            droneFlight = droneFlight2;
        }
        return droneFlight;
    }

    public static boolean isFriendly(DroneFlight droneFlight, Vec3 vec3, double d) {
        return d > 0.0 && droneFlight.hasHome() && droneFlight.home().distToCenterSqr((Position)vec3) <= d * d;
    }

    public List<DroneFlight> followersOf(DroneFlight droneFlight) {
        ArrayList<DroneFlight> arrayList = new ArrayList<DroneFlight>();
        for (DroneFlight droneFlight2 : this.flights.values()) {
            if (!droneFlight.id().equals(droneFlight2.leader()) || !droneFlight2.isAlive()) continue;
            arrayList.add(droneFlight2);
        }
        return arrayList;
    }

    public List<DroneFlight> inBox(AABB aABB) {
        ArrayList<DroneFlight> arrayList = new ArrayList<DroneFlight>();
        for (DroneFlight droneFlight : this.flights.values()) {
            if (!aABB.intersects(droneFlight.box())) continue;
            arrayList.add(droneFlight);
        }
        return arrayList;
    }

    public DroneFlight launch(ServerLevel serverLevel, DroneKind droneKind, Vec3 vec3, float f, BlockPos blockPos, @Nullable ServerPlayer serverPlayer) {
        return this.launch(serverLevel, droneKind, vec3, f, blockPos, BlockPos.containing((Position)vec3), serverPlayer);
    }

    public DroneFlight launch(ServerLevel serverLevel, DroneKind droneKind, Vec3 vec3, float f, BlockPos blockPos, BlockPos blockPos2, @Nullable ServerPlayer serverPlayer) {
        DroneFlight droneFlight = new DroneFlight(UUID.randomUUID(), this.nextNetId++, droneKind, vec3, f);
        droneFlight.setTarget(blockPos);
        droneFlight.setHome(blockPos2);
        if (serverPlayer != null) {
            droneFlight.setOperator(serverPlayer.getUUID());
        }
        this.flights.put(droneFlight.id(), droneFlight);
        this.setDirty();
        return droneFlight;
    }

    public void tick(ServerLevel serverLevel) {
        Object object;
        if (this.flights.isEmpty() && this.munitions.isEmpty()) {
            return;
        }
        ArrayList<Integer> arrayList = null;
        Iterator<DroneFlight> iterator = this.flights.values().iterator();
        while (iterator.hasNext()) {
            object = iterator.next();
            ChunkForcing.follow(serverLevel, ((DroneFlight)object).id(), ((DroneFlight)object).position().x, ((DroneFlight)object).position().z, ((DroneFlight)object).velocity().x, ((DroneFlight)object).velocity().z);
            this.checkProjectiles(serverLevel, (DroneFlight)object);
            if (!((DroneFlight)object).tick(serverLevel, this)) continue;
            ChunkForcing.release(serverLevel, ((DroneFlight)object).id());
            if (((DroneFlight)object).state() == DroneState.LANDED) {
                this.rebindRemote(serverLevel, (DroneFlight)object);
            }
            if (arrayList == null) {
                arrayList = new ArrayList();
            }
            arrayList.add(((DroneFlight)object).netId());
            iterator.remove();
        }
        object = this.munitions.iterator();
        while (object.hasNext()) {
            Munition munition = (Munition)object.next();
            if (!munition.tick(serverLevel)) continue;
            if (arrayList == null) {
                arrayList = new ArrayList<Integer>();
            }
            arrayList.add(munition.netId());
            object.remove();
        }
        if (arrayList != null) {
            this.broadcast(serverLevel, new DroneRemovePayload(arrayList));
        }
        this.sync(serverLevel);
        this.setDirty();
    }

    private void rebindRemote(ServerLevel serverLevel, DroneFlight droneFlight) {
        if (droneFlight.operator() == null) {
            return;
        }
        ServerPlayer serverPlayer = serverLevel.getServer().getPlayerList().getPlayer(droneFlight.operator());
        if (serverPlayer == null) {
            return;
        }
        BlockPos blockPos = BlockPos.containing((Position)droneFlight.position());
        for (ItemStack itemStack : serverPlayer.getInventory().items) {
            UUID uUID = (UUID)itemStack.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
            if (uUID == null || !uUID.equals(droneFlight.id())) continue;
            itemStack.remove((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
            itemStack.set((DataComponentType)ModDataComponents.LINKED_DRONE.get(), (Object)blockPos);
        }
        serverPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.drone.landed", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.GREEN), true);
    }

    public void addMunition(Munition munition) {
        this.munitions.add(munition);
        this.setDirty();
    }

    public int nextNetId() {
        return this.nextNetId++;
    }

    private void checkProjectiles(ServerLevel serverLevel, DroneFlight droneFlight) {
        DroneKill.scan(serverLevel, droneFlight);
    }

    private void sync(ServerLevel serverLevel) {
        if (serverLevel.players().isEmpty()) {
            return;
        }
        if (++this.syncCounter % 1 != 0) {
            return;
        }
        double d = AirSystemConfig.syncRange();
        double d2 = d * d;
        ArrayList<DroneFlight> arrayList = new ArrayList<DroneFlight>(this.flights.values());
        ArrayList<DroneSyncPayload.Snapshot> arrayList2 = new ArrayList<DroneSyncPayload.Snapshot>(arrayList.size());
        for (DroneFlight iterator : arrayList) {
            arrayList2.add(DroneSyncPayload.Snapshot.of(iterator));
        }
        ArrayList arrayList3 = new ArrayList(this.munitions.size());
        for (Munition munition : this.munitions) {
            arrayList3.add(DroneSyncPayload.MunitionSnapshot.of(munition));
        }
        for (Munition munition : serverLevel.players()) {
            Vec3 vec3 = munition.position();
            UUID uUID = munition.getUUID();
            ArrayList<DroneSyncPayload.Snapshot> arrayList4 = new ArrayList<DroneSyncPayload.Snapshot>(arrayList.size());
            for (int i = 0; i < arrayList.size(); ++i) {
                DroneFlight droneFlight = (DroneFlight)arrayList.get(i);
                boolean bl = uUID.equals(droneFlight.operator());
                if (!bl && !(vec3.distanceToSqr(droneFlight.position()) <= d2)) continue;
                arrayList4.add((DroneSyncPayload.Snapshot)arrayList2.get(i));
            }
            ArrayList<DroneSyncPayload.MunitionSnapshot> arrayList5 = new ArrayList<DroneSyncPayload.MunitionSnapshot>(this.munitions.size());
            for (int i = 0; i < this.munitions.size(); ++i) {
                if (!(vec3.distanceToSqr(this.munitions.get(i).position()) <= d2)) continue;
                arrayList5.add((DroneSyncPayload.MunitionSnapshot)arrayList3.get(i));
            }
            if (!arrayList4.isEmpty() || !arrayList5.isEmpty()) {
                PacketDistributor.sendToPlayer((ServerPlayer)munition, (CustomPacketPayload)new DroneSyncPayload(arrayList4, arrayList5), (CustomPacketPayload[])new CustomPacketPayload[0]);
            }
            this.sendTelemetry((ServerPlayer)munition);
        }
    }

    private void sendTelemetry(ServerPlayer serverPlayer) {
        if (serverPlayer.tickCount % 5 != 0) {
            return;
        }
        for (DroneFlight droneFlight : this.flights.values()) {
            if (droneFlight.operator() == null || !droneFlight.operator().equals(serverPlayer.getUUID())) continue;
            PacketDistributor.sendToPlayer((ServerPlayer)serverPlayer, (CustomPacketPayload)new DroneTelemetryPayload(droneFlight.netId(), droneFlight.target(), droneFlight.fuel(), droneFlight.munitions(), droneFlight.kind().getCoreHits() - droneFlight.coreHits(), this.followersOf(droneFlight).size()), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }

    private void broadcast(ServerLevel serverLevel, DroneRemovePayload droneRemovePayload) {
        for (ServerPlayer serverPlayer : serverLevel.players()) {
            PacketDistributor.sendToPlayer((ServerPlayer)serverPlayer, (CustomPacketPayload)droneRemovePayload, (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }

    public int abortAll(ServerLevel serverLevel) {
        int n = this.flights.size();
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (DroneFlight object : this.flights.values()) {
            ChunkForcing.release(serverLevel, object.id());
            arrayList.add(object.netId());
        }
        this.flights.clear();
        for (Munition munition : this.munitions) {
            arrayList.add(munition.netId());
        }
        this.munitions.clear();
        if (!arrayList.isEmpty()) {
            this.broadcast(serverLevel, new DroneRemovePayload(arrayList));
        }
        this.setDirty();
        return n;
    }

    public void remove(ServerLevel serverLevel, DroneFlight droneFlight) {
        if (this.flights.remove(droneFlight.id()) != null) {
            ChunkForcing.release(serverLevel, droneFlight.id());
            this.broadcast(serverLevel, new DroneRemovePayload(List.of(Integer.valueOf(droneFlight.netId()))));
            this.setDirty();
        }
    }

    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        CargoStore.saveFlights(compoundTag, provider);
        ListTag listTag = new ListTag();
        for (DroneFlight object : this.flights.values()) {
            listTag.add((Object)object.save());
        }
        compoundTag.put("Flights", (Tag)listTag);
        ListTag listTag2 = new ListTag();
        for (Munition munition : this.munitions) {
            listTag2.add((Object)munition.save());
        }
        compoundTag.put("Munitions", (Tag)listTag2);
        compoundTag.putInt("NextNetId", this.nextNetId);
        return compoundTag;
    }

    private static DroneFlightManager load(CompoundTag compoundTag, HolderLookup.Provider provider) {
        CargoStore.loadFlights(compoundTag, provider);
        DroneFlightManager droneFlightManager = new DroneFlightManager();
        droneFlightManager.nextNetId = Math.max(1, compoundTag.getInt("NextNetId"));
        ListTag listTag = compoundTag.getList("Flights", 10);
        for (int i = 0; i < listTag.size(); ++i) {
            DroneFlight droneFlight = DroneFlight.load(listTag.getCompound(i), droneFlightManager.nextNetId++);
            droneFlightManager.flights.put(droneFlight.id(), droneFlight);
        }
        ListTag listTag2 = compoundTag.getList("Munitions", 10);
        for (int i = 0; i < listTag2.size(); ++i) {
            droneFlightManager.munitions.add(Munition.load(listTag2.getCompound(i), droneFlightManager.nextNetId++));
        }
        return droneFlightManager;
    }
}

