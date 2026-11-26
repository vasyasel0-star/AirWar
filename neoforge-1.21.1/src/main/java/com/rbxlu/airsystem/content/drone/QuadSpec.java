/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.content.drone;

import com.rbxlu.airsystem.client.FlightMode;
import com.rbxlu.airsystem.content.drone.DroneKind;

public record QuadSpec(float thrustToWeight, float rate, float yawRate, float uptilt, boolean selfLevel) {
    private final float uptilt;

    public static QuadSpec of(DroneKind droneKind) {
        if (droneKind == DroneKind.CARGO) {
            droneKind = DroneKind.VAMPIRE;
        }
        if (droneKind == DroneKind.QUEEN_HORNET) {
            droneKind = DroneKind.FPV_10;
        }
        if (droneKind == DroneKind.STRIZH) {
            droneKind = DroneKind.FPV_10;
        }
        if (droneKind == null) {
            return null;
        }
        return switch (droneKind.name()) {
            case "FPV_SCOUT" -> new QuadSpec(5.0f, 26.0f, 24.0f, 35.0f, false);
            case "FPV_7" -> new QuadSpec(3.2f, 24.0f, 22.0f, 30.0f, false);
            case "FPV_10" -> new QuadSpec(2.4f, 22.0f, 20.0f, 25.0f, false);
            case "VAMPIRE" -> new QuadSpec(1.8f, 18.0f, 16.0f, 0.0f, true);
            default -> null;
        };
    }

    public float hoverThrottle() {
        return 1.0f / this.thrustToWeight;
    }

    public float uptilt() {
        return FlightMode.getCameraPitch(this.uptilt);
    }
}

