/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.builders.LayerDefinition;

/**
 * Shahed-101: same triangle mesh as Shahed-107 (shahed_107.mesh), drawn smaller (ShahedScale),
 * with its own texture without the red stripes (shahed_101.png).
 */
public final class Shahed101Model {
    private Shahed101Model() {
    }

    public static LayerDefinition create() {
        return Shahed107Model.create();
    }
}
