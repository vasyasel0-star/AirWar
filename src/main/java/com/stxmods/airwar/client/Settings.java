package com.stxmods.airwar.client;

import net.minecraft.client.Minecraft;

import java.io.*;
import java.nio.file.Files;
import java.util.Properties;

/** Pilot's settings, kept in config/airwar-client.properties. */
public final class Settings {
    public static float sensitivity = 1f;
    public static int cameraTilt = 20;

    private static File file() { return new File(Minecraft.getInstance().gameDirectory, "config/airwar-client.properties"); }

    public static void load() {
        try (InputStream in = Files.newInputStream(file().toPath())) {
            Properties p = new Properties();
            p.load(in);
            sensitivity = Float.parseFloat(p.getProperty("sensitivity", "1"));
            cameraTilt = Integer.parseInt(p.getProperty("cameraTilt", "20"));
        } catch (IOException | NumberFormatException ignored) {
            // first start: defaults
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("sensitivity", Float.toString(sensitivity));
        p.setProperty("cameraTilt", Integer.toString(cameraTilt));
        try (OutputStream out = Files.newOutputStream(file().toPath())) {
            p.store(out, "AirWar");
        } catch (IOException e) {
            System.err.println("[AirWar] cannot save settings: " + e);
        }
    }
}
