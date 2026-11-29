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

public final class PalianytsiaModel {
    private static float radius(float f) {
        if (f < -5.0f) {
            float f2 = (f + 19.0f) / 14.0f;
            if (f2 < 0.0f) {
                f2 = 0.0f;
            }
            return Math.max(1.0f, 2.7f * (float)Math.sqrt(Math.max(0.0f, 1.0f - (1.0f - f2) * (1.0f - f2))));
        }
        if (f < 6.0f) {
            return 2.7f;
        }
        return 2.7f - (f - 6.0f) / 11.0f * 0.5f;
    }

    private static void ring(CubeListBuilder cubeListBuilder, float f, float f2, float f3, int n, int n2) {
        float f4 = f * 0.414f;
        float f5 = f - f4;
        cubeListBuilder.texOffs(n, n2).addBox(-f, -f5, f2, 2.0f * f, 2.0f * f5, f3).texOffs(n, n2).addBox(-f5, -f, f2, 2.0f * f5, f4, f3).texOffs(n, n2).addBox(-f5, f5, f2, 2.0f * f5, f4, f3);
    }

    public static LayerDefinition create() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        int n = 0;
        float f = -19.0f;
        while (f < -13.0f) {
            PalianytsiaModel.ring(cubeListBuilder, PalianytsiaModel.radius(f + 0.5f), f, 1.0f, n % 2 * 22, n / 2 % 2 * 12);
            f += 1.0f;
            ++n;
        }
        f = -13.0f;
        while (f < 17.0f) {
            PalianytsiaModel.ring(cubeListBuilder, PalianytsiaModel.radius(f + 1.0f), f, 2.0f, n % 2 * 22, n / 2 % 2 * 12);
            f += 2.0f;
            ++n;
        }
        PalianytsiaModel.ring(cubeListBuilder, 1.9f, 17.0f, 1.0f, 0, 64);
        PalianytsiaModel.ring(cubeListBuilder, 1.4f, 18.0f, 0.5f, 0, 64);
        cubeListBuilder.texOffs(0, 30).addBox(-0.35f, -7.2f, 9.5f, 0.7f, 5.0f, 5.5f).texOffs(0, 30).addBox(-0.35f, -9.4f, 12.0f, 0.7f, 2.4f, 3.0f);
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offsetAndRotation((float)0.0f, (float)-6.5f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f));
        for (int i = -1; i <= 1; i += 2) {
            CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
            CubeListBuilder cubeListBuilder3 = CubeListBuilder.create();
            CubeListBuilder cubeListBuilder4 = CubeListBuilder.create();
            if (i > 0) {
                cubeListBuilder2.texOffs(0, 30).addBox(0.0f, -0.25f, -2.8f, 6.0f, 0.5f, 5.6f).texOffs(0, 30).addBox(6.0f, -0.22f, -2.3f, 5.0f, 0.44f, 4.6f);
                cubeListBuilder3.texOffs(0, 30).addBox(0.0f, -0.3f, -1.5f, 3.5f, 0.6f, 3.0f).texOffs(0, 30).addBox(3.5f, -0.25f, -1.2f, 2.0f, 0.5f, 2.4f);
                cubeListBuilder4.texOffs(0, 30).addBox(0.0f, -0.2f, -1.9f, 3.0f, 0.4f, 3.8f);
            } else {
                cubeListBuilder2.texOffs(0, 30).addBox(-6.0f, -0.25f, -2.8f, 6.0f, 0.5f, 5.6f).texOffs(0, 30).addBox(-11.0f, -0.22f, -2.3f, 5.0f, 0.44f, 4.6f);
                cubeListBuilder3.texOffs(0, 30).addBox(-3.5f, -0.3f, -1.5f, 3.5f, 0.6f, 3.0f).texOffs(0, 30).addBox(-5.5f, -0.25f, -1.2f, 2.0f, 0.5f, 2.4f);
                cubeListBuilder4.texOffs(0, 30).addBox(-3.0f, -0.2f, -1.9f, 3.0f, 0.4f, 3.8f);
            }
            PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild(i > 0 ? "wingR" : "wingL", cubeListBuilder2, PartPose.offsetAndRotation((float)((float)i * 2.2f), (float)0.3f, (float)-3.0f, (float)0.0f, (float)0.0f, (float)0.0f));
            partDefinition3.addOrReplaceChild("tip" + (i > 0 ? "R" : "L"), cubeListBuilder4, PartPose.offsetAndRotation((float)((float)i * 11.0f), (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)((float)(-i) * 0.6f)));
            partDefinition2.addOrReplaceChild(i > 0 ? "tailR" : "tailL", cubeListBuilder3, PartPose.offsetAndRotation((float)((float)i * 2.1f), (float)0.0f, (float)13.5f, (float)0.0f, (float)0.0f, (float)0.0f));
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)128, (int)128);
    }
}

