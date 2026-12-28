package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** AirWar settings: general, flight keys, action keys, gamepad sticks and buttons. */
final class SettingsScreen extends PanelScreen {
    private static final String[] TABS = {"general", "flight", "keys", "sticks", "buttons"};
    private static int tab;
    private final Screen parent;
    /** Line waiting for a key, stick or button; -1 none. */
    private int listening = -1;
    private final float[] rest = new float[6];

    SettingsScreen(Screen parent) {
        super(Component.translatable("screen.airwar.tab.settings"));
        this.parent = parent;
        Controls.load();
    }

    private static KeyMapping[] mappings() {
        return new KeyMapping[]{Pilot.EXIT, Pilot.MODE, Pilot.BOOM, Pilot.CAMERA, Pilot.ASSIST, Pilot.NVG,
                Pilot.THERMAL, Pilot.FREELOOK, Pilot.LAND};
    }

    private static Component tr(String key, Object... args) { return Component.translatable("screen.airwar.set." + key, args); }
    private static Component onOff(boolean v) { return Component.translatable(v ? "options.on" : "options.off"); }

    @Override
    protected void init() {
        layout(7);
        int x = left + 8, w = W - 16, half = w / 2 - 2;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            button(tr("tab." + TABS[i]), x + i * (w / 5), top + 34, w / 5 - 2, () -> {
                tab = n;
                listening = -1;
                rebuildWidgets();
            }).active = tab != i;
        }
        int y = top + 34 + ROW;
        switch (tab) {
            case 0 -> {
                button(Component.translatable("screen.airwar.sensitivity", Math.round(Settings.sensitivity * 100)), x, y, w, () ->
                        change(() -> Settings.sensitivity = Settings.sensitivity >= 2.4f ? 0.3f : Mth.clamp(Settings.sensitivity + 0.1f, 0.3f, 2.5f)));
                button(Component.translatable("screen.airwar.tilt", Settings.cameraTilt), x, y + ROW, w, () ->
                        change(() -> Settings.cameraTilt = (Settings.cameraTilt + 5) % 50));
                button(Component.translatable(Settings.acroAssist ? "screen.airwar.assist.on" : "screen.airwar.assist.off"), x, y + 2 * ROW, w,
                        () -> change(() -> Settings.acroAssist = !Settings.acroAssist));
                button(Component.translatable("screen.airwar.hints", onOff(Settings.showHints)), x, y + 3 * ROW, w,
                        () -> change(() -> Settings.showHints = !Settings.showHints));
            }
            case 1 -> {
                for (int i = 0; i < Controls.keys.length; i++) {
                    Component name = InputConstants.Type.KEYSYM.getOrCreate(Controls.keys[i]).getDisplayName();
                    line(i, tr(Controls.KEY_ID[i]), name, x + i % 2 * (half + 4), y + i / 2 * ROW, half);
                }
                button(tr("reset"), x, y + 4 * ROW, w, () -> {
                    Controls.resetKeys();
                    rebuildWidgets();
                });
            }
            case 2 -> {
                KeyMapping[] all = mappings();
                for (int i = 0; i < all.length; i++) {
                    line(i, tr("key." + i), all[i].getTranslatedKeyMessage(),
                            x + i % 2 * (half + 4), y + i / 2 * ROW, half);
                }
            }
            case 3 -> {
                button(tr("pad", onOff(Controls.pad)), x, y, half, () -> pad(() -> Controls.pad = !Controls.pad));
                button(tr("invert", onOff(Controls.invert)), x + half + 4, y, half, () -> pad(() -> Controls.invert = !Controls.invert));
                button(tr("sens", Math.round(Controls.padSens * 100)), x, y + ROW, half, () ->
                        pad(() -> Controls.padSens = Controls.padSens >= 1.95f ? 0.3f : Controls.padSens + 0.1f));
                button(tr("deadzone", Math.round(Controls.deadzone * 100)), x + half + 4, y + ROW, half, () ->
                        pad(() -> Controls.deadzone = Controls.deadzone >= 0.29f ? 0.02f : Controls.deadzone + 0.04f));
                for (int i = 0; i < Controls.axes.length; i++) {
                    line(i, tr(Controls.AXIS_ID[i]), tr("axis", Controls.axes[i] + 1), x + i % 2 * (half + 4), y + (2 + i / 2) * ROW, half);
                }
                button(tr("reset"), x, y + 4 * ROW, w, () -> {
                    Controls.resetPad();
                    rebuildWidgets();
                });
            }
            default -> {
                for (int i = 0; i < Controls.buttons.length; i++) {
                    line(i, tr(Controls.BUTTON_ID[i]), tr("button", Controls.buttons[i] + 1), x + i % 2 * (half + 4), y + i / 2 * ROW, half);
                }
            }
        }
        button(Component.translatable("gui.back"), x, top + 34 + 6 * ROW, w, this::onClose);
    }

    private void line(int index, Component name, Component value, int x, int y, int w) {
        Component label = name.copy().append(": ").append(listening == index ? Component.literal("...") : value);
        button(label, x, y, w, () -> {
            listening = index;
            Controls.poll();
            for (int i = 0; i < 6; i++) rest[i] = Controls.raw(i);
            rebuildWidgets();
        });
    }

    private void change(Runnable r) {
        r.run();
        Settings.save();
        rebuildWidgets();
    }

    private void pad(Runnable r) {
        r.run();
        Controls.save();
        rebuildWidgets();
    }

    @Override
    public void tick() {
        if (tab < 3) return;
        Controls.poll();
        if (listening < 0) return;
        for (int i = 0; tab == 3 && i < 6; i++) {
            if (Math.abs(Controls.raw(i) - rest[i]) > 0.6f) {
                Controls.axes[listening] = i;
                finish();
                return;
            }
        }
        for (int i = 0; tab == 4 && i <= GLFW.GLFW_GAMEPAD_BUTTON_LAST; i++) {
            if (Controls.rawButton(i)) {
                Controls.buttons[listening] = i;
                finish();
                return;
            }
        }
    }

    private void finish() {
        listening = -1;
        Controls.save();
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (listening < 0) return super.keyPressed(key, scan, modifiers);
        if (key != GLFW.GLFW_KEY_ESCAPE) {
            if (tab == 1) {
                Controls.keys[listening] = key;
                Controls.save();
            } else if (tab == 2) {
                mappings()[listening].setKey(InputConstants.getKey(key, scan));
                minecraft.options.save();
                KeyMapping.resetMapping();
            }
        }
        listening = -1;
        rebuildWidgets();
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    protected Component hint() {
        if (tab >= 3 && !Controls.connected()) return tr("nopad");
        return tr(listening >= 0 ? "waiting" : "hint");
    }
}
