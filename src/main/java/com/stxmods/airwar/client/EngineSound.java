package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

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
        if (drone.isRemoved()) {
            stop();
            return;
        }
        x = drone.getX();
        y = drone.getY();
        z = drone.getZ();
        double speed = Math.sqrt(drone.distanceToSqr(drone.xOld, drone.yOld, drone.zOld));
        volume = drone.isPiloted() && drone.localPilot == cam ? 1.0f : 0.001f;
        pitch = Mth.clamp(0.8f + (float) speed * 0.35f, 0.6f, 1.8f);
    }
}
