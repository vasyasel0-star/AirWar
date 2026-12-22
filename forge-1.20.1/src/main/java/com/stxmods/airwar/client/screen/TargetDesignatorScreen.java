/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.screen;

import com.rbxlu.airsystem.network.ModNetwork;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class TargetDesignatorScreen extends Screen {
    private static final int PANEL_W = 292;
    private static final int PANEL_H = 204;
    private final InteractionHand hand;
    @Nullable
    private final BlockPos aimedPos;
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    @Nullable
    private Component status;
    private int statusColor = 0xFF39FF88;

    public TargetDesignatorScreen(InteractionHand hand, @Nullable BlockPos aimedPos) {
        super(Component.translatable("screen.airwar.designator"));
        this.hand = hand;
        this.aimedPos = aimedPos;
    }

    private int left() { return (this.width - PANEL_W) / 2; }
    private int top() { return Math.max(4, (this.height - PANEL_H) / 2); }

    private ItemStack stack() {
        return this.minecraft != null && this.minecraft.player != null
                ? this.minecraft.player.getItemInHand(this.hand)
                : ItemStack.EMPTY;
    }

    @Override
    protected void init() {
        int x0 = this.left();
        int y0 = this.top();
        ItemStack st = this.stack();
        ModDataComponents.TargetPoint current = ModDataComponents.get(st, ModDataComponents.TARGET_POINT);
        List<ModDataComponents.TargetPoint> history = ModDataComponents.getOrDefault(st, ModDataComponents.TARGET_HISTORY, List.of());

        // History buttons on the left column
        int maxHistory = Math.min(6, history.size());
        for (int i = 0; i < maxHistory; i++) {
            ModDataComponents.TargetPoint pt = history.get(i);
            String label = String.format("%d, %d, %d", pt.x(), pt.y(), pt.z());
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(label), b -> this.fillCoords(pt.x(), pt.y(), pt.z()))
                    .bounds(x0 + 12, y0 + 48 + i * 22, 128, 19)
                    .build());
        }

        // Editable X, Y, Z boxes on the right column
        int rx = x0 + 152;
        this.xBox = new EditBox(this.font, rx + 18, y0 + 48, 108, 18, Component.literal("X"));
        this.yBox = new EditBox(this.font, rx + 18, y0 + 72, 108, 18, Component.literal("Y"));
        this.zBox = new EditBox(this.font, rx + 18, y0 + 96, 108, 18, Component.literal("Z"));
        this.xBox.setMaxLength(10);
        this.yBox.setMaxLength(10);
        this.zBox.setMaxLength(10);
        if (this.aimedPos != null) {
            this.fillCoords(this.aimedPos.getX(), this.aimedPos.getY(), this.aimedPos.getZ());
        } else if (current != null) {
            this.fillCoords(current.x(), current.y(), current.z());
        } else if (!history.isEmpty()) {
            ModDataComponents.TargetPoint first = history.get(0);
            this.fillCoords(first.x(), first.y(), first.z());
        } else if (this.minecraft != null && this.minecraft.player != null) {
            BlockPos p = this.minecraft.player.blockPosition();
            this.fillCoords(p.getX(), p.getY(), p.getZ());
        }
        this.addRenderableWidget(this.xBox);
        this.addRenderableWidget(this.yBox);
        this.addRenderableWidget(this.zBox);

        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.designator.save"), b -> this.saveOnly())
                .bounds(rx, y0 + 124, 126, 20)
                .build());

        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.designator.launch"), b -> this.saveAndLaunch())
                .bounds(rx, y0 + 148, 126, 24)
                .build());

        this.setInitialFocus(this.xBox);
    }

    private void fillCoords(int x, int y, int z) {
        this.xBox.setValue(Integer.toString(x));
        this.yBox.setValue(Integer.toString(y));
        this.zBox.setValue(Integer.toString(z));
        this.status = null;
    }

    @Nullable
    private BlockPos parseCoords() {
        try {
            int x = Integer.parseInt(this.xBox.getValue().trim());
            int y = Integer.parseInt(this.yBox.getValue().trim());
            int z = Integer.parseInt(this.zBox.getValue().trim());
            return new BlockPos(x, y, z);
        } catch (NumberFormatException e) {
            this.status = Component.translatable("screen.airwar.remote.bad_coords");
            this.statusColor = 0xFFFF5555;
            return null;
        }
    }

    private void saveOnly() {
        BlockPos pos = this.parseCoords();
        if (pos == null) return;
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_TARGET, pos, "TD"));
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_REQUIRE_TARGET, BlockPos.ZERO, "1"));
        this.status = Component.translatable("screen.airwar.designator.saved");
        this.statusColor = 0xFF39FF88;
    }

    private void saveAndLaunch() {
        BlockPos pos = this.parseCoords();
        if (pos == null) return;
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_TARGET, pos, "TD"));
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_REQUIRE_TARGET, BlockPos.ZERO, "1"));
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.LAUNCH, pos, ""));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int x0 = this.left();
        int y0 = this.top();

        // Rugged tactical phone / PDA frame
        g.fill(x0 - 2, y0 - 2, x0 + PANEL_W + 2, y0 + PANEL_H + 2, 0xFF0A0E12);
        g.fill(x0, y0, x0 + PANEL_W, y0 + PANEL_H, 0xFF141B20);
        g.fill(x0 + 6, y0 + 26, x0 + PANEL_W - 6, y0 + PANEL_H - 8, 0xFF09140E);
        // Top header bar
        g.fill(x0, y0, x0 + PANEL_W, y0 + 24, 0xFF1D262D);
        g.drawString(this.font, this.title, x0 + 10, y0 + 8, 0xFF39FF88, false);

        ItemStack st = this.stack();
        BlockPos pad = ModDataComponents.get(st, ModDataComponents.LINKED_DRONE);
        boolean hasFlight = ModDataComponents.get(st, ModDataComponents.LINKED_FLIGHT) != null;
        Component linkComp = hasFlight
                ? Component.translatable("screen.airwar.designator.in_flight")
                : (pad != null
                    ? Component.literal("UAV: " + pad.getX() + " " + pad.getY() + " " + pad.getZ())
                    : Component.translatable("screen.airwar.designator.no_link"));
        int linkColor = (hasFlight || pad != null) ? 0xFF39FF88 : 0xFFFF6666;
        g.drawString(this.font, linkComp, x0 + PANEL_W - this.font.width(linkComp) - 10, y0 + 8, linkColor, false);

        g.drawString(this.font, Component.translatable("screen.airwar.designator.recent"), x0 + 12, y0 + 34, 0xFF8BE8A8, false);
        g.drawString(this.font, Component.translatable("screen.airwar.designator.edit"), x0 + 152, y0 + 34, 0xFF8BE8A8, false);

        if (ModDataComponents.getOrDefault(st, ModDataComponents.TARGET_HISTORY, List.of()).isEmpty()) {
            g.drawString(this.font, Component.translatable("screen.airwar.designator.empty"), x0 + 12, y0 + 54, 0xFF557766, false);
        }

        g.drawString(this.font, "X:", x0 + 152, y0 + 53, 0xFFB8FFD0, false);
        g.drawString(this.font, "Y:", x0 + 152, y0 + 77, 0xFFB8FFD0, false);
        g.drawString(this.font, "Z:", x0 + 152, y0 + 101, 0xFFB8FFD0, false);

        if (this.status != null) {
            g.drawString(this.font, this.status, x0 + 152, y0 + 178, this.statusColor, false);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
