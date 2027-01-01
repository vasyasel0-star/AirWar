package com.stxmods.airwar.client;

import com.stxmods.airwar.client.ui.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Small dark window in the middle of the screen with a white top edge. */
abstract class PanelScreen extends Screen {
    protected static final int W = 280, ROW = 24;
    protected int left, top, panelHeight;

    PanelScreen(Component title) {
        super(title);
    }

    protected void layout(int rows) {
        panelHeight = 34 + rows * ROW + 12;
        left = (width - W) / 2;
        top = Math.max(8, (height - panelHeight) / 2 - 10);
    }

    protected Button button(Component label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(FlatButton.flat(label, b -> action.run()).bounds(x, y, w, 20).build());
    }

    protected abstract Component hint();

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
        g.fill(left, top, left + W, top + panelHeight, 0xF016181D);
        g.fill(left, top, left + W, top + 1, Theme.tint(0xFFFFFFFF));
        g.drawCenteredString(font, title, width / 2, top + 13, Theme.tint(0xFFF2F4F6));
        super.render(g, mx, my, pt);
        Hints.draw(g, top + panelHeight, null, hint());
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** The screen dims the world itself; vanilla's blur would be painted over the panel. */
    @Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {}
}
