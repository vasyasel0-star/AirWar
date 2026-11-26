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
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.client.screen;

import com.rbxlu.airsystem.client.Theme;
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
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class RemoteControlScreen
extends Screen {
    private static final int PANEL_WIDTH = 230;
    private static final int PANEL_HEIGHT = 184;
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

    private int left() {
        return (this.width - 230) / 2;
    }

    private int top() {
        return (this.height - 184) / 2;
    }

    protected void init() {
        int n = this.left();
        int n2 = this.top();
        Boolean bl = (Boolean)this.remoteStack().get((DataComponentType)ModDataComponents.REQUIRE_TARGET.get());
        this.requireTarget = bl == null || bl != false;
        this.modeButton = Button.builder((Component)this.modeLabel(), button -> this.toggleMode()).bounds(n + 12, n2 + 30, 206, 20).build();
        this.addRenderableWidget((GuiEventListener)this.modeButton);
        this.coordinatesBox = new EditBox(this.font, n + 12, n2 + 80, 206, 20, (Component)Component.translatable((String)"screen.airwar.remote.coordinates"));
        this.coordinatesBox.setMaxLength(48);
        this.coordinatesBox.setHint((Component)Component.literal((String)"x y z"));
        ModDataComponents.TargetPoint targetPoint = this.savedTarget();
        if (targetPoint != null) {
            this.coordinatesBox.setValue(targetPoint.toString());
        }
        this.addRenderableWidget((GuiEventListener)this.coordinatesBox);
        this.pasteButton = Button.builder((Component)Component.translatable((String)"screen.airwar.remote.paste"), button -> this.pasteFromClipboard()).bounds(n + 12, n2 + 106, 104, 20).build();
        this.addRenderableWidget((GuiEventListener)this.pasteButton);
        this.saveButton = Button.builder((Component)Component.translatable((String)"screen.airwar.remote.save"), button -> this.saveTarget()).bounds(n + 122, n2 + 106, 96, 20).build();
        this.addRenderableWidget((GuiEventListener)this.saveButton);
        this.startButton = Button.builder((Component)Component.translatable((String)"screen.airwar.remote.start"), button -> this.start()).bounds(n + 12, n2 + 132, 206, 24).build();
        this.addRenderableWidget((GuiEventListener)this.startButton);
        this.applyMode();
        this.setInitialFocus((GuiEventListener)this.coordinatesBox);
    }

    private Component modeLabel() {
        return Component.translatable((String)(this.requireTarget ? "screen.airwar.remote.mode_target" : "screen.airwar.remote.mode_free"));
    }

    private void toggleMode() {
        this.requireTarget = !this.requireTarget;
        PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(3, BlockPos.ZERO, this.requireTarget ? "1" : "0"), (CustomPacketPayload[])new CustomPacketPayload[0]);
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
        return (ModDataComponents.TargetPoint)this.remoteStack().get((DataComponentType)ModDataComponents.TARGET_POINT.get());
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
        PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(0, blockPos, this.hand.name()), (CustomPacketPayload[])new CustomPacketPayload[0]);
        this.setStatus("screen.airwar.remote.saved", Theme.map(-11141291));
        return true;
    }

    private void start() {
        if (this.requireTarget && !this.saveTarget()) {
            return;
        }
        PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(1, BlockPos.ZERO, this.hand.name()), (CustomPacketPayload[])new CustomPacketPayload[0]);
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
        guiGraphics.fill(n - 2, n2 - 2, n + 230 + 2, n2 + 184 + 2, Theme.map(-15394790));
        guiGraphics.fill(n, n2, n + 230, n2 + 184, Theme.map(-14407637));
        guiGraphics.fill(n, n2, n + 230, n2 + 20, Theme.map(-14987986));
        guiGraphics.drawCenteredString(this.font, this.title, n + 115, n2 + 6, Theme.map(-2039584));
        BlockPos blockPos = (BlockPos)this.remoteStack().get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
        UUID uUID = (UUID)this.remoteStack().get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
        MutableComponent mutableComponent = uUID != null ? Component.translatable((String)"screen.airwar.remote.drone_in_flight").withStyle(ChatFormatting.AQUA) : (blockPos != null ? Component.translatable((String)"screen.airwar.remote.drone_connected").withStyle(ChatFormatting.GREEN) : Component.translatable((String)"screen.airwar.remote.drone_missing").withStyle(ChatFormatting.RED));
        guiGraphics.drawString(this.font, (Component)mutableComponent, n + 12, n2 + 22, -1, false);
        ModDataComponents.TargetPoint targetPoint = this.savedTarget();
        MutableComponent mutableComponent2 = !this.requireTarget ? Component.translatable((String)"screen.airwar.remote.target_not_needed").withStyle(ChatFormatting.AQUA) : (targetPoint != null ? Component.translatable((String)"screen.airwar.remote.current_target", (Object[])new Object[]{targetPoint.toString()}).withStyle(ChatFormatting.GOLD) : Component.translatable((String)"screen.airwar.remote.no_target").withStyle(ChatFormatting.GRAY));
        guiGraphics.drawString(this.font, (Component)mutableComponent2, n + 12, n2 + 56, -1, false);
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)(this.requireTarget ? "screen.airwar.remote.coordinates" : "screen.airwar.remote.manual_hint")), n + 12, n2 + 68, Theme.map(-5592406), false);
        if (this.status != null) {
            guiGraphics.drawCenteredString(this.font, this.status, n + 115, n2 + 162, this.statusColor);
        } else {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.remote.hint").withStyle(ChatFormatting.DARK_GRAY), n + 115, n2 + 162, Theme.map(-8947849));
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

