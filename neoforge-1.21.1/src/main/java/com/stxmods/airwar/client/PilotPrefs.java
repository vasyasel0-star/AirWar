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

/** First-flight tutorial flag (config/airwar_ui.properties). */
public final class PilotPrefs {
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
   /** Control hints at the bottom of the drone view. */
   public static boolean hints() {
      return Boolean.parseBoolean(load().getProperty("hints", "true"));
   }

   public static void setHints(boolean on) {
      load().setProperty("hints", Boolean.toString(on));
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
