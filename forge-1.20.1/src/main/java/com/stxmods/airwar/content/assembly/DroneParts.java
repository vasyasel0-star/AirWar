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
 *  net.minecraft.util.Mth
 */
package com.stxmods.airwar.content.assembly;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.util.Mth;

public record DroneParts(int frames, int engines) {
    public static DroneParts of(DroneKind droneKind) {
        int n = Mth.clamp((int)(1 + (int)(droneKind.getLength() / 1.8f)), (int)1, (int)5);
        int n2 = switch (droneKind.getEngineSound()) {
            case JET -> 2;
            default -> droneKind.isMultirotor() ? 2 : 1;
        };
        return new DroneParts(n, n2);
    }
}

