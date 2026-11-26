/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 */
package com.rbxlu.airsystem.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.util.Mth;

public record DroneParts(int frames, int engines) {
    public static DroneParts of(DroneKind droneKind) {
        int n = Mth.clamp((int)(1 + (int)(droneKind.getLength() / 1.8f)), (int)1, (int)5);
        int n2 = switch (droneKind.getEngineSound()) {
            case DroneKind.EngineSound.JET -> 2;
            default -> droneKind.isMultirotor() ? 2 : 1;
        };
        return new DroneParts(n, n2);
    }
}

