package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Flight keys and gamepad, kept in config/airwar-controls.properties. */
final class Controls {
    static final int FORWARD = 0, BACK = 1, LEFT = 2, RIGHT = 3, UP = 4, DOWN = 5;
    static final String[] KEY_ID = {"forward", "back", "left", "right", "up", "down"};
    private static final int[] KEY_DEF = {87, 83, 65, 68, 32, 340};
    static final int[] keys = KEY_DEF.clone();

    static final int ROLL = 0, PITCH = 1, YAW = 2, THROTTLE = 3;
    static final String[] AXIS_ID = {"roll", "pitch", "yaw", "throttle"};
    private static final int[] AXIS_DEF = {2, 3, 0, 1};
    static final int[] axes = AXIS_DEF.clone();

    static final int EXIT = 0, MODE = 1, BOOM = 2, FIRE = 3, CAMERA = 4;
    static final String[] BUTTON_ID = {"exit", "mode", "detonate", "fire", "camera"};
    private static final int[] BUTTON_DEF = {1, 3, 2, 5, 4};
    static final int[] buttons = BUTTON_DEF.clone();

    static boolean pad = true, invert;
    static float padSens = 1f, deadzone = 0.1f;

    private static GLFWGamepadState state;
    private static boolean connected, loaded;
    private static final boolean[] now = new boolean[GLFW.GLFW_GAMEPAD_BUTTON_LAST + 1];
    private static final boolean[] before = new boolean[GLFW.GLFW_GAMEPAD_BUTTON_LAST + 1];

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/airwar-controls.properties");
    }

    static void load() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(file())) return;
        try (InputStream in = Files.newInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < keys.length; i++) keys[i] = number(p, "key." + KEY_ID[i], keys[i]);
            for (int i = 0; i < axes.length; i++) axes[i] = Math.floorMod(number(p, "axis." + AXIS_ID[i], axes[i]), 6);
            for (int i = 0; i < buttons.length; i++) buttons[i] = Math.floorMod(number(p, "button." + BUTTON_ID[i], buttons[i]), now.length);
            pad = Boolean.parseBoolean(p.getProperty("pad", "true"));
            invert = Boolean.parseBoolean(p.getProperty("invert", "false"));
            padSens = number(p, "sens", 100) / 100f;
            deadzone = number(p, "deadzone", 10) / 100f;
        } catch (IOException e) {
            System.err.println("[AirWar] cannot read controls: " + e);
        }
    }

    private static int number(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, "" + def));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    static void save() {
        Properties p = new Properties();
        for (int i = 0; i < keys.length; i++) p.setProperty("key." + KEY_ID[i], "" + keys[i]);
        for (int i = 0; i < axes.length; i++) p.setProperty("axis." + AXIS_ID[i], "" + axes[i]);
        for (int i = 0; i < buttons.length; i++) p.setProperty("button." + BUTTON_ID[i], "" + buttons[i]);
        p.setProperty("pad", "" + pad);
        p.setProperty("invert", "" + invert);
        p.setProperty("sens", "" + Math.round(padSens * 100));
        p.setProperty("deadzone", "" + Math.round(deadzone * 100));
        try {
            Files.createDirectories(file().getParent());
            try (OutputStream out = Files.newOutputStream(file())) {
                p.store(out, "AirWar controls");
            }
        } catch (IOException e) {
            System.err.println("[AirWar] cannot save controls: " + e);
        }
    }

    static void resetKeys() {
        System.arraycopy(KEY_DEF, 0, keys, 0, keys.length);
        save();
    }

    static void resetPad() {
        System.arraycopy(AXIS_DEF, 0, axes, 0, axes.length);
        System.arraycopy(BUTTON_DEF, 0, buttons, 0, buttons.length);
        save();
    }

    static boolean down(int action) {
        load();
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && InputConstants.isKeyDown(mc.getWindow().getWindow(), keys[action]);
    }

    static float keyAxis(int plus, int minus) {
        return (down(plus) ? 1 : 0) - (down(minus) ? 1 : 0);
    }

    /** Reads the first gamepad; call once per tick before pressed() and held(). */
    static void poll() {
        load();
        System.arraycopy(now, 0, before, 0, now.length);
        connected = false;
        if (state == null) state = GLFWGamepadState.create();
        for (int id = 0; id <= GLFW.GLFW_JOYSTICK_LAST; id++) {
            if (GLFW.glfwJoystickIsGamepad(id) && GLFW.glfwGetGamepadState(id, state)) {
                connected = true;
                break;
            }
        }
        for (int i = 0; i < now.length; i++) now[i] = connected && state.buttons(i) == GLFW.GLFW_PRESS;
    }

    static boolean connected() { return connected; }
    static float raw(int axis) { return connected ? state.axes(axis) : 0; }
    static boolean rawButton(int i) { return now[i] && !before[i]; }

    private static boolean usable() {
        return pad && connected && Minecraft.getInstance().screen == null;
    }

    /** -1..1, up and right are positive. */
    static float stick(int action) {
        if (!usable()) return 0;
        int axis = axes[action];
        float v = state.axes(axis);
        if (axis >= 4) v = (v + 1) / 2; // triggers rest at -1
        else if (axis == 1 || axis == 3) v = -v;
        if (action == PITCH && invert) v = -v;
        float a = Math.abs(v);
        return a < deadzone ? 0 : Math.signum(v) * Math.min(1, (a - deadzone) / (1 - deadzone));
    }

    static boolean held(int action) { return usable() && now[buttons[action]]; }
    static boolean pressed(int action) { return usable() && rawButton(buttons[action]); }
}
