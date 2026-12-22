/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.content.item.RemoteControlItem;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Renders the mini-screen status overlay (LINKED -> fade to black, NO SIGNAL + static -> fade out)
 * when holding the Remote Control in first-person view (Forge 1.20.1).
 */
public final class RemoteScreenOverlay implements IGuiOverlay {
    public static final RemoteScreenOverlay INSTANCE = new RemoteScreenOverlay();
    private static final Random RNG = new Random();

    private RemoteScreenOverlay() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenW, int screenH) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (!(mc.player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof RemoteControlItem)
                && !(mc.player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof RemoteControlItem)) {
            return;
        }
        RemoteLinkState.Mode m = RemoteLinkState.mode();
        if (m == RemoteLinkState.Mode.IDLE) {
            return;
        }
        float alpha = RemoteLinkState.fadeAlpha();
        int a = Math.max(0, Math.min(255, (int)(alpha * 255.0f)));
        if (a <= 4) {
            return;
        }

        int w = 132;
        int h = 54;
        int x = (screenW - w) / 2;
        int y = screenH - 118;

        // Bezel & dark screen background
        int borderCol = (a << 24) | (m == RemoteLinkState.Mode.LINKED ? 0x22C55E : 0xEF4444);
        int bgCol = (Math.min(240, a) << 24) | 0x05080B;
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, borderCol);
        g.fill(x, y, x + w, y + h, bgCol);

        if (m == RemoteLinkState.Mode.LINKED) {
            // Signal bars
            int bars = 4;
            for (int i = 0; i < bars; i++) {
                int bh = 4 + i * 3;
                int bx = x + 6 + i * 4;
                int by = y + 16 - bh;
                g.fill(bx, by, bx + 3, y + 16, (a << 24) | 0x38E58C);
            }
            String title = Component.translatable("hud.airwar.remote.linked").getString();
            g.drawCenteredString(mc.font, title, x + w / 2, y + 20, (a << 24) | 0x38E58C);
            if (!RemoteLinkState.label().isEmpty()) {
                g.drawCenteredString(mc.font, RemoteLinkState.label(), x + w / 2, y + 34, (a << 24) | 0xB8F5D4);
            }
            // Subtle fade-to-black curtain at the end
            float p = RemoteLinkState.progress();
            if (p > 0.65f) {
                int darkA = Math.min(240, (int)(((p - 0.65f) / 0.35f) * 240.0f));
                g.fill(x, y, x + w, y + h, (darkA << 24) | 0x000000);
            }
        } else {
            // Static noise / interference on signal loss
            long frame = System.currentTimeMillis() / 35L;
            RNG.setSeed(frame * 31337L);
            for (int i = 0; i < 42; i++) {
                int nx = x + RNG.nextInt(w - 6);
                int ny = y + RNG.nextInt(h - 2);
                int nw = 2 + RNG.nextInt(14);
                int gray = 90 + RNG.nextInt(155);
                int na = Math.min(a, 110 + RNG.nextInt(110));
                g.fill(nx, ny, Math.min(x + w, nx + nw), ny + 1, (na << 24) | (gray << 16) | (gray << 8) | gray);
            }
            // Scanlines
            for (int sy = y; sy < y + h; sy += 3) {
                g.fill(x, sy, x + w, sy + 1, ((a / 4) << 24) | 0x000000);
            }
            // Glitch bar
            int gy = y + (int)((frame * 7L) % (h - 6));
            g.fill(x, gy, x + w, gy + 3, ((a / 3) << 24) | 0xFF3333);
            boolean blink = (System.currentTimeMillis() / 220L) % 2L == 0L;
            if (blink) {
                String msg = Component.translatable("hud.airwar.remote.signal_lost").getString();
                g.drawCenteredString(mc.font, msg, x + w / 2, y + 22, (a << 24) | 0xFF4D4D);
            }
        }
    }
}
