/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.minecraftforge.client.event.ClientTickEvent$Pre
 *  net.minecraftforge.client.event.ScreenEvent$Closing
 *  net.minecraftforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$MouseButtonPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$Render$Post
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.chuika.ChuikaExitPayload;
import com.stxmods.airwar.chuika.ChuikaMod;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.chuika.JamPanel;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ScreenEvent;
import com.rbxlu.airsystem.network.ModNetwork;

@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class ChuikaClient {
    private static Screen bound;
    private static Field manualField;

    private ChuikaClient() {
    }

    private static int argb(int n, int n2) {
        return n << 24 | n2 << 16 | n2 << 8 | n2;
    }

    public static boolean isChuika(Screen screen) {
        if (!(screen instanceof DroneFeedScreen)) {
            return false;
        }
        if (bound == screen) {
            return true;
        }
        long l = ChuikaMod.ARMED_AT;
        if (l != 0L && System.currentTimeMillis() - l < 5000L) {
            bound = screen;
            ChuikaMod.ARMED_AT = 0L;
            return true;
        }
        return false;
    }

    private static boolean cursorHidden;

    /** ALT in the Chuika view: hide / show the mouse cursor. */
    private static void setCursorHidden(boolean hidden) {
        cursorHidden = hidden;
        try {
            org.lwjgl.glfw.GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), org.lwjgl.glfw.GLFW.GLFW_CURSOR, hidden ? org.lwjgl.glfw.GLFW.GLFW_CURSOR_HIDDEN : org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL);
        } catch (Throwable ignored) {
            cursorHidden = false;
        }
    }

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        boolean chuikaKey = isChuika(pre.getScreen());
        JamClient.onKey(pre);
        if (chuikaKey && (pre.getKeyCode() == 342 || pre.getKeyCode() == 346)) {
            setCursorHidden(!cursorHidden);
            pre.setCanceled(true);
            return;
        }
        if ((chuikaKey && pre.getKeyCode() != 256) || Minecraft.getInstance().screen != pre.getScreen()) {
            pre.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouse(ScreenEvent.MouseButtonPressed.Pre pre) {
        boolean chuikaClick = isChuika(pre.getScreen());
        JamClient.onMouse(pre);
        // the screen may have been closed by the Chuika button: cancel the click so it is not passed to a null screen (crash)
        if (chuikaClick || Minecraft.getInstance().screen != pre.getScreen()) {
            pre.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent pre) {
        if (pre.phase != TickEvent.Phase.START) {
            return;
        }
        JamClient.tick();
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null || screen != bound || !(screen instanceof DroneFeedScreen)) {
            return;
        }
        DroneFeedScreen droneFeedScreen = (DroneFeedScreen)screen;
        ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
        if (clientDrone == null) {
            return;
        }
        try {
            if (manualField == null) {
                manualField = RC.getDeclaredField(clientDrone.getClass(), "manual");
                manualField.setAccessible(true);
            }
            manualField.setBoolean(clientDrone, false);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    @SubscribeEvent
    public static void onClosing(ScreenEvent.Closing closing) {
        JamPanel.beforeClosing();
        if (cursorHidden) {
            setCursorHidden(false);
        }
        if (bound != null && closing.getScreen() == bound) {
            bound = null;
            ModNetwork.sendToServer(new ChuikaExitPayload());
        }
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post post) {
        JamClient.onRender(post);
    }
}

