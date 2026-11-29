/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  com.rbxlu.airsystem.network.ModNetwork
 *  org.lwjgl.glfw.GLFW
 *  org.lwjgl.glfw.GLFWGamepadState
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.client.AcroSettings;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.FreeLookAssist;
import com.stxmods.airwar.client.FreeLookFix;
import com.stxmods.airwar.client.FreeLookLog;
import com.stxmods.airwar.client.MouseAcro;
import com.stxmods.airwar.client.PadInput;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.stxmods.airwar.util.RC;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import com.rbxlu.airsystem.network.ModNetwork;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

public final class FreeLook {
    public static double mouseSensitivity = 1.0;
    public static double pitchRate = 1.0;
    public static double rollRate = 1.0;
    public static double expo = 0.45;
    public static boolean invertPitch = true;
    public static double cameraTilt = 20.0;
    public static double yawSpeed = 0.4;
    public static double maxRateFraction = 1.5;
    public static double yawSmooth = 0.3;
    public static double cameraSmooth = 0.012;
    public static double precisionScale = 0.35;
    public static double padCurve = 0.7;
    public static double padMaxRate = 300.0;
    private static final long ACTIVE_NS = 700000000L;
    private static final double BACKLOG_DEG = 270.0;
    private static double qw = 1.0;
    private static double qx = 0.0;
    private static double qy = 0.0;
    private static double qz = 0.0;
    private static boolean init = false;
    private static long lastApplyNs = 0L;
    private static long lastFrameNs = 0L;
    private static int activeNetId = -1;
    private static double remRoll = 0.0;
    private static double remPitch = 0.0;
    private static double yawFrac = 0.0;
    private static int yawDir = 0;
    private static double curRate = 24.0;
    private static double curYawRate = 22.0;
    private static double speedPitch = 0.0;
    private static double speedRoll = 0.0;
    private static boolean haveLast = false;
    private static double lastX;
    private static double lastY;
    private static float srvYaw;
    private static float srvPitch;
    private static float srvRoll;
    private static int srvNetId;
    private static long srvNs;
    private static double[] cv;
    private static boolean vInit;
    private static float outYaw;
    private static float outPitch;
    private static float outRoll;
    private static boolean configLoaded;
    private static boolean keyDownLeft;
    private static boolean keyDownRight;
    private static boolean precise;
    private static GLFWGamepadState padState;
    private static boolean padFailed;
    private static int padJid;
    static double padRoll;
    static double padPitch;
    static double padYaw;
    static int padBits;
    static int padMag;
    private static double degCache;
    private static long degCacheNs;
    private static Method degMethod;
    private static boolean degFailed;

    private FreeLook() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static void loadConfig() {
        if (configLoaded) {
            return;
        }
        configLoaded = true;
        try {
            Properties properties;
            block16: {
                Path path = Path.of((String)"config", (String[])new String[]{"airwar_mouseacro_v2.properties"});
                if (!Files.exists(path, new LinkOption[0])) {
                    block14: {
                        try {
                            Properties properties2;
                            block15: {
                                Path path2 = Path.of((String)"config", (String[])new String[]{"airwar_mouseacro.properties"});
                                if (!Files.exists(path2, new LinkOption[0])) break block14;
                                properties2 = new Properties();
                                InputStream inputStream = Files.newInputStream(path2, new OpenOption[0]);
                                try {
                                    properties2.load(inputStream);
                                    if (inputStream == null) break block15;
                                }
                                catch (Throwable throwable) {
                                    RC.log(throwable);
                                    Throwable throwable2 = throwable;
                                    if (inputStream == null) throw throwable2;
                                    try {
                                        inputStream.close();
                                        throw throwable2;
                                    }
                                    catch (Throwable throwable3) {
                                        RC.log(throwable3);
                                        Throwable throwable4 = throwable3;
                                        throwable2.addSuppressed(throwable4);
                                    }
                                    throw throwable2;
                                }
                                inputStream.close();
                            }
                            invertPitch = Boolean.parseBoolean(properties2.getProperty("invertPitch", String.valueOf(invertPitch)).trim());
                            cameraTilt = FreeLook.num(properties2, "cameraTilt", cameraTilt, 0.0, 60.0);
                        }
                        catch (Throwable throwable) {
                            RC.log(throwable);
                            Throwable throwable5 = throwable;
                        }
                    }
                    FreeLook.saveConfig();
                    return;
                }
                properties = new Properties();
                InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);
                try {
                    properties.load(inputStream);
                    if (inputStream == null) break block16;
                }
                catch (Throwable throwable) {
                    RC.log(throwable);
                    Throwable throwable6 = throwable;
                    if (inputStream == null) throw throwable6;
                    try {
                        inputStream.close();
                        throw throwable6;
                    }
                    catch (Throwable throwable7) {
                        RC.log(throwable7);
                        Throwable throwable8 = throwable7;
                        throwable6.addSuppressed(throwable8);
                    }
                    throw throwable6;
                }
                inputStream.close();
            }
            mouseSensitivity = FreeLook.num(properties, "mouseSensitivity", mouseSensitivity, 0.05, 10.0);
            pitchRate = FreeLook.num(properties, "pitchRate", pitchRate, 0.05, 10.0);
            rollRate = FreeLook.num(properties, "rollRate", rollRate, 0.05, 10.0);
            expo = FreeLook.num(properties, "expo", expo, 0.0, 1.0);
            cameraTilt = FreeLook.num(properties, "cameraTilt", cameraTilt, 0.0, 60.0);
            yawSpeed = FreeLook.num(properties, "yawSpeed", yawSpeed, 0.05, 1.0);
            maxRateFraction = FreeLook.num(properties, "maxRateFraction", maxRateFraction, 0.2, 4.0);
            yawSmooth = FreeLook.num(properties, "yawSmooth", yawSmooth, 0.05, 1.0);
            cameraSmooth = FreeLook.num(properties, "cameraSmooth", cameraSmooth, 0.0, 0.2);
            precisionScale = FreeLook.num(properties, "precisionScale", precisionScale, 0.05, 1.0);
            padCurve = FreeLook.num(properties, "padCurve", padCurve, 0.0, 1.0);
            padMaxRate = FreeLook.num(properties, "padMaxRate", padMaxRate, 60.0, 1500.0);
            invertPitch = Boolean.parseBoolean(properties.getProperty("invertPitch", String.valueOf(invertPitch)).trim());
            return;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable9 = throwable;
        }
    }

    private static void saveConfig() {
        try {
            Path path = Path.of((String)"config", (String[])new String[]{"airwar_mouseacro_v2.properties"});
            String string = "# Project AirWar - mouse acro tuning\n# mouse X = roll, mouse Y = pitch (flips), A/D = yaw, Space/Shift = throttle, W = push forward, S = brake\n# mouseSensitivity and yawSpeed are set in the AirWar settings menu now     \n# global multiplier over the vanilla mouse sensitivity slider\nmouseSensitivity=" + FreeLook.round(mouseSensitivity) + "\n# per-axis multipliers\npitchRate=" + pitchRate + "\nrollRate=" + rollRate + "\n# 0 = linear, 1 = very soft centre / aggressive on fast moves\nexpo=" + expo + "\n# true: mouse up = nose down (like a real FPV stick). false: mouse up = nose up\ninvertPitch=" + invertPitch + "\n# top rotation speed, multiplier of the drone's base rate (about 480 deg/s at 1.0). Raise for faster flips\nmaxRateFraction=" + maxRateFraction + "\n# A/D yaw speed, fraction of max yaw rate (0.05..1)\nyawSpeed=" + yawSpeed + "\n# A/D yaw ramp (0.05 very soft .. 1 instant)\nyawSmooth=" + yawSmooth + "\n# camera light smoothing in seconds (0 = off)\ncameraSmooth=" + cameraSmooth + "\n# hold Left Ctrl = precision mode: mouse sensitivity multiplier (for tight gaps)\nprecisionScale=" + precisionScale + "\n# gamepad: left stick = roll, right stick up/down = pitch, L1/R1 = yaw, RT = throttle up, LT = throttle down\n# stick curve 0 linear .. 1 cubic (fine centre) and top rotation speed in deg/s at full stick\npadCurve=" + padCurve + "\npadMaxRate=" + padMaxRate + "\n# camera up-tilt in degrees (0..60)\ncameraTilt=" + cameraTilt + "\n";
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Files.writeString((Path)path, (CharSequence)string, (OpenOption[])new OpenOption[0]);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    private static double round(double d) {
        return (double)Math.round(d * 1000.0) / 1000.0;
    }

    private static double num(Properties properties, String string, double d, double d2, double d3) {
        try {
            double d4 = Double.parseDouble(properties.getProperty(string, String.valueOf(d)).trim());
            return Math.max(d2, Math.min(d3, d4));
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return d;
        }
    }

    static void tick(int n, int n2, double d, double d2) {
        if (JamClient.locked()) {
            return;
        }
        AcroSettings.apply();
        lastApplyNs = System.nanoTime();
        if (n2 != activeNetId) {
            activeNetId = n2;
            init = false;
        }
        yawDir = (n & 0x80) != 0 ? 1 : ((n & 0x40) != 0 ? -1 : 0);
        curRate = d > 0.0 ? d : 24.0;
        curYawRate = d2 > 0.0 ? d2 : 22.0;
    }

    static void send(int n) {
        if (JamClient.locked()) {
            return;
        }
        if (!init || n != activeNetId || n < 0) {
            return;
        }
        double[] dArray = new double[]{qx, qy, qz, qw};
        int n2 = 0;
        for (int i = 1; i < 4; ++i) {
            if (!(Math.abs(dArray[i]) > Math.abs(dArray[n2]))) continue;
            n2 = i;
        }
        double d = dArray[n2] < 0.0 ? -1.0 : 1.0;
        int n3 = n2 << 30;
        int n4 = 20;
        for (int i = 0; i < 4; ++i) {
            if (i == n2) continue;
            double d2 = dArray[i] * d / 0.7071067811865476;
            d2 = Math.max(-1.0, Math.min(1.0, d2));
            int n5 = (int)Math.round((d2 * 0.5 + 0.5) * 1023.0);
            n3 |= n5 << n4;
            n4 -= 10;
        }
        ModNetwork.sendToServer(new DroneInputPayload(n | 0x40000000, n3));
    }

    static void reset() {
        init = false;
        haveLast = false;
        remRoll = 0.0;
        remPitch = 0.0;
        yawFrac = 0.0;
        speedPitch = 0.0;
        speedRoll = 0.0;
        vInit = false;
    }

    public static boolean active() {
        if (JamClient.locked()) {
            return false;
        }
        return MouseAcro.enabled && FlightMode.mode == 1 && System.nanoTime() - lastApplyNs < 700000000L;
    }

    public static float tilt() {
        AcroSettings.apply();
        return MouseAcro.enabled && FlightMode.mode == 1 ? (float)cameraTilt : 0.0f;
    }

    public static void frame() {
        if (JamClient.locked()) {
            return;
        }
        try {
            long l = System.nanoTime();
            double d = lastFrameNs == 0L ? 0.0 : (double)(l - lastFrameNs) / 1.0E9;
            lastFrameNs = l;
            if (d < 0.0) {
                d = 0.0;
            }
            if (d > 0.05) {
                d = 0.05;
            }
            if (!FreeLook.active()) {
                FreeLook.reset();
                return;
            }
            if (!init) {
                FreeLook.tryInit(l);
                return;
            }
            double d2 = 0.0;
            double d3 = 0.0;
            long l2 = GLFW.glfwGetCurrentContext();
            if (l2 != 0L) {
                if (GLFW.glfwGetInputMode((long)l2, (int)208897) == 212995) {
                    double[] dArray = new double[1];
                    double[] dArray2 = new double[1];
                    GLFW.glfwGetCursorPos((long)l2, (double[])dArray, (double[])dArray2);
                    if (haveLast) {
                        d2 = dArray[0] - lastX;
                        d3 = dArray2[0] - lastY;
                        if (Math.abs(d2) >= 800.0 || Math.abs(d3) >= 800.0) {
                            d2 = 0.0;
                            d3 = 0.0;
                        }
                    }
                    lastX = dArray[0];
                    lastY = dArray2[0];
                    haveLast = true;
                } else {
                    haveLast = false;
                }
                FreeLook.hotkeys(l2);
                precise = GLFW.glfwGetKey((long)l2, (int)341) == 1;
            }
            PadInput.poll();
            double d4 = FreeLook.degPerPixel() * mouseSensitivity * (precise ? precisionScale : 1.0);
            double d5 = curRate * 20.0 * maxRateFraction;
            double d6 = FreeLook.shape(d2 * d4 * rollRate, d, d5, true);
            double d7 = FreeLook.shape(d3 * d4 * pitchRate * (invertPitch ? -1.0 : 1.0), d, d5, false);
            FreeLookAssist.advance(d6, d7, d, d5);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            FreeLookLog.report(throwable2);
            FreeLook.reset();
        }
    }

    static int padBits() {
        return padBits;
    }

    static int padMag() {
        return padMag;
    }

    static boolean precise() {
        return precise;
    }

    private static double stick(float f) {
        double d = Math.abs(f);
        if (d < 0.08) {
            return 0.0;
        }
        d = Math.min(1.0, (d - 0.08) / 0.92);
        double d2 = (1.0 - padCurve) * d + padCurve * d * d * d;
        return f < 0.0f ? -d2 : d2;
    }

    private static void pollPad() {
        padRoll = 0.0;
        padPitch = 0.0;
        padYaw = 0.0;
        padBits = 0;
        if (padFailed) {
            return;
        }
        try {
            if (padState == null) {
                padState = GLFWGamepadState.calloc();
            }
            if (padJid < 0 || !GLFW.glfwJoystickIsGamepad((int)padJid)) {
                padJid = -1;
                for (int i = 0; i < 16; ++i) {
                    if (!GLFW.glfwJoystickIsGamepad((int)i)) continue;
                    padJid = i;
                    break;
                }
                if (padJid < 0) {
                    return;
                }
            }
            if (!GLFW.glfwGetGamepadState((int)padJid, (GLFWGamepadState)padState)) {
                return;
            }
            padYaw = (padState.buttons(5) == 1 ? 1.0 : 0.0) - (padState.buttons(4) == 1 ? 1.0 : 0.0);
            padRoll = FreeLook.stickS(padState.axes(0));
            padPitch = FreeLook.stickS(padState.axes(3));
            double d = FreeLook.trig();
            if (Math.abs(d) > 0.05) {
                padBits |= d > 0.0 ? 16 : 32;
                padMag = (int)Math.max(1L, Math.round(Math.abs(d) * 15.0));
            }
            if (padState.axes(5) > 0.0f) {
                padBits |= 0;
            }
            if (padState.axes(4) > 0.0f) {
                padBits |= 0;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            padFailed = true;
        }
    }

    private static void tryInit(long l) {
        if (srvNetId == activeNetId && l - srvNs < 1000000000L) {
            double[] dArray = FreeLook.fromEuler(srvYaw, srvPitch, srvRoll);
            qw = dArray[0];
            qx = dArray[1];
            qy = dArray[2];
            qz = dArray[3];
            init = true;
            haveLast = false;
            remRoll = 0.0;
            remPitch = 0.0;
            yawFrac = 0.0;
            vInit = false;
            FreeLook.toOut(0.0);
        }
    }

    private static void hotkeys(long l) {
    }

    private static double yawTau() {
        double d = Math.min(yawSmooth, 0.999);
        if (d >= 0.99) {
            return 0.001;
        }
        return -0.05 / Math.log(1.0 - d);
    }

    static void advance(double d, double d2, double d3, double d4) {
        double d5 = d4 * d3;
        remRoll = FreeLook.clamp(remRoll + d, 270.0);
        remPitch = FreeLook.clamp(remPitch + d2, 270.0);
        double d6 = FreeLook.clamp(remRoll, d5);
        double d7 = FreeLook.clamp(remPitch, d5);
        remRoll -= d6;
        remPitch -= d7;
        remRoll = FreeLook.clamp(remRoll, 6.0);
        remPitch = FreeLook.clamp(remPitch, 6.0);
        d6 += padRoll * padMaxRate * d3;
        d7 += padPitch * (invertPitch ? -1.0 : 1.0) * padMaxRate * d3;
        double d8 = Math.max(-1.0, Math.min(1.0, (double)yawDir + padYaw)) * yawSpeed;
        yawFrac += (d8 - yawFrac) * (1.0 - Math.exp(-d3 / FreeLook.yawTau()));
        if (yawDir == 0 && Math.abs(yawFrac) < 0.005) {
            yawFrac = 0.0;
        }
        double d9 = yawFrac * curYawRate * 20.0 * d3;
        FreeLook.rotate(1, Math.toRadians(-d9));
        FreeLook.rotate(0, Math.toRadians(d7));
        FreeLook.rotate(2, Math.toRadians(d6));
        FreeLook.normalize();
        FreeLook.toOut(d3);
    }

    private static double clamp(double d, double d2) {
        return Math.max(-d2, Math.min(d2, d));
    }

    private static double shape(double d, double d2, double d3, boolean bl) {
        double d4 = Math.max(d2, 0.004);
        double d5 = 1.0 - Math.exp(-d4 / 0.05);
        double d6 = Math.abs(d) / d4;
        double d7 = bl ? speedRoll : speedPitch;
        d7 += (d6 - d7) * d5;
        if (bl) {
            speedRoll = d7;
        } else {
            speedPitch = d7;
        }
        double d8 = Math.min(2.0, d7 / Math.max(d3, 1.0));
        return d * (1.0 - expo + expo * d8 * d8);
    }

    public static float yaw(float f, int n) {
        srvYaw = f;
        srvNetId = n;
        srvNs = System.nanoTime();
        return FreeLook.active() && init && n == activeNetId ? outYaw : f;
    }

    public static float pitch(float f, int n) {
        srvPitch = f;
        srvNetId = n;
        srvNs = System.nanoTime();
        return FreeLook.active() && init && n == activeNetId ? outPitch : f;
    }

    public static float roll(float f, int n) {
        srvRoll = f;
        srvNetId = n;
        srvNs = System.nanoTime();
        return FreeLook.active() && init && n == activeNetId ? outRoll : f;
    }

    private static double degPerPixel() {
        long l = System.nanoTime();
        if (l - degCacheNs < 500000000L) {
            return degCache;
        }
        degCacheNs = l;
        degCache = FreeLook.degPerPixelSlow();
        return degCache;
    }

    private static double degPerPixelSlow() {
        if (!degFailed) {
            try {
                if (degMethod == null) {
                    degMethod = RC.getDeclaredMethod(FlightMode.class, "degPerPixel", new Class[0]);
                    degMethod.setAccessible(true);
                }
                return ((Number)degMethod.invoke(null, new Object[0])).doubleValue();
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
                degFailed = true;
            }
        }
        return 0.15;
    }

    private static void rotate(int n, double d) {
        double d2 = d * 0.5;
        double d3 = Math.sin(d2);
        double d4 = Math.cos(d2);
        double d5 = n == 0 ? d3 : 0.0;
        double d6 = n == 1 ? d3 : 0.0;
        double d7 = n == 2 ? d3 : 0.0;
        double d8 = qw * d4 - qx * d5 - qy * d6 - qz * d7;
        double d9 = qw * d5 + qx * d4 + qy * d7 - qz * d6;
        double d10 = qw * d6 - qx * d7 + qy * d4 + qz * d5;
        double d11 = qw * d7 + qx * d6 - qy * d5 + qz * d4;
        qw = d8;
        qx = d9;
        qy = d10;
        qz = d11;
    }

    private static void normalize() {
        double d = Math.sqrt(qw * qw + qx * qx + qy * qy + qz * qz);
        if (d < 1.0E-9) {
            qw = 1.0;
            qx = 0.0;
            qy = 0.0;
            qz = 0.0;
            return;
        }
        qw /= d;
        qx /= d;
        qy /= d;
        qz /= d;
    }

    static double[] fromEuler(double d, double d2, double d3) {
        double[] dArray = new double[]{1.0, 0.0, 0.0, 0.0};
        dArray = FreeLook.mul(dArray, FreeLook.axisQ(1, Math.toRadians(-d)));
        dArray = FreeLook.mul(dArray, FreeLook.axisQ(0, Math.toRadians(d2)));
        dArray = FreeLook.mul(dArray, FreeLook.axisQ(2, Math.toRadians(d3)));
        return dArray;
    }

    private static double[] axisQ(int n, double d) {
        double d2 = d * 0.5;
        double d3 = Math.sin(d2);
        return new double[]{Math.cos(d2), n == 0 ? d3 : 0.0, n == 1 ? d3 : 0.0, n == 2 ? d3 : 0.0};
    }

    private static double[] mul(double[] dArray, double[] dArray2) {
        return new double[]{dArray[0] * dArray2[0] - dArray[1] * dArray2[1] - dArray[2] * dArray2[2] - dArray[3] * dArray2[3], dArray[0] * dArray2[1] + dArray[1] * dArray2[0] + dArray[2] * dArray2[3] - dArray[3] * dArray2[2], dArray[0] * dArray2[2] - dArray[1] * dArray2[3] + dArray[2] * dArray2[0] + dArray[3] * dArray2[1], dArray[0] * dArray2[3] + dArray[1] * dArray2[2] - dArray[2] * dArray2[1] + dArray[3] * dArray2[0]};
    }

    private static void toOut(double d) {
        double d2;
        double d3 = d2 = cameraSmooth <= 0.0 || d <= 0.0 ? 1.0 : 1.0 - Math.exp(-d / cameraSmooth);
        if (!vInit) {
            cv = new double[]{qw, qx, qy, qz};
            vInit = true;
        } else {
            double d4 = cv[0] * qw + cv[1] * qx + cv[2] * qy + cv[3] * qz < 0.0 ? -1.0 : 1.0;
            double d5 = cv[0] + (d4 * qw - cv[0]) * d2;
            double d6 = cv[1] + (d4 * qx - cv[1]) * d2;
            double d7 = cv[2] + (d4 * qy - cv[2]) * d2;
            double d8 = cv[3] + (d4 * qz - cv[3]) * d2;
            double d9 = Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7 + d8 * d8);
            cv = d9 < 1.0E-9 ? new double[]{qw, qx, qy, qz} : new double[]{d5 / d9, d6 / d9, d7 / d9, d8 / d9};
        }
        double[] dArray = FreeLookFix.toEuler(cv[0], cv[1], cv[2], cv[3]);
        outYaw = (float)dArray[0];
        outPitch = (float)dArray[1];
        outRoll = (float)dArray[2];
    }

    static {
        srvNetId = -1;
        srvNs = 0L;
        cv = new double[]{1.0, 0.0, 0.0, 0.0};
        vInit = false;
        padJid = -1;
        degCache = 0.15;
        degCacheNs = 0L;
    }

    static double trig() {
        return (padState.axes(5) - padState.axes(4)) / 2.0f;
    }

    static double stickS(float f) {
        return FreeLook.stick(f) * 0.55;
    }
}

