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
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.minecraftforge.client.event.InputEvent$MouseScrollingEvent
 *  net.minecraftforge.client.event.ScreenEvent$MouseScrolled$Pre
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFov
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.FeedCamExt;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.FreeLook;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;

@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class FeedZoom {
    private static double zoom = 1.0;

    private FeedZoom() {
    }

    private static boolean active() {
        if (FeedCamExt.zoomActive()) {
            return true;
        }
        try {
            return Minecraft.getInstance().screen instanceof DroneFeedScreen && (GimbalCam.active() || FlightMode.cursorHidden || FreeLook.active());
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    public static double zoom() {
        return zoom;
    }

    public static void reset() {
        zoom = 1.0;
    }

    private static void scroll(double d) {
        if (GimbalCam.active()) {
            zoom = Math.max(0.06, Math.min(1.0, zoom * Math.pow(0.85, d)));
            return;
        }
        if (FeedCamExt.scrolled(d)) {
            return;
        }
        if (d != 0.0) {
            zoom = Math.max(0.12, Math.min(1.0, zoom * Math.pow(0.88, d)));
        }
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent mouseScrollingEvent) {
        if (!FeedZoom.active()) {
            return;
        }
        FeedZoom.scroll(mouseScrollingEvent.getScrollDelta());
        mouseScrollingEvent.setCanceled(true);
    }

    @SubscribeEvent
    public static void onScreenScroll(ScreenEvent.MouseScrolled.Pre pre) {
        if (!FeedZoom.active()) {
            return;
        }
        FeedZoom.scroll(pre.getScrollDelta());
        pre.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov computeFov) {
        if (!FeedZoom.active()) {
            zoom = 1.0;
            return;
        }
        if (zoom < 1.0) {
            computeFov.setFOV(computeFov.getFOV() * zoom);
        }
    }
}

