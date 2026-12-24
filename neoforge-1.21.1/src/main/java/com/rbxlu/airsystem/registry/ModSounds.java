/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "airwar");
   public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_ALERT = register("siren_alert");
   public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_ALL_CLEAR = register("siren_all_clear");
   public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_BUTTON_CLICK = register("alarm_button_click");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_PISTON = register("drone_piston");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_JET = register("drone_jet");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_ELECTRIC = register("drone_electric");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_DIVE = register("drone_dive");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_LAUNCH = register("drone_launch");
   public static final DeferredHolder<SoundEvent, SoundEvent> ENGINE_FAILURE = register("engine_failure");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_BOXER = register("drone_boxer");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_SINGLE = register("drone_single");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_TURBOFAN = register("drone_turbofan");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_QUAD = register("drone_quad");
   public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_HEX = register("drone_hex");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_ROCKET = register("launch_rato");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_CATAPULT = register("launch_catapult");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_RUNWAY = register("launch_runway");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_ROTOR = register("launch_rotor");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAND_PARACHUTE = register("land_parachute");
   public static final DeferredHolder<SoundEvent, SoundEvent> TOUCHDOWN_SOFT = register("touchdown_soft");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAND_RUNWAY = register("land_runway");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAND_ROTOR = register("land_rotor");
   public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_NEAR = register("explosion_near");
   public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_DISTANT = register("explosion_distant");
   public static final DeferredHolder<SoundEvent, SoundEvent> WINDOW_SHATTER = register("window_shatter");
   public static final DeferredHolder<SoundEvent, SoundEvent> DEBRIS_FALL = register("debris_fall");
   public static final DeferredHolder<SoundEvent, SoundEvent> RADAR_LOCK = register("radar_lock");
   public static final DeferredHolder<SoundEvent, SoundEvent> REMOTE_BEEP = register("remote_beep");
   public static final DeferredHolder<SoundEvent, SoundEvent> REMOTE_ERROR = register("remote_error");
   public static final DeferredHolder<SoundEvent, SoundEvent> MAP_MARK = register("map_mark");
   public static final DeferredHolder<SoundEvent, SoundEvent> SILENCE = register("silence");
   public static final DeferredHolder<SoundEvent, SoundEvent> SHAHED_ENGINE = register("shahed_engine");
   public static final DeferredHolder<SoundEvent, SoundEvent> SHAHED_CAM = register("shahed_cam");
   public static final DeferredHolder<SoundEvent, SoundEvent> FPV_ENGINE = register("fpv_engine");
   public static final DeferredHolder<SoundEvent, SoundEvent> FPV_CAM = register("fpv_cam");
   public static final DeferredHolder<SoundEvent, SoundEvent> FPV_SHARP_ENGINE = register("fpv_sharp_engine");
   public static final DeferredHolder<SoundEvent, SoundEvent> FPV_SHARP_CAM = register("fpv_sharp_cam");
   public static final DeferredHolder<SoundEvent, SoundEvent> RC_JET_ENGINE = register("rc_jet_engine");
   public static final DeferredHolder<SoundEvent, SoundEvent> RC_JET_CAM = register("rc_jet_cam");
   public static final DeferredHolder<SoundEvent, SoundEvent> RC_PISTON_ENGINE = register("rc_piston_engine");
   public static final DeferredHolder<SoundEvent, SoundEvent> RC_PISTON_CAM = register("rc_piston_cam");
   public static final DeferredHolder<SoundEvent, SoundEvent> REMOTE_LINK = register("remote_link");
   public static final DeferredHolder<SoundEvent, SoundEvent> LAND_FPV_OFF = register("land_fpv_off");

   public static SoundEvent engine(DroneKind var0) {
        int rcx = recordedClass(var0);
        if (rcx == 3) {
            return (SoundEvent)FPV_SHARP_ENGINE.get();
        }
        if (rcx == 2) {
            return (SoundEvent)FPV_ENGINE.get();
        }
        if (rcx == 4) {
            return (SoundEvent)RC_JET_ENGINE.get();
        }
        if (rcx == 5) {
            return (SoundEvent)RC_PISTON_ENGINE.get();
        }
      if (var0 == DroneKind.BABA_YAGA) {
            return (SoundEvent)DRONE_HEX.get();
        }
        if (DroneKind.isCargo(var0)) {
         var0 = DroneKind.FPV_SCOUT;
      }
      return switch (var0) {
         case PALIANYTSIA, GERAN_3, GERAN_5 -> (SoundEvent)DRONE_JET.get();
         case S_70, FP_5 -> (SoundEvent)DRONE_TURBOFAN.get();
         case ORION, BAYRAKTAR_TB2, SHAHED_129, LIUTYI, TB_01, UJ_22 -> (SoundEvent)DRONE_BOXER.get();
         case ORLAN_10, ORLAN_30, GRANAT_4, BOBER -> (SoundEvent)DRONE_SINGLE.get();
         case SHAHED_131, SHAHED_136, SHAHED_107, SHAHED_101, GERAN_2 -> (SoundEvent)SHAHED_ENGINE.get();
         case GARPIYA_A1, GERBERA -> (SoundEvent)DRONE_PISTON.get();
         case FPV_7, FPV_10, STRIZH, FPV_SCOUT -> (SoundEvent)FPV_ENGINE.get();
         case VAMPIRE -> (SoundEvent)DRONE_HEX.get();
         default -> (SoundEvent)DRONE_ELECTRIC.get();
      };
   }

   /** 0 = ordinary synthetic engine, 1 = recorded Shahed, 2 = recorded FPV. */
   private static int recordedClass(DroneKind kind) {
        if (DroneKind.isCargo(kind)) {
            kind = DroneKind.FPV_SCOUT;
        }
        switch (kind) {
            case SHAHED_131: case SHAHED_136: case SHAHED_101: case SHAHED_107: case GERAN_2:
                return 1;
            // sharp racing-FPV recording (user-supplied "Single FPV quadcopter")
            case FPV_7: case FPV_10: case STRIZH:
                return 3;
            default:
                // electric drones -> recorded FPV loop; jets -> RC jet recording; piston planes -> An-2 recording
                switch (kind.getEngineSound()) {
                    case ELECTRIC: return 2;
                    case JET: return 4;
                    default: return 5;
                }
        }
    }

    /** Per-model pitch of the recorded loops: big/heavy drones sound lower, tiny FPVs higher. */
    public static float pitch(DroneKind kind) {
        if (DroneKind.isCargo(kind)) {
            return 0.82f;
        }
        switch (kind) {
            case FPV_7: return 1.08f;
            case FPV_10: return 0.97f;
            case STRIZH: return 1.15f;
            case FPV_SCOUT: return 1.0f;
            case VAMPIRE: return 0.85f;
            case QUEEN_HORNET: return 0.85f;
            case BABA_YAGA: return 0.78f;
            // jets
            case S_70: case FP_5: return 1.0f;
            case SHAHED_238: case GERAN_3: return 1.05f;
            case PALIANYTSIA: case GERAN_5: return 1.15f;
            // piston planes: bigger airframe -> lower tone
            case SHAHED_129: case BAYRAKTAR_TB2: case ORION: return 0.88f;
            case LIUTYI: case TB_01: return 0.95f;
            case ORLAN_10: case GRANAT_4: return 1.08f;
            case ORLAN_30: return 1.02f;
            case BOBER: case GERBERA: return 1.12f;
            default:
                return recordedClass(kind) == 2 ? 0.62f : 1.0f;
        }
    }

   /** In-camera loop (heard while the player watches through this drone) or null for other drones. */
   public static SoundEvent camera(DroneKind var0) {
      int var1 = recordedClass(var0);
      return var1 == 1 ? (SoundEvent)SHAHED_CAM.get() : (var1 == 3 ? (SoundEvent)FPV_SHARP_CAM.get() : (var1 == 2 ? (SoundEvent)FPV_CAM.get() : (var1 == 4 ? (SoundEvent)RC_JET_CAM.get() : (var1 == 5 ? (SoundEvent)RC_PISTON_CAM.get() : null))));
   }

   /** Initial volume of the outside loop = how far (x16 blocks) it can be heard. */
   public static float range(DroneKind var0) {
      int var1 = recordedClass(var0);
      return var1 == 1 ? 5.0F : (var1 == 3 ? 3.0f : (var1 == 2 ? 2.5f : (var1 == 4 ? 5.0f : (var1 == 5 ? 4.0f : 1.0f))));
   }

   public static SoundEvent launch(DroneKind var0) {
      return switch (var0.getLaunch()) {
         case ROCKET -> (SoundEvent)LAUNCH_ROCKET.get();
         case CATAPULT -> (SoundEvent)LAUNCH_CATAPULT.get();
         case RUNWAY -> (SoundEvent)LAUNCH_RUNWAY.get();
         case VERTICAL -> (SoundEvent)LAUNCH_ROTOR.get();
      };
   }

   public static SoundEvent touchdown(DroneKind var0) {
      return switch (var0.getRecovery()) {
         case RUNWAY -> (SoundEvent)LAND_RUNWAY.get();
         case VERTICAL -> (SoundEvent)LAND_ROTOR.get();
         default -> (SoundEvent)TOUCHDOWN_SOFT.get();
      };
   }

   private static DeferredHolder<SoundEvent, SoundEvent> register(String var0) {
      return SOUNDS.register(var0, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("airwar", var0)));
   }

   public static void register(IEventBus var0) {
      SOUNDS.register(var0);
   }

   private ModSounds() {
   }
}
