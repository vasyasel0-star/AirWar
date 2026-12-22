/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.rbxlu.airsystem.client.screen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.rbxlu.airsystem.network.ModNetwork;

public class RemoteControlScreen
extends Screen {
    private static final int PANEL_WIDTH = 200;
    private static final int PANEL_HEIGHT = 154;
    private final InteractionHand hand;
    private EditBox coordinatesBox;
    private Button startButton;
    private Button modeButton;
    private Button pasteButton;
    private Button saveButton;
    private boolean requireTarget = true;
    @Nullable
    private Component status;
    private int statusColor = -1;

    public RemoteControlScreen(InteractionHand interactionHand) {
        super((Component)Component.translatable((String)"screen.airwar.remote"));
        this.hand = interactionHand;
    }

    private boolean compact() {
        return this.height < 164;
    }

    private int panelW() {
        return 200;
    }

    private int panelH() {
        return this.compact() ? 132 : 154;
    }

    private int ry(int normal, int compactValue) {
        return this.compact() ? compactValue : normal;
    }

    private int left() {
        return (this.width - this.panelW()) / 2;
    }

    private int top() {
        return Math.max(2, (this.height - this.panelH()) / 2);
    }

    protected void init() {
        int n = this.left();
        int n2 = this.top();
        Boolean bl = ModDataComponents.get(this.remoteStack(), ModDataComponents.REQUIRE_TARGET);
        this.requireTarget = bl == null || bl;
        this.modeButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)this.modeLabel(), button -> this.toggleMode()).bounds(n + 10, n2 + this.ry(30, 26), 180, this.ry(18, 16)).build();
        this.addRenderableWidget(this.modeButton);
        this.coordinatesBox = new EditBox(this.font, n + 10, n2 + this.ry(72, 62), 180, this.ry(18, 16), (Component)Component.translatable((String)"screen.airwar.remote.coordinates"));
        this.coordinatesBox.setMaxLength(48);
        this.coordinatesBox.setHint((Component)Component.literal((String)"x y z"));
        ModDataComponents.TargetPoint targetPoint = this.savedTarget();
        if (targetPoint != null) {
            this.coordinatesBox.setValue(targetPoint.toString());
        }
        this.addRenderableWidget(this.coordinatesBox);
        this.pasteButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.remote.paste"), button -> this.pasteFromClipboard()).bounds(n + 10, n2 + this.ry(94, 80), 88, this.ry(18, 16)).build();
        this.addRenderableWidget(this.pasteButton);
        this.saveButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.remote.save"), button -> this.saveTarget()).bounds(n + 102, n2 + this.ry(94, 80), 88, this.ry(18, 16)).build();
        this.addRenderableWidget(this.saveButton);
        this.startButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.remote.start"), button -> this.start()).bounds(n + 10, n2 + this.ry(116, 98), 180, this.ry(22, 18)).build();
        this.addRenderableWidget(this.startButton);
        this.applyMode();
        this.setInitialFocus((GuiEventListener)this.coordinatesBox);
    }

    private Component modeLabel() {
        return Component.translatable((String)(this.requireTarget ? "screen.airwar.remote.mode_target" : "screen.airwar.remote.mode_free"));
    }

    private void toggleMode() {
        this.requireTarget = !this.requireTarget;
        ModNetwork.sendToServer(new RemoteActionPayload(3, BlockPos.ZERO, this.requireTarget ? "1" : "0"));
        this.applyMode();
    }

    private void applyMode() {
        this.modeButton.setMessage(this.modeLabel());
        this.coordinatesBox.setEditable(this.requireTarget);
        this.coordinatesBox.visible = this.requireTarget;
        this.pasteButton.visible = this.requireTarget;
        this.saveButton.visible = this.requireTarget;
        this.status = null;
    }

    private ItemStack remoteStack() {
        return this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getItemInHand(this.hand) : ItemStack.EMPTY;
    }

    @Nullable
    private ModDataComponents.TargetPoint savedTarget() {
        return (ModDataComponents.TargetPoint)com.rbxlu.airsystem.registry.ModDataComponents.get(this.remoteStack(), (DataComponentType)ModDataComponents.TARGET_POINT.get());
    }

    private void pasteFromClipboard() {
        if (this.minecraft == null) {
            return;
        }
        String string = this.minecraft.keyboardHandler.getClipboard();
        if (string == null || string.isBlank()) {
            this.setStatus("screen.airwar.remote.clipboard_empty", Theme.map(-43691));
            return;
        }
        this.coordinatesBox.setValue(string.trim());
        this.setStatus("screen.airwar.remote.pasted", Theme.map(-11141291));
    }

    @Nullable
    private BlockPos parseCoordinates(String string) {
        String string2 = string.replace("/tp", " ").replace(",", " ").replace("[", " ").replace("]", " ").replace("~", " ").trim();
        String[] stringArray = string2.split("\\s+");
        if (stringArray.length < 3) {
            return null;
        }
        try {
            int n = (int)Math.floor(Double.parseDouble(stringArray[stringArray.length - 3]));
            int n2 = (int)Math.floor(Double.parseDouble(stringArray[stringArray.length - 2]));
            int n3 = (int)Math.floor(Double.parseDouble(stringArray[stringArray.length - 1]));
            return new BlockPos(n, n2, n3);
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    private boolean saveTarget() {
        BlockPos blockPos = this.parseCoordinates(this.coordinatesBox.getValue());
        if (blockPos == null) {
            this.setStatus("screen.airwar.remote.bad_coordinates", Theme.map(-43691));
            return false;
        }
        ModNetwork.sendToServer(new RemoteActionPayload(0, blockPos, this.hand.name()));
        this.setStatus("screen.airwar.remote.saved", Theme.map(-11141291));
        return true;
    }

    private void start() {
        if (this.requireTarget && !this.saveTarget()) {
            return;
        }
        ModNetwork.sendToServer(new RemoteActionPayload(1, BlockPos.ZERO, this.hand.name()));
        this.onClose();
    }

    private void setStatus(String string, int n) {
        this.status = Component.translatable((String)string);
        this.statusColor = n;
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.renderPanel(guiGraphics);
        super.render(guiGraphics, n, n2, f);
    }

    private void renderPanel(GuiGraphics guiGraphics) {
        int n = this.left();
        int n2 = this.top();
      guiGraphics.fill(n - 1, n2 - 1, n + this.panelW() + 1, n2 + this.panelH() + 1, 0x33FFFFFF);
      guiGraphics.fill(n, n2, n + this.panelW(), n2 + this.panelH(), 0xF2121418);
      guiGraphics.fill(n + 10, n2 + this.ry(19, 13), n + this.panelW() - 10, n2 + this.ry(20, 14), Theme.map(0xFF5AA9FF));
        guiGraphics.drawCenteredString(this.font, this.title, n + this.panelW() / 2, n2 + this.ry(6, 3), Theme.map(-2039584));
        BlockPos blockPos = ModDataComponents.get(this.remoteStack(), ModDataComponents.LINKED_DRONE);
        UUID uUID = ModDataComponents.get(this.remoteStack(), ModDataComponents.LINKED_FLIGHT);
        MutableComponent mutableComponent = uUID != null ? Component.translatable((String)"screen.airwar.remote.drone_in_flight").withStyle(ChatFormatting.AQUA) : (blockPos != null ? Component.translatable((String)"screen.airwar.remote.drone_connected").withStyle(ChatFormatting.GREEN) : Component.translatable((String)"screen.airwar.remote.drone_missing").withStyle(ChatFormatting.RED));
        guiGraphics.drawString(this.font, (Component)mutableComponent, n + 10, n2 + this.ry(22, 16), -1, false);
        ModDataComponents.TargetPoint targetPoint = this.savedTarget();
        MutableComponent mutableComponent2 = !this.requireTarget ? Component.translatable((String)"screen.airwar.remote.target_not_needed").withStyle(ChatFormatting.AQUA) : (targetPoint != null ? Component.translatable((String)"screen.airwar.remote.current_target", (Object[])new Object[]{targetPoint.toString()}).withStyle(ChatFormatting.GOLD) : Component.translatable((String)"screen.airwar.remote.no_target").withStyle(ChatFormatting.GRAY));
        guiGraphics.drawString(this.font, (Component)mutableComponent2, n + 10, n2 + this.ry(54, 44), -1, false);
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)(this.requireTarget ? "screen.airwar.remote.coordinates" : "screen.airwar.remote.manual_hint")), n + 10, n2 + this.ry(63, 54), Theme.map(-5592406), false);
        if (this.status != null) {
            guiGraphics.drawCenteredString(this.font, this.status, n + this.panelW() / 2, n2 + this.ry(142, 120), this.statusColor);
        } else {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.remote.hint").withStyle(ChatFormatting.DARK_GRAY), n + this.panelW() / 2, n2 + this.ry(142, 120), Theme.map(-8947849));
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

