/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.FreeLook;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;

public final class FreeLookLog {
    private static int n;
    private static long lastDump;

    private FreeLookLog() {
    }

    public static void report(Throwable throwable) {
        if (n++ < 5) {
            System.err.println("[AirSystem/FreeLook] exception in frame(): " + String.valueOf(throwable));
            throwable.printStackTrace();
        }
    }

    private static String f(String string) {
        try {
            Field field = RC.getDeclaredField(FreeLook.class, string);
            field.setAccessible(true);
            return String.valueOf(field.get(null));
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return "?";
        }
    }

    public static void tick() {
    }
}

