/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.lang.MatchException
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, (String)"airwar");
    public static final RegistryObject<SoundEvent> SIREN_ALERT = ModSounds.register("siren_alert");
    public static final RegistryObject<SoundEvent> SIREN_ALL_CLEAR = ModSounds.register("siren_all_clear");
    public static final RegistryObject<SoundEvent> ALARM_BUTTON_CLICK = ModSounds.register("alarm_button_click");
    public static final RegistryObject<SoundEvent> DRONE_PISTON = ModSounds.register("drone_piston");
    public static final RegistryObject<SoundEvent> DRONE_JET = ModSounds.register("drone_jet");
    public static final RegistryObject<SoundEvent> DRONE_ELECTRIC = ModSounds.register("drone_electric");
    public static final RegistryObject<SoundEvent> DRONE_DIVE = ModSounds.register("drone_dive");
    public static final RegistryObject<SoundEvent> DRONE_LAUNCH = ModSounds.register("drone_launch");
    public static final RegistryObject<SoundEvent> ENGINE_FAILURE = ModSounds.register("engine_failure");
    public static final RegistryObject<SoundEvent> DRONE_BOXER = ModSounds.register("drone_boxer");
    public static final RegistryObject<SoundEvent> DRONE_SINGLE = ModSounds.register("drone_single");
    public static final RegistryObject<SoundEvent> DRONE_TURBOFAN = ModSounds.register("drone_turbofan");
    public static final RegistryObject<SoundEvent> DRONE_QUAD = ModSounds.register("drone_quad");
    public static final RegistryObject<SoundEvent> DRONE_HEX = ModSounds.register("drone_hex");
    public static final RegistryObject<SoundEvent> LAUNCH_ROCKET = ModSounds.register("launch_rato");
    public static final RegistryObject<SoundEvent> LAUNCH_CATAPULT = ModSounds.register("launch_catapult");
    public static final RegistryObject<SoundEvent> LAUNCH_RUNWAY = ModSounds.register("launch_runway");
    public static final RegistryObject<SoundEvent> LAUNCH_ROTOR = ModSounds.register("launch_rotor");
    public static final RegistryObject<SoundEvent> LAND_PARACHUTE = ModSounds.register("land_parachute");
    public static final RegistryObject<SoundEvent> TOUCHDOWN_SOFT = ModSounds.register("touchdown_soft");
    public static final RegistryObject<SoundEvent> LAND_RUNWAY = ModSounds.register("land_runway");
    public static final RegistryObject<SoundEvent> LAND_ROTOR = ModSounds.register("land_rotor");
    public static final RegistryObject<SoundEvent> EXPLOSION_NEAR = ModSounds.register("explosion_near");
    public static final RegistryObject<SoundEvent> EXPLOSION_DISTANT = ModSounds.register("explosion_distant");
    public static final RegistryObject<SoundEvent> WINDOW_SHATTER = ModSounds.register("window_shatter");
    public static final RegistryObject<SoundEvent> DEBRIS_FALL = ModSounds.register("debris_fall");
    public static final RegistryObject<SoundEvent> RADAR_LOCK = ModSounds.register("radar_lock");
    public static final RegistryObject<SoundEvent> REMOTE_BEEP = ModSounds.register("remote_beep");
    public static final RegistryObject<SoundEvent> REMOTE_ERROR = ModSounds.register("remote_error");
    public static final RegistryObject<SoundEvent> MAP_MARK = ModSounds.register("map_mark");
    public static final RegistryObject<SoundEvent> SILENCE = ModSounds.register("silence");
    public static final RegistryObject<SoundEvent> SHAHED_ENGINE = ModSounds.register("shahed_engine");
    public static final RegistryObject<SoundEvent> SHAHED_CAM = ModSounds.register("shahed_cam");
    public static final RegistryObject<SoundEvent> FPV_ENGINE = ModSounds.register("fpv_engine");
    public static final RegistryObject<SoundEvent> FPV_CAM = ModSounds.register("fpv_cam");
    public static final RegistryObject<SoundEvent> FPV_SHARP_ENGINE = ModSounds.register("fpv_sharp_engine");
    public static final RegistryObject<SoundEvent> FPV_SHARP_CAM = ModSounds.register("fpv_sharp_cam");
    public static final RegistryObject<SoundEvent> RC_JET_ENGINE = ModSounds.register("rc_jet_engine");
    public static final RegistryObject<SoundEvent> RC_JET_CAM = ModSounds.register("rc_jet_cam");
    public static final RegistryObject<SoundEvent> RC_PISTON_ENGINE = ModSounds.register("rc_piston_engine");
    public static final RegistryObject<SoundEvent> RC_PISTON_CAM = ModSounds.register("rc_piston_cam");
    public static final RegistryObject<SoundEvent> REMOTE_LINK = ModSounds.register("remote_link");
    public static final RegistryObject<SoundEvent> LAND_FPV_OFF = ModSounds.register("land_fpv_off");

    public static SoundEvent engine(DroneKind droneKind) {
        int rcx = recordedClass(droneKind);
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
        if (droneKind == DroneKind.BABA_YAGA) {
            return (SoundEvent)DRONE_HEX.get();
        }
        if (DroneKind.isCargo(droneKind)) {
            droneKind = DroneKind.FPV_SCOUT;
        }
        return switch (droneKind) {
            case SHAHED_238, GERAN_3, GERAN_5 -> (SoundEvent)DRONE_JET.get();
            case PALIANYTSIA, FP_5 -> (SoundEvent)DRONE_TURBOFAN.get();
            case SHAHED_131, SHAHED_136, SHAHED_101, SHAHED_107, GERAN_2 -> (SoundEvent)SHAHED_ENGINE.get();
            case ORLAN_10, ORLAN_30, GRANAT_4, GARPIYA_A1 -> (SoundEvent)DRONE_SINGLE.get();
            case ORION, S_70, LIUTYI, TB_01, UJ_22, SHAHED_129, BAYRAKTAR_TB2 -> (SoundEvent)DRONE_PISTON.get();
            case FPV_7, FPV_10, FPV_SCOUT -> (SoundEvent)FPV_ENGINE.get();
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
    public static SoundEvent camera(DroneKind droneKind) {
        int n = ModSounds.recordedClass(droneKind);
        return n == 1 ? (SoundEvent)SHAHED_CAM.get() : (n == 3 ? (SoundEvent)FPV_SHARP_CAM.get() : (n == 2 ? (SoundEvent)FPV_CAM.get() : (n == 4 ? (SoundEvent)RC_JET_CAM.get() : (n == 5 ? (SoundEvent)RC_PISTON_CAM.get() : null))));
    }

    /** Initial volume of the outside loop = how far (x16 blocks) it can be heard. */
    public static float range(DroneKind droneKind) {
        int n = ModSounds.recordedClass(droneKind);
        return n == 1 ? 5.0f : (n == 3 ? 3.0f : (n == 2 ? 2.5f : (n == 4 ? 5.0f : (n == 5 ? 4.0f : 1.0f))));
    }

    public static SoundEvent launch(DroneKind droneKind) {
        return switch (droneKind.getLaunch()) {
            default -> throw new IllegalStateException();
            case ROCKET -> (SoundEvent)LAUNCH_ROCKET.get();
            case CATAPULT -> (SoundEvent)LAUNCH_CATAPULT.get();
            case RUNWAY -> (SoundEvent)LAUNCH_RUNWAY.get();
            case VERTICAL -> (SoundEvent)LAUNCH_ROTOR.get();
        };
    }

    public static SoundEvent touchdown(DroneKind droneKind) {
        return switch (droneKind.getRecovery()) {
            case RUNWAY -> (SoundEvent)LAND_RUNWAY.get();
            case VERTICAL -> (SoundEvent)LAND_ROTOR.get();
            default -> (SoundEvent)TOUCHDOWN_SOFT.get();
        };
    }

    private static RegistryObject<SoundEvent> register(String string) {
        return SOUNDS.register(string, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation((String)"airwar", (String)string)));
    }

    public static void register(IEventBus iEventBus) {
        SOUNDS.register(iEventBus);
    }

    private ModSounds() {
    }
}

