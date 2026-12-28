package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * Engine sound instance for drones.
 * Fixed in 0.5.0: external sound now also plays for autopilot/flying unpiloted drones.
 */
public class EngineSound extends AbstractTickableSoundInstance {
    private final DroneEntity drone;
    /** true: what the pilot hears through the camera, false: what is heard outside. */
    private final boolean cam;

    public EngineSound(DroneEntity drone, boolean cam) {
        super(event(drone, cam), SoundSource.NEUTRAL, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom());
        this.drone = drone;
        this.cam = cam;
        this.looping = true;
        this.volume = 0.01f;
    }

    private static SoundEvent event(DroneEntity d, boolean cam) {
        if (d.droneType().id.startsWith("shahed") || d.droneType().id.equals("gerbera")) {
            return (cam ? AirWar.SND_SHAHED_CAM : AirWar.SND_SHAHED).get();
        }
        return switch (d.droneType().engine) {
            case FPV -> (cam ? AirWar.SND_FPV_CAM : AirWar.SND_FPV).get();
            case PISTON -> (cam ? AirWar.SND_PISTON_CAM : AirWar.SND_PISTON).get();
            case JET -> (cam ? AirWar.SND_JET_CAM : AirWar.SND_JET).get();
        };
    }

    @Override
    public boolean canStartSilent() { return true; }

    @Override
    public void tick() {
        if (drone.isRemoved() || cam && !drone.localPilot) {
            stop();
            return;
        }
        x = drone.getX();
        y = drone.getY();
        z = drone.getZ();
        double speed = Math.sqrt(drone.distanceToSqr(drone.xOld, drone.yOld, drone.zOld));
        boolean active = drone.isPiloted() || speed > 0.04;
        if (cam) {
            // Internal FPV mic: only when locally piloting in 1st person
            volume = (drone.localPilot && Settings.cameraMode == 0 && active) ? 0.9f : 0.001f;
        } else {
            // External sound: plays when flying (piloted by others, autopilot, or 3rd person view)
            boolean hearExternal = active && (!drone.localPilot || Settings.cameraMode != 0);
            volume = hearExternal ? Mth.clamp(0.45f + (float) speed * 0.45f, 0.35f, 1.4f) : 0.001f;
        }
        pitch = Mth.clamp(0.78f + (float) speed * 0.38f, 0.6f, 1.85f);
    }
}
