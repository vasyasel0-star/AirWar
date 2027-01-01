package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** Engine loop: either the one heard outside (3D) or the one heard through the camera. */
public class EngineSound extends AbstractTickableSoundInstance {
    private final DroneEntity drone;
    private final boolean cam;
    private int quiet;

    public EngineSound(DroneEntity drone, boolean cam) {
        super(event(drone.droneType(), cam), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.drone = drone;
        this.cam = cam;
        this.looping = true;
        // the audible distance is fixed from the volume at start, so start the outside loop loud
        this.volume = cam ? 0.001f : 1f;
        if (cam) {
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        } else {
            this.x = drone.getX();
            this.y = drone.getY();
            this.z = drone.getZ();
        }
    }

    private static SoundEvent event(DroneType t, boolean cam) {
        // Shahed 129 is a different, propeller reconnaissance UAV, so match the loitering ones by id
        if (t.id.equals("shahed_101") || t.id.equals("shahed_107") || t.id.equals("shahed_131")
                || t.id.equals("shahed_136") || t.id.equals("geran_2") || t.id.equals("gerbera")) {
            return (cam ? AirWar.SND_SHAHED_CAM : AirWar.SND_SHAHED).get();
        }
        if (t.id.equals("fpv_7") || t.id.equals("fpv_10") || t.id.equals("strizh")) {
            return (cam ? AirWar.SND_SHARP_CAM : AirWar.SND_SHARP).get();
        }
        return switch (t.engine) {
            case FPV -> (cam ? AirWar.SND_FPV_CAM : AirWar.SND_FPV).get();
            case PISTON -> (cam ? AirWar.SND_PISTON_CAM : AirWar.SND_PISTON).get();
            case JET -> (cam ? AirWar.SND_JET_CAM : AirWar.SND_JET).get();
        };
    }

    /** Heavier airframes sound lower. */
    private static float tone(DroneType t) {
        return switch (t.id) {
            case "fpv_7" -> 1.08f;
            case "strizh" -> 1.15f;
            case "vampire", "queen_hornet" -> 0.85f;
            case "shahed_129", "bayraktar_tb2", "orion" -> 0.88f;
            case "liutyi", "tb_01" -> 0.95f;
            case "orlan_10", "granat_4" -> 1.08f;
            case "bober", "gerbera" -> 1.12f;
            case "baba_yaga" -> 0.75f;
            case "cargo_drone" -> 0.82f;
            case "palianytsia", "geran_5" -> 1.15f;
            default -> 1f;
        };
    }

    static boolean running(DroneEntity d) {
        return d.isPiloted() || d.distanceToSqr(d.xOld, d.yOld, d.zOld) > 0.0016;
    }

    @Override
    public boolean canStartSilent() { return true; }

    @Override
    public void tick() {
        if (drone.isRemoved() || cam && !drone.localView) {
            stop();
            return;
        }
        double speed = Math.sqrt(drone.distanceToSqr(drone.xOld, drone.yOld, drone.zOld));
        boolean active = running(drone);
        boolean inside = drone.localView && Pilot.view() == 0;
        if (cam) {
            volume = inside && active ? 0.8f : 0.001f;
        } else {
            quiet = active ? 0 : quiet + 1;
            if (quiet > 40) {
                stop();
                return;
            }
            x = drone.getX();
            y = drone.getY();
            z = drone.getZ();
            volume = active && !inside ? Mth.clamp(0.7f + (float) speed * 0.3f, 0.7f, 1f) : 0.001f;
        }
        float power = drone.localView ? Pilot.throttle() : drone.throttle();
        if (drone.droneType().wheeled() && power < 0.01f) volume = 0.001f; // engine shut down
        float rpm = drone.droneType().quad ? (cam ? 0.75f + power * 0.6f : 0.85f + (float) speed * 0.25f)
                : 0.65f + power * 0.5f;
        pitch = Mth.clamp(rpm * tone(drone.droneType()), 0.6f, 1.9f);
    }
}
