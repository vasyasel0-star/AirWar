package com.stxmods.airwar.client;

import com.stxmods.airwar.client.ui.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

/** Gamepad setup: device status, live sticks, bindings on one page and feel on the other. */
final class PadScreen extends Screen {
    private static final int AXES = 4, ROW = 20;
    private static final String[] XBOX = {"A", "B", "X", "Y", "LB", "RB", "Back", "Start", "Guide", "LS", "RS",
            "↑", "→", "↓", "←", "LT", "RT"};
    private static final String[] PS = {"✕", "○", "□", "△", "L1", "R1", "Share", "Options", "PS", "L3", "R3",
            "↑", "→", "↓", "←", "L2", "R2"};

    private final Screen parent;
    private boolean tuning;
    /** Binding that waits for input: 0..3 sticks, then buttons; -1 none. */
    private int listening = -1;
    /** Capture starts only after everything on the pad has been let go. */
    private boolean armed;
    private final float[] rest = new float[Controls.AXIS_COUNT];

    PadScreen(Screen parent) {
        super(Component.translatable("screen.airwar.pad.title"));
        this.parent = parent;
        Controls.load();
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("screen.airwar.pad." + key, args);
    }

    private static Component onOff(boolean v) { return Component.translatable(v ? "options.on" : "options.off"); }

    /** 1 Xbox, 2 PlayStation: chosen by hand, or guessed from the device name. */
    private static int style() {
        if (Controls.layout != 0) return Controls.layout;
        String n = Controls.name().toLowerCase(Locale.ROOT);
        return n.contains("playstation") || n.contains("dualshock") || n.contains("dualsense") || n.contains("sony")
                || n.contains("ps4") || n.contains("ps5") || n.contains("wireless controller") ? 2 : 1;
    }

    private static String button(int i) { return (style() == 2 ? PS : XBOX)[i]; }

    private static Component axis(int i) {
        return switch (i) {
            case 4 -> Component.literal(button(15));
            case 5 -> Component.literal(button(16));
            case 6 -> Component.literal(button(15) + " / " + button(16));
            case 7 -> Component.literal(button(4) + " / " + button(5));
            default -> tr("axis." + i);
        };
    }

    @Override
    protected void init() {
        int x = width / 2 - 154;
        if (!tuning) {
            int rows = AXES + Controls.buttons.length;
            for (int i = 0; i < rows; i++) {
                int n = i;
                Component name = i < AXES ? Component.translatable("screen.airwar.set." + Controls.AXIS_ID[i])
                        : Component.translatable("screen.airwar.set." + Controls.BUTTON_ID[i - AXES]);
                Component value = listening == i ? Component.literal("...")
                        : i < AXES ? axis(Controls.axes[i]) : Component.literal(button(Controls.buttons[i - AXES]));
                addRenderableWidget(FlatButton.flat(name.copy().append(": ").append(value), b -> listen(n))
                        .bounds(x + i % 2 * 156, 80 + i / 2 * ROW, 152, 18).build());
            }
        } else {
            addRenderableWidget(new IntSlider(x, 84, 308, 30, 200, Math.round(Controls.padSens * 100),
                    v -> Component.translatable("screen.airwar.set.sens", v), v -> Controls.padSens = v / 100f));
            addRenderableWidget(new IntSlider(x, 108, 308, 0, 30, Math.round(Controls.deadzone * 100),
                    v -> Component.translatable("screen.airwar.set.deadzone", v), v -> Controls.deadzone = v / 100f));
            addRenderableWidget(new IntSlider(x, 132, 308, 0, 100, Math.round(Controls.curve * 100),
                    v -> tr("curve", v), v -> Controls.curve = v / 100f));
            add(Component.translatable("screen.airwar.set.pad", onOff(Controls.pad)), x, 156, 152,
                    () -> Controls.pad = !Controls.pad);
            add(Component.translatable("screen.airwar.set.invert", onOff(Controls.invert)), x + 156, 156, 152,
                    () -> Controls.invert = !Controls.invert);
            add(tr("layout", Controls.layout == 0 ? tr("auto") : Component.literal(Controls.layout == 1 ? "Xbox" : "PlayStation")),
                    x, 180, 308, () -> Controls.layout = (Controls.layout + 1) % 3);
        }
        int y = 208;
        add(tr(tuning ? "page.bind" : "page.feel"), x, y, 120, () -> tuning = !tuning);
        add(Component.translatable("screen.airwar.set.reset"), x + 124, y, 90, Controls::resetPad);
        add(Component.translatable("gui.back"), x + 218, y, 90, this::onClose);
    }

    private void add(Component label, int x, int y, int w, Runnable action) {
        addRenderableWidget(FlatButton.flat(label, b -> {
            listening = -1;
            action.run();
            if (minecraft.screen == this) {
                Controls.save();
                rebuildWidgets();
            }
        }).bounds(x, y, w, 20).build());
    }

    private void listen(int n) {
        listening = listening == n ? -1 : n;
        armed = false;
        rebuildWidgets();
    }

    /** Axes that can be picked by moving them; single triggers are covered by the pair. */
    private static boolean pickable(int i) { return i != 4 && i != 5; }

    @Override
    public void tick() {
        Controls.poll();
        if (listening < 0 || !Controls.connected()) return;
        boolean idle = true;
        for (int i = 0; i < Controls.AXIS_COUNT; i++) {
            if (pickable(i) && Math.abs(Controls.raw(i)) > 0.4f) idle = false;
        }
        for (int i = 0; i < Controls.BUTTON_COUNT; i++) {
            if (Controls.isDown(i)) idle = false;
        }
        if (!armed) {
            armed = idle;
            if (armed) for (int i = 0; i < rest.length; i++) rest[i] = Controls.raw(i);
            return;
        }
        if (listening < AXES) {
            int best = -1;
            float most = 0.6f;
            for (int i = 0; i < Controls.AXIS_COUNT; i++) {
                float moved = Math.abs(Controls.raw(i) - rest[i]);
                if (pickable(i) && moved > most) {
                    most = moved;
                    best = i;
                }
            }
            if (best >= 0) finish(best);
        } else {
            for (int i = 0; i < Controls.BUTTON_COUNT; i++) {
                if (Controls.rawButton(i)) {
                    finish(i);
                    return;
                }
            }
        }
    }

    private void finish(int value) {
        if (listening < AXES) Controls.axes[listening] = value;
        else Controls.buttons[listening - AXES] = value;
        listening = -1;
        Controls.save();
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (listening >= 0 && key == GLFW.GLFW_KEY_ESCAPE) {
            listening = -1;
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void stick(GuiGraphics g, int x, int y, float h, float v) {
        g.fill(x - 19, y - 19, x + 19, y + 19, Theme.tint(0xFF77797D));
        g.fill(x - 18, y - 18, x + 18, y + 18, 0xFF0C0E11);
        g.fill(x - 18, y, x + 18, y + 1, 0xFF3A3D42);
        g.fill(x, y - 18, x + 1, y + 18, 0xFF3A3D42);
        int px = x + Math.round(h * 15), py = y - Math.round(v * 15);
        g.fill(px - 2, py - 2, px + 3, py + 3, Theme.tint(0xFFFFFFFF));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
        int cx = width / 2;
        g.drawCenteredString(font, title, cx, 8, Theme.tint(0xFFF2F4F6));
        boolean on = Controls.connected();
        g.drawCenteredString(font, on ? tr("found", Controls.name()) : tr("none"), cx, 20, on ? 0xFF38E58C : 0xFFFF5555);
        if (on) {
            stick(g, cx - 134, 52, Controls.raw(0), Controls.raw(1));
            stick(g, cx + 134, 52, Controls.raw(2), Controls.raw(3));
            StringBuilder held = new StringBuilder();
            for (int i = 0; i < Controls.BUTTON_COUNT; i++) {
                if (Controls.isDown(i)) held.append(held.length() == 0 ? "" : "  ").append(button(i));
            }
            g.drawCenteredString(font, held.toString(), cx, 42, Theme.tint(0xFFF2F4F6));
        }
        if (listening >= 0) g.drawCenteredString(font, tr("waiting"), cx, 62, 0xFFFFC845);
        super.render(g, mx, my, pt);
    }

    @Override
    public void onClose() {
        Controls.save();
        minecraft.setScreen(parent);
    }

    /** Drawn by hand at the start of render, so super.render must not blur over the text. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {}

    @Override
    public boolean isPauseScreen() { return false; }
}
