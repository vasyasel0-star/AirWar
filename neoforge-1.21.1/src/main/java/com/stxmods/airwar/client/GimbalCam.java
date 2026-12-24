/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.chuika.ChuikaClient;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.content.drone.QuadSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;

/** Free-look camera with zoom for long-range UAVs. The drone keeps flying and obeying the keys. */
public final class GimbalCam {
    private static final float YAW_LIMIT = 120.0f;
    private static boolean active;
    private static int netId = -1;
    private static float yawOffset;
    private static float pitch;
    private static boolean haveLast;
    private static double lastX;
    private static double lastY;

    private GimbalCam() {
    }

    public static boolean active() {
        return active && Minecraft.getInstance().screen instanceof DroneFeedScreen;
    }

    /** True if this drone's own model must not be drawn (the camera sits inside it). */
    public static boolean hides(int id) {
        return active() && id == netId;
    }

    public static void toggle(DroneFeedScreen screen, ClientDroneStore.ClientDrone drone) {
        if (active) {
            stop();
            return;
        }
        if (drone == null || drone.kind().getId().startsWith("fpv") || ChuikaClient.isChuika(screen) || JamClient.locked()) {
            return;
        }
        active = true;
        netId = drone.netId();
        yawOffset = 0.0f;
        pitch = 25.0f;
        haveLast = false;
        FlightMode.grab(true);
    }

    public static void stop() {
        if (!active) {
            return;
        }
        active = false;
        netId = -1;
        FlightMode.grab(false);
        FeedZoom.reset();
    }

    public static void tick(DroneFeedScreen screen, ClientDroneStore.ClientDrone drone) {
        if (!active) {
            return;
        }
        if (drone == null || drone.netId() != netId || JamClient.locked()) {
            stop();
        } else if (Minecraft.getInstance().isWindowActive()) {
            FlightMode.grab(true);
        }
    }

    public static void apply(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (!active() || !(mc.screen instanceof DroneFeedScreen screen)) {
            return;
        }
        ClientDroneStore.ClientDrone drone = screen.drone();
        if (drone == null || drone.netId() != netId) {
            return;
        }
        long window = mc.getWindow().getWindow();
        double[] x = new double[1];
        double[] y = new double[1];
        GLFW.glfwGetCursorPos(window, x, y);
        if (haveLast) {
            double dx = x[0] - lastX;
            double dy = y[0] - lastY;
            if (Math.abs(dx) < 800.0 && Math.abs(dy) < 800.0) {
                double sensitivity = mc.options.sensitivity().get() * 0.6 + 0.2;
                double degrees = sensitivity * sensitivity * sensitivity * 8.0 * 0.15 * FeedZoom.zoom();
                yawOffset = Mth.clamp(yawOffset + (float)(dx * degrees), -YAW_LIMIT, YAW_LIMIT);
                pitch = Mth.clamp(pitch + (float)(dy * degrees), -45.0f, 89.0f);
            }
        }
        lastX = x[0];
        lastY = y[0];
        haveLast = true;
        float partial = (float)event.getPartialTick();
        event.setYaw(FeedCamFix.sy(drone, partial) + yawOffset);
        event.setPitch(pitch);
        event.setRoll(0.0f);
        Vec3 pos = drone.lerpPosition(partial);
        FeedCamFix.setCameraPos(event.getCamera(), pos.x, pos.y + 0.6, pos.z);
    }
}
