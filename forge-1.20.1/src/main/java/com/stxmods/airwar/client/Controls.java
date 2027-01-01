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

    static final int EXIT = 0, MODE = 1, BOOM = 2, FIRE = 3, CAMERA = 4, THRUST = 5, BRAKE = 6;
    /** GLFW axes 0..5, then pairs: triggers, bumpers, d-pad left/right and up/down. */
    static final int AXIS_COUNT = 10;
    /** GLFW buttons, then the two triggers used as buttons. */
    static final int BUTTON_COUNT = GLFW.GLFW_GAMEPAD_BUTTON_LAST + 3;
    static final String[] BUTTON_ID = {"exit", "mode", "detonate", "fire", "camera", "thrust", "brake"};
    private static final int[] BUTTON_DEF = {1, 3, 2, 5, 4, 16, 15};
    static final int[] buttons = BUTTON_DEF.clone();

    static boolean pad = true, invert;
    static float padSens = 1f, deadzone = 0.1f, curve = 0.4f;
    /** Button names: 0 auto, 1 Xbox, 2 PlayStation. */
    static int layout;
    private static String name = "";

    private static GLFWGamepadState state;
    private static boolean connected, loaded;
    private static final boolean[] now = new boolean[BUTTON_COUNT];
    private static final boolean[] before = new boolean[BUTTON_COUNT];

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
            for (int i = 0; i < axes.length; i++) axes[i] = Math.floorMod(number(p, "axis." + AXIS_ID[i], axes[i]), AXIS_COUNT);
            for (int i = 0; i < buttons.length; i++) buttons[i] = Math.floorMod(number(p, "button." + BUTTON_ID[i], buttons[i]), now.length);
            pad = Boolean.parseBoolean(p.getProperty("pad", "true"));
            invert = Boolean.parseBoolean(p.getProperty("invert", "false"));
            padSens = number(p, "sens", 100) / 100f;
            deadzone = number(p, "deadzone", 10) / 100f;
            curve = number(p, "curve", 40) / 100f;
            layout = Math.floorMod(number(p, "layout", 0), 3);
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
        p.setProperty("curve", "" + Math.round(curve * 100));
        p.setProperty("layout", "" + layout);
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
        pad = true;
        invert = false;
        padSens = 1f;
        deadzone = 0.1f;
        curve = 0.4f;
        layout = 0;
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
                String found = GLFW.glfwGetGamepadName(id);
                name = found == null ? "Gamepad" : found;
                break;
            }
        }
        for (int i = 0; i <= GLFW.GLFW_GAMEPAD_BUTTON_LAST; i++) now[i] = connected && state.buttons(i) == GLFW.GLFW_PRESS;
        now[15] = connected && state.axes(4) > -0.3f;
        now[16] = connected && state.axes(5) > -0.3f;
    }

    static boolean connected() { return connected; }
    static String name() { return name; }
    static boolean isDown(int button) { return now[button]; }
    static boolean rawButton(int i) { return now[i] && !before[i]; }

    private static float pair(int plus, int minus) { return (now[plus] ? 1 : 0) - (now[minus] ? 1 : 0); }

    /** Position of an axis, up and right positive; single triggers go 0..1. */
    static float raw(int axis) {
        if (!connected) return 0;
        return switch (axis) {
            case 0, 2 -> state.axes(axis);
            case 1, 3 -> -state.axes(axis);
            case 4, 5 -> (state.axes(axis) + 1) / 2;
            case 6 -> (state.axes(5) - state.axes(4)) / 2;
            case 7 -> pair(5, 4);
            case 8 -> pair(12, 14);
            default -> pair(11, 13);
        };
    }

    private static boolean usable() {
        return pad && connected && Minecraft.getInstance().screen == null;
    }

    /** -1..1 after dead zone and response curve. */
    static float stick(int action) {
        if (!usable()) return 0;
        float v = raw(axes[action]);
        if (action == PITCH && invert) v = -v;
        float a = Math.abs(v);
        if (a <= deadzone) return 0;
        a = Math.min(1, (a - deadzone) / (1 - deadzone));
        return Math.signum(v) * ((1 - curve) * a + curve * a * a * a);
    }

    static boolean held(int action) { return usable() && now[buttons[action]]; }
    static boolean pressed(int action) { return usable() && rawButton(buttons[action]); }
}
