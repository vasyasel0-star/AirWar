/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.PadPref;
import com.stxmods.airwar.client.PadSlider;
import com.stxmods.airwar.client.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ColorScreen
extends Screen {
    private final Screen parent;

    public ColorScreen(Screen screen) {
        super((Component)Component.translatable((String)"airwar.color.title"));
        this.parent = screen;
    }

    protected void init() {
        int n = this.width / 2;
        int n2 = this.height / 2 - 40;
        this.addRenderableWidget(new PadSlider(n - 110, n2, 220, 20, "airwar.color.hue", PadPref.HUE, null));
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.tune.reset"), button -> {
            PadPref.HUE.set(215);
            PadPref.flush();
            this.minecraft.setScreen((Screen)new ColorScreen(this.parent));
        }).bounds(n - 110, n2 + 90, 108, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.pad.done"), button -> this.onClose()).bounds(n + 2, n2 + 90, 108, 20).build());
    }

    public void onClose() {
        PadPref.flush();
        this.minecraft.setScreen(this.parent);
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        super.render(guiGraphics, n, n2, f);
        int n3 = this.width / 2;
        int n4 = this.height / 2 - 40;
        guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"airwar.color.title"), n3, n4 - 26, -1);
        guiGraphics.fill(n3 - 110, n4 + 30, n3 + 110, n4 + 82, Theme.map(-15787469));
        guiGraphics.fill(n3 - 108, n4 + 32, n3 + 108, n4 + 36, Theme.map(-12605953));
        guiGraphics.fill(n3 - 104, n4 + 44, n3 - 60, n4 + 76, Theme.map(-14927253));
        guiGraphics.fill(n3 - 54, n4 + 44, n3 - 10, n4 + 76, Theme.map(-13668400));
        guiGraphics.fill(n3 - 4, n4 + 44, n3 + 40, n4 + 76, Theme.map(-11162881));
        guiGraphics.fill(n3 + 46, n4 + 44, n3 + 104, n4 + 76, Theme.map(-7419649));
    }
}

