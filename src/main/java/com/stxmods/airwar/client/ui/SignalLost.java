package com.stxmods.airwar.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Random;

/** Short gray "signal lost" static overlay after the controlled drone crashes or is destroyed. */
public final class SignalLost {
    private static final long DURATION = 1100L;
    private static long start;
    private static boolean pending;
    private static final Random RNG = new Random();

    private SignalLost() {
    }

    public static void show() {
        pending = true;
    }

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
        if (left <= 0L) return 0;
        if (left < 280L) return (int) (255L * left / 280L);
        return 255;
    }

    public static void renderHud(GuiGraphics g) {
        int a = alpha();
        if (a < 8) return;
        int w = g.guiWidth(), h = g.guiHeight();
        g.fill(0, 0, w, h, (a * 210 / 255) << 24 | 0x3D4147);
        RNG.setSeed(System.currentTimeMillis() / 45L);
        for (int i = 0; i < 85; i++) {
            int y = RNG.nextInt(Math.max(1, h));
            int shade = RNG.nextBoolean() ? 0xFFFFFF : 0x090A0C;
            g.fill(0, y, w, y + 1 + RNG.nextInt(2), (a / 6) << 24 | shade);
        }
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 500.0F);
        Font font = Minecraft.getInstance().font;
        Component label = Component.translatable("hud.airwar.remote.signal_lost");
        int tw = font.width(label);
        g.fill(w / 2 - tw - 12, h / 2 - 18, w / 2 + tw + 12, h / 2 + 12, (a * 210 / 255) << 24 | 0x1A0606);
        g.fill(w / 2 - tw - 12, h / 2 - 18, w / 2 + tw + 12, h / 2 - 16, a << 24 | 0xFF4444);
        g.fill(w / 2 - tw - 12, h / 2 + 10, w / 2 + tw + 12, h / 2 + 12, a << 24 | 0xFF4444);
        g.pose().translate(w / 2.0F, h / 2.0F - 10.0F, 0.0F);
        g.pose().scale(1.6F, 1.6F, 1.0F);
        g.drawCenteredString(font, label, 0, 0, a << 24 | 0xFFFFFF);
        g.pose().popPose();
    }
}
