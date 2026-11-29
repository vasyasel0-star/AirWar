/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirWarHub;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Supplier;

public final class ConfigScreenHook {
    private static boolean done;

    private ConfigScreenHook() {
    }

    public static void register(Object object2) {
        if (done || object2 == null) {
            return;
        }
        done = true;
        try {
            Class<?> clazz = Class.forName("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
            Class<?> clazz2 = Class.forName("net.neoforged.neoforge.client.gui.ConfigurationScreen");
            Class<?> clazz3 = Class.forName("net.neoforged.fml.ModContainer");
            Class<?> clazz4 = Class.forName("net.minecraft.client.gui.screens.Screen");
            Constructor<?> constructor = clazz2.getConstructor(clazz3, clazz4);
            Object supplier = Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
                String string = method.getName();
                if (string.equals("createScreen")) {
                    return AirWarHub.create(constructor, objectArray[0], objectArray[1]);
                }
                if (string.equals("hashCode")) {
                    return System.identityHashCode(object);
                }
                if (string.equals("equals")) {
                    return object == objectArray[0];
                }
                if (string.equals("toString")) {
                    return "AirWarConfigScreenFactory";
                }
                return null;
            });
            Method method2 = null;
            for (Method method3 : object2.getClass().getMethods()) {
                if (!method3.getName().equals("registerExtensionPoint") || method3.getParameterCount() != 2) continue;
                method2 = method3;
                break;
            }
            if (method2 == null) {
                throw new NoSuchMethodException("registerExtensionPoint");
            }
            Object supplier2 = Supplier.class.isAssignableFrom(method2.getParameterTypes()[1]) ? (Supplier<Object>)(() -> supplier) : supplier;
            method2.invoke(object2, clazz, supplier2);
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] could not register config screen: " + String.valueOf(throwable));
        }
    }
}

