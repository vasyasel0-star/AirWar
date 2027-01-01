package com.stxmods.airwar.client;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** A slider over whole numbers. */
final class IntSlider extends AbstractSliderButton {
    private final int min, max;
    private final IntFunction<Component> label;
    private final IntConsumer changed;

    IntSlider(int x, int y, int w, int min, int max, int start, IntFunction<Component> label, IntConsumer changed) {
        super(x, y, w, 20, Component.empty(), (start - min) / (double) (max - min));
        this.min = min;
        this.max = max;
        this.label = label;
        this.changed = changed;
        updateMessage();
    }

    private int number() { return min + (int) Math.round(value * (max - min)); }

    @Override
    protected void updateMessage() { setMessage(label.apply(number())); }

    @Override
    protected void applyValue() { changed.accept(number()); }
}
