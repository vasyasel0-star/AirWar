/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

public final class RC {
    private static final Object MISS = new Object();
    private static final ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, Object>> C = new ConcurrentHashMap();
    private static final ConcurrentHashMap<String, Boolean> SEEN = new ConcurrentHashMap();

    private static String key(String string, String string2, Class<?>[] classArray) {
        StringBuilder stringBuilder = new StringBuilder(string).append(':').append(string2);
        if (classArray != null) {
            for (Class<?> clazz : classArray) {
                stringBuilder.append(',').append(clazz == null ? "null" : clazz.getName());
            }
        }
        return stringBuilder.toString();
    }

    private static Object look(int n, Class<?> clazz2, String string, Class<?>[] classArray) throws NoSuchMethodException, NoSuchFieldException {
        string = Srg.m(string);
        String string2;
        ConcurrentHashMap concurrentHashMap = C.computeIfAbsent(clazz2, clazz -> new ConcurrentHashMap());
        Object object = concurrentHashMap.get(string2 = RC.key(String.valueOf(n), string, classArray));
        if (object == null) {
            try {
                switch (n) {
                    case 0: {
                        object = clazz2.getMethod(string, classArray);
                        break;
                    }
                    case 1: {
                        object = clazz2.getDeclaredMethod(string, classArray);
                        break;
                    }
                    case 2: {
                        object = clazz2.getField(string);
                        break;
                    }
                    default: {
                        object = clazz2.getDeclaredField(string);
                        break;
                    }
                }
            }
            catch (NoSuchFieldException | NoSuchMethodException | SecurityException exception) {
                object = MISS;
            }
            concurrentHashMap.put(string2, object);
        }
        if (object == MISS) {
            if (n < 2) {
                throw new NoSuchMethodException(clazz2.getName() + "." + string);
            }
            throw new NoSuchFieldException(string);
        }
        return object;
    }

    public static Method getMethod(Class<?> clazz, String string, Class<?>[] classArray) throws NoSuchMethodException {
        try {
            return (Method)RC.look(0, clazz, string, classArray);
        }
        catch (NoSuchFieldException noSuchFieldException) {
            throw new NoSuchMethodException(string);
        }
    }

    public static Method getDeclaredMethod(Class<?> clazz, String string, Class<?>[] classArray) throws NoSuchMethodException {
        try {
            return (Method)RC.look(1, clazz, string, classArray);
        }
        catch (NoSuchFieldException noSuchFieldException) {
            throw new NoSuchMethodException(string);
        }
    }

    public static Field getField(Class<?> clazz, String string) throws NoSuchFieldException {
        try {
            return (Field)RC.look(2, clazz, string, null);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            throw new NoSuchFieldException(string);
        }
    }

    public static Field getDeclaredField(Class<?> clazz, String string) throws NoSuchFieldException {
        try {
            return (Field)RC.look(3, clazz, string, null);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            throw new NoSuchFieldException(string);
        }
    }

    public static void log(Throwable throwable) {
        try {
            StackTraceElement[] stackTraceElementArray = throwable.getStackTrace();
            String string = throwable.getClass().getName() + "@" + (stackTraceElementArray.length > 0 ? stackTraceElementArray[0].toString() : "?");
            if (SEEN.size() < 200 && SEEN.putIfAbsent(string, Boolean.TRUE) == null) {
                System.err.println("[AirSystem] swallowed error (logged once): " + String.valueOf(throwable));
                if (stackTraceElementArray.length > 0) {
                    System.err.println("    at " + String.valueOf(stackTraceElementArray[0]) + (String)(stackTraceElementArray.length > 1 ? "\n    at " + String.valueOf(stackTraceElementArray[1]) : ""));
                }
            }
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
    }
}

