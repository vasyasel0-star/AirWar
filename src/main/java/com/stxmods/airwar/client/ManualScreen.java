package com.stxmods.airwar.client;

import com.stxmods.airwar.client.ui.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Clean tactical flight manual screen documenting all AirWar 0.5.0 standalone controls and gear. */
public class ManualScreen extends Screen {
    private int page = 0;

    public ManualScreen() {
        super(Component.translatable("screen.airwar.manual.title"));
    }

    @Override
    protected void init() {
        int bw = 80, y = height / 2 + 78;
        addRenderableWidget(FlatButton.flat(Component.literal("<"), b -> { page = Math.max(0, page - 1); })
                .bounds(width / 2 - bw - 10, y, bw, 20).build());
        addRenderableWidget(FlatButton.flat(Component.literal(">"), b -> { page = Math.min(2, page + 1); })
                .bounds(width / 2 + 10, y, bw, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int cw = 320, ch = 190;
        int x = (width - cw) / 2, y = (height - ch) / 2 - 6;
        g.fill(x, y, x + cw, y + ch, 0xF0141A1E);
        g.fill(x, y, x + cw, y + 2, 0xFF42FF8A);
        g.fill(x, y + ch - 2, x + cw, y + ch, 0xFF42FF8A);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFF42FF8A);
        g.drawString(font, (page + 1) + " / 3", x + cw - 30, y + 8, 0xFF9AA7AE);

        String[] lines = switch (page) {
            case 0 -> new String[]{
                    "screen.airwar.manual.p1.h",
                    "screen.airwar.manual.p1.1",
                    "screen.airwar.manual.p1.2",
                    "screen.airwar.manual.p1.3",
                    "screen.airwar.manual.p1.4",
                    "screen.airwar.manual.p1.5",
                    "screen.airwar.manual.p1.6",
                    "screen.airwar.manual.p1.7"
            };
            case 1 -> new String[]{
                    "screen.airwar.manual.p2.h",
                    "screen.airwar.manual.p2.1",
                    "screen.airwar.manual.p2.2",
                    "screen.airwar.manual.p2.3",
                    "screen.airwar.manual.p2.4",
                    "screen.airwar.manual.p2.5",
                    "screen.airwar.manual.p2.6"
            };
            default -> new String[]{
                    "screen.airwar.manual.p3.h",
                    "screen.airwar.manual.p3.1",
                    "screen.airwar.manual.p3.2",
                    "screen.airwar.manual.p3.3",
                    "screen.airwar.manual.p3.4",
                    "screen.airwar.manual.p3.5"
            };
        };

        int ly = y + 28;
        for (int i = 0; i < lines.length; i++) {
            int color = i == 0 ? 0xFFFFD166 : 0xFFD9E2E5;
            g.drawString(font, Component.translatable(lines[i]), x + 14, ly, color);
            ly += i == 0 ? 18 : 15;
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
