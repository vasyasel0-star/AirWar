/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.builders.LayerDefinition;

/**
 * Shahed-101. Own class, so Shahed-131/136/Geran can be changed without touching it (and vice versa).
 * For now the geometry is still the old Geran-2 body (scale: {@link ShahedScale}, texture: shahed_101.png);
 * replace the body of {@link #create()} when a dedicated model exists.
 */
public final class Shahed101Model {
    private Shahed101Model() {
    }

    public static LayerDefinition create() {
        return GeranModels.create(false);
    }
}
