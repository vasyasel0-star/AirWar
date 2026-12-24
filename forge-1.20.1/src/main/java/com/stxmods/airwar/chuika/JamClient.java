/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.Window
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$MouseButtonPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$Render$Post
 *  com.rbxlu.airsystem.network.ModNetwork
 *  org.lwjgl.glfw.GLFW
 */
package com.stxmods.airwar.chuika;

import com.mojang.blaze3d.platform.Window;
import com.stxmods.airwar.chuika.ChuikaClient;
import com.stxmods.airwar.chuika.JamFx;
import com.stxmods.airwar.chuika.JamPanel;
import com.stxmods.airwar.chuika.JamState;
import com.stxmods.airwar.chuika.Noise;
import com.stxmods.airwar.chuika.SwitchPayload;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ScreenEvent;
import com.rbxlu.airsystem.network.ModNetwork;
import org.lwjgl.glfw.GLFW;

public final class JamClient {
    public static final float CHUIKA_BASE = 0.3f;
    private static final int BW = 120;
    private static final int BH = 20;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm:ss");
    private static Method clear;
    private static boolean closing;
    private static boolean thermal;
    private static boolean fxOn;
    private static int glowTimer;
    private static boolean tDown;
    private static boolean fxOk;
    private static long lastToggle;
    private static final List<Entity> GLOWED;

    private static boolean eligible(ClientDroneStore.ClientDrone clientDrone) {
        return JamPanel.eligible(clientDrone);
    }

    private static void fx(boolean bl) {
        JamFx.fx(false); // the chain is drawn by FeedWeather, with or without a shader pack
        fxOk = !com.stxmods.airwar.client.FeedWeather.thermalBroken();
    }

    private static void toggle() {
        long l = System.currentTimeMillis();
        if (l - lastToggle < 250L) {
            return;
        }
        lastToggle = l;
        thermal = !thermal;
    }

    private static void unglow() {
        for (Entity entity : GLOWED) {
            try {
                entity.setGlowingTag(false);
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
            }
        }
        GLOWED.clear();
    }

    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        DroneFeedScreen droneFeedScreen;
        block8: {
            block7: {
                JamPanel.onKey(pre);
                Screen screen = pre.getScreen();
                int n = pre.getKeyCode();
                if ((n == 9999 || n == 9999 || n == 9999 || n == 9999) && screen instanceof DroneFeedScreen) {
                    droneFeedScreen = (DroneFeedScreen)screen;
                    if (ChuikaClient.isChuika(screen)) {
                        ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
                        if (clientDrone != null) {
                            ModNetwork.sendToServer(new SwitchPayload(clientDrone.netId(), n == 9999 || n == 9999 ? 1 : -1));
                        }
                        pre.setCanceled(true);
                        return;
                    }
                }
                if (pre.getKeyCode() != 84 || !(screen instanceof DroneFeedScreen)) break block7;
                droneFeedScreen = (DroneFeedScreen)screen;
                if (!ChuikaClient.isChuika(screen)) break block8;
            }
            return;
        }
        if (!JamClient.eligible(droneFeedScreen.drone())) {
            return;
        }
        JamClient.toggle();
        pre.setCanceled(true);
    }

    public static boolean isThermalOn() {
        return fxOn;
    }

    public static void tick() {
        Minecraft var0 = Minecraft.getInstance();
        Screen var1_1 = var0.screen;
        boolean var2_2 = false;
        ClientDroneStore.ClientDrone var3_3 = null;
        if (var1_1 instanceof DroneFeedScreen var4_4 && !ChuikaClient.isChuika(var1_1)) {
            var3_3 = var4_4.drone();
            if (JamClient.eligible(var3_3)) {
                boolean var5_5 = org.lwjgl.glfw.GLFW.glfwGetKey(var0.getWindow().getWindow(), 84) == 1;
                if (var5_5 && !JamClient.tDown) {
                    JamClient.toggle();
                }
                JamClient.tDown = var5_5;
            }
            var2_2 = JamClient.thermal && JamClient.eligible(var3_3);
        } else {
            JamClient.thermal = false;
        }
        if (var2_2 != JamClient.fxOn) {
            JamClient.fx(var2_2);
            JamClient.fxOn = var2_2;
            if (!var2_2) {
                JamClient.unglow();
            }
        }
        if (var2_2 && var0.level != null && var3_3 != null && false && ++JamClient.glowTimer >= 10) {
            JamClient.glowTimer = 0;
            Vec3 var4_pos = var3_3.position();
            for (Entity var6_7 : var0.level.entitiesForRendering()) {
                double var7_8, var9_9, var11_10;
                if (!(var6_7 instanceof LivingEntity) || var6_7 == var0.player || var6_7.getClass().getSimpleName().equals("ArmorStand") || (var7_8 = var6_7.getX() - var4_pos.x) * var7_8 + (var9_9 = var6_7.getY() - var4_pos.y) * var9_9 + (var11_10 = var6_7.getZ() - var4_pos.z) * var11_10 > 90000.0) continue;
                var6_7.setGlowingTag(true);
                if (JamClient.GLOWED.contains(var6_7)) continue;
                JamClient.GLOWED.add(var6_7);
            }
        }
    }

    private JamClient() {
    }

    private static void hideButtons(Screen screen) {
        try {
            if (clear == null) {
                clear = RC.getDeclaredMethod(Screen.class, "clearWidgets", new Class[0]);
                clear.setAccessible(true);
            }
            clear.invoke(screen, new Object[0]);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static boolean locked() {
        Screen screen = Minecraft.getInstance().screen;
        return screen instanceof DroneFeedScreen && ChuikaClient.isChuika(screen);
    }

    private static double[] mouse() {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        return new double[]{minecraft.mouseHandler.xpos() * (double)window.getGuiScaledWidth() / (double)window.getScreenWidth(), minecraft.mouseHandler.ypos() * (double)window.getGuiScaledHeight() / (double)window.getScreenHeight()};
    }

    private static boolean overButton(Screen screen) {
        double[] dArray = JamClient.mouse();
        int n = screen.width / 2 - 60;
        int n2 = screen.height - 38;
        return dArray[0] >= (double)n && dArray[0] <= (double)(n + 120) && dArray[1] >= (double)n2 && dArray[1] <= (double)(n2 + 20);
    }

    public static void onMouse(ScreenEvent.MouseButtonPressed.Pre pre) {
        JamPanel.onMouse(pre);
        Screen screen = pre.getScreen();
        if (!(screen instanceof DroneFeedScreen) || !ChuikaClient.isChuika(screen)) {
            return;
        }
        if (JamClient.overButton(screen)) {
            Minecraft.getInstance().execute(() -> screen.onClose());
        }
    }

    public static void onRender(ScreenEvent.Render.Post post) {
        Object object;
        Screen screen = post.getScreen();
        if (!(screen instanceof DroneFeedScreen)) {
            JamPanel.render(post);
            return;
        }
        DroneFeedScreen droneFeedScreen = (DroneFeedScreen)screen;
        boolean bl = ChuikaClient.isChuika(screen);
        if (!bl) {
            closing = false;
        }
        float f = 0.0f;
        ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
        if (clientDrone != null) {
            f = JamState.level(clientDrone.netId());
        }
        GuiGraphics guiGraphics = post.getGuiGraphics();
        Minecraft minecraft = Minecraft.getInstance();
        if (bl) {
            JamClient.hideButtons(screen);
        }
        if (bl && clientDrone != null && minecraft.player != null) {
            double d;
            Vec3 pos = clientDrone.position();
            double d2 = pos.x - minecraft.player.getX();
            if (d2 * d2 + (d = pos.z - minecraft.player.getZ()) * d > 40000.0) {
                if (!closing) {
                    closing = true;
                    minecraft.execute(() -> minecraft.setScreen(null));
                }
                JamPanel.render(post);
                return;
            }
        }
        if (bl) {
            long l;
            if (f < 0.3f) {
                f = 0.3f;
            }
            if ((l = System.currentTimeMillis() % 5000L) < 1300L) {
                float f2 = 1.0f - (float)Math.abs(l - 650L) / 650.0f;
                f = Math.max(f, 0.3f + 0.6f * f2);
            }
            JamClient.camera(guiGraphics, screen.width, screen.height);
            if (clientDrone != null) {
                Vec3 vec3 = clientDrone.position();
                guiGraphics.drawString(minecraft.font, String.format("X: %.0f   Y: %.0f   Z: %.0f", vec3.x, vec3.y, vec3.z), 52, 42, Theme.map(-1644826));
            }
        }
        if (!bl && JamClient.eligible(clientDrone)) {
            if (thermal && !fxOk) {
                guiGraphics.fill(0, 0, screen.width, screen.height, Theme.map(-1872732064));
            }
            object = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.thermal", new Object[]{net.minecraft.client.resources.language.I18n.get(thermal ? "screen.airwar.chuika.on" : "screen.airwar.chuika.off", new Object[0])});
            guiGraphics.drawString(minecraft.font, (String)object, (screen.width - minecraft.font.width((String)object)) / 2, screen.height - 34, thermal ? -1 : Theme.map(-5592406));
            if (thermal) {
                guiGraphics.drawString(minecraft.font, "THERMAL  WHT", screen.width - 90, 10, -1);
            }
        }
        if (f > 0.01f) {
            Noise.draw(guiGraphics, screen.width, screen.height, f);
        }
        if (bl) {
            JamClient.button(guiGraphics, screen);
        }
        JamPanel.render(post);
    }

    private static void camera(GuiGraphics guiGraphics, int n, int n2) {
        int n3;
        int n4;
        int n5;
        int n6;
        Minecraft minecraft = Minecraft.getInstance();
        for (n6 = 0; n6 < n2; n6 += 3) {
            guiGraphics.fill(0, n6, n, n6 + 1, Theme.map(0x16000000));
        }
        for (n6 = 0; n6 < 12; ++n6) {
            n5 = (int)(84.0 * Math.pow(1.0 - (double)n6 / 12.0, 2.0));
            n4 = n5 << 24;
            n3 = n6 * 3;
            guiGraphics.fill(0, n3, n, n3 + 3, n4);
            guiGraphics.fill(0, n2 - n3 - 3, n, n2 - n3, n4);
            guiGraphics.fill(n3, 0, n3 + 3, n2, n4);
            guiGraphics.fill(n - n3 - 3, 0, n - n3, n2, n4);
        }
        n6 = 16;
        n5 = 28;
        n4 = 2;
        n3 = Theme.map(-855638017);
        guiGraphics.fill(n6, n6, n6 + n5, n6 + n4, n3);
        guiGraphics.fill(n6, n6, n6 + n4, n6 + n5, n3);
        guiGraphics.fill(n - n6 - n5, n6, n - n6, n6 + n4, n3);
        guiGraphics.fill(n - n6 - n4, n6, n - n6, n6 + n5, n3);
        guiGraphics.fill(n6, n2 - n6 - n4, n6 + n5, n2 - n6, n3);
        guiGraphics.fill(n6, n2 - n6 - n5, n6 + n4, n2 - n6, n3);
        guiGraphics.fill(n - n6 - n5, n2 - n6 - n4, n - n6, n2 - n6, n3);
        guiGraphics.fill(n - n6 - n4, n2 - n6 - n5, n - n6, n2 - n6, n3);
        if (System.currentTimeMillis() / 600L % 2L == 0L) {
            guiGraphics.fill(n - 66, 24, n - 58, 32, Theme.map(-2088928));
        }
        guiGraphics.drawString(minecraft.font, "REC", n - 54, 24, Theme.map(-1644826));
        guiGraphics.drawString(minecraft.font, "CAM 01", 52, 30, Theme.map(-4210753));
        guiGraphics.drawString(minecraft.font, LocalDateTime.now().format(FMT), 52, n2 - 40, Theme.map(-1644826));
    }

    private static void button(GuiGraphics guiGraphics, Screen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        int n = screen.width / 2 - 60;
        int n2 = screen.height - 38;
        boolean bl = JamClient.overButton(screen);
        guiGraphics.fill(n - 1, n2 - 1, n + 120 + 1, n2 + 20 + 1, Theme.map(-5592406));
        guiGraphics.fill(n, n2, n + 120, n2 + 20, bl ? Theme.map(-11918814) : Theme.map(-15329770));
        String string = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.tab_pick", new Object[0]);
        guiGraphics.drawString(minecraft.font, string, (screen.width - minecraft.font.width(string)) / 2, n2 - 14, Theme.map(-4210753));
        String string2 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.disconnect", new Object[0]);
        guiGraphics.drawString(minecraft.font, string2, n + (120 - minecraft.font.width(string2)) / 2, n2 + 6, Theme.map(-986896));
    }

    static {
        GLOWED = new ArrayList<Entity>();
    }
}

