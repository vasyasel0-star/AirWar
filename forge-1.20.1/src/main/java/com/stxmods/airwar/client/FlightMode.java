/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 *  org.lwjgl.glfw.GLFW
 */
package com.stxmods.airwar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.client.ArcadeBank;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
import com.stxmods.airwar.client.FeedCamExt;
import com.stxmods.airwar.client.MouseAcro;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;

public final class FlightMode {
    public static int mode = 2;
    public static boolean cursorHidden = false;
   /** True after the player released the cursor by hand; stops the automatic capture. */
   public static boolean userFree;

   static void grab(boolean on) {
      long w = GLFW.glfwGetCurrentContext();
      if (w != 0L && (GLFW.glfwGetInputMode(w, 208897) == 212995) != on) {
         GLFW.glfwSetInputMode(w, 208897, on ? 212995 : 212993);
         haveLast = false;
      }
      cursorHidden = on;
   }
    public static float cameraPitch = 0.0f;
    public static final int INPUT_ANGLE = 256;
    public static final int INPUT_ARCADE = 512;
    public static final int HEAD_FLAG = Integer.MIN_VALUE;
    public static final int YAW_SHIFT = 10;
    public static final int PITCH_SHIFT = 21;
    public static final float PITCH_LIMIT = 85.0f;
    private static final int GLFW_CURSOR = 208897;
    private static final int CURSOR_NORMAL = 212993;
    private static final int CURSOR_DISABLED = 212995;
    private static final long FRESH_NS = 300000000L;
    private static boolean wasAltDown;
    private static boolean haveLast;
    private static double lastX;
    private static double lastY;
    static float headYaw;
    static float headPitch;
    private static boolean headInit;
    private static boolean headActive;
    private static double pendingDx;
    public static int feedNetId;
    private static Method netIdMethod;
    private static long lastApplyNs;
    private static long lastScreenNs;
    private static Method sensMethod;
    private static Method mcGet;
    private static Field optionsField;
    private static Method optGet;
    private static boolean sensFailed;
    private static ResourceLocation texBladeL;
    private static ResourceLocation texBladeR;
    private static ResourceLocation texWarhead;

    private FlightMode() {
    }

    public static boolean next() {
        if (mode == 2) {
            mode = 1;
        }
        if (!MouseAcro.enabled) {
            MouseAcro.enabled = true;
            MouseAcro.reset();
            return false;
        }
        MouseAcro.enabled = false;
        mode = 2;
        return true;
    }

    public static float getCameraPitch(float f) {
        return mode == 2 ? 0.0f : f;
    }

    public static String angleKey() {
        return mode == 2 ? "screen.airwar.feed.mode_arcade" : "screen.airwar.feed.mode_acro";
    }

    private static boolean fresh() {
        long l = System.nanoTime();
        return headInit && headActive && mode == 2 && l - lastApplyNs < 300000000L && l - lastScreenNs < 300000000L;
    }

    private static float wrap360(float f) {
        return (f %= 360.0f) < 0.0f ? f + 360.0f : f;
    }

    private static double degPerPixel() {
        double d = 0.5;
        if (!sensFailed) {
            Object object;
            try {
                if (sensMethod == null) {
                    Class<?> mcClass = Class.forName("net.minecraft.client.Minecraft");
                    mcGet = RC.getMethod(mcClass, "getInstance", new Class[0]);
                    optionsField = RC.getField(mcClass, "options");
                    sensMethod = RC.getMethod(optionsField.getType(), "sensitivity", new Class[0]);
                    optGet = RC.getMethod(sensMethod.getReturnType(), "get", new Class[0]);
                }
                object = optionsField.get(mcGet.invoke(null, new Object[0]));
                d = ((Number)optGet.invoke(sensMethod.invoke(object, new Object[0]), new Object[0])).doubleValue();
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                object = throwable;
                sensFailed = true;
            }
        }
        double d2 = d * 0.6 + 0.2;
        return d2 * d2 * d2 * 8.0 * 0.15;
    }

    private static void poll(long l) {
        boolean bl;
        if (FeedCamExt.skipPoll(l)) {
            return;
        }
        if (JamClient.locked()) {
            return;
        }
        boolean bl2 = GLFW.glfwGetInputMode((long)l, (int)208897) == 212995;
        boolean bl3 = bl = GLFW.glfwGetKey(l, KeyBinds.get(KeyBinds.CURSOR)) == 1 || KeyBinds.get(KeyBinds.CURSOR) == 342 && GLFW.glfwGetKey(l, 346) == 1;
        if (bl && !wasAltDown) {
            bl2 = !bl2;
            GLFW.glfwSetInputMode((long)l, (int)208897, (int)(bl2 ? 212995 : 212993));
               userFree = !bl2;
            haveLast = false;
        }
        wasAltDown = bl;
        cursorHidden = bl2;
        if (!bl2) {
            haveLast = false;
            return;
        }
        double[] dArray = new double[1];
        double[] dArray2 = new double[1];
        GLFW.glfwGetCursorPos((long)l, (double[])dArray, (double[])dArray2);
        if (haveLast) {
            double d = dArray[0] - lastX;
            double d2 = dArray2[0] - lastY;
            if (Math.abs(d) < 800.0 && Math.abs(d2) < 800.0 && !headActive) {
                pendingDx += d;
                MouseAcro.add(d, d2);
            }
            if (Math.abs(d) < 800.0 && Math.abs(d2) < 800.0 && headActive && mode == 2) {
                double d3 = FlightMode.degPerPixel();
                headYaw = FlightMode.wrap360(headYaw + (float)(d * d3));
                if ((headPitch += (float)(d2 * d3)) > 85.0f) {
                    headPitch = 85.0f;
                }
                if (headPitch < -85.0f) {
                    headPitch = -85.0f;
                }
                cameraPitch = headPitch;
            }
        }
        lastX = dArray[0];
        lastY = dArray2[0];
        haveLast = true;
    }

    public static void screenTick() {
        if (JamClient.locked()) {
            return;
        }
        lastScreenNs = System.nanoTime();
        long l = GLFW.glfwGetCurrentContext();
        if (l != 0L) {
            FlightMode.poll(l);
        }
    }

    private static boolean isQuad(Object object) {
        if (!(object instanceof Enum)) {
            return false;
        }
        String string = CargoStore.alias(((Enum)object).name());
        return string.equals("FPV_SCOUT") || string.equals("FPV_7") || string.equals("FPV_10") || string.equals("STRIZH") || string.equals("QUEEN_HORNET") || string.equals("VAMPIRE");
    }

    public static int apply(int n, float f, float f2, Object object, int n2) {
        long l;
        long l2 = GLFW.glfwGetCurrentContext();
        if (l2 == 0L) {
            return n;
        }
        feedNetId = n2;
        lastScreenNs = l = System.nanoTime();
        if (!FlightMode.isQuad(object)) {
            headActive = false;
            headInit = false;
            FlightMode.poll(l2);
            double d = pendingDx;
            pendingDx = 0.0;
            if (cursorHidden) {
                if (d > 0.3) {
                    n |= 0x88;
                } else if (d < -0.3) {
                    n |= 0x42;
                }
            }
            return n;
        }
        if (!headInit || l - lastApplyNs > 1000000000L) {
            headYaw = FlightMode.wrap360(f);
            cameraPitch = headPitch = Math.max(-85.0f, Math.min(85.0f, f2));
            headInit = true;
            haveLast = false;
        }
        lastApplyNs = l;
        headActive = mode == 2;
        FlightMode.poll(l2);
        pendingDx = 0.0;
        if (mode == 1 && MouseAcro.enabled) {
            n = MouseAcro.apply(n, cursorHidden);
        }
        if (mode != 2) {
            return n;
        }
        n &= 0xFFFFFF3F;
        ArcadeBank.keys(n &= 0x3FF);
        n |= 0x80000300;
        int n3 = Math.round(FlightMode.wrap360(headYaw) / 360.0f * 2048.0f) & 0x7FF;
        int n4 = Math.round((headPitch + 90.0f) / 180.0f * 1023.0f);
        n4 = Math.max(0, Math.min(1023, n4));
        n |= n3 << 10;
        return n |= n4 << 21;
    }

    private static boolean firstPerson() {
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object = RC.getMethod(clazz, "getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object2 = RC.getField(clazz, "options").get(object);
            Object object3 = RC.getMethod(object2.getClass(), "getCameraType", new Class[0]).invoke(object2, new Object[0]);
            return (Boolean)RC.getMethod(object3.getClass(), "isFirstPerson", new Class[0]).invoke(object3, new Object[0]);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return true;
        }
    }

    private static boolean ownFirstPerson(Object object) {
        if (!FlightMode.fresh() || !FlightMode.firstPerson()) {
            return false;
        }
        try {
            if (netIdMethod == null) {
                netIdMethod = RC.getMethod(object.getClass(), "netId", new Class[0]);
            }
            return (Integer)netIdMethod.invoke(object, new Object[0]) == feedNetId;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    public static float rYaw(float f, Object object) {
        return FlightMode.ownFirstPerson(object) ? headYaw : f;
    }

    public static float rPitch(float f, Object object) {
        return FlightMode.ownFirstPerson(object) ? headPitch : f;
    }

    public static float rRoll(float f, Object object) {
        return FlightMode.ownFirstPerson(object) ? 0.0f : f;
    }

    public static boolean keepDrone(boolean bl, Object object) {
        if (mode != mode) {
            return bl;
        }
        if (!bl || !FlightMode.freshAny()) {
            return bl;
        }
        try {
            if (netIdMethod == null) {
                netIdMethod = RC.getMethod(object.getClass(), "netId", new Class[0]);
            }
            return (Integer)netIdMethod.invoke(object, new Object[0]) != feedNetId;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return bl;
        }
    }

    public static void cameraPost(ViewportEvent.ComputeCameraAngles computeCameraAngles) {
        if (!FlightMode.fresh()) {
            return;
        }
        long l = GLFW.glfwGetCurrentContext();
        if (l != 0L) {
            FlightMode.poll(l);
        }
        computeCameraAngles.setYaw(headYaw);
        computeCameraAngles.setPitch(headPitch);
        computeCameraAngles.setRoll(0.0f);
        ArcadeBank.cam(computeCameraAngles);
    }

    public static float hudYaw(float f) {
        return FlightMode.fresh() ? headYaw : f;
    }

    public static boolean swallowClicks() {
        return cursorHidden;
    }

    public static void onClose() {
      userFree = false;
        headInit = false;
        headActive = false;
        haveLast = false;
        wasAltDown = false;
        cursorHidden = false;
        long l = GLFW.glfwGetCurrentContext();
        if (l != 0L && GLFW.glfwGetInputMode((long)l, (int)208897) == 212995) {
            GLFW.glfwSetInputMode((long)l, (int)208897, (int)212993);
        }
    }

    public static void drawOverlay(GuiGraphics guiGraphics, int n, int n2, ClientDroneStore.ClientDrone clientDrone) {
        boolean bl;
        if (JamClient.locked()) {
            return;
        }
        if (mode != mode) {
            return;
        }
        if (clientDrone == null || !FlightMode.blades((Object)clientDrone.kind())) {
            return;
        }
        if (texBladeL == null) {
            texBladeL = new ResourceLocation((String)"airwar", (String)"textures/gui/fpv_blade_left.png");
            texBladeR = new ResourceLocation((String)"airwar", (String)"textures/gui/fpv_blade_right.png");
            texWarhead = new ResourceLocation((String)"airwar", (String)"textures/gui/fpv_warhead.png");
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        double d = (double)System.nanoTime() / 1.0E9;
        int n3 = (int)((float)n * 0.26f);
        int n4 = n3 * 160 / 512;
        int n5 = (int)Math.round(Math.sin(d * 61.0) * 1.5);
        int n6 = (int)Math.round(Math.sin(d * 53.0 + 1.0) * 1.5);
        int n7 = (int)((float)n2 * 0.3f);
        guiGraphics.blit(texBladeL, 0, n7 + n5, n3, n4, 0.0f, (float)((int)(System.nanoTime() / 20000000L) % 12 * 160), 512, 160, 512, 1920);
        guiGraphics.blit(texBladeR, n - n3, n7 + (int)((float)n2 * 0.03f) + n6, n3, n4, 0.0f, (float)(((int)(System.nanoTime() / 20000000L) + 5) % 12 * 160), 512, 160, 512, 1920);
        boolean bl2 = bl = FlightMode.ovl((Object)clientDrone.kind()) && (clientDrone.kind().hasWarhead() || clientDrone.kind().getRole() == DroneKind.Role.STRIKE && ClientTelemetry.isFor(clientDrone.netId()) && ClientTelemetry.munitions() > 0);
        if (bl) {
            int n8 = (int)((float)n2 * 0.206f);
            int n9 = n8 * 620 / 412;
            int n10 = n2 - (int)((float)n9 * 1.0f);
            guiGraphics.blit(texWarhead, (n - n8) / 2, n10, n8, n9, 0.0f, 0.0f, 412, 620, 412, 620);
        }
        RenderSystem.disableBlend();
    }

    static {
        feedNetId = -1;
    }

    private static boolean freshAny() {
        long l = System.nanoTime();
        return l - lastApplyNs < 300000000L && l - lastScreenNs < 300000000L;
    }

    /** Drones that get the spinning-blade overlay in the camera view (FPV, Mavic 3, Queen Hornet, cargo). */
    private static final java.util.Set<String> WITH_BLADES = java.util.Set.of("FPV_7", "FPV_10", "FPV_SCOUT", "VAMPIRE", "QUEEN_HORNET", "CARGO", "BABA_YAGA");

    private static boolean blades(Object object) {
        return object instanceof Enum && WITH_BLADES.contains(((Enum)object).name());
    }

    private static boolean ovl(Object object) {
        String string;
        return object instanceof Enum && ((string = ((Enum)object).name()).equals("FPV_7") || string.equals("FPV_10"));
    }
}

