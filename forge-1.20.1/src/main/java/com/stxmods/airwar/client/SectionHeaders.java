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
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
 *  net.minecraft.core.NonNullList
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.world.inventory.AbstractContainerMenu
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.minecraftforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$MouseButtonPressed$Pre
 *  net.minecraftforge.client.event.ScreenEvent$Render$Post
 *  net.minecraftforge.event.entity.player.ItemTooltipEvent
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.registry.SectionMark;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class SectionHeaders {
    private static boolean hover;
    private static final int BODY = -14275792;
    private static final int EDGE = -15789548;
    private static final int LINE = -13353918;
    private static final int LABEL_BG = -13880262;
    private static final int LABEL_FG = -1380108;
    private static final int ACC_DRONES = -1922757;
    private static final int ACC_EQUIP = -11553879;
    private static final int PAD = -7631989;

    private static List<Slot> slotsOf(Screen screen) {
        AbstractContainerMenu abstractContainerMenu = ((AbstractContainerScreen)screen).getMenu();
        NonNullList nonNullList = abstractContainerMenu.slots;
        return nonNullList;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post post) {
        hover = false;
        try {
            Screen screen = post.getScreen();
            if (!(screen instanceof CreativeModeInventoryScreen)) {
                return;
            }
            List<Slot> list = SectionHeaders.slotsOf(screen);
            int n = Math.min(list.size(), 45);
            int n2 = (screen.width - 195) / 2;
            int n3 = (screen.height - 136) / 2;
            int n4 = post.getMouseX();
            int n5 = post.getMouseY();
            GuiGraphics guiGraphics = post.getGuiGraphics();
            guiGraphics.pose().pushPose();
            try {
                int n6;
                int n7;
                int n8;
                String string;
                ItemStack itemStack;
                guiGraphics.pose().translate(0.0f, 0.0f, 300.0f);
                for (int i = 0; i < n; ++i) {
                    Slot slot = list.get(i);
                    itemStack = slot.getItem();
                    string = SectionMark.kind(itemStack);
                    if (string == null) continue;
                    int n9 = n2 + slot.x;
                    n8 = n3 + slot.y;
                    if (n4 >= n9 - 1 && n4 < n9 + 17 && n5 >= n8 - 1 && n5 < n8 + 17) {
                        hover = true;
                    }
                    if (string.equals("pad")) {
                        guiGraphics.fill(n9, n8, n9 + 16, n8 + 16, Theme.map(-7631989));
                        continue;
                    }
                    if (!string.equals("hdr")) continue;
                    n7 = n9 - 1;
                    int n10 = n9 + 17;
                    n6 = SectionMark.title(itemStack).endsWith("equipment") ? Theme.map(-11553879) : Theme.map(-1922757);
                    guiGraphics.fill(n7, n8 - 1, n10, n8 + 17, Theme.map(-14275792));
                    guiGraphics.fill(n7, n8 - 1, n10, n8, n6);
                    guiGraphics.fill(n7, n8 + 16, n10, n8 + 17, n6);
                    String string2 = SectionMark.idx(itemStack);
                    if (string2.equals("0")) {
                        guiGraphics.fill(n7, n8 - 1, n7 + 1, n8 + 17, n6);
                    }
                    if (!string2.equals("8")) continue;
                    guiGraphics.fill(n10 - 1, n8 - 1, n10, n8 + 17, n6);
                }
                Font font = Minecraft.getInstance().font;
                for (int i = 0; i < n; ++i) {
                    Slot sl = list.get(i);
                    ItemStack st = sl.getItem();
                    String string3 = SectionMark.kind(st);
                    if (string3 == null || !string3.equals("hdr") || !SectionMark.idx(st).equals("0")) continue;
                    n8 = n2 + sl.x;
                    n7 = n3 + sl.y;
                    MutableComponent mutableComponent = Component.translatable((String)SectionMark.title(st));
                    n6 = font.width((FormattedText)mutableComponent);
                    int n11 = n8 - 1 + 81;
                    guiGraphics.drawString(font, (Component)mutableComponent, n11 - n6 / 2, n7 + 4, Theme.map(-1380108), true);
                }
            }
            finally {
                guiGraphics.pose().popPose();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @SubscribeEvent
    public static void onMouse(ScreenEvent.MouseButtonPressed.Pre pre) {
        try {
            Screen screen = pre.getScreen();
            if (!(screen instanceof CreativeModeInventoryScreen)) {
                return;
            }
            List<Slot> list = SectionHeaders.slotsOf(screen);
            int n = Math.min(list.size(), 45);
            int n2 = (screen.width - 195) / 2;
            int n3 = (screen.height - 136) / 2;
            double d = pre.getMouseX();
            double d2 = pre.getMouseY();
            for (int i = 0; i < n; ++i) {
                Slot slot = list.get(i);
                if (SectionMark.kind(slot.getItem()) == null) continue;
                int n4 = n2 + slot.x;
                int n5 = n3 + slot.y;
                if (!(d >= (double)(n4 - 1)) || !(d < (double)(n4 + 17)) || !(d2 >= (double)(n5 - 1)) || !(d2 < (double)(n5 + 17))) continue;
                pre.setCanceled(true);
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        try {
            if (!hover) {
                return;
            }
            if (!(pre.getScreen() instanceof CreativeModeInventoryScreen)) {
                return;
            }
            int n = pre.getKeyCode();
            if (n >= 49 && n <= 57 || n == 81) {
                pre.setCanceled(true);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent itemTooltipEvent) {
        try {
            if (SectionMark.kind(itemTooltipEvent.getItemStack()) != null) {
                itemTooltipEvent.getToolTip().clear();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private SectionHeaders() {
    }
}

