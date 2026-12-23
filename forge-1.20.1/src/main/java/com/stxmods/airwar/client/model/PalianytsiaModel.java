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

public final class PalianytsiaModel {
    public static LayerDefinition create() {
        // drawn from meshes/palianytsia.mesh (tools/gen_harpy_palianytsia.py); DroneModel only needs the "body" part
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -6.5F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
