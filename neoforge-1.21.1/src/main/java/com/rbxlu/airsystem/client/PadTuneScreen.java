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
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.PadPref;
import com.rbxlu.airsystem.client.PadSlider;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PadTuneScreen
extends Screen {
    private final Screen parent;
    private Button invertBtn;

    public PadTuneScreen(Screen screen) {
        super((Component)Component.translatable((String)"airwar.tune.title"));
        this.parent = screen;
    }

    private Component invertText() {
        return Component.translatable((String)(PadPref.INVERT.bool() ? "airwar.tune.invert.on" : "airwar.tune.invert.off"));
    }

    protected void init() {
        int n = this.width / 2;
        int n2 = this.height / 2 - 66;
        this.addRenderableWidget((GuiEventListener)new PadSlider(n - 110, n2, 220, 20, "airwar.tune.sens", PadPref.SENS, null));
        this.addRenderableWidget((GuiEventListener)new PadSlider(n - 110, n2 + 26, 220, 20, "airwar.tune.deadzone", PadPref.DEADZONE, null));
        this.addRenderableWidget((GuiEventListener)new PadSlider(n - 110, n2 + 52, 220, 20, "airwar.tune.curve", PadPref.CURVE, null));
        this.invertBtn = (Button)this.addRenderableWidget((GuiEventListener)Button.builder((Component)this.invertText(), button -> {
            PadPref.INVERT.set(!PadPref.INVERT.bool());
            PadPref.INVERT.save();
            button.setMessage(this.invertText());
        }).bounds(n - 110, n2 + 78, 220, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"airwar.tune.reset"), button -> {
            PadPref.SENS.set(60);
            PadPref.DEADZONE.set(10);
            PadPref.CURVE.set(40);
            PadPref.INVERT.set(false);
            PadPref.flush();
            this.rebuild();
        }).bounds(n - 110, n2 + 110, 108, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"airwar.pad.done"), button -> this.onClose()).bounds(n + 2, n2 + 110, 108, 20).build());
    }

    private void rebuild() {
        this.minecraft.setScreen((Screen)new PadTuneScreen(this.parent));
    }

    public void onClose() {
        PadPref.flush();
        this.minecraft.setScreen(this.parent);
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        super.render(guiGraphics, n, n2, f);
        guiGraphics.drawCenteredString(this.font, this.title(), this.width / 2, this.height / 2 - 90, -1);
    }

    private Component title() {
        return Component.translatable((String)"airwar.tune.title");
    }
}

