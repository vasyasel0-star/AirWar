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
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.BuildCreativeModeTabContentsEvent
 *  net.minecraftforge.event.tick.LevelTickEvent$Post
 *  com.rbxlu.airsystem.network.ModNetwork
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  com.stxmods.airwar.network.IPayloadContext
 *  net.minecraftforge.registries.RegisterEvent
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.chuika.ChuikaMod;
import com.stxmods.airwar.chuika.Collide;
import com.stxmods.airwar.chuika.JamData;
import com.stxmods.airwar.chuika.JamOrigin;
import com.stxmods.airwar.chuika.JamPayload;
import com.stxmods.airwar.chuika.JamState;
import com.stxmods.airwar.chuika.JammerBlock;
import com.stxmods.airwar.chuika.SwitchPayload;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import com.rbxlu.airsystem.network.ModNetwork;
import net.minecraftforge.registries.RegisterEvent;

public final class JamMod {
    public static final ResourceLocation ID = new ResourceLocation((String)"airwar", (String)"signal_jammer");
    public static final double FAR = 150.0;
    public static final double STRONG = 100.0;
    public static final double KILL_START = 40.0;
    private static Block block;
    private static Item item;
    private static final Map<UUID, Integer> SENT;
    private static final Set<UUID> ARMED;

    private JamMod() {
    }

    public static void init(IEventBus iEventBus) {
        iEventBus.addListener(JamMod::onRegister);
        iEventBus.addListener(JamMod::onTab);
        MinecraftForge.EVENT_BUS.addListener(JamMod::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(Collide::onTick);
    }

    private static Block theBlock() {
        if (block == null) {
            block = new JammerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0f, 6.0f).sound(SoundType.METAL).noOcclusion());
        }
        return block;
    }

    private static void onRegister(RegisterEvent registerEvent) {
        registerEvent.register(Registries.BLOCK, ID, () -> JamMod.theBlock());
        registerEvent.register(Registries.ITEM, ID, () -> {
            item = new BlockItem(JamMod.theBlock(), new Item.Properties());
            return item;
        });
    }

    public static void onJam(JamPayload jamPayload) {
        if (jamPayload.netId() == -1) {
            if (jamPayload.level() > 0.0f) {
                ChuikaMod.ARMED_AT = System.currentTimeMillis();
            }
        } else {
            JamState.set(jamPayload.netId(), jamPayload.level());
        }
    }

    public static void doSwitch(ServerPlayer serverPlayer, int n, int n2) {
        int n3;
        if (!ChuikaMod.VIEWING.contains(serverPlayer.getUUID())) {
            return;
        }
        ServerLevel serverLevel = serverPlayer.serverLevel();
        ArrayList<DroneFlight> arrayList = new ArrayList<DroneFlight>();
        for (DroneFlight droneFlight3 : DroneFlightManager.get(serverLevel).flights()) {
            if (!droneFlight3.state().isAirborne() || droneFlight3.state().isFinished() || !(JamMod.flat2(droneFlight3, serverPlayer) <= 40000.0)) continue;
            arrayList.add(droneFlight3);
        }
        if (arrayList.size() < 2) {
            return;
        }
        arrayList.sort((droneFlight, droneFlight2) -> Double.compare(JamMod.flat2(droneFlight, serverPlayer), JamMod.flat2(droneFlight2, serverPlayer)));
        int n4 = 0;
        for (n3 = 0; n3 < arrayList.size(); ++n3) {
            if (((DroneFlight)arrayList.get(n3)).netId() != n) continue;
            n4 = n3;
        }
        n3 = arrayList.size();
        DroneFlight droneFlight4 = (DroneFlight)arrayList.get(((n4 + JamOrigin.off(n2)) % n3 + n3) % n3);
        DroneFeedSessions.open(serverPlayer, droneFlight4);
        ChuikaMod.VIEWING.add(serverPlayer.getUUID());
        ARMED.remove(serverPlayer.getUUID());
    }

    private static void onTab(BuildCreativeModeTabContentsEvent buildCreativeModeTabContentsEvent) {
        if (item != null && "airwar".equals(buildCreativeModeTabContentsEvent.getTabKey().location().getNamespace()) && "main_disabled".equals(buildCreativeModeTabContentsEvent.getTabKey().location().getPath())) {
            buildCreativeModeTabContentsEvent.accept((ItemLike)item);
        }
    }

    /** A pad this close to a jammer cannot get a link at all. */
   public static boolean blocksLaunch(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pad) {
      for (Long packed : JamData.get(level).positions) {
         net.minecraft.core.BlockPos jammer = net.minecraft.core.BlockPos.of(packed);
         if (jammer.distSqr(pad) <= KILL_START * KILL_START && (!level.hasChunkAt(jammer) || level.getBlockState(jammer).is(theBlock()))) {
            return true;
         }
      }
      return false;
   }

   public static float levelFor(double d) {
        if (d > 150.0) {
            return 0.0f;
        }
        if (d > 100.0) {
            return (float)(0.1 + 0.55 * (150.0 - d) / 50.0);
        }
        if (d > 40.0) {
            return (float)(0.65 + 0.32 * (100.0 - d) / 60.0);
        }
        return 0.97f;
    }

    private static void onLevelTick(TickEvent.LevelTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        Object object22;
        Level level = post.level;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        long l = serverLevel.getGameTime();
        if (l % 5L != 0L) {
            return;
        }
        for (ServerPlayer player : serverLevel.players()) {
            UUID serializable2 = player.getUUID();
            boolean bl = ChuikaMod.VIEWING.contains(serializable2);
            if (bl) {
                if (!ARMED.add(serializable2)) continue;
                ModNetwork.sendToPlayer(player, new JamPayload(-1, 1.0f));
                continue;
            }
            ARMED.remove(serializable2);
        }
        JamData jamData = JamData.get(serverLevel);
        if (l % 100L == 0L && block != null) {
            for (Long l2 : new ArrayList<Long>(jamData.positions)) {
                BlockPos blockPos = BlockPos.of((long)l2);
                if (!serverLevel.hasChunkAt(blockPos) || serverLevel.getBlockState(blockPos).is(block)) continue;
                jamData.remove(blockPos);
            }
        }
        if (jamData.positions.isEmpty() && SENT.isEmpty()) {
            return;
        }
        DroneFlightManager flightMgr = DroneFlightManager.get(serverLevel);
        HashSet<UUID> hashSet = new HashSet<UUID>();
        for (DroneFlight droneFlight : flightMgr.flights()) {
            hashSet.add(droneFlight.id());
        }
        SENT.keySet().retainAll(hashSet);
        for (DroneFlight droneFlight : new ArrayList<DroneFlight>(flightMgr.flights())) {
            Integer sentVal;
            if (droneFlight.state().isFinished() || !droneFlight.state().isAirborne()) {
                SENT.remove(droneFlight.id());
                continue;
            }
            Vec3 vec3 = droneFlight.position();
            double d = Double.MAX_VALUE;
            for (Long posLong : jamData.positions) {
                double d2;
                double d3;
                BlockPos blockPos = BlockPos.of(posLong);
                double d4 = (double)blockPos.getX() + 0.5 - vec3.x;
                double d5 = Math.sqrt(d4 * d4 + (d3 = (double)blockPos.getY() + 0.5 - vec3.y) * d3 + (d2 = (double)blockPos.getZ() + 0.5 - vec3.z) * d2);
                if (!(d5 < d)) continue;
                d = d5;
            }
            float f = JamMod.levelFor(d);
            sentVal = SENT.get(droneFlight.id());
            if (f > 0.0f) {
                SENT.put(droneFlight.id(), 1);
                if (l % 10L == 0L) {
                    JamMod.send(serverLevel, droneFlight.netId(), f);
                }
            } else if (sentVal != null) {
                SENT.remove(droneFlight.id());
                JamMod.send(serverLevel, droneFlight.netId(), 0.0f);
            }
            if (!(d <= 40.0)) continue;
            JamMod.kill(serverLevel, droneFlight);
        }
    }

    public static double flat2(DroneFlight droneFlight, ServerPlayer serverPlayer) {
        Vec3 vec3 = droneFlight.position();
        Vec3 vec32 = JamOrigin.pos(serverPlayer);
        double d = vec3.x - vec32.x;
        double d2 = vec3.z - vec32.z;
        return d * d + d2 * d2;
    }

    public static boolean cmdBlocked(DroneCommandPayload droneCommandPayload, com.stxmods.airwar.network.IPayloadContext iPayloadContext) {
        return droneCommandPayload.command() != 2 && JamMod.viewOnly(iPayloadContext);
    }

    public static boolean viewOnly(com.stxmods.airwar.network.IPayloadContext iPayloadContext) {
        ServerPlayer serverPlayer;
        Player player = iPayloadContext.player();
        return player instanceof ServerPlayer && ChuikaMod.VIEWING.contains((serverPlayer = (ServerPlayer)player).getUUID());
    }

    private static void kill(ServerLevel serverLevel, DroneFlight droneFlight) {
        droneFlight.failEngine(serverLevel, null);
    }

    private static void send(ServerLevel serverLevel, int n, float f) {
        JamPayload jamPayload = new JamPayload(n, f);
        for (ServerPlayer serverPlayer : serverLevel.players()) {
            ModNetwork.sendToPlayer((ServerPlayer)serverPlayer, jamPayload);
        }
    }

    static {
        SENT = new HashMap<UUID, Integer>();
        ARMED = ConcurrentHashMap.newKeySet();
    }
}

