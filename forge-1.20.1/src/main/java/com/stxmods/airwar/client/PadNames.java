/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  org.lwjgl.glfw.GLFW
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class PadNames {
    static final int XBOX = 0;
    static final int PS = 1;
    static final int OTHER = 2;
    static boolean gamepad;
    static boolean present;
    static String name;
    static int type;
    private static long lastScan;

    private PadNames() {
    }

    static void scan() {
        long l = System.nanoTime();
        if (lastScan != 0L && l - lastScan < 400000000L) {
            return;
        }
        lastScan = l;
        try {
            int n;
            gamepad = false;
            present = false;
            String string = null;
            for (n = 0; n < 16; ++n) {
                if (!GLFW.glfwJoystickIsGamepad((int)n)) continue;
                gamepad = true;
                present = true;
                string = GLFW.glfwGetGamepadName((int)n);
                break;
            }
            if (!gamepad) {
                for (n = 0; n < 16; ++n) {
                    if (!GLFW.glfwJoystickPresent((int)n)) continue;
                    present = true;
                    string = GLFW.glfwGetJoystickName((int)n);
                    break;
                }
            }
            name = string == null ? "?" : string;
            type = PadNames.detect(name);
        }
        catch (Throwable throwable) {
            gamepad = false;
            present = false;
            name = "";
            type = 2;
        }
    }

    private static int detect(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        if (string2.contains("xbox") || string2.contains("x-box") || string2.contains("xinput")) {
            return 0;
        }
        if (string2.contains("playstation") || string2.contains("ps3") || string2.contains("ps4") || string2.contains("ps5") || string2.contains("dualshock") || string2.contains("dualsense") || string2.contains("sony") || string2.contains("wireless controller")) {
            return 1;
        }
        return 2;
    }

    static int layout() {
        try {
            return Math.max(0, Math.min(3, AirSystemClientConfig.padLayout()));
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    static int eff() {
        int n = PadNames.layout();
        if (n == 1) {
            return 0;
        }
        if (n == 2) {
            return 1;
        }
        if (n == 3) {
            return 2;
        }
        return type;
    }

    static Component typeLabel() {
        int n = PadNames.eff();
        String string = n == 0 ? "xbox" : (n == 1 ? "ps" : "neutral");
        return Component.translatable((String)("airwar.pad.type." + string + (PadNames.layout() != 0 ? ".manual" : "")));
    }

    static Component status() {
        PadNames.scan();
        if (gamepad) {
            return Component.translatable((String)"airwar.pad.status.ok", (Object[])new Object[]{name, PadNames.typeLabel()});
        }
        if (present) {
            return Component.translatable((String)"airwar.pad.status.unmapped", (Object[])new Object[]{name});
        }
        return Component.translatable((String)"airwar.pad.status.none");
    }

    static Component bind(String string) {
        if (string.equals("NONE")) {
            return Component.translatable((String)"airwar.pad.name.NONE");
        }
        int n = PadNames.eff();
        return Component.translatable((String)("airwar.pad.name." + (n == 1 ? "ps" : (n == 0 ? "xbox" : "neutral")) + "." + string));
    }

    static {
        name = "";
        type = 2;
    }
}

