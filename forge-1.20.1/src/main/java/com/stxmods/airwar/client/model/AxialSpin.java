/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.ModelPart
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.ModelPart;

public final class AxialSpin {
    private AxialSpin() {
    }

    public static void spin(ModelPart modelPart, float f) {
        if (modelPart.hasChild("axial")) {
            modelPart.zRot = f;
        } else {
            modelPart.yRot = f;
        }
    }
}

