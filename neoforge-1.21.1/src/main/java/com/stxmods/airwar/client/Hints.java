package com.stxmods.airwar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Two centred lines of key help: a grey one and one on a dark strip. */
final class Hints {
    static void draw(GuiGraphics g, int y, Component top, Component bottom) {
        Font font = Minecraft.getInstance().font;
        int cx = g.guiWidth() / 2;
        if (top != null) g.drawCenteredString(font, top, cx, y, Theme.tint(0xFFB8BCC2));
        int half = font.width(bottom) / 2 + 5;
        g.fill(cx - half, y + 10, cx + half, y + 22, 0x90000000);
        g.drawCenteredString(font, bottom, cx, y + 12, Theme.tint(0xFFF2F4F6));
    }
}
