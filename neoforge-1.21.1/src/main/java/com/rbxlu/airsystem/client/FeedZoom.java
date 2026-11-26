/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.client.event.InputEvent$MouseScrollingEvent
 *  net.neoforged.neoforge.client.event.ScreenEvent$MouseScrolled$Pre
 *  net.neoforged.neoforge.client.event.ViewportEvent$ComputeFov
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.FeedCamExt;
import com.rbxlu.airsystem.client.FlightMode;
import com.rbxlu.airsystem.client.FreeLook;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.util.RC;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class FeedZoom {
    private static double zoom = 1.0;

    private FeedZoom() {
    }

    private static boolean active() {
        if (FeedCamExt.zoomActive()) {
            return true;
        }
        try {
            return Minecraft.getInstance().screen instanceof DroneFeedScreen && (FlightMode.cursorHidden || FreeLook.active());
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    private static void scroll(double d) {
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
        FeedZoom.scroll(mouseScrollingEvent.getScrollDeltaY());
        mouseScrollingEvent.setCanceled(true);
    }

    @SubscribeEvent
    public static void onScreenScroll(ScreenEvent.MouseScrolled.Pre pre) {
        if (!FeedZoom.active()) {
            return;
        }
        FeedZoom.scroll(pre.getScrollDeltaY());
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

