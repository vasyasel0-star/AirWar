/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.glfw.GLFW
 *  org.lwjgl.glfw.GLFWGamepadState
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.FreeLook;
import com.stxmods.airwar.client.PadAxis;
import com.stxmods.airwar.client.PadButton;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

public final class PadInput {
    private static GLFWGamepadState state;
    private static int jid;
    private static boolean ok;
    private static boolean failed;
    private static long lastNs;

    private PadInput() {
    }

    static boolean refresh() {
        long l = System.nanoTime();
        if (l - lastNs < 2000000L) {
            return ok;
        }
        lastNs = l;
        ok = false;
        if (failed) {
            return false;
        }
        try {
            if (state == null) {
                state = GLFWGamepadState.calloc();
            }
            if (jid < 0 || !GLFW.glfwJoystickIsGamepad((int)jid)) {
                jid = -1;
                for (int i = 0; i < 16; ++i) {
                    if (!GLFW.glfwJoystickIsGamepad((int)i)) continue;
                    jid = i;
                    break;
                }
            }
            if (jid < 0) {
                return false;
            }
            ok = GLFW.glfwGetGamepadState((int)jid, (GLFWGamepadState)state);
        }
        catch (Throwable throwable) {
            failed = true;
            ok = false;
        }
        return ok;
    }

    private static float trig(int n) {
        return (state.axes(n) + 1.0f) * 0.5f;
    }

    static double raw(PadAxis padAxis) {
        switch (padAxis) {
            case LEFT_STICK_X: {
                return state.axes(0);
            }
            case LEFT_STICK_Y: {
                return -state.axes(1);
            }
            case RIGHT_STICK_X: {
                return state.axes(2);
            }
            case RIGHT_STICK_Y: {
                return -state.axes(3);
            }
            case TRIGGERS: {
                return PadInput.trig(5) - PadInput.trig(4);
            }
            case BUMPERS: {
                return (state.buttons(5) == 1 ? 1.0 : 0.0) - (state.buttons(4) == 1 ? 1.0 : 0.0);
            }
            case DPAD_X: {
                return (state.buttons(12) == 1 ? 1.0 : 0.0) - (state.buttons(14) == 1 ? 1.0 : 0.0);
            }
            case DPAD_Y: {
                return (state.buttons(11) == 1 ? 1.0 : 0.0) - (state.buttons(13) == 1 ? 1.0 : 0.0);
            }
        }
        return 0.0;
    }

    static double shape(double d) {
        double d2 = AirSystemClientConfig.padDeadzone();
        double d3 = Math.abs(d);
        if (d3 <= d2) {
            return 0.0;
        }
        double d4 = Math.min(1.0, (d3 - d2) / (1.0 - d2));
        double d5 = AirSystemClientConfig.padCurve();
        d4 = (1.0 - d5) * d4 + d5 * d4 * d4 * d4;
        return d < 0.0 ? -d4 : d4;
    }

    static double axis(PadAxis padAxis) {
        return PadInput.shape(PadInput.raw(padAxis));
    }

    static boolean pressed(PadButton padButton) {
        switch (padButton) {
            case A: {
                return state.buttons(0) == 1;
            }
            case B: {
                return state.buttons(1) == 1;
            }
            case X: {
                return state.buttons(2) == 1;
            }
            case Y: {
                return state.buttons(3) == 1;
            }
            case LB: {
                return state.buttons(4) == 1;
            }
            case RB: {
                return state.buttons(5) == 1;
            }
            case BACK: {
                return state.buttons(6) == 1;
            }
            case START: {
                return state.buttons(7) == 1;
            }
            case LEFT_STICK_CLICK: {
                return state.buttons(9) == 1;
            }
            case RIGHT_STICK_CLICK: {
                return state.buttons(10) == 1;
            }
            case DPAD_UP: {
                return state.buttons(11) == 1;
            }
            case DPAD_RIGHT: {
                return state.buttons(12) == 1;
            }
            case DPAD_DOWN: {
                return state.buttons(13) == 1;
            }
            case DPAD_LEFT: {
                return state.buttons(14) == 1;
            }
            case LT: {
                return PadInput.trig(4) > 0.35f;
            }
            case RT: {
                return PadInput.trig(5) > 0.35f;
            }
        }
        return false;
    }

    static double pitch() {
        double d = PadInput.axis(AirSystemClientConfig.bindPitch());
        return AirSystemClientConfig.padInvertPitch() ? d : -d;
    }

    static void poll() {
        FreeLook.padRoll = 0.0;
        FreeLook.padPitch = 0.0;
        FreeLook.padYaw = 0.0;
        FreeLook.padBits = 0;
        if (!PadInput.refresh()) {
            return;
        }
        double d = AirSystemClientConfig.padSensitivity();
        FreeLook.padRoll = PadInput.axis(AirSystemClientConfig.bindRoll()) * d;
        FreeLook.padPitch = PadInput.pitch() * d;
        FreeLook.padYaw = PadInput.axis(AirSystemClientConfig.bindYaw()) * d;
        double d2 = PadInput.axis(AirSystemClientConfig.bindThrottle());
        int n = 0;
        if (Math.abs(d2) > 0.05) {
            n |= d2 > 0.0 ? 16 : 32;
            FreeLook.padMag = (int)Math.max(1L, Math.round(Math.abs(d2) * 15.0));
        }
        if (PadInput.pressed(AirSystemClientConfig.bindForward())) {
            n |= 1;
        }
        if (PadInput.pressed(AirSystemClientConfig.bindBrake())) {
            n |= 4;
        }
        FreeLook.padBits = n;
    }

    public static boolean keyDown(long l, int n) {
        if (GLFW.glfwGetKey((long)l, (int)n) == 1) {
            return true;
        }
        if (!PadInput.refresh()) {
            return false;
        }
        switch (n) {
            case 87: {
                return PadInput.pressed(AirSystemClientConfig.bindForward());
            }
            case 83: {
                return PadInput.pressed(AirSystemClientConfig.bindBrake());
            }
            case 65: {
                return PadInput.axis(AirSystemClientConfig.bindYaw()) < -0.5;
            }
            case 68: {
                return PadInput.axis(AirSystemClientConfig.bindYaw()) > 0.5;
            }
            case 32: {
                return PadInput.axis(AirSystemClientConfig.bindThrottle()) > 0.4;
            }
            case 340: {
                return PadInput.axis(AirSystemClientConfig.bindThrottle()) < -0.4;
            }
            case 81: {
                return PadInput.pressed(PadButton.LB);
            }
            case 69: {
                return PadInput.pressed(PadButton.RB);
            }
        }
        return false;
    }

    static {
        jid = -1;
    }
}

