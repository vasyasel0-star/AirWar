/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;

/** User-configurable keyboard binds for manually flown drones (saved to config/airwar_keybinds.properties). */
public final class KeyBinds {
   public static final int COUNT = 22;
   /** Long-range binds: PLANE..PLANE+7 mirror movement 0..7, then strike and camera. */
   public static final int PLANE = 12;
   public static final int PLANE_STRIKE = 20;
   public static final int PLANE_CAMERA = 21;
   /** Index of the first non-movement bind (movement binds are 0..7 and map to input mask bits). */
   public static final int MODE = 8;
   public static final int GROUP = 9;
   public static final int STRIKE = 10;
   public static final int CURSOR = 11;
   static final int[] DEF = new int[]{87, 65, 83, 68, 32, 340, 81, 69, 82, 71, 66, 342,
      87, 65, 83, 68, 32, 340, 81, 69, 66, 342};
   static final String[] ID = new String[]{"forward", "left", "back", "right", "up", "down", "q", "e", "mode", "group", "strike", "cursor",
      "p_forward", "p_left", "p_back", "p_right", "p_up", "p_down", "p_q", "p_e", "p_strike", "p_camera"};
   static final String[] RU = new String[]{
      "Вперёд / тангаж вниз", "Влево", "Назад / тангаж вверх", "Вправо", "Газ вверх / вверх", "Газ вниз / вниз", "Крен/рыскание влево (Q)", "Крен/рыскание вправо (E)",
      "Режим полёта", "Группа", "Удар", "Курсор скрыть/показать",
      "Тангаж вниз", "Курс влево", "Тангаж вверх", "Курс вправо", "Газ больше", "Газ меньше", "Рыскание влево", "Рыскание вправо", "Удар", "Свободная камера"
   };
   static final String[] EN = new String[]{
      "Forward / pitch down", "Left", "Back / pitch up", "Right", "Throttle up / up", "Throttle down / down", "Roll/yaw left (Q)", "Roll/yaw right (E)",
      "Flight mode", "Group", "Strike", "Hide/show cursor",
      "Pitch down", "Turn left", "Pitch up", "Turn right", "Throttle up", "Throttle down", "Yaw left", "Yaw right", "Strike", "Free camera"
   };
   private static final int[] keys = DEF.clone();
   private static boolean loaded;

   private KeyBinds() {
   }

   private static Path file() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("airwar_keybinds.properties");
   }

   private static synchronized void load() {
      if (loaded) {
         return;
      }

      loaded = true;

      try {
         Path p = file();
         if (Files.exists(p)) {
            Properties pr = new Properties();

            try (InputStream in = Files.newInputStream(p)) {
               pr.load(in);
            }

            for (int i = 0; i < COUNT; i++) {
               String v = pr.getProperty(ID[i]);
               if (v != null) {
                  keys[i] = Integer.parseInt(v.trim());
               }
            }
            // first start after the update: long-range binds take over the player's old ones
            for (int i = 0; i < 8; i++) {
               if (pr.getProperty(ID[PLANE + i]) == null) {
                  keys[PLANE + i] = keys[i];
               }
            }
            if (pr.getProperty(ID[PLANE_STRIKE]) == null) {
               keys[PLANE_STRIKE] = keys[STRIKE];
            }
         }
      } catch (Throwable t) {
         System.err.println("[AirWar] cannot read keybinds: " + t);
         System.arraycopy(DEF, 0, keys, 0, COUNT);
      }
   }

   private static synchronized void save() {
      try {
         Path p = file();
         Files.createDirectories(p.getParent());
         Properties pr = new Properties();

         for (int i = 0; i < COUNT; i++) {
            pr.setProperty(ID[i], Integer.toString(keys[i]));
         }

         try (OutputStream out = Files.newOutputStream(p)) {
            pr.store(out, "AirWar drone keyboard binds (GLFW key codes)");
         }
      } catch (Throwable t) {
         System.err.println("[AirWar] cannot save keybinds: " + t);
      }
   }

   public static int get(int i) {
      load();
      return keys[i];
   }

   /** Binds a key; if another action already uses it the two actions swap keys, so nothing is left unbound. */
   public static void set(int i, int key) {
      load();
      int old = keys[i];

      for (int j = 0; j < COUNT; j++) {
         if (j != i && (j >= PLANE) == (i >= PLANE) && keys[j] == key) {
            keys[j] = old;
         }
      }

      keys[i] = key;
      save();
   }

   public static void resetAll() {
      load();
      System.arraycopy(DEF, 0, keys, 0, COUNT);
      save();
   }

   /** Index of a movement bind (0..7) for a quadcopter or for a long-range UAV. */
   public static int move(boolean quad, int i) {
      return quad ? i : PLANE + i;
   }

   public static boolean isControl(int key) {
      load();

      for (int i = 0; i < 8; i++) {
         if (keys[i] == key || keys[PLANE + i] == key) {
            return true;
         }
      }

      return false;
   }

   public static String name(int key) {
      // Latin letters/digits always shown as on the keycap (GLFW would return Cyrillic "К" for R on a Russian layout)
      if ((key >= 65 && key <= 90) || (key >= 48 && key <= 57)) {
         return String.valueOf((char)key);
      }
      try {
         return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
      } catch (Throwable t) {
         return "Key " + key;
      }
   }
}
