/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Shahed-107. Own model, no longer shared with Shahed-131/136 (GeranModels).
 * The geometry is a triangle mesh (assets/airwar/meshes/shahed_107.mesh) drawn by {@link MeshModel};
 * this layer only provides the "body" part that DroneModel needs for the idle wobble.
 */
public final class Shahed107Model {
    private Shahed107Model() {
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 0.0F));
        return LayerDefinition.create(mesh, 16, 16);
    }
}
