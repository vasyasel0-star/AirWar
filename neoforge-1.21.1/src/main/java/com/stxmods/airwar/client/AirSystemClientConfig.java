/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class AirSystemClientConfig {
   private static final Builder BUILDER = new Builder();
   private static final IntValue ALARM_VOLUME = BUILDER.comment("Volume of sirens and the alarm button, 0-100% (on top of the Blocks slider)")
      .defineInRange("volume.alarmVolume", 100, 0, 100);
   private static final IntValue DRONE_VOLUME = BUILDER.comment("Volume of engines, launches and dives, 0-100% (on top of the Friendly Creatures slider)")
      .defineInRange("volume.droneVolume", 100, 0, 100);
   private static final IntValue CALL_VOLUME = BUILDER.comment("Volume of radio calls, beeps and radar locks, 0-100% (on top of the Players slider)")
      .defineInRange("volume.callVolume", 100, 0, 100);
   private static final IntValue MOUSE_SENSITIVITY = BUILDER.comment("Acro (mouse) mode: sensitivity in percent. 100 = default")
      .defineInRange("acro.mouseSensitivity", 100, 5, 500);
   private static final IntValue W_ASSIST = BUILDER.comment("Acro (mouse) mode: steering assist while W is held, in percent. 100 = off (old behaviour)")
      .defineInRange("acro.wAssistLevel", 150, 100, 400);
   private static final PadPref PAD_SENS = PadPref.SENS;
   private static final PadPref PAD_DEADZONE = PadPref.DEADZONE;
   private static final PadPref PAD_CURVE = PadPref.CURVE;
   private static final PadPref PAD_INVERT = PadPref.INVERT;
   private static final PadPref BIND_ROLL = PadPref.ROLL;
   private static final PadPref BIND_PITCH = PadPref.PITCH;
   private static final PadPref BIND_YAW = PadPref.YAW;
   private static final PadPref BIND_THROTTLE = PadPref.THROTTLE;
   private static final PadPref BIND_FORWARD = PadPref.FORWARD;
   private static final PadPref BIND_BRAKE = PadPref.BRAKE;
   private static final IntValue ARCADE_BANK = BUILDER.comment("Arcade mode: visual camera bank in turns, in percent. 0 = off, negative = reversed")
      .defineInRange("camera.arcadeBank", 100, -200, 200);
   public static final ModConfigSpec SPEC = BUILDER.build();
   private static final IntValue ARCADE_BANK_STRAFE = BUILDER.comment(
         "Arcade mode: visual camera roll when moving with A/D, in percent of the mouse-turn bank (100 = same strength as the mouse). Multiplied by the main Arcade camera bank setting. 0 = off, negative = reversed"
      )
      .defineInRange("camera.arcadeBankStrafe", 100, -200, 200);
   private static final IntValue ARCADE_BANK_PITCH = BUILDER.comment(
         "Arcade mode: visual camera nose tilt when moving with W/S, in percent of the mouse-turn bank (100 = same strength as the mouse). Multiplied by the main Arcade camera bank setting. 0 = off, negative = reversed"
      )
      .defineInRange("camera.arcadeBankPitch", 40, -200, 200);
   private static final PadPref PAD_LAYOUT = PadPref.LAYOUT;

   private AirSystemClientConfig() {
   }

   public static void markLoaded() {
   }

   private static float percent(IntValue var0, float var1) {
      try {
         return (float)((Integer)var0.get()).intValue() / 100.0F;
      } catch (RuntimeException var3) {
         return var1;
      }
   }

   public static float alarmVolume() {
      return percent(ALARM_VOLUME, 1.0F);
   }

   public static float droneVolume() {
      return percent(DRONE_VOLUME, 1.0F);
   }

   public static float callVolume() {
      return percent(CALL_VOLUME, 1.0F);
   }

   public static float keyboardAcro() {
      return 1.0F;
   }

   public static float wAssist() {
      return percent(W_ASSIST, 1.5F);
   }

   private static <E extends Enum<E>> E value(EnumValue<E> var0, E var1) {
      try {
         return (E)var0.get();
      } catch (RuntimeException var3) {
         return (E)var1;
      }
   }

   public static double padSensitivity() {
      return PadPref.sens();
   }

   public static double padDeadzone() {
      return PadPref.deadzone();
   }

   public static double padCurve() {
      return PadPref.curve();
   }

   public static boolean padInvertPitch() {
      return PadPref.invert();
   }

   public static PadAxis bindRoll() {
      return PadPref.roll();
   }

   public static PadAxis bindPitch() {
      return PadPref.pitch();
   }

   public static PadAxis bindYaw() {
      return PadPref.yaw();
   }

   public static PadAxis bindThrottle() {
      return PadPref.throttle();
   }

   public static PadButton bindForward() {
      return PadPref.forward();
   }

   public static PadButton bindBrake() {
      return PadPref.brake();
   }

   public static float arcadeBank() {
      return percent(ARCADE_BANK, 1.0F);
   }

   public static double mouseSensitivity(double var0) {
      return (double)percent(MOUSE_SENSITIVITY, (float)var0);
   }

   public static float arcadeBankStrafe() {
      return percent(ARCADE_BANK_STRAFE, 1.0F);
   }

   public static float arcadeBankPitch() {
      return percent(ARCADE_BANK_PITCH, 1.0F);
   }

   public static int padLayout() {
      return PadPref.layout();
   }

   private static IntValue pick(int id) {
      return switch (id) {
         case 0 -> MOUSE_SENSITIVITY;
         case 1 -> ARCADE_BANK;
         case 2 -> DRONE_VOLUME;
         case 3 -> ALARM_VOLUME;
         default -> CALL_VOLUME;
      };
   }

   static int raw(int id) {
      try {
         return pick(id).get();
      } catch (RuntimeException e) {
         return 100;
      }
   }

   static void setRaw(int id, int value) {
      try {
         pick(id).set(value);
         pick(id).save();
      } catch (RuntimeException e) {
         System.err.println("[AirWar] cannot save setting: " + e);
      }
   }
}
