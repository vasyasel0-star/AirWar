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

import com.stxmods.airwar.client.ColorScreen;
import com.stxmods.airwar.client.PadNames;
import com.stxmods.airwar.client.PadScreen;
import java.lang.reflect.Constructor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AirWarHub
extends Screen {
    private final Screen parent;
    private final Constructor<?> ctor;
    private final Object container;

    private AirWarHub(Screen screen, Constructor<?> constructor, Object object) {
        super((Component)Component.translatable((String)"airwar.hub.title"));
        this.parent = screen;
        this.ctor = constructor;
        this.container = object;
    }

    public static Object create(Constructor<?> constructor, Object object, Object object2) throws Exception {
        return new AirWarHub((Screen)object2, constructor, object);
    }

    public AirWarHub(Screen screen) {
        super((Component)Component.translatable((String)"airwar.hub.title"));
        this.parent = screen;
        this.ctor = null;
        this.container = null;
    }

    private void openFull() {
        if (this.ctor == null) {
            this.minecraft.setScreen((Screen)new ForgeConfigScreen(this));
            return;
        }
        try {
            Object obj = this.ctor.newInstance(new Object[]{this.container, this});
            this.minecraft.setScreen((Screen)obj);
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] cannot open full config: " + String.valueOf(throwable));
        }
    }

    protected void init() {
        int n = this.width / 2;
        int n2 = this.height / 2 - 52;
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"airwar.hub.main"), button -> this.openFull()).bounds(n - 110, n2, 220, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"airwar.hub.pad"), button -> this.minecraft.setScreen((Screen)new PadScreen(this, null))).bounds(n - 110, n2 + 26, 220, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"airwar.hub.color"), button -> this.minecraft.setScreen((Screen)new ColorScreen(this))).bounds(n - 110, n2 + 52, 220, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"Бинды дальнобойных БПЛА / Drone keybinds"), button -> this.minecraft.setScreen((Screen)new KeyBindScreen(this))).bounds(n - 110, n2 + 78, 220, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"airwar.hub.done"), button -> this.onClose()).bounds(n - 110, n2 + 114, 220, 20).build());
    }

    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, n, n2, f);
        int n3 = this.width / 2;
        int n4 = this.height / 2 - 52;
        guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"airwar.hub.title"), n3, n4 - 40, -1);
        guiGraphics.drawCenteredString(this.font, PadNames.status(), n3, n4 - 22, -1);
    }
}

