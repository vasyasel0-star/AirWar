package com.stxmods.airwar.client;

import com.stxmods.airwar.client.ui.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Picks the interface colour; the whole screen previews it. */
final class ColorScreen extends Screen {
    private final Screen parent;

    ColorScreen(Screen parent) {
        super(Component.translatable("screen.airwar.color.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2, y = height / 2 - 30;
        addRenderableWidget(new IntSlider(cx - 110, y, 220, 0, 360, Settings.accent,
                v -> v == 0 ? Component.translatable("screen.airwar.color.white")
                        : Component.translatable("screen.airwar.color.hue", v),
                v -> Settings.accent = v));
        addRenderableWidget(FlatButton.flat(Component.translatable("screen.airwar.set.reset"), b -> {
            Settings.accent = 0;
            rebuildWidgets();
        }).bounds(cx - 110, y + 70, 108, 20).build());
        addRenderableWidget(FlatButton.flat(Component.translatable("gui.back"), b -> onClose())
                .bounds(cx + 2, y + 70, 108, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
        int cx = width / 2, y = height / 2 - 30;
        g.drawCenteredString(font, title, cx, y - 24, Theme.tint(0xFFF2F4F6));
        g.fill(cx - 110, y + 30, cx + 110, y + 60, 0xF016181D);
        g.fill(cx - 110, y + 30, cx + 110, y + 31, Theme.tint(0xFFFFFFFF));
        g.drawCenteredString(font, "ALT 120 m   SPD 85 km/h   + [ ] +", cx, y + 41, Theme.tint(0xFFF4F6F4));
        super.render(g, mx, my, pt);
    }

    @Override
    public void onClose() {
        Settings.save();
        minecraft.setScreen(parent);
    }

    /** Drawn by hand at the start of render, so super.render must not blur over the text. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {}

    @Override
    public boolean isPauseScreen() { return false; }
}
