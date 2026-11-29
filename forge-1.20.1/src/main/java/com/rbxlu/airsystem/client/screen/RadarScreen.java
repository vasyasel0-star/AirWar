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
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.util.Mth
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.rbxlu.airsystem.client.screen;

import net.minecraft.client.gui.components.Button;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.stxmods.airwar.util.RadarStation;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import com.rbxlu.airsystem.network.ModNetwork;

public class RadarScreen
extends Screen {
    private static final int QUERY_INTERVAL = 10;
    private static final int PANEL_WIDTH = 168;
    private static final int BACKGROUND = -267776246;
    private static final int GRID = -14792152;
    private static final int GRID_BRIGHT = -13734340;
    private static final int TEXT = -8593268;
    private static final int HOSTILE = -2074042;
    private static final int FRIENDLY = -9514753;
    private final BlockPos screenPos;
    private BlockPos origin = BlockPos.ZERO;
    private int range = 320;
    private int stations;
    private List<RadarContact> contacts = List.of();
    private int queryCooldown;
    private float sweep;

    public RadarScreen(BlockPos blockPos) {
        super((Component)Component.translatable((String)"screen.airwar.radar.title"));
        this.screenPos = blockPos;
    }

    public void accept(RadarContactsPayload radarContactsPayload) {
        this.origin = radarContactsPayload.origin();
        this.range = radarContactsPayload.range();
        this.stations = radarContactsPayload.stations();
        this.contacts = radarContactsPayload.contacts();
    }

    protected void init() {
        this.queryCooldown = 0;
        try {
            this.addRenderableWidget((Button)RadarStation.button(0, this.screenPos, this.width, this.height));
            this.addRenderableWidget((Button)RadarStation.button(1, this.screenPos, this.width, this.height));
            this.addRenderableWidget((Button)RadarStation.button(2, this.screenPos, this.width, this.height));
        }
        catch (Throwable throwable) {}
    }

    public void tick() {
        if (--this.queryCooldown <= 0) {
            this.queryCooldown = 10;
            ModNetwork.sendToServer(new RadarQueryPayload(this.screenPos));
        }
    }

    public boolean isPauseScreen() {
        return false;
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        super.render(guiGraphics, n, n2, f);
        this.sweep += f * 1.8f;
        if (this.sweep >= 360.0f) {
            this.sweep -= 360.0f;
        }
        int n3 = Math.max(60, Math.min((this.width - 168 - 60) / 2, this.height / 2 - 30));
        int n4 = 24 + n3;
        int n5 = this.height / 2;
        guiGraphics.fill(0, 0, this.width, this.height, Theme.map(-267776246));
        this.scope(guiGraphics, n4, n5, n3);
        this.blips(guiGraphics, n4, n5, n3);
        this.panel(guiGraphics, this.width - 168 - 12, Math.max(16, n5 - n3));
    }

    private void scope(GuiGraphics guiGraphics, int n, int n2, int n3) {
        for (int i = 1; i <= 4; ++i) {
            RadarScreen.circle(guiGraphics, n, n2, n3 * i / 4, i == 4 ? Theme.map(-13734340) : Theme.map(-14792152));
        }
        guiGraphics.fill(n - n3, n2, n + n3, n2 + 1, Theme.map(-14792152));
        guiGraphics.fill(n, n2 - n3, n + 1, n2 + n3, Theme.map(-14792152));
        double d = Math.toRadians(this.sweep);
        int n4 = n + (int)(Math.sin(d) * (double)n3);
        int n5 = n2 - (int)(Math.cos(d) * (double)n3);
        RadarScreen.line(guiGraphics, n, n2, n4, n5, Theme.map(-13734340));
        guiGraphics.drawString(this.font, "N", n - 3, n2 - n3 - 11, Theme.map(-8593268), false);
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.radar.range", (Object[])new Object[]{this.range}), n - n3, n2 + n3 + 6, Theme.map(-8593268), false);
    }

    private void blips(GuiGraphics guiGraphics, int n, int n2, int n3) {
        double d = (double)n3 / (double)this.range;
        for (RadarContact radarContact : this.contacts) {
            double d2 = (double)radarContact.x() - ((double)this.origin.getX() + 0.5);
            double d3 = (double)radarContact.z() - ((double)this.origin.getZ() + 0.5);
            int n4 = n + (int)(d2 * d);
            int n5 = n2 + (int)(d3 * d);
            if (Mth.square((int)(n4 - n)) + Mth.square((int)(n5 - n2)) > Mth.square((int)n3)) continue;
            int n6 = radarContact.friendly() ? Theme.map(-9514753) : Theme.map(-2074042);
            guiGraphics.fill(n4 - 2, n5 - 2, n4 + 3, n5 + 3, n6);
            guiGraphics.fill(n4 - 1, n5 - 1, n4 + 2, n5 + 2, -1);
            double d4 = Math.toRadians(radarContact.heading());
            int n7 = n4 + (int)(-Math.sin(d4) * 8.0);
            int n8 = n5 + (int)(Math.cos(d4) * 8.0);
            RadarScreen.line(guiGraphics, n4, n5, n7, n8, n6);
        }
    }

    private void panel(GuiGraphics guiGraphics, int n, int n2) {
        guiGraphics.drawString(this.font, (Component)this.title.copy().withStyle(ChatFormatting.BOLD), n, n2, Theme.map(-8593268), false);
        guiGraphics.drawString(this.font, (Component)(this.stations == 0 ? Component.translatable((String)"message.airwar.radar.no_station") : Component.translatable((String)"screen.airwar.radar.stations", (Object[])new Object[]{this.stations})), n, n2 + 12, this.stations == 0 ? Theme.map(-2074042) : Theme.map(-13734340), false);
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.radar.contacts", (Object[])new Object[]{this.contacts.size()}), n, n2 + 24, Theme.map(-8593268), false);
        int n3 = n2 + 42;
        for (RadarContact radarContact : this.contacts) {
            if (n3 > this.height - 30) break;
            double d = (double)radarContact.x() - ((double)this.origin.getX() + 0.5);
            double d2 = (double)radarContact.z() - ((double)this.origin.getZ() + 0.5);
            int n4 = Math.floorMod((int)Math.toDegrees(Math.atan2(d, -d2)), 360);
            int n5 = (int)Math.sqrt(d * d + d2 * d2);
            MutableComponent mutableComponent = radarContact.friendly() ? Component.translatable((String)radarContact.droneKind().getTranslationKey()) : Component.translatable((String)radarContact.sizeClass().key());
            guiGraphics.drawString(this.font, (Component)mutableComponent, n, n3, radarContact.friendly() ? Theme.map(-9514753) : Theme.map(-2074042), false);
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.radar.track", (Object[])new Object[]{n4, n5}), n, n3 + 10, Theme.map(-8593268), false);
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.radar.altitude", (Object[])new Object[]{(int)radarContact.y(), (int)(radarContact.speed() * 72.0f)}), n, n3 + 20, Theme.map(-8593268), false);
            n3 += 34;
        }
        if (this.contacts.isEmpty()) {
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.radar.clear"), n, n2 + 42, Theme.map(-13734340), false);
        }
    }

    private static void circle(GuiGraphics guiGraphics, int n, int n2, int n3, int n4) {
        int n5 = Math.max(48, n3 * 2);
        for (int i = 0; i < n5; ++i) {
            double d = (double)i * 2.0 * Math.PI / (double)n5;
            int n6 = n + (int)(Math.cos(d) * (double)n3);
            int n7 = n2 + (int)(Math.sin(d) * (double)n3);
            guiGraphics.fill(n6, n7, n6 + 1, n7 + 1, n4);
        }
    }

    private static void line(GuiGraphics guiGraphics, int n, int n2, int n3, int n4, int n5) {
        int n6 = Math.max(Math.abs(n3 - n), Math.abs(n4 - n2));
        for (int i = 0; i <= n6; ++i) {
            float f = n6 == 0 ? 0.0f : (float)i / (float)n6;
            int n7 = Math.round(Mth.lerp((float)f, (float)n, (float)n3));
            int n8 = Math.round(Mth.lerp((float)f, (float)n2, (float)n4));
            guiGraphics.fill(n7, n8, n7 + 1, n8 + 1, n5);
        }
    }
}

