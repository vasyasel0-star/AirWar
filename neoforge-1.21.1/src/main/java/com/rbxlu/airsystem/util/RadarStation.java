/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 *  net.neoforged.neoforge.network.PacketDistributor
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.rbxlu.airsystem.util;

import com.rbxlu.airsystem.client.ClientHooks;
import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.rbxlu.airsystem.util.ScreenAlarm;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class RadarStation {
    private static final double SIREN_RANGE = 192.0;
    private static final Map<Object, Boolean> OFF = new WeakHashMap<Object, Boolean>();
    private static final Map<Object, AirRaidSirenBlockEntity> SIREN = new WeakHashMap<Object, AirRaidSirenBlockEntity>();

    private RadarStation() {
    }

    public static boolean isAuto(Object object) {
        return !OFF.containsKey(object);
    }

    private static AirRaidSirenBlockEntity siren(RadarBlockEntity radarBlockEntity, boolean bl) {
        AirRaidSirenBlockEntity airRaidSirenBlockEntity = SIREN.get((Object)radarBlockEntity);
        if (airRaidSirenBlockEntity == null && bl) {
            new AirRaidSirenBlockEntity(radarBlockEntity.getBlockPos(), ScreenAlarm.sirenState()).virtualFlag = true;
            airRaidSirenBlockEntity = new AirRaidSirenBlockEntity(radarBlockEntity.getBlockPos(), ScreenAlarm.sirenState());
            airRaidSirenBlockEntity.setLevel(radarBlockEntity.getLevel());
            SIREN.put((Object)radarBlockEntity, airRaidSirenBlockEntity);
        }
        return airRaidSirenBlockEntity;
    }

    public static void tick(RadarBlockEntity radarBlockEntity) {
        try {
            Level level = radarBlockEntity.getLevel();
            if (level == null || level.isClientSide) {
                return;
            }
            AirRaidSirenBlockEntity airRaidSirenBlockEntity = SIREN.get((Object)radarBlockEntity);
            if (airRaidSirenBlockEntity != null) {
                airRaidSirenBlockEntity.serverTick();
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public static void ownSiren(RadarBlockEntity radarBlockEntity, boolean bl) {
        AirRaidSirenBlockEntity airRaidSirenBlockEntity = RadarStation.siren(radarBlockEntity, bl);
        if (airRaidSirenBlockEntity == null) {
            return;
        }
        if (bl) {
            if (!airRaidSirenBlockEntity.isActive() && !airRaidSirenBlockEntity.isAllClear()) {
                airRaidSirenBlockEntity.sound(true, null);
            }
        } else if (airRaidSirenBlockEntity.isActive()) {
            airRaidSirenBlockEntity.sound(false, null);
        }
    }

    public static void afterSweep(RadarBlockEntity radarBlockEntity) {
        try {
            Level level = radarBlockEntity.getLevel();
            if (level == null || level.isClientSide || OFF.containsKey((Object)radarBlockEntity)) {
                return;
            }
            List<RadarContact> list = radarBlockEntity.contacts();
            if (list == null) {
                return;
            }
            boolean bl = false;
            for (RadarContact object : list) {
                if (false) continue;
                bl = true;
                break;
            }
            if (!bl) {
                return;
            }
            RadarStation.ownSiren(radarBlockEntity, true);
            BlockPos blockPos = radarBlockEntity.getBlockPos();
            for (BlockPos blockPos2 : new ArrayList<BlockPos>(AirRaidSirenBlockEntity.registered(level))) {
                AirRaidSirenBlockEntity airRaidSirenBlockEntity;
                BlockEntity blockEntity;
                double d;
                double d2;
                double d3 = blockPos2.getX() - blockPos.getX();
                if (d3 * d3 + (d2 = (double)(blockPos2.getY() - blockPos.getY())) * d2 + (d = (double)(blockPos2.getZ() - blockPos.getZ())) * d > 36864.0 || !((blockEntity = level.getBlockEntity(blockPos2)) instanceof AirRaidSirenBlockEntity) || (airRaidSirenBlockEntity = (AirRaidSirenBlockEntity)blockEntity).isActive() || airRaidSirenBlockEntity.isAllClear()) continue;
                airRaidSirenBlockEntity.sound(true, null);
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public static InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        try {
            if (level.isClientSide) {
                ClientHooks.openRadarScreen(blockPos);
            }
            return InteractionResult.SUCCESS;
        }
        catch (Throwable throwable) {
            return InteractionResult.PASS;
        }
    }

    public static boolean query(IPayloadContext iPayloadContext, RadarQueryPayload radarQueryPayload) {
        try {
            Player player = iPayloadContext.player();
            if (!(player instanceof ServerPlayer)) {
                return false;
            }
            ServerPlayer serverPlayer = (ServerPlayer)player;
            BlockEntity blockEntity = serverPlayer.level().getBlockEntity(radarQueryPayload.screen());
            if (blockEntity instanceof RadarBlockEntity) {
                RadarBlockEntity radarBlockEntity = (RadarBlockEntity)blockEntity;
                ArrayList arrayList = radarBlockEntity.contacts();
                PacketDistributor.sendToPlayer((ServerPlayer)serverPlayer, (CustomPacketPayload)new RadarContactsPayload(radarQueryPayload.screen(), AirSystemConfig.radarRange(), 1, arrayList == null ? new ArrayList() : arrayList), (CustomPacketPayload[])new CustomPacketPayload[0]);
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return false;
    }

    public static boolean remote(IPayloadContext iPayloadContext, RemoteActionPayload remoteActionPayload) {
        if (ScreenAlarm.remote(iPayloadContext, remoteActionPayload)) {
            return true;
        }
        try {
            int n = remoteActionPayload.action();
            if (n < 100 || n > 102) {
                return false;
            }
            Player player = iPayloadContext.player();
            if (!(player instanceof ServerPlayer)) {
                return true;
            }
            ServerPlayer serverPlayer = (ServerPlayer)player;
            BlockPos blockPos = remoteActionPayload.target();
            Level level = serverPlayer.level();
            double d = (double)blockPos.getX() - serverPlayer.getX();
            double d2 = (double)blockPos.getY() - serverPlayer.getY();
            double d3 = (double)blockPos.getZ() - serverPlayer.getZ();
            if (d * d + d2 * d2 + d3 * d3 > 9216.0) {
                return true;
            }
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (n == 102) {
                if (blockEntity instanceof RadarBlockEntity) {
                    RadarStation.toggle(blockEntity, serverPlayer);
                } else if (blockEntity instanceof RadarScreenBlockEntity) {
                    RadarScreenBlockEntity radarScreenBlockEntity = (RadarScreenBlockEntity)blockEntity;
                    boolean bl = false;
                    for (BlockPos blockPos2 : radarScreenBlockEntity.stations()) {
                        BlockEntity blockEntity2 = level.getBlockEntity(blockPos2);
                        if (!(blockEntity2 instanceof RadarBlockEntity)) continue;
                        RadarStation.toggle(blockEntity2, null);
                        bl = true;
                    }
                    serverPlayer.displayClientMessage((Component)Component.literal((String)(bl ? "\u0421\u0442\u0430\u043d\u0446\u0438\u0438: \u0430\u0432\u0442\u043e\u0442\u0440\u0435\u0432\u043e\u0433\u0430 \u043f\u0435\u0440\u0435\u043a\u043b\u044e\u0447\u0435\u043d\u0430" : "\u041d\u0435\u0442 \u0441\u0432\u044f\u0437\u0430\u043d\u043d\u044b\u0445 \u0441\u0442\u0430\u043d\u0446\u0438\u0439")), true);
                }
                return true;
            }
            int n2 = 0;
            if (blockEntity instanceof RadarBlockEntity) {
                RadarBlockEntity radarBlockEntity = (RadarBlockEntity)blockEntity;
                RadarStation.ownSiren(radarBlockEntity, n == 100);
                ++n2;
            }
            for (BlockPos blockPos3 : new ArrayList<BlockPos>(AirRaidSirenBlockEntity.registered(level))) {
                BlockEntity blockEntity3;
                double d4;
                double d5;
                double d6 = blockPos3.getX() - blockPos.getX();
                if (d6 * d6 + (d5 = (double)(blockPos3.getY() - blockPos.getY())) * d5 + (d4 = (double)(blockPos3.getZ() - blockPos.getZ())) * d4 > 36864.0 || !((blockEntity3 = level.getBlockEntity(blockPos3)) instanceof AirRaidSirenBlockEntity)) continue;
                AirRaidSirenBlockEntity airRaidSirenBlockEntity = (AirRaidSirenBlockEntity)blockEntity3;
                if (n == 100 && !airRaidSirenBlockEntity.isActive()) {
                    airRaidSirenBlockEntity.sound(true, null);
                    ++n2;
                    continue;
                }
                if (n != 101 || !airRaidSirenBlockEntity.isActive()) continue;
                airRaidSirenBlockEntity.sound(false, null);
                ++n2;
            }
            serverPlayer.displayClientMessage((Component)Component.literal((String)((n == 100 ? "\u0422\u0440\u0435\u0432\u043e\u0433\u0430: \u0441\u0438\u0440\u0435\u043d \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u043e " : "\u041e\u0442\u0431\u043e\u0439: \u0441\u0438\u0440\u0435\u043d \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u043e ") + n2)), true);
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
        return true;
    }

    private static void toggle(BlockEntity blockEntity, ServerPlayer serverPlayer) {
        boolean bl;
        if (OFF.containsKey(blockEntity)) {
            OFF.remove(blockEntity);
            bl = false;
        } else {
            OFF.put(blockEntity, Boolean.TRUE);
            bl = true;
        }
        if (serverPlayer != null) {
            serverPlayer.displayClientMessage((Component)Component.literal((String)(bl ? "\u0420\u0430\u0434\u0430\u0440: \u0430\u0432\u0442\u043e\u0442\u0440\u0435\u0432\u043e\u0433\u0430 \u0412\u042b\u041a\u041b" : "\u0420\u0430\u0434\u0430\u0440: \u0430\u0432\u0442\u043e\u0442\u0440\u0435\u0432\u043e\u0433\u0430 \u0412\u041a\u041b")), true);
        }
    }

    public static Button button(int n, BlockPos blockPos, int n2, int n3) {
        try {
            int n4 = 100 + n;
            String string = n == 0 ? "\u0422\u0440\u0435\u0432\u043e\u0433\u0430" : (n == 1 ? "\u041e\u0442\u0431\u043e\u0439" : "\u0410\u0432\u0442\u043e\u0442\u0440\u0435\u0432\u043e\u0433\u0430 \u0432\u043a\u043b/\u0432\u044b\u043a\u043b");
            int n5 = n2 - 168 + 8;
            int n6 = n3 - 66 + n * 21;
            return Button.builder((Component)Component.literal((String)string), button -> PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(n4, blockPos, ""), (CustomPacketPayload[])new CustomPacketPayload[0])).bounds(n5, n6, 152, 19).build();
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}

