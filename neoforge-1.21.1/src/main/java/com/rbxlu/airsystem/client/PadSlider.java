/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.components.AbstractSliderButton
 *  net.minecraft.network.chat.Component
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.PadPref;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class PadSlider
extends AbstractSliderButton {
    private final PadPref pref;
    private final String key;
    private final Runnable onChange;

    PadSlider(int n, int n2, int n3, int n4, String string, PadPref padPref, Runnable runnable) {
        super(n, n2, n3, n4, (Component)Component.literal((String)""), (double)(padPref.intValue() - padPref.min()) / (double)(padPref.max() - padPref.min()));
        this.pref = padPref;
        this.key = string;
        this.onChange = runnable;
        this.updateMessage();
    }

    private int current() {
        return this.pref.min() + (int)Math.round(this.value * (double)(this.pref.max() - this.pref.min()));
    }

    protected void updateMessage() {
        this.setMessage((Component)Component.translatable((String)this.key, (Object[])new Object[]{this.current()}));
    }

    protected void applyValue() {
        this.pref.set(this.current());
        if (this.onChange != null) {
            this.onChange.run();
        }
    }

    public void onRelease(double d, double d2) {
        super.onRelease(d, d2);
        this.pref.save();
    }
}

