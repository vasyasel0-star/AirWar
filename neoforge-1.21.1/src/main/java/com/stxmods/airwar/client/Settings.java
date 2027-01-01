package com.stxmods.airwar.client;

import net.minecraft.client.Minecraft;

import java.io.*;
import java.nio.file.Files;
import java.util.Properties;

/** Pilot's settings, kept in config/airwar-client.properties. */
public final class Settings {
    public static float sensitivity = 1f;
    public static int cameraTilt = 20;
    /** 0 = FPV, 1 = 3rd person chase, 2 = 3rd person front/orbit */
    public static int cameraMode = 0;
    /** 3rd person camera distance in metres (2..24). */
    public static float thirdPersonDist = 5.5f;
    /** 0 = Tactical Green, 1 = Amber, 2 = White, 3 = Cyan */
    public static int hudTheme = 0;
    public static boolean showHints = true;
    /** Water drops and camera sway in rain. */
    public static boolean rainFx = true;
    /** Interface colour as a hue 1..360; 0 is the original white. */
    public static int accent;
    /** How heavy arcade turning gets near top speed: 0 not at all, 100 the most. */
    public static int arcadeTurn = 35;

    public static int hudColor() {
        return switch (hudTheme & 3) {
            case 1 -> 0xFFFFB02E;
            case 2 -> 0xFFF2F5F7;
            case 3 -> 0xFF3CE8FF;
            default -> 0xFF42FF8A;
        };
    }

    public static String hudThemeKey() {
        return switch (hudTheme & 3) {
            case 1 -> "screen.airwar.theme.amber";
            case 2 -> "screen.airwar.theme.white";
            case 3 -> "screen.airwar.theme.cyan";
            default -> "screen.airwar.theme.green";
        };
    }

    private static File file() {
        return new File(Minecraft.getInstance().gameDirectory, "config/airwar-client.properties");
    }

    public static void load() {
        File f = file();
        if (!f.exists()) return;
        try (InputStream in = Files.newInputStream(f.toPath())) {
            Properties p = new Properties();
            p.load(in);
            sensitivity = clamp(parseFloat(p.getProperty("sensitivity"), 1f), 0.3f, 2.5f);
            cameraTilt = Math.max(0, Math.min(45, parseInt(p.getProperty("cameraTilt"), 20)));
            cameraMode = Math.max(0, Math.min(2, parseInt(p.getProperty("cameraMode"), 0)));
            thirdPersonDist = clamp(parseFloat(p.getProperty("thirdPersonDist"), 5.5f), 3f, 40f);
            hudTheme = Math.max(0, Math.min(3, parseInt(p.getProperty("hudTheme"), 0)));
            showHints = Boolean.parseBoolean(p.getProperty("showHints", "true"));
            rainFx = Boolean.parseBoolean(p.getProperty("rainFx", "true"));
            accent = Math.max(0, Math.min(360, parseInt(p.getProperty("accent"), 0)));
            arcadeTurn = Math.max(0, Math.min(100, parseInt(p.getProperty("arcadeTurn"), 35)));
        } catch (IOException ignored) {
            // first start: defaults
        }
    }

    public static void save() {
        File f = file();
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        Properties p = new Properties();
        p.setProperty("sensitivity", Float.toString(sensitivity));
        p.setProperty("cameraTilt", Integer.toString(cameraTilt));
        p.setProperty("cameraMode", Integer.toString(cameraMode));
        p.setProperty("thirdPersonDist", Float.toString(thirdPersonDist));
        p.setProperty("hudTheme", Integer.toString(hudTheme));
        p.setProperty("showHints", Boolean.toString(showHints));
        p.setProperty("rainFx", Boolean.toString(rainFx));
        p.setProperty("accent", Integer.toString(accent));
        p.setProperty("arcadeTurn", Integer.toString(arcadeTurn));
        try (OutputStream out = Files.newOutputStream(f.toPath())) {
            p.store(out, "AirWar Client Settings");
        } catch (IOException e) {
            System.err.println("[AirWar] cannot save settings: " + e);
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float parseFloat(String s, float def) {
        if (s == null) return def;
        try { return Float.parseFloat(s); } catch (NumberFormatException e) { return def; }
    }

    private static int parseInt(String s, int def) {
        if (s == null) return def;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }
}
