/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.lang.MatchException
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create((Registry)BuiltInRegistries.SOUND_EVENT, (String)"airwar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_ALERT = ModSounds.register("siren_alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_ALL_CLEAR = ModSounds.register("siren_all_clear");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_BUTTON_CLICK = ModSounds.register("alarm_button_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_PISTON = ModSounds.register("drone_piston");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_JET = ModSounds.register("drone_jet");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_ELECTRIC = ModSounds.register("drone_electric");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_DIVE = ModSounds.register("drone_dive");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_LAUNCH = ModSounds.register("drone_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENGINE_FAILURE = ModSounds.register("engine_failure");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_BOXER = ModSounds.register("drone_boxer");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_SINGLE = ModSounds.register("drone_single");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_TURBOFAN = ModSounds.register("drone_turbofan");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_QUAD = ModSounds.register("drone_quad");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRONE_HEX = ModSounds.register("drone_hex");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_ROCKET = ModSounds.register("launch_rato");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_CATAPULT = ModSounds.register("launch_catapult");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_RUNWAY = ModSounds.register("launch_runway");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH_ROTOR = ModSounds.register("launch_rotor");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAND_PARACHUTE = ModSounds.register("land_parachute");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOUCHDOWN_SOFT = ModSounds.register("touchdown_soft");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAND_RUNWAY = ModSounds.register("land_runway");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAND_ROTOR = ModSounds.register("land_rotor");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_NEAR = ModSounds.register("explosion_near");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_DISTANT = ModSounds.register("explosion_distant");
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDOW_SHATTER = ModSounds.register("window_shatter");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEBRIS_FALL = ModSounds.register("debris_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> RADAR_LOCK = ModSounds.register("radar_lock");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMOTE_BEEP = ModSounds.register("remote_beep");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMOTE_ERROR = ModSounds.register("remote_error");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAP_MARK = ModSounds.register("map_mark");
    public static final DeferredHolder<SoundEvent, SoundEvent> SILENCE = ModSounds.register("silence");

    public static SoundEvent engine(DroneKind droneKind) {
        if (droneKind == DroneKind.CARGO) {
            droneKind = DroneKind.FPV_SCOUT;
        }
        return switch (droneKind) {
            case SHAHED_238, GERAN_3 -> (SoundEvent)DRONE_JET.get();
            case PALIANYTSIA -> (SoundEvent)DRONE_TURBOFAN.get();
            case SHAHED_131, SHAHED_136, SHAHED_101, SHAHED_107, GERAN_2 -> (SoundEvent)DRONE_BOXER.get();
            case ORLAN_10, ORLAN_30, GRANAT_4, PD_2, GARPIYA_A1 -> (SoundEvent)DRONE_SINGLE.get();
            case ORION, S_70, LIUTYI, UJ_22, SHAHED_129, BAYRAKTAR_TB2 -> (SoundEvent)DRONE_PISTON.get();
            case FPV_7, FPV_10, FPV_SCOUT -> (SoundEvent)DRONE_QUAD.get();
            case VAMPIRE -> (SoundEvent)DRONE_HEX.get();
            default -> (SoundEvent)DRONE_ELECTRIC.get();
        };
    }

    public static SoundEvent launch(DroneKind droneKind) {
        return switch (droneKind.getLaunch()) {
            default -> throw new MatchException(null, null);
            case DroneKind.Launch.ROCKET -> (SoundEvent)LAUNCH_ROCKET.get();
            case DroneKind.Launch.CATAPULT -> (SoundEvent)LAUNCH_CATAPULT.get();
            case DroneKind.Launch.RUNWAY -> (SoundEvent)LAUNCH_RUNWAY.get();
            case DroneKind.Launch.VERTICAL -> (SoundEvent)LAUNCH_ROTOR.get();
        };
    }

    public static SoundEvent touchdown(DroneKind droneKind) {
        return switch (droneKind.getRecovery()) {
            case DroneKind.Recovery.RUNWAY -> (SoundEvent)LAND_RUNWAY.get();
            case DroneKind.Recovery.VERTICAL -> (SoundEvent)LAND_ROTOR.get();
            default -> (SoundEvent)TOUCHDOWN_SOFT.get();
        };
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String string) {
        return SOUNDS.register(string, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)string)));
    }

    public static void register(IEventBus iEventBus) {
        SOUNDS.register(iEventBus);
    }

    private ModSounds() {
    }
}

