/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.FreeLook;
import com.rbxlu.airsystem.util.RC;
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

