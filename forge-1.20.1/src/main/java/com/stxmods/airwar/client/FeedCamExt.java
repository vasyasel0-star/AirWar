/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.FeedCam;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

public final class FeedCamExt {
    private static Method feedScreen;
    private static Method isFirst;
    private static Method isQuad;
    private static Method mc;
    private static Field back;
    private static Field up;
    private static boolean registered;

    private static void init() throws Exception {
        if (feedScreen != null) {
            return;
        }
        Class<FeedCam> clazz = FeedCam.class;
        feedScreen = RC.getDeclaredMethod(clazz, "feedScreen", new Class[0]);
        feedScreen.setAccessible(true);
        isFirst = RC.getDeclaredMethod(clazz, "isFirst", new Class[0]);
        isFirst.setAccessible(true);
        isQuad = RC.getDeclaredMethod(clazz, "isQuad", new Class[]{Object.class});
        isQuad.setAccessible(true);
        mc = RC.getDeclaredMethod(clazz, "mc", new Class[0]);
        mc.setAccessible(true);
        back = RC.getDeclaredField(clazz, "BACK");
        back.setAccessible(true);
        up = RC.getDeclaredField(clazz, "UP");
        up.setAccessible(true);
    }

    private static boolean feedOpen() {
        try {
            FeedCamExt.init();
            return feedScreen.invoke(null, new Object[0]) != null;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    public static boolean zoomActive() {
        return FeedCamExt.feedOpen();
    }

    public static boolean skipPoll(long l) {
        try {
            FeedCamExt.init();
            Object object = feedScreen.invoke(null, new Object[0]);
            if (object == null) {
                return false;
            }
            if (((Boolean)isQuad.invoke(null, object)).booleanValue()) {
                return false;
            }
            FlightMode.cursorHidden = false;
            Class<?> clazz = Class.forName("org.lwjgl.glfw.GLFW");
            int n = (Integer)RC.getMethod(clazz, "glfwGetInputMode", new Class[]{Long.TYPE, Integer.TYPE}).invoke(null, l, 208897);
            if (n == 212995) {
                RC.getMethod(clazz, "glfwSetInputMode", new Class[]{Long.TYPE, Integer.TYPE, Integer.TYPE}).invoke(null, l, 208897, 212993);
            }
            return true;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    public static boolean scrolled(double d) {
        try {
            FeedCamExt.init();
            if (feedScreen.invoke(null, new Object[0]) == null) {
                return false;
            }
            if (((Boolean)isFirst.invoke(null, new Object[0])).booleanValue()) {
                return false;
            }
            double d2 = back.getDouble(null) - d * 1.0;
            d2 = Math.max(2.5, Math.min(30.0, d2));
            back.setDouble(null, d2);
            up.setDouble(null, d2 * 0.375);
            return true;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    private static void register() {
        if (registered) {
            return;
        }
        registered = true;
        try {
            Class<?> clazz = Class.forName("net.minecraftforge.common.MinecraftForge");
            Object object3 = RC.getField(clazz, "EVENT_BUS").get(null);
            Class<?> clazz2 = Class.forName("net.minecraftforge.eventbus.api.EventPriority");
            Object var3_4 = null;
            for (Object obj : clazz2.getEnumConstants()) {
                if (!obj.toString().equals("NORMAL")) continue;
                var3_4 = obj;
            }
            Class<?> clazz3 = Class.forName("net.minecraftforge.client.event.RenderPlayerEvent$Pre");
            Class<Consumer> clazz4 = Consumer.class;
            Object object4 = Proxy.newProxyInstance(clazz4.getClassLoader(), new Class[]{clazz4}, (object, method, objectArray) -> {
                if (method.getName().equals("accept") && FeedCamExt.feedOpen()
                        && objectArray[0] instanceof net.minecraftforge.client.event.RenderPlayerEvent.Pre playerEvent
                        && playerEvent.getEntity() == net.minecraft.client.Minecraft.getInstance().player) {
                    // hide only OUR OWN body while the drone feed is open; other players must stay visible
                    try {
                        RC.getMethod(objectArray[0].getClass(), "setCanceled", new Class[]{Boolean.TYPE}).invoke(objectArray[0], true);
                    }
                    catch (Throwable throwable) {
                        RC.log(throwable);
                        Throwable throwable2 = throwable;
                    }
                }
                return null;
            });
            Method listenerMethod = null;
            for (Method method2 : object3.getClass().getMethods()) {
                if (!method2.getName().equals("addListener") || method2.getParameterCount() != 4) continue;
                listenerMethod = method2;
            }
            if (listenerMethod != null) {
                listenerMethod.invoke(object3, var3_4, Boolean.FALSE, clazz3, object4);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static void pre() {
        FeedCamExt.register();
    }

    public static void post() {
    }

    static {
        registered = false;
    }
}

