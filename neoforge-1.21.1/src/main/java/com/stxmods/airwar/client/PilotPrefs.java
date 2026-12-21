/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Difficulty preset and first-flight tutorial flag (config/airwar_ui.properties). */
public final class PilotPrefs {
   public static final int NOVICE = 0, NORMAL = 1, PRO = 2;
   private static final Path FILE = Path.of("config", "airwar_ui.properties");
   private static final Properties P = new Properties();
   private static boolean loaded;

   private static synchronized Properties load() {
      if (!loaded) {
         loaded = true;
         try (InputStream in = Files.newInputStream(FILE)) {
            P.load(in);
         } catch (Exception ignored) {
         }
      }
      return P;
   }

   private static synchronized void save() {
      try {
         Files.createDirectories(FILE.getParent());
         try (OutputStream out = Files.newOutputStream(FILE)) {
            P.store(out, "AirWar interface");
         }
      } catch (Exception e) {
         System.err.println("[AirWar] cannot save interface settings: " + e);
      }
   }

   public static int level() {
      String v = load().getProperty("level", "0");
      return v.equals("2") ? PRO : v.equals("1") ? NORMAL : NOVICE;
   }

   public static void setLevel(int level) {
      load().setProperty("level", Integer.toString(level));
      save();
   }

   public static boolean tutorialDone() {
      return Boolean.parseBoolean(load().getProperty("tutorialDone", "false"));
   }

   public static void setTutorialDone(boolean done) {
      load().setProperty("tutorialDone", Boolean.toString(done));
      save();
   }
}
