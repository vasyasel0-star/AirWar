package com.stxmods.airwar.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Random;

/** Original AirWar gray static "signal lost" screen after the controlled drone is destroyed. */
public final class SignalLost {
    private static final long DURATION = 900L;
    private static long start;
    private static boolean pending;
    private static final Random RNG = new Random();

    private SignalLost() {}

    public static void show() { pending = true; }

    public static void cancel() {
        pending = false;
        start = 0L;
    }

    private static int alpha() {
        if (pending) {
            pending = false;
            start = System.currentTimeMillis();
        }
        long left = start + DURATION - System.currentTimeMillis();
        return left <= 0L ? 0 : 255;
    }

    public static void renderHud(GuiGraphics g) {
        int a = alpha();
        if (a < 8) return;
        int w = g.guiWidth(), h = g.guiHeight();
        g.fill(0, 0, w, h, (a << 24) | 0x55585D);
        RNG.setSeed(System.currentTimeMillis() / 50L);
        for (int i = 0; i < 90; i++) {
            int y = RNG.nextInt(Math.max(1, h));
            g.fill(0, y, w, y + 1, ((a / 7) << 24) | (RNG.nextBoolean() ? 0xFFFFFF : 0x000000));
        }
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 500.0F);
        Font font = Minecraft.getInstance().font;
        Component label = Component.translatable("hud.airwar.remote.signal_lost");
        g.fill(w / 2 - font.width(label) - 10, h / 2 - 34, w / 2 + font.width(label) + 10, h / 2 - 12, ((a * 200 / 255) << 24));
        g.pose().translate(w / 2.0F, h / 2.0F - 30.0F, 0.0F);
        g.pose().scale(2.0F, 2.0F, 1.0F);
        g.drawCenteredString(font, label, 0, 0, (a << 24) | 0xFFFFFF);
        g.pose().popPose();
    }
}
