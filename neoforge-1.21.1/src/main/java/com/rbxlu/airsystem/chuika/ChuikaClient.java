/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Pre
 *  net.neoforged.neoforge.client.event.ScreenEvent$Closing
 *  net.neoforged.neoforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.neoforged.neoforge.client.event.ScreenEvent$MouseButtonPressed$Pre
 *  net.neoforged.neoforge.client.event.ScreenEvent$Render$Post
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.chuika.ChuikaExitPayload;
import com.rbxlu.airsystem.chuika.ChuikaMod;
import com.rbxlu.airsystem.chuika.JamClient;
import com.rbxlu.airsystem.chuika.JamPanel;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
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

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        JamClient.onKey(pre);
        if (ChuikaClient.isChuika(pre.getScreen()) && pre.getKeyCode() != 256) {
            pre.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouse(ScreenEvent.MouseButtonPressed.Pre pre) {
        JamClient.onMouse(pre);
        if (ChuikaClient.isChuika(pre.getScreen())) {
            pre.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre pre) {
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
        if (bound != null && closing.getScreen() == bound) {
            bound = null;
            PacketDistributor.sendToServer((CustomPacketPayload)new ChuikaExitPayload(), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post post) {
        JamClient.onRender(post);
    }
}

