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

