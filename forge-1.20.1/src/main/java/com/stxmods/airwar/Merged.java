/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar;

public final class Merged {
    private static boolean done;

    private Merged() {
    }

    public static void init(Object object) {
        if (done) {
            return;
        }
        done = true;
        Merged.start("com.stxmods.airwar.chuika.ChuikaMod", object);
        Merged.start("com.airsbw.AirLockMod", object);
        Merged.start("com.stxmods.airwar.manual.ManualMod", object);
    }

    private static void start(String string, Object object) {
        try {
            Class<?> clazz = Class.forName(string);
            Class<?> clazz2 = Class.forName("net.minecraftforge.eventbus.api.IEventBus");
            clazz.getConstructor(clazz2).newInstance(object);
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] could not start " + string + ": " + String.valueOf(throwable));
        }
    }
}

