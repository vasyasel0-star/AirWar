package com.stxmods.airwar.client;

import com.stxmods.airwar.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The radar station: a scope with north at the top, a list of contacts and the alarm switch. */
public final class RadarScreen extends Screen {
    private static final int SCOPE = 70;
    private Net.RadarData data;
    private Button alarm;
    private int ticks;

    private RadarScreen(Net.RadarData data) {
        super(Component.translatable("screen.airwar.radar.title"));
        this.data = data;
    }

    static void show(Net.RadarData data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof RadarScreen open) {
            open.data = data;
            open.label();
        } else if (mc.screen == null) {
            mc.setScreen(new RadarScreen(data));
        }
    }

    @Override
    protected void init() {
        alarm = addRenderableWidget(Button.builder(Component.empty(),
                b -> Net.toServer(new Net.RadarAsk(data.pos(), true))).bounds(width / 2 - 100, height / 2 + 82, 200, 20).build());
        label();
    }

    private void label() {
        if (alarm != null) alarm.setMessage(Component.translatable(data.alarm() ? "screen.airwar.radar.on" : "screen.airwar.radar.off"));
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) Net.toServer(new Net.RadarAsk(data.pos(), false));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        int left = width / 2 - 150, top = height / 2 - 100;
        g.fill(left, top, left + 300, top + 208, 0xF010151A);
        g.drawString(font, title, left + 8, top + 7, Theme.tint(0xFFFFFFFF));
        int cx = left + 8 + SCOPE, cy = top + 22 + SCOPE;
        g.fill(cx - SCOPE, cy - SCOPE, cx + SCOPE, cy + SCOPE, 0xFF06140C);
        for (int ring = 1; ring <= 2; ring++) {
            int r = SCOPE * ring / 2 - 2;
            for (int a = 0; a < 90; a++) {
                double rad = a * Math.PI / 45;
                int x = cx + (int) (Math.cos(rad) * r), y = cy + (int) (Math.sin(rad) * r);
                g.fill(x, y, x + 1, y + 1, Theme.tint(0xFF2E7D4F));
            }
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, Theme.tint(0xFFFFFFFF));
        g.drawCenteredString(font, Component.translatable("screen.airwar.radar.north"), cx, cy - SCOPE + 3, Theme.tint(0xFF2E7D4F));
        int row = top + 22, listX = left + 156;
        for (Net.Contact c : data.contacts()) {
            double scale = (SCOPE - 4) / com.stxmods.airwar.block.AlarmRadarBlock.RANGE;
            int x = cx + (int) Math.max(-SCOPE + 2, Math.min(SCOPE - 3, c.x() * scale));
            int y = cy + (int) Math.max(-SCOPE + 2, Math.min(SCOPE - 3, c.z() * scale));
            g.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFF4433);
            if (row < top + 158) {
                int dist = (int) Math.sqrt((double) c.x() * c.x() + (double) c.z() * c.z());
                g.drawString(font, font.plainSubstrByWidth(Component.translatable("item.airwar." + c.kind()).getString(), 90),
                        listX, row, Theme.tint(0xFFE0E6EA));
                g.drawString(font, dist + " m  " + (c.y() >= 0 ? "+" : "") + c.y(), listX + 94, row, Theme.tint(0xFF9AA7AE));
                row += 11;
            }
        }
        if (data.contacts().isEmpty()) g.drawString(font, Component.translatable("msg.airwar.radar.clear"), listX, row, Theme.tint(0xFF42FF8A));
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** The screen dims the world itself; vanilla's blur would be painted over the panel. */
    @Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {}
}
