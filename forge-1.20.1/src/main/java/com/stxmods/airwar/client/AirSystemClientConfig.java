/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$EnumValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.PadAxis;
import com.stxmods.airwar.client.PadButton;
import com.stxmods.airwar.client.PadPref;
import net.minecraftforge.common.ForgeConfigSpec;

public final class AirSystemClientConfig {
    private static final ForgeConfigSpec.Builder BUILDER;
    private static final ForgeConfigSpec.IntValue ALARM_VOLUME;
    private static final ForgeConfigSpec.IntValue DRONE_VOLUME;
    private static final ForgeConfigSpec.IntValue CALL_VOLUME;
    private static final ForgeConfigSpec.IntValue MOUSE_SENSITIVITY;
    private static final ForgeConfigSpec.IntValue W_ASSIST;
    private static final PadPref PAD_SENS;
    private static final PadPref PAD_DEADZONE;
    private static final PadPref PAD_CURVE;
    private static final PadPref PAD_INVERT;
    private static final PadPref BIND_ROLL;
    private static final PadPref BIND_PITCH;
    private static final PadPref BIND_YAW;
    private static final PadPref BIND_THROTTLE;
    private static final PadPref BIND_FORWARD;
    private static final PadPref BIND_BRAKE;
    private static final ForgeConfigSpec.IntValue ARCADE_BANK;
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue ARCADE_BANK_STRAFE;
    private static final ForgeConfigSpec.IntValue ARCADE_BANK_PITCH;
    private static final PadPref PAD_LAYOUT;

    private AirSystemClientConfig() {
    }

    public static void markLoaded() {
    }

    private static float percent(ForgeConfigSpec.IntValue intValue, float f) {
        try {
            return (float)((Integer)intValue.get()).intValue() / 100.0f;
        }
        catch (RuntimeException runtimeException) {
            return f;
        }
    }

    public static float alarmVolume() {
        return AirSystemClientConfig.percent(ALARM_VOLUME, 1.0f);
    }

    public static float droneVolume() {
        return AirSystemClientConfig.percent(DRONE_VOLUME, 1.0f);
    }

    public static float callVolume() {
        return AirSystemClientConfig.percent(CALL_VOLUME, 1.0f);
    }

    public static float keyboardAcro() {
        return 1.0f;
    }

    public static float wAssist() {
        return AirSystemClientConfig.percent(W_ASSIST, 1.5f);
    }

    private static <E extends Enum<E>> E value(ForgeConfigSpec.EnumValue<E> enumValue, E e) {
        try {
            return (E)((Enum)enumValue.get());
        }
        catch (RuntimeException runtimeException) {
            return e;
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
        return AirSystemClientConfig.percent(ARCADE_BANK, 1.0f);
    }

    public static double mouseSensitivity(double d) {
        return AirSystemClientConfig.percent(MOUSE_SENSITIVITY, (float)d);
    }

    static {
        BIND_ROLL = PadPref.ROLL;
        BIND_PITCH = PadPref.PITCH;
        BIND_YAW = PadPref.YAW;
        BIND_THROTTLE = PadPref.THROTTLE;
        BIND_FORWARD = PadPref.FORWARD;
        BIND_BRAKE = PadPref.BRAKE;
        PAD_SENS = PadPref.SENS;
        PAD_DEADZONE = PadPref.DEADZONE;
        PAD_CURVE = PadPref.CURVE;
        PAD_INVERT = PadPref.INVERT;
        PAD_LAYOUT = PadPref.LAYOUT;
        BUILDER = new ForgeConfigSpec.Builder();
        ARCADE_BANK = BUILDER.comment("Arcade mode: visual camera bank in turns, in percent. 0 = off, negative = reversed").defineInRange("camera.arcadeBank", 100, -200, 200);
        ARCADE_BANK_STRAFE = BUILDER.comment("Arcade mode: visual camera roll when moving with A/D, in percent of the mouse-turn bank (100 = same strength as the mouse). Multiplied by the main Arcade camera bank setting. 0 = off, negative = reversed").defineInRange("camera.arcadeBankStrafe", 100, -200, 200);
        ARCADE_BANK_PITCH = BUILDER.comment("Arcade mode: visual camera nose tilt when moving with W/S, in percent of the mouse-turn bank (100 = same strength as the mouse). Multiplied by the main Arcade camera bank setting. 0 = off, negative = reversed").defineInRange("camera.arcadeBankPitch", 40, -200, 200);
        MOUSE_SENSITIVITY = BUILDER.comment("Acro (mouse) mode: sensitivity in percent. 100 = default").defineInRange("acro.mouseSensitivity", 100, 5, 500);
        W_ASSIST = BUILDER.comment("Acro (mouse) mode: steering assist while W is held, in percent. 100 = off (old behaviour)").defineInRange("acro.wAssistLevel", 150, 100, 400);
        ALARM_VOLUME = BUILDER.comment("Volume of sirens and the alarm button, 0-100% (on top of the Blocks slider)").defineInRange("volume.alarmVolume", 100, 0, 100);
        DRONE_VOLUME = BUILDER.comment("Volume of engines, launches and dives, 0-100% (on top of the Friendly Creatures slider)").defineInRange("volume.droneVolume", 100, 0, 100);
        CALL_VOLUME = BUILDER.comment("Volume of radio calls, beeps and radar locks, 0-100% (on top of the Players slider)").defineInRange("volume.callVolume", 100, 0, 100);
        SPEC = BUILDER.build();
    }

    public static float arcadeBankStrafe() {
        return AirSystemClientConfig.percent(ARCADE_BANK_STRAFE, 1.0f);
    }

    public static float arcadeBankPitch() {
        return AirSystemClientConfig.percent(ARCADE_BANK_PITCH, 1.0f);
    }

    public static int padLayout() {
        return PadPref.layout();
    }

   private static ForgeConfigSpec.IntValue pick(int id) {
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
