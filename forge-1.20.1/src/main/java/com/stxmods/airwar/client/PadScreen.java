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
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.stxmods.airwar.client.PadAxis;
import com.stxmods.airwar.client.PadButton;
import com.stxmods.airwar.client.PadInput;
import com.stxmods.airwar.client.PadNames;
import com.stxmods.airwar.client.PadTuneScreen;
import com.stxmods.airwar.client.Theme;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PadScreen
extends Screen {
    private static final String[] FIELD = new String[]{"BIND_ROLL", "BIND_PITCH", "BIND_YAW", "BIND_THROTTLE", "BIND_FORWARD", "BIND_BRAKE"};
    private static final String[] KEY = new String[]{"roll", "pitch", "yaw", "throttle", "forward", "brake"};
    private static final boolean[] AXIS = new boolean[]{true, true, true, true, false, false};
    private static final String[] DEF = new String[]{"RIGHT_STICK_X", "RIGHT_STICK_Y", "LEFT_STICK_X", "LEFT_STICK_Y", "RT", "LT"};
    private static final PadAxis[] SCAN_AXES = new PadAxis[]{PadAxis.LEFT_STICK_X, PadAxis.LEFT_STICK_Y, PadAxis.RIGHT_STICK_X, PadAxis.RIGHT_STICK_Y, PadAxis.TRIGGERS, PadAxis.BUMPERS, PadAxis.DPAD_X, PadAxis.DPAD_Y};
    private final Screen parent;
    private final Runnable openAll;
    private final Button[] bind = new Button[6];
    private final Button[] reset = new Button[6];
    private Button layoutBtn;
    private int listening = -1;
    private boolean armed;
    private int rowY0 = 128;
    private int rowStep = 22;

    public PadScreen(Screen screen, Runnable runnable) {
        super((Component)Component.translatable((String)"airwar.pad.title"));
        this.parent = screen;
        this.openAll = runnable;
    }

    private static Object value(String string) throws Exception {
        Field field = AirSystemClientConfig.class.getDeclaredField(string);
        field.setAccessible(true);
        return field.get(null);
    }

    private static String current(int n) {
        try {
            Object object = PadScreen.value(FIELD[n]);
            Method method = object.getClass().getMethod("get", new Class[0]);
            method.setAccessible(true);
            Object object2 = method.invoke(object, new Object[0]);
            return ((Enum)object2).name();
        }
        catch (Throwable throwable) {
            return DEF[n];
        }
    }

    private static void store(int n, String string) {
        try {
            Object object = PadScreen.value(FIELD[n]);
            Enum enum_ = AXIS[n] ? PadAxis.valueOf(string) : PadButton.valueOf(string);
            Method method = object.getClass().getMethod("set", Object.class);
            method.setAccessible(true);
            method.invoke(object, enum_);
            try {
                Method method2 = object.getClass().getMethod("save", new Class[0]);
                method2.setAccessible(true);
                method2.invoke(object, new Object[0]);
            }
            catch (Throwable throwable) {}
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] could not store gamepad binding: " + String.valueOf(throwable));
        }
    }

    protected void init() {
        int n;
        int n2 = this.width / 2;
        this.rowStep = Math.max(20, Math.min(22, (this.height - 128 - 40) / 6));
        for (n = 0; n < 6; ++n) {
            int n3 = n;
            int n4 = this.rowY0 + n * this.rowStep;
            this.bind[n] = this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.literal((String)""), button -> this.start(n3)).bounds(n2 - 20, n4, 130, 20).build());
            this.reset[n] = this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.pad.reset"), button -> {
                this.listening = -1;
                PadScreen.store(n3, DEF[n3]);
            }).bounds(n2 + 114, n4, 56, 20).build());
        }
        this.layoutBtn = this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.literal((String)""), button -> PadScreen.cycleLayout()).bounds(n2 - 90, 78, 180, 20).build());
        n = this.rowY0 + 6 * this.rowStep + 8;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.pad.resetall"), button -> {
            this.listening = -1;
            for (int i = 0; i < 6; ++i) {
                PadScreen.store(i, DEF[i]);
            }
        }).bounds(n2 - 170, n, 100, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.pad.more"), button -> Minecraft.getInstance().setScreen((Screen)new PadTuneScreen(this))).bounds(n2 - 66, n, 130, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"airwar.pad.done"), button -> this.onClose()).bounds(n2 + 70, n, 100, 20).build());
    }

    private static void cycleLayout() {
        try {
            Object object = PadScreen.value("PAD_LAYOUT");
            int n = (PadNames.layout() + 1) % 4;
            Method method = object.getClass().getMethod("set", Object.class);
            method.setAccessible(true);
            method.invoke(object, n);
            try {
                Method method2 = object.getClass().getMethod("save", new Class[0]);
                method2.setAccessible(true);
                method2.invoke(object, new Object[0]);
            }
            catch (Throwable throwable) {}
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] could not store gamepad layout: " + String.valueOf(throwable));
        }
    }

    private void start(int n) {
        this.listening = this.listening == n ? -1 : n;
        this.armed = false;
    }

    public boolean keyPressed(int n, int n2, int n3) {
        if (this.listening >= 0 && n == 256) {
            this.listening = -1;
            return true;
        }
        return super.keyPressed(n, n2, n3);
    }

    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static boolean anyActive() {
        for (PadAxis enum_ : SCAN_AXES) {
            if (!(Math.abs(PadInput.raw(enum_)) > 0.4)) continue;
            return true;
        }
        for (Enum enum_ : PadButton.values()) {
            if (enum_ == PadButton.NONE || !PadInput.pressed((PadButton)enum_)) continue;
            return true;
        }
        return false;
    }

    private void capture() {
        block5: {
            block4: {
                if (this.listening < 0 || !PadNames.gamepad || !PadInput.refresh()) {
                    return;
                }
                if (!this.armed) {
                    this.armed = !PadScreen.anyActive();
                    return;
                }
                if (!AXIS[this.listening]) break block4;
                Enum enum_ = null;
                double d = 0.6;
                for (PadAxis padAxis : SCAN_AXES) {
                    double d2 = Math.abs(PadInput.raw(padAxis));
                    if (!(d2 > d)) continue;
                    d = d2;
                    enum_ = padAxis;
                }
                if (enum_ == null) break block5;
                PadScreen.store(this.listening, enum_.name());
                this.listening = -1;
                break block5;
            }
            for (PadButton padButton : PadButton.values()) {
                if (padButton == PadButton.NONE || !PadInput.pressed(padButton)) continue;
                PadScreen.store(this.listening, padButton.name());
                this.listening = -1;
                break;
            }
        }
    }

    private void stick(GuiGraphics guiGraphics, int n, int n2, double d, double d2, String string) {
        int n3 = 22;
        guiGraphics.fill(n - n3, n2 - n3, n + n3, n2 + n3, Theme.map(-14803426));
        guiGraphics.fill(n - n3, n2 - n3, n + n3, n2 - n3 + 1, Theme.map(-9408400));
        guiGraphics.fill(n - n3, n2 + n3 - 1, n + n3, n2 + n3, Theme.map(-9408400));
        guiGraphics.fill(n - n3, n2 - n3, n - n3 + 1, n2 + n3, Theme.map(-9408400));
        guiGraphics.fill(n + n3 - 1, n2 - n3, n + n3, n2 + n3, Theme.map(-9408400));
        guiGraphics.fill(n - n3, n2, n + n3, n2 + 1, Theme.map(-12961222));
        guiGraphics.fill(n, n2 - n3, n + 1, n2 + n3, Theme.map(-12961222));
        int n4 = (int)(Math.max(-1.0, Math.min(1.0, d)) * (double)(n3 - 4));
        int n5 = (int)(-Math.max(-1.0, Math.min(1.0, d2)) * (double)(n3 - 4));
        guiGraphics.fill(n + n4 - 3, n2 + n5 - 3, n + n4 + 4, n2 + n5 + 4, Theme.map(-11141291));
        guiGraphics.drawString(this.font, string, n - this.font.width(string) / 2, n2 + n3 + 3, Theme.map(-5592406));
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        int n3;
        PadNames.scan();
        this.capture();
        for (n3 = 0; n3 < 6; ++n3) {
            if (this.bind[n3] == null) continue;
            if (this.listening == n3) {
                this.bind[n3].setMessage((Component)Component.translatable((String)(AXIS[n3] ? "airwar.pad.listen.axis" : "airwar.pad.listen.button")));
                continue;
            }
            this.bind[n3].setMessage(PadNames.bind(PadScreen.current(n3)));
        }
        if (this.layoutBtn != null) {
            n3 = PadNames.layout();
            this.layoutBtn.setMessage((Component)Component.translatable((String)"airwar.pad.layout", (Object[])new Object[]{Component.translatable((String)(n3 == 0 ? "airwar.pad.layout.auto" : (n3 == 1 ? "airwar.pad.layout.xbox" : (n3 == 2 ? "airwar.pad.layout.ps" : "airwar.pad.layout.neutral"))))}));
        }
        super.render(guiGraphics, n, n2, f);
        n3 = this.width / 2;
        guiGraphics.drawCenteredString(this.font, this.title(), n3, 10, -1);
        guiGraphics.drawCenteredString(this.font, PadNames.status(), n3, 25, -1);
        if (PadNames.gamepad && PadInput.refresh()) {
            this.stick(guiGraphics, n3 - 120, 66, PadInput.raw(PadAxis.LEFT_STICK_X), PadInput.raw(PadAxis.LEFT_STICK_Y), "L");
            this.stick(guiGraphics, n3 + 120, 66, PadInput.raw(PadAxis.RIGHT_STICK_X), PadInput.raw(PadAxis.RIGHT_STICK_Y), "R");
            StringBuilder stringBuilder = new StringBuilder();
            PadButton[] buttons = PadButton.values();
            int n4 = buttons.length;
            for (int i = 0; i < n4; ++i) {
                PadButton padButton = buttons[i];
                if (padButton == PadButton.NONE || !PadInput.pressed(padButton)) continue;
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }
                stringBuilder.append(PadNames.bind(padButton.name()).getString());
            }
            String object = stringBuilder.length() == 0 ? Component.translatable((String)"airwar.pad.idle").getString() : Component.translatable((String)"airwar.pad.pressed", (Object[])new Object[]{stringBuilder.toString()}).getString();
            while (this.font.width(object) > 190 && object.length() > 4) {
                object = object.substring(0, object.length() - 2);
            }
            guiGraphics.drawCenteredString(this.font, (Component)Component.literal(object), n3, 64, -1);
        } else {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"airwar.pad.nopad.live"), n3, 64, Theme.map(-6710887));
        }
        guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"airwar.pad.hint"), n3, 106, Theme.map(-4473925));
        for (int i = 0; i < 6; ++i) {
            int n5 = this.rowY0 + i * this.rowStep + 6;
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)("airwar.pad.row." + KEY[i])), n3 - 170, n5, -1, true);
        }
    }

    private Component title() {
        return Component.translatable((String)"airwar.pad.title");
    }
}

