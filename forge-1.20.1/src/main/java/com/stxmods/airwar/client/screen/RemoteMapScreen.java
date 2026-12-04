/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.core.BlockPos
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.stxmods.airwar.client.screen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.rbxlu.airsystem.network.ModNetwork;

public class RemoteMapScreen
extends WorldMapScreen {
    private boolean requireTarget = true;
    private Button modeButton;
    private EditBox coordBox;

    public RemoteMapScreen(InteractionHand interactionHand) {
        super(interactionHand);
    }

    @Override
    public int mapTop() {
        return this.height < 300 ? Math.max(30, (this.height - 192) / 2) : Math.max(30, (this.height - 296) / 2 + 30);
    }

    private ItemStack remote() {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        return localPlayer == null ? ItemStack.EMPTY : localPlayer.getItemInHand(this.hand);
    }

    private Component modeLabel() {
        return Component.translatable((String)(this.requireTarget ? "screen.airwar.map.mode_target" : "screen.airwar.map.mode_free"));
    }

    @Override
    protected void init() {
        super.init();
        try {
            ModDataComponents.TargetPoint targetPoint;
            ItemStack itemStack = this.remote();
            Boolean bl = (Boolean)com.rbxlu.airsystem.registry.ModDataComponents.get(itemStack, (DataComponentType)ModDataComponents.REQUIRE_TARGET.get());
            if (bl != null) {
                this.requireTarget = bl;
            }
            if ((targetPoint = (ModDataComponents.TargetPoint)com.rbxlu.airsystem.registry.ModDataComponents.get(itemStack, (DataComponentType)ModDataComponents.TARGET_POINT.get())) != null && this.marker == null) {
                this.marker = targetPoint.pos();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        int n = this.width / 2;
        int n2 = n - 148;
        int n3 = this.mapTop() + 198;
        int n4 = this.mapTop() + 240;
      boolean side = this.height < 300;
      int sw = Math.max(100, Math.min(150, (this.width - 192) / 2 - 8));
      int sx = this.mapLeft() + 192 + 6;
        int n5 = 0;
        for (GuiEventListener guiEventListener : this.children()) {
            if (!(guiEventListener instanceof Button)) continue;
            Button button2 = (Button)guiEventListener;
            if (n5 == 0) {
                button2.visible = false;
                button2.active = false;
            } else if (n5 == 1) {
                button2.setX(side ? sx : n2 + 246);
                button2.setY(side ? this.mapTop() + 44 : n3);
               button2.setWidth(side ? sw : 50);
            }
            ++n5;
        }
        this.coordBox = new EditBox(this.font, side ? sx : n2, side ? this.mapTop() : n3, side ? sw : 186, 20, (Component)Component.translatable((String)"screen.airwar.remote.coordinates"));
        this.coordBox.setMaxLength(40);
        this.coordBox.setHint((Component)Component.literal((String)"x y z"));
        if (this.marker != null) {
            this.coordBox.setValue(this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ());
        }
        this.addRenderableWidget(this.coordBox);
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.airwar.map.apply"), button -> this.applyManual()).bounds(side ? sx : n2 + 188, side ? this.mapTop() + 22 : n3, side ? sw : 56, 20).build());
        this.modeButton = Button.builder((Component)this.modeLabel(), button -> this.toggleMode()).bounds(side ? sx : n2, side ? this.mapTop() + 68 : n4, side ? sw : 140, 20).build();
        this.addRenderableWidget(this.modeButton);
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.airwar.map.launch"), button -> this.launch()).bounds(side ? sx : n2 + 142, side ? this.mapTop() + 92 : n4, side ? sw : 154, 20).build());
    }

    private void applyManual() {
        String string2;
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        String[] stringArray = this.coordBox.getValue().trim().split("[^-0-9]+");
        int[] nArray = new int[3];
        int n = 0;
        for (String s : stringArray) {
            if (s.isEmpty() || s.equals("-")) continue;
            try {
                if (n < 3) {
                    nArray[n] = Integer.parseInt(s);
                }
                ++n;
            }
            catch (NumberFormatException numberFormatException) {
                n = -100;
                break;
            }
        }
        if (n != 2 && n != 3) {
            if (localPlayer != null) {
                localPlayer.displayClientMessage((Component)Component.translatable((String)"screen.airwar.remote.bad_coordinates"), true);
            }
            return;
        }
        int n2 = nArray[0];
        int n3 = n == 3 ? nArray[1] : 64;
        int n4 = n == 3 ? nArray[2] : nArray[1];
        BlockPos pos = new BlockPos(n2, n3, n4);
        this.marker = pos;
        this.centerX = n2;
        this.centerZ = n4;
        this.needsRebuild = true;
        this.coordBox.setValue(n2 + " " + n3 + " " + n4);
        ModNetwork.sendToServer(new RemoteActionPayload(0, pos, this.hand.name()));
        if (localPlayer != null) {
            localPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.map.target_sent", (Object[])new Object[]{n2, n3, n4}), true);
        }
    }

    private void toggleMode() {
        this.requireTarget = !this.requireTarget;
        ModNetwork.sendToServer(new RemoteActionPayload(3, BlockPos.ZERO, this.requireTarget ? "1" : "0"));
        this.modeButton.setMessage(this.modeLabel());
    }

    private void launch() {
        if (this.requireTarget && this.marker == null) {
            LocalPlayer localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null) {
                localPlayer.displayClientMessage((Component)Component.translatable((String)"message.airwar.remote.error_no_target"), true);
            }
            return;
        }
        ModNetwork.sendToServer(new RemoteActionPayload(1, BlockPos.ZERO, this.hand.name()));
        this.onClose();
    }

    @Override
    public boolean mouseClicked(double d, double d2, int n) {
        BlockPos blockPos;
        if (n == 0 && (blockPos = this.toWorld(d, d2)) != null) {
            this.marker = blockPos;
            this.coordBox.setValue(blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ());
            ModNetwork.sendToServer(new RemoteActionPayload(0, blockPos, this.hand.name()));
            return true;
        }
        return super.mouseClicked(d, d2, n);
    }

    public boolean keyPressed(int n, int n2, int n3) {
        if ((n == 257 || n == 335) && this.coordBox != null && this.coordBox.isFocused()) {
            this.applyManual();
            return true;
        }
        return super.keyPressed(n, n2, n3);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics) {
        super.renderBackground(guiGraphics);
        int n3 = this.mapLeft();
        int n4 = this.mapTop();
        int n5 = this.width / 2 - 154;
        int n6 = this.width / 2 + 154;
        int n7 = n4 - 30;
        int n8 = n4 + 266;
        guiGraphics.fill(n5 - 1, n7 - 1, n6 + 1, n8 + 1, Theme.map(-14535606));
        guiGraphics.fill(n5, n7, n6, n8, Theme.map(-267380958));
        guiGraphics.fill(n5, n7, n6, n7 + 3, Theme.map(-12605441));
        guiGraphics.fill(n5 + 4, n4 + 195, n6 - 4, n4 + 196, Theme.map(-14535606));
        guiGraphics.fill(n5 + 4, n4 + 237, n6 - 4, n4 + 238, Theme.map(-14535606));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, n, n2, f);
        if (this.marker == null && this.toWorld(n, n2) == null) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.map.no_target"), this.width / 2, this.mapTop() + 226, Theme.map(-3615003));
        }
    }
}

