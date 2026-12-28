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
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DebrisModel {
    private static final int[][] SHAPES = new int[][]{{10, 1, 7, 0, 0}, {14, 1, 3, 0, 9}, {4, 3, 4, 36, 0}, {2, 2, 3, 36, 8}, {1, 1, 8, 48, 8}, {5, 4, 5, 0, 14}, {6, 1, 4, 22, 14}, {8, 2, 5, 0, 24}, {3, 1, 6, 30, 24}, {7, 1, 2, 44, 20}};
    private final ModelPart[] pieces = new ModelPart[SHAPES.length];

    public static int shapes() {
        return SHAPES.length;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        for (int i = 0; i < SHAPES.length; ++i) {
            int[] nArray = SHAPES[i];
            partDefinition.addOrReplaceChild("piece_" + i, CubeListBuilder.create().texOffs(nArray[3], nArray[4]).addBox((float)(-nArray[0]) / 2.0f, (float)(-nArray[1]) / 2.0f, (float)(-nArray[2]) / 2.0f, (float)nArray[0], (float)nArray[1], (float)nArray[2]), PartPose.ZERO);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)64, (int)64);
    }

    public DebrisModel(ModelPart modelPart) {
        for (int i = 0; i < SHAPES.length; ++i) {
            this.pieces[i] = modelPart.getChild("piece_" + i);
        }
    }

    public ModelPart piece(int n) {
        return this.pieces[n];
    }

    public static boolean isSheet(int n) {
        return SHAPES[n][1] <= 1;
    }

    public static float halfHeight(int n) {
        return (float)SHAPES[n][1] / 32.0f;
    }
}

