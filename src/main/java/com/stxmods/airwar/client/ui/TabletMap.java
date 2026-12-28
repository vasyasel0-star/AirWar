package com.stxmods.airwar.client.ui;

import com.stxmods.airwar.client.TabletScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Field-tablet look for the world map: bezel, range rings, heading arrow and a line to the mark. */
public final class TabletMap {
    private static final int SIZE = 192;
    private static final int AMBER = 0xFFFFB640;
    private static final int INK = 0xFFD9E2C5;

    public static void draw(GuiGraphics g, Font font, TabletScreen map, ResourceLocation texture,
                            int scale, int mouseX, int mouseY) {
        int x = map.mapLeft(), y = map.mapTop();
        g.fill(x - 9, y - 30, x + SIZE + 9, y + SIZE + 9, 0xFF2B3024);
        g.fill(x - 7, y - 28, x + SIZE + 7, y + SIZE + 7, 0xFF454C38);
        for (int cx : new int[]{x - 6, x + SIZE + 3}) {
            for (int cy : new int[]{y - 27, y + SIZE + 3}) g.fill(cx, cy, cx + 3, cy + 3, 0xFF15170F);
        }
        g.fill(x - 2, y - 2, x + SIZE + 2, y + SIZE + 2, 0xFF10120C);
        if (texture != null) g.blit(texture, x, y, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
        g.drawString(font, map.getTitle(), x, y - 22, INK, false);
        Component scaleText = Component.translatable("screen.airwar.map.scale", scale);
        g.drawString(font, scaleText, x + SIZE - font.width(scaleText), y - 22, AMBER, false);
        for (int i = 16; i < SIZE; i += 16) {
            g.fill(x + i, y, x + i + 1, y + 4, INK);
            g.fill(x, y + i, x + 4, y + i + 1, INK);
        }
        g.drawCenteredString(font, "N", x + SIZE / 2, y + 6, AMBER);

        g.enableScissor(x, y, x + SIZE, y + SIZE);
        var player = Minecraft.getInstance().player;
        BlockPos mark = map.marker;
        if (player != null) {
            int px = x + SIZE / 2 + (player.getBlockX() - map.centerX) / scale;
            int py = y + SIZE / 2 + (player.getBlockZ() - map.centerZ) / scale;
            ring(g, px, py, 32);
            ring(g, px, py, 64);
            if (mark != null) {
                int mx = x + SIZE / 2 + (mark.getX() - map.centerX) / scale;
                int my = y + SIZE / 2 + (mark.getZ() - map.centerZ) / scale;
                int steps = Math.min(600, Math.max(Math.abs(mx - px), Math.abs(my - py)));
                for (int i = 0; i < steps; i += 5) dot(g, px + (mx - px) * i / steps, py + (my - py) * i / steps, AMBER);
                for (int i = -5; i <= 5; i++) {
                    dot(g, mx + i, my + i, 0xFFFF4030);
                    dot(g, mx + i, my - i, 0xFFFF4030);
                }
            }
            double yaw = Math.toRadians(player.getYRot());
            double fx = -Math.sin(yaw), fy = Math.cos(yaw);
            for (int back = 0; back <= 8; back++) {
                for (int side = -back / 2; side <= back / 2; side++) {
                    int along = 5 - back;
                    dot(g, px + (int) Math.round(fx * along - fy * side), py + (int) Math.round(fy * along + fx * side), 0xFF5CE1FF);
                }
            }
        }
        BlockPos cursor = map.toWorld(mouseX, mouseY);
        if (cursor != null) {
            g.fill(x, mouseY, x + SIZE, mouseY + 1, 0x55FFFFFF);
            g.fill(mouseX, y, mouseX + 1, y + SIZE, 0x55FFFFFF);
        }
        if (map.hasDrone) {
            int ux = x + SIZE / 2 + ((int) map.droneX - map.centerX) / scale;
            int uy = y + SIZE / 2 + ((int) map.droneZ - map.centerZ) / scale;
            g.fill(ux - 3, uy - 3, ux + 4, uy + 4, 0xFF000000);
            g.fill(ux - 2, uy - 2, ux + 3, uy + 3, 0xFF39FF88);
        }
        g.disableScissor();

        int mid = x + SIZE / 2, line = y + SIZE + 34;
        if (cursor != null) g.drawCenteredString(font, cursor.getX() + " " + cursor.getY() + " " + cursor.getZ(), mid, line, INK);
        if (mark != null) {
            String text = mark.getX() + " " + mark.getY() + " " + mark.getZ();
            if (player != null) text += "  (" + (int) Math.sqrt(player.blockPosition().distSqr(mark)) + ")";
            g.drawCenteredString(font, Component.translatable("screen.airwar.map.marked", text), mid, line + 12, AMBER);
        }
        g.drawCenteredString(font, Component.translatable("screen.airwar.map.hint"),
                mid, line + 24, 0xFF888888);
    }

    private static void ring(GuiGraphics g, int cx, int cy, int radius) {
        for (int i = 0; i < radius * 4; i++) {
            double a = Math.PI * 2 * i / (radius * 4);
            dot(g, cx + (int) Math.round(Math.cos(a) * radius), cy + (int) Math.round(Math.sin(a) * radius), 0x66D9E2C5);
        }
    }

    private static void dot(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y, x + 1, y + 1, color);
    }

    private TabletMap() {}
}
