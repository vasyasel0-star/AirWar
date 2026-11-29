/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class QueenHornetModel {
    private static CubeListBuilder b(int n) {
        return CubeListBuilder.create().texOffs(0, n * 16);
    }

    private static CubeListBuilder bx(int n, float f, float f2, float f3, float f4, float f5, float f6) {
        return QueenHornetModel.b(n).addBox(f, f2, f3, f4, f5, f6);
    }

    public static LayerDefinition create() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = QueenHornetModel.b(0).addBox(-1.7f, -0.2f, -3.6f, 3.4f, 0.4f, 7.2f).texOffs(0, 16).addBox(-1.5f, -1.9f, -3.1f, 3.0f, 0.3f, 6.2f).texOffs(0, 0).addBox(-1.3f, -1.6f, -2.7f, 0.4f, 1.4f, 0.4f).addBox(0.9f, -1.6f, -2.7f, 0.4f, 1.4f, 0.4f).addBox(-1.3f, -1.6f, 2.3f, 0.4f, 1.4f, 0.4f).addBox(0.9f, -1.6f, 2.3f, 0.4f, 1.4f, 0.4f).addBox(-1.1f, -3.0f, 0.2f, 2.2f, 1.1f, 3.2f).texOffs(0, 16).addBox(-0.9f, -3.35f, 0.5f, 1.8f, 0.35f, 2.6f).addBox(-1.15f, -2.6f, 1.5f, 2.3f, 0.3f, 0.6f).texOffs(0, 32).addBox(-1.0f, -1.75f, -4.4f, 2.0f, 1.35f, 1.7f).texOffs(0, 0).addBox(-0.6f, -1.5f, -4.75f, 1.2f, 0.85f, 0.4f).texOffs(0, 80).addBox(-0.35f, -1.3f, -4.9f, 0.7f, 0.45f, 0.2f).texOffs(0, 16).addBox(-0.5f, -1.95f, -4.2f, 1.0f, 0.2f, 1.2f).texOffs(0, 64).addBox(-0.7f, -3.1f, 3.5f, 0.4f, 0.3f, 0.5f).addBox(0.3f, -3.1f, 3.5f, 0.4f, 0.3f, 0.5f).texOffs(0, 0).addBox(-0.3f, -2.1f, 3.0f, 0.6f, 0.5f, 0.6f).addBox(-0.1f, -5.4f, 3.1f, 0.2f, 3.3f, 0.2f).texOffs(0, 112).addBox(-0.15f, -5.9f, 3.05f, 0.3f, 0.5f, 0.3f).texOffs(0, 32).addBox(-1.2f, -0.5f, 3.6f, 2.4f, 0.7f, 0.8f).texOffs(0, 96).addBox(-2.6f, 0.6f, -2.6f, 1.0f, 1.0f, 1.0f).texOffs(0, 0).addBox(-1.7f, 0.9f, -2.3f, 0.8f, 0.3f, 0.3f);
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.ZERO);
        float f = 1.9f;
        CubeListBuilder cubeListBuilder2 = QueenHornetModel.b(1).addBox(-0.9f, -0.9f, -2.4f, 1.8f, 1.8f, 4.8f).texOffs(0, 32).addBox(-1.0f, -1.0f, -0.3f, 2.0f, 2.0f, 0.7f).texOffs(0, 96).addBox(-0.95f, -0.95f, -2.5f, 1.9f, 1.9f, 0.5f);
        CubeListBuilder cubeListBuilder3 = QueenHornetModel.b(1).addBox(-0.9f, -0.9f, -2.4f, 1.8f, 1.8f, 4.8f).texOffs(0, 32).addBox(-1.0f, -1.0f, -0.3f, 2.0f, 2.0f, 0.7f).texOffs(0, 96).addBox(-0.95f, -0.95f, -2.5f, 1.9f, 1.9f, 0.5f);
        partDefinition2.addOrReplaceChild("mun_a", cubeListBuilder2, PartPose.offset((float)0.0f, (float)f, (float)0.0f));
        partDefinition2.addOrReplaceChild("mun_b", cubeListBuilder3, PartPose.offsetAndRotation((float)0.0f, (float)f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.7854f));
        partDefinition2.addOrReplaceChild("mun_cap", QueenHornetModel.bx(0, -0.5f, -0.5f, 2.4f, 1.0f, 1.0f, 0.7f), PartPose.offset((float)0.0f, (float)f, (float)0.0f));
        partDefinition2.addOrReplaceChild("mun_clamp", QueenHornetModel.bx(2, -0.5f, 0.1f, -1.6f, 1.0f, 0.8f, 0.6f), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        partDefinition2.addOrReplaceChild("mun_clamp2", QueenHornetModel.bx(2, -0.5f, 0.1f, 1.0f, 1.0f, 0.8f, 0.6f), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        float f2 = 4.4f;
        int[][] nArrayArray = new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int i = 0; i < 4; ++i) {
            float f3 = nArrayArray[i][0];
            float f4 = nArrayArray[i][1];
            float f5 = (float)Math.atan2(-f3, -f4);
            CubeListBuilder cubeListBuilder4 = QueenHornetModel.b(0).addBox(-0.5f, -0.3f, -6.2f, 1.0f, 0.6f, 6.2f).texOffs(0, 16).addBox(-0.55f, -0.4f, -5.2f, 1.1f, 0.15f, 3.6f).texOffs(0, 32).addBox(-0.65f, -0.5f, -2.6f, 1.3f, 1.0f, 0.9f).texOffs(0, 0).addBox(-0.7f, -0.45f, -1.7f, 1.4f, 0.8f, 1.7f).texOffs(0, 16).addBox(-0.45f, -0.15f, -6.0f, 0.9f, 0.3f, 0.5f);
            partDefinition2.addOrReplaceChild("arm" + i, cubeListBuilder4, PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)f5, (float)0.0f));
            CubeListBuilder cubeListBuilder5 = QueenHornetModel.b(0).addBox(-0.9f, -1.1f, -0.9f, 1.8f, 1.1f, 1.8f).texOffs(0, 64).addBox(-0.65f, -1.35f, -0.65f, 1.3f, 0.25f, 1.3f).texOffs(0, 16).addBox(-0.75f, 0.0f, -0.75f, 1.5f, 0.3f, 1.5f);
            partDefinition2.addOrReplaceChild("motor" + i, cubeListBuilder5, PartPose.offset((float)(f3 * f2), (float)-0.3f, (float)(f4 * f2)));
            CubeListBuilder cubeListBuilder6 = QueenHornetModel.b(0).addBox(0.3f, -0.06f, -0.35f, 1.0f, 0.12f, 0.7f).addBox(1.3f, -0.06f, -0.28f, 1.5f, 0.12f, 0.56f).texOffs(0, 16).addBox(-0.4f, -0.3f, -0.4f, 0.8f, 0.4f, 0.8f);
            PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("rotor" + i, cubeListBuilder6, PartPose.offset((float)(f3 * f2), (float)-1.75f, (float)(f4 * f2)));
            CubeListBuilder cubeListBuilder7 = QueenHornetModel.b(0).addBox(0.3f, -0.06f, -0.35f, 1.0f, 0.12f, 0.7f).addBox(1.3f, -0.06f, -0.28f, 1.5f, 0.12f, 0.56f);
            partDefinition3.addOrReplaceChild("pb1", cubeListBuilder7, PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)2.0944f, (float)0.0f));
            partDefinition3.addOrReplaceChild("pb2", cubeListBuilder7, PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)4.1888f, (float)0.0f));
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)128, (int)128);
    }
}

