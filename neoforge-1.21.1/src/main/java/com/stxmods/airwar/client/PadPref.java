/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public final class PadPref {
   private static final Properties PROPS = new Properties();
   private static boolean loaded;
   private final String key;
   private final Object def;
   private final int min;
   private final int max;
   private final int kind;
   private final Class<? extends Enum> et;
   public static final PadPref ROLL = axis("padBindRoll", PadAxis.RIGHT_STICK_X);
   public static final PadPref PITCH = axis("padBindPitch", PadAxis.RIGHT_STICK_Y);
   public static final PadPref YAW = axis("padBindYaw", PadAxis.LEFT_STICK_X);
   public static final PadPref THROTTLE = axis("padBindThrottle", PadAxis.LEFT_STICK_Y);
   public static final PadPref FORWARD = btn("padBindForward", PadButton.RT);
   public static final PadPref BRAKE = btn("padBindBrake", PadButton.LT);
   public static final PadPref SENS = num("padSensitivity", 60, 10, 200);
   public static final PadPref DEADZONE = num("padDeadzone", 10, 0, 40);
   public static final PadPref CURVE = num("padCurve", 40, 0, 100);
   public static final PadPref INVERT = new PadPref("padInvertPitch", Boolean.FALSE, 0, 0, 1, null);
   public static final PadPref LAYOUT = num("padLayout", 0, 0, 3);
   public static final PadPref HUE = num("uiHue", 215, 0, 420);

   private static File file() {
      return new File("config", "airwar-pad.properties");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try (FileInputStream var0 = new FileInputStream(file())) {
            PROPS.load(var0);
         } catch (Throwable var5) {
         }
      }
   }

   public static synchronized void flush() {
      try {
         File var0 = file();
         if (var0.getParentFile() != null) {
            var0.getParentFile().mkdirs();
         }

         try (FileOutputStream var1 = new FileOutputStream(var0)) {
            PROPS.store(var1, "AirWar gamepad and UI settings");
         }
      } catch (Throwable var6) {
         System.err.println("[AirWar] cannot save pad settings: " + var6);
      }
   }

   private PadPref(String var1, Object var2, int var3, int var4, int var5, Class<? extends Enum> var6) {
      this.key = var1;
      this.def = var2;
      this.min = var3;
      this.max = var4;
      this.kind = var5;
      this.et = var6;
   }

   private static PadPref num(String var0, int var1, int var2, int var3) {
      return new PadPref(var0, var1, var2, var3, 0, null);
   }

   private static PadPref axis(String var0, PadAxis var1) {
      return new PadPref(var0, var1, 0, 0, 2, PadAxis.class);
   }

   private static PadPref btn(String var0, PadButton var1) {
      return new PadPref(var0, var1, 0, 0, 2, PadButton.class);
   }

   public int min() {
      return this.min;
   }

   public int max() {
      return this.max;
   }

   public Object get() {
      load();
      String var1 = PROPS.getProperty(this.key);
      if (var1 == null) {
         return this.def;
      } else {
         try {
            switch (this.kind) {
               case 0:
                  return Math.max(this.min, Math.min(this.max, Integer.parseInt(var1.trim())));
               case 1:
                  return Boolean.parseBoolean(var1.trim());
               default:
                  return Enum.valueOf(this.et, var1.trim());
            }
         } catch (Throwable var3) {
            return this.def;
         }
      }
   }

   public int intValue() {
      return (Integer)this.get();
   }

   public boolean bool() {
      return (Boolean)this.get();
   }

   public void set(Object var1) {
      load();
      if (this.kind == 0 && var1 instanceof Number) {
         var1 = Math.max(this.min, Math.min(this.max, ((Number)var1).intValue()));
      }

      PROPS.setProperty(this.key, var1 instanceof Enum ? ((Enum)var1).name() : String.valueOf(var1));
      if (this == HUE) {
         Theme.invalidate();
      }
   }

   public void save() {
      flush();
   }

   public static double sens() {
      return (double)SENS.intValue() / 100.0;
   }

   public static double deadzone() {
      return (double)DEADZONE.intValue() / 100.0;
   }

   public static double curve() {
      return (double)CURVE.intValue() / 100.0;
   }

   public static boolean invert() {
      return INVERT.bool();
   }

   public static int layout() {
      return LAYOUT.intValue();
   }

   public static PadAxis roll() {
      return (PadAxis)ROLL.get();
   }

   public static PadAxis pitch() {
      return (PadAxis)PITCH.get();
   }

   public static PadAxis yaw() {
      return (PadAxis)YAW.get();
   }

   public static PadAxis throttle() {
      return (PadAxis)THROTTLE.get();
   }

   public static PadButton forward() {
      return (PadButton)FORWARD.get();
   }

   public static PadButton brake() {
      return (PadButton)BRAKE.get();
   }
}
