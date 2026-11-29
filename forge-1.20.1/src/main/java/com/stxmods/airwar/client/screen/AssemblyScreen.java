/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.inventory.AbstractContainerMenu
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.item.ItemStack
 */
package com.stxmods.airwar.client.screen;

import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.content.assembly.AssemblyMenu;
import com.stxmods.airwar.content.assembly.DroneFuel;
import com.stxmods.airwar.content.assembly.DroneParts;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.Tweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AssemblyScreen
extends AbstractContainerScreen<AssemblyMenu> {
    private static final int LIST_X = 8;
    private static final int LIST_Y = 20;
    private static final int LIST_WIDTH = 122;
    private static final int ROW_HEIGHT = 11;
    private static final int ROWS = 7;
    private static final int INFO_Y = 102;
    private static final int INFO_LINE = 11;
    private static final int BUILD_X = 146;
    private static final int BUILD_Y = 86;
    private static final int BUILD_WIDTH = 68;
    private static final int BUILD_HEIGHT = 16;
    private static final int PANEL = -15263209;
    private static final int PANEL_EDGE = -13747666;
    private static final int SLOT = -16250360;
    private static final int SLOT_EDGE = -14010836;
    private static final int TEXT = -6367066;
    private static final int TEXT_DIM = -10519965;
    private static final int PICKED = -13874638;
    private static final int READY = -13734340;
    private static final int BLOCKED = -10868186;
    private int scroll;

    public AssemblyScreen(AssemblyMenu assemblyMenu, Inventory inventory, Component component) {
        super(assemblyMenu, inventory, component);
        this.imageWidth = 256;
        this.imageHeight = 222;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    protected void init() {
        super.init();
        this.scroll = Mth.clamp((int)(this.chosenEntry() - 3), (int)0, (int)Math.max(0, this.entries() - 7));
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, n, n2, f);
        this.renderTooltip(guiGraphics, n, n2);
    }

    protected void renderBg(GuiGraphics guiGraphics, float f, int n, int n2) {
        guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, Theme.map(-15590876));
        guiGraphics.renderOutline(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, Theme.map(-14139302));
        this.roster(guiGraphics, n, n2);
        this.bay(guiGraphics);
        this.buildButton(guiGraphics, n, n2);
        for (Slot slot : ((AssemblyMenu)this.menu).slots) {
            guiGraphics.fill(this.leftPos + slot.x - 1, this.topPos + slot.y - 1, this.leftPos + slot.x + 17, this.topPos + slot.y + 17, Theme.map(-16117994));
            guiGraphics.renderOutline(this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 18, 18, Theme.map(-14535606));
        }
    }

    private int entries() {
        return Tweaks.kinds().length;
    }

    private Component entryName(int n) {
        return Component.translatable((String)Tweaks.kinds()[n].getTranslationKey());
    }

    private int chosenEntry() {
        return Tweaks.indexOf(((AssemblyMenu)this.menu).selected());
    }

    private void roster(GuiGraphics guiGraphics, int n, int n2) {
        int n3;
        int n4;
        int n5;
        int n6;
        int n7;
        guiGraphics.fill(this.leftPos + 8 - 2, this.topPos + 20 - 2, this.leftPos + 8 + 122 + 2, this.topPos + 20 + 77 + 2, Theme.map(-16117994));
        int n8 = this.entries();
        for (n7 = 0; n7 < 7 && n7 + this.scroll < n8; ++n7) {
            n6 = n7 + this.scroll;
            n5 = this.topPos + 20 + n7 * 11;
            n4 = n6 == this.chosenEntry() ? 1 : 0;
            int n9 = n3 = n >= this.leftPos + 8 && n < this.leftPos + 8 + 122 && n2 >= n5 && n2 < n5 + 11 ? 1 : 0;
            if (n4 != 0 || n3 != 0) {
                guiGraphics.fill(this.leftPos + 8, n5, this.leftPos + 8 + 122, n5 + 11, n4 != 0 ? Theme.map(-14135186) : Theme.map(-15195600));
            }
            guiGraphics.drawString(this.font, this.entryName(n6), this.leftPos + 8 + 3, n5 + 2, n4 != 0 ? Theme.map(-4729616) : Theme.map(-8744019), false);
        }
        if (n8 > 7) {
            n7 = this.topPos + 20;
            n6 = 77;
            n5 = Math.max(8, n6 * 7 / n8);
            n4 = n6 - n5;
            n3 = n4 * this.scroll / Math.max(1, n8 - 7);
            guiGraphics.fill(this.leftPos + 8 + 122 + 2, n7 + n3, this.leftPos + 8 + 122 + 5, n7 + n3 + n5, Theme.map(-14139302));
        }
    }

    private void bay(GuiGraphics guiGraphics) {
        MutableComponent mutableComponent = Component.translatable((String)((AssemblyMenu)this.menu).selected().getTranslationKey());
        guiGraphics.drawString(this.font, (Component)mutableComponent.copy().withStyle(ChatFormatting.BOLD), this.leftPos + 146, this.topPos + 20, Theme.map(-4729616), false);
        DroneKind droneKind = ((AssemblyMenu)this.menu).selected();
        DroneParts droneParts = DroneParts.of(droneKind);
        this.info(guiGraphics, 0, (Component)Component.translatable((String)"screen.airwar.assembly.needs", (Object[])new Object[]{AssemblyScreen.partList(droneParts.frames(), droneParts.engines(), 0, 0)}));
        this.info(guiGraphics, 1, (Component)Component.translatable((String)(DroneFuel.isCombustion(droneKind) ? "screen.airwar.assembly.fuel_canister" : "screen.airwar.assembly.fuel_battery")));
        this.info(guiGraphics, 2, (Component)Component.translatable((String)"screen.airwar.assembly.optional"));
    }

    private static Component partList(int n, int n2, int n3, int n4) {
        MutableComponent mutableComponent = Component.empty();
        AssemblyScreen.appendPart(mutableComponent, "screen.airwar.assembly.part_frame", n);
        AssemblyScreen.appendPart(mutableComponent, "screen.airwar.assembly.part_engine", n2);
        AssemblyScreen.appendPart(mutableComponent, "screen.airwar.assembly.part_optics", n3);
        AssemblyScreen.appendPart(mutableComponent, "screen.airwar.assembly.part_guidance", n4);
        return mutableComponent;
    }

    private static void appendPart(MutableComponent mutableComponent, String string, int n) {
        if (n <= 0) {
            return;
        }
        if (!mutableComponent.getSiblings().isEmpty()) {
            mutableComponent.append(", ");
        }
        mutableComponent.append((Component)Component.translatable((String)string, (Object[])new Object[]{n}));
    }

    private void info(GuiGraphics guiGraphics, int n, Component component) {
        guiGraphics.drawString(this.font, component, this.leftPos + 8, this.topPos + 102 + n * 11, Theme.map(-8744019), false);
    }

    private void buildButton(GuiGraphics guiGraphics, int n, int n2) {
        ItemStack itemStack = ((AssemblyMenu)this.menu).preview();
        boolean bl = !itemStack.isEmpty();
        boolean bl2 = this.overBuild(n, n2);
        int n3 = this.leftPos + 146;
        int n4 = this.topPos + 86;
        guiGraphics.fill(n3, n4, n3 + 68, n4 + 16, bl ? (bl2 ? Theme.map(-12605441) : Theme.map(-13992000)) : Theme.map(-10868186));
        MutableComponent mutableComponent = Component.translatable((String)(bl ? "screen.airwar.assembly.build" : "screen.airwar.assembly.missing"));
        guiGraphics.drawCenteredString(this.font, (Component)mutableComponent, n3 + 34, n4 + 4, Theme.map(-1379590));
        if (bl) {
            guiGraphics.renderItem(itemStack, n3 + 68 + 6, n4);
        }
    }

    private boolean overBuild(double d, double d2) {
        return d >= (double)(this.leftPos + 146) && d < (double)(this.leftPos + 146 + 68) && d2 >= (double)(this.topPos + 86) && d2 < (double)(this.topPos + 86 + 16);
    }

    public boolean mouseClicked(double d, double d2, int n) {
        int n2 = this.entries();
        for (int i = 0; i < 7 && i + this.scroll < n2; ++i) {
            int n3 = this.topPos + 20 + i * 11;
            if (!(d >= (double)(this.leftPos + 8)) || !(d < (double)(this.leftPos + 8 + 122)) || !(d2 >= (double)n3) || !(d2 < (double)(n3 + 11))) continue;
            int n4 = i + this.scroll;
            this.send(n4);
            return true;
        }
        if (this.overBuild(d, d2) && !((AssemblyMenu)this.menu).preview().isEmpty()) {
            this.send(-1);
            return true;
        }
        return super.mouseClicked(d, d2, n);
    }

    private void send(int n) {
        if (this.minecraft == null || this.minecraft.gameMode == null || this.minecraft.player == null) {
            return;
        }
        this.minecraft.gameMode.handleInventoryButtonClick(((AssemblyMenu)this.menu).containerId, n);
        this.minecraft.player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.4f, 1.2f);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        int n = Math.max(0, this.entries() - 7);
        this.scroll = Mth.clamp((int)(this.scroll - (int)Math.signum(d4)), (int)0, (int)n);
        return true;
    }

    protected void renderLabels(GuiGraphics guiGraphics, int n, int n2) {
    }
}

