/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class JamOrigin {
    public static volatile double cx;
    public static volatile double cz;
    public static volatile boolean has;
    private static Field sessionsF;
    private static Field xF;
    private static Field zF;
    private static boolean tried;

    private JamOrigin() {
    }

    public static void use(Player player) {
        try {
            if (player != null && player.level() != null && player.level().isClientSide()) {
                cx = player.getX();
                cz = player.getZ();
                has = true;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static Vec3 pos(ServerPlayer serverPlayer) {
        try {
            Object object;
            Object object2;
            if (!tried) {
                tried = true;
                Class<?> sessionHolder = Class.forName("com.rbxlu.airsystem.util.DroneFeedSessions");
                sessionsF = RC.getDeclaredField(sessionHolder, "SESSIONS");
                sessionsF.setAccessible(true);
                Class<?> sessionCls = Class.forName("com.rbxlu.airsystem.util.DroneFeedSessions$Session");
                xF = RC.getDeclaredField(sessionCls, "x");
                zF = RC.getDeclaredField(sessionCls, "z");
                xF.setAccessible(true);
                zF.setAccessible(true);
            }
            if (sessionsF != null && (object = ((Map)(object2 = sessionsF.get(null))).get(serverPlayer.getUUID())) != null) {
                return new Vec3(xF.getDouble(object), 0.0, zF.getDouble(object));
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
        return serverPlayer.position();
    }

    public static int off(int n) {
        return n == 2 ? 0 : (n >= 0 ? 1 : -1);
    }
}

