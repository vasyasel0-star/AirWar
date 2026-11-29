/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.stxmods.airwar.client.model;

import com.stxmods.airwar.client.model.MavicFix;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class MavicModel {
    private static final float S = 0.75f;

    private MavicModel() {
    }

    public static LayerDefinition create(float f) {
        MavicFix.reset();
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        MavicModel.buildBody(partDefinition);
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }

    private static void c(CubeListBuilder cubeListBuilder, int n, int n2, float f, float f2, float f3, float f4, float f5, float f6) {
        float[] fArray = MavicFix.xf(MavicFix.next(), f, f2, f3, f4, f5, f6);
        f = fArray[0];
        f2 = fArray[1];
        f3 = fArray[2];
        f4 = fArray[3];
        f5 = fArray[4];
        f6 = fArray[5];
        float f7 = -0.25f * f4 / 2.0f;
        float f8 = -0.25f * f5 / 2.0f;
        float f9 = -0.25f * f6 / 2.0f;
        cubeListBuilder.texOffs(n, n2).addBox(0.75f * f + f7, 0.75f * f2 + f8, 0.75f * f3 + f9, f4, f5, f6, new CubeDeformation(f7, f8, f9));
    }

    private static void buildBody(PartDefinition partDefinition) {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder, 0, 0, -4.0f, -3.2f, -4.5f, 8.0f, 5.2f, 12.5f);
        MavicModel.c(cubeListBuilder, 42, 0, -3.6f, 2.0f, -3.2f, 7.2f, 0.7f, 10.5f);
        MavicModel.c(cubeListBuilder, 115, 0, -3.5f, -2.8f, -7.6f, 7.0f, 3.9f, 3.2f);
        MavicModel.c(cubeListBuilder, 37, 27, -3.1f, -2.25f, -7.78f, 6.2f, 1.3f, 0.2f);
        MavicModel.c(cubeListBuilder, 112, 19, -3.2f, -3.4f, -6.9f, 6.4f, 0.7f, 2.6f);
        MavicModel.c(cubeListBuilder, 84, 0, -3.7f, -3.9f, 0.5f, 7.4f, 0.9f, 7.3f);
        MavicModel.c(cubeListBuilder, 51, 27, -1.2f, -4.05f, 6.2f, 2.4f, 0.25f, 1.2f);
        MavicModel.c(cubeListBuilder, 131, 19, -1.0f, -3.55f, -3.8f, 2.0f, 0.3f, 3.6f);
        MavicModel.c(cubeListBuilder, 212, 19, -2.6f, -1.6f, 8.0f, 5.2f, 2.6f, 0.25f);
        MavicModel.c(cubeListBuilder, 60, 27, -3.0f, 2.72f, -3.2f, 6.0f, 0.12f, 1.3f);
        MavicModel.c(cubeListBuilder, 76, 27, -3.3f, -3.45f, -2.2f, 0.5f, 0.15f, 1.6f);
        MavicModel.c(cubeListBuilder, 76, 27, 2.8f, -3.45f, -2.2f, 0.5f, 0.15f, 1.6f);
        MavicModel.c(cubeListBuilder, 42, 19, -5.8f, -2.3f, -4.7f, 1.8f, 2.8f, 2.6f);
        MavicModel.c(cubeListBuilder, 52, 19, -5.8f, -2.3f, 3.4f, 1.8f, 2.8f, 2.9f);
        MavicModel.c(cubeListBuilder, 42, 19, 4.0f, -2.3f, -4.7f, 1.8f, 2.8f, 2.6f);
        MavicModel.c(cubeListBuilder, 52, 19, 4.0f, -2.3f, 3.4f, 1.8f, 2.8f, 2.9f);
        MavicModel.c(cubeListBuilder, 137, 0, -3.0f, -6.6f, -0.5f, 6.0f, 2.7f, 5.2f);
        MavicModel.c(cubeListBuilder, 144, 19, -1.6f, -7.3f, 0.8f, 3.2f, 0.7f, 2.4f);
        MavicModel.c(cubeListBuilder, 82, 27, -0.4f, -7.9f, 1.6f, 0.8f, 0.6f, 0.8f);
        MavicModel.c(cubeListBuilder, 87, 27, -3.4f, -6.9f, 0.2f, 6.8f, 0.55f, 1.1f);
        MavicModel.c(cubeListBuilder, 79, 0, -4.6f, -6.7f, 0.2f, 0.6f, 9.9f, 1.1f);
        MavicModel.c(cubeListBuilder, 79, 0, 4.0f, -6.7f, 0.2f, 0.6f, 9.9f, 1.1f);
        MavicModel.c(cubeListBuilder, 104, 27, -4.6f, 2.7f, 0.2f, 9.2f, 0.5f, 1.1f);
        MavicModel.c(cubeListBuilder, 87, 27, -3.4f, -6.9f, 3.6f, 6.8f, 0.55f, 1.1f);
        MavicModel.c(cubeListBuilder, 79, 0, -4.6f, -6.7f, 3.6f, 0.6f, 9.9f, 1.1f);
        MavicModel.c(cubeListBuilder, 79, 0, 4.0f, -6.7f, 3.6f, 0.6f, 9.9f, 1.1f);
        MavicModel.c(cubeListBuilder, 104, 27, -4.6f, 2.7f, 3.6f, 9.2f, 0.5f, 1.1f);
        MavicModel.c(cubeListBuilder, 224, 19, -1.0f, 1.1f, -6.6f, 2.0f, 1.2f, 1.8f);
        MavicModel.c(cubeListBuilder, 178, 0, -3.1f, 0.7f, -8.6f, 0.7f, 3.4f, 3.6f);
        MavicModel.c(cubeListBuilder, 178, 0, 2.4f, 0.7f, -8.6f, 0.7f, 3.4f, 3.6f);
        MavicModel.c(cubeListBuilder, 188, 0, -2.4f, 0.9f, -9.0f, 4.8f, 3.0f, 3.6f);
        MavicModel.c(cubeListBuilder, 233, 19, -3.35f, 1.7f, -7.6f, 0.4f, 1.4f, 1.4f);
        MavicModel.c(cubeListBuilder, 233, 19, 2.95f, 1.7f, -7.6f, 0.4f, 1.4f, 1.4f);
        MavicModel.c(cubeListBuilder, 238, 19, -1.4f, 1.4f, -9.5f, 2.8f, 2.0f, 0.5f);
        MavicModel.c(cubeListBuilder, 157, 19, -1.0f, 1.0f, -9.5f, 2.0f, 2.8f, 0.5f);
        MavicModel.c(cubeListBuilder, 246, 19, -1.0f, 1.5f, -9.8f, 2.0f, 1.8f, 0.3f);
        MavicModel.c(cubeListBuilder, 0, 27, -0.7f, 1.2f, -9.78f, 1.4f, 2.4f, 0.28f);
        MavicModel.c(cubeListBuilder, 126, 27, 1.45f, 1.0f, -9.3f, 0.9f, 0.9f, 0.3f);
        MavicModel.c(cubeListBuilder, 206, 0, -8.8f, 2.7f, -1.8f, 17.6f, 0.8f, 5.4f);
        MavicModel.c(cubeListBuilder, 163, 19, -2.1f, 3.5f, -1.5f, 1.6f, 1.3f, 2.6f);
        MavicModel.c(cubeListBuilder, 189, 27, -1.8f, 4.8f, -0.9f, 1.0f, 0.3f, 0.6f);
        MavicModel.c(cubeListBuilder, 194, 27, -1.6f, 2.9f, -1.7f, 0.3f, 0.7f, 0.3f);
        MavicModel.c(cubeListBuilder, 197, 27, -1.15f, 2.9f, -1.7f, 0.3f, 0.7f, 0.3f);
        MavicModel.c(cubeListBuilder, 163, 19, 0.5f, 3.5f, -1.5f, 1.6f, 1.3f, 2.6f);
        MavicModel.c(cubeListBuilder, 189, 27, 0.8f, 4.8f, -0.9f, 1.0f, 0.3f, 0.6f);
        MavicModel.c(cubeListBuilder, 194, 27, 1.0f, 2.9f, -1.7f, 0.3f, 0.7f, 0.3f);
        MavicModel.c(cubeListBuilder, 197, 27, 1.45f, 2.9f, -1.7f, 0.3f, 0.7f, 0.3f);
        MavicModel.c(cubeListBuilder, 94, 19, -10.9f, -3.1f, -8.9f, 2.8f, 2.6f, 2.8f);
        MavicModel.c(cubeListBuilder, 173, 19, -11.1f, -1.9f, -9.1f, 3.2f, 0.4f, 3.2f);
        MavicModel.c(cubeListBuilder, 156, 27, -10.3f, -3.5f, -8.3f, 1.6f, 0.4f, 1.6f);
        MavicModel.c(cubeListBuilder, 200, 27, -10.0f, -1.2f, -9.1f, 1.0f, 0.5f, 0.2f);
        MavicModel.c(cubeListBuilder, 94, 19, 8.1f, -3.1f, -8.9f, 2.8f, 2.6f, 2.8f);
        MavicModel.c(cubeListBuilder, 173, 19, 7.9f, -1.9f, -9.1f, 3.2f, 0.4f, 3.2f);
        MavicModel.c(cubeListBuilder, 156, 27, 8.7f, -3.5f, -8.3f, 1.6f, 0.4f, 1.6f);
        MavicModel.c(cubeListBuilder, 200, 27, 9.0f, -1.2f, -9.1f, 1.0f, 0.5f, 0.2f);
        MavicModel.c(cubeListBuilder, 94, 19, 8.1f, -3.1f, 7.1f, 2.8f, 2.6f, 2.8f);
        MavicModel.c(cubeListBuilder, 173, 19, 7.9f, -1.9f, 6.9f, 3.2f, 0.4f, 3.2f);
        MavicModel.c(cubeListBuilder, 156, 27, 8.7f, -3.5f, 7.7f, 1.6f, 0.4f, 1.6f);
        MavicModel.c(cubeListBuilder, 204, 27, 9.0f, -1.2f, 9.95f, 1.0f, 0.5f, 0.2f);
        MavicModel.c(cubeListBuilder, 94, 19, -10.9f, -3.1f, 7.1f, 2.8f, 2.6f, 2.8f);
        MavicModel.c(cubeListBuilder, 173, 19, -11.1f, -1.9f, 6.9f, 3.2f, 0.4f, 3.2f);
        MavicModel.c(cubeListBuilder, 156, 27, -10.3f, -3.5f, 7.7f, 1.6f, 0.4f, 1.6f);
        MavicModel.c(cubeListBuilder, 204, 27, -10.0f, -1.2f, 9.95f, 1.0f, 0.5f, 0.2f);
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, MavicFix.off(0.0f, -7.0499997f, 0.0f));
        CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder2, 63, 19, -2.9f, 7.0f, -2.4f, 5.8f, 0.5f, 4.8f);
        MavicModel.c(cubeListBuilder2, 130, 27, -2.9f, 6.0f, -2.4f, 5.8f, 1.5f, 0.5f);
        MavicModel.c(cubeListBuilder2, 130, 27, -2.9f, 6.0f, 1.9f, 5.8f, 1.5f, 0.5f);
        MavicModel.c(cubeListBuilder2, 0, 19, -3.4f, 6.2f, -2.4f, 0.5f, 1.3f, 4.8f);
        MavicModel.c(cubeListBuilder2, 0, 19, 2.9f, 6.2f, -2.4f, 0.5f, 1.3f, 4.8f);
        MavicModel.c(cubeListBuilder2, 107, 19, -3.4f, 3.4f, -0.7f, 0.5f, 3.2f, 1.4f);
        MavicModel.c(cubeListBuilder2, 161, 0, -3.0f, 3.9f, -1.6f, 6.0f, 3.2f, 3.2f);
        MavicModel.c(cubeListBuilder2, 12, 19, 3.0f, 4.3f, -1.1f, 1.2f, 2.4f, 2.2f);
        MavicModel.c(cubeListBuilder2, 25, 19, -0.6f, 3.7f, -1.8f, 1.2f, 3.6f, 3.6f);
        MavicModel.c(cubeListBuilder2, 86, 19, -2.7f, 3.9f, -1.4f, 0.7f, 2.8f, 2.8f);
        MavicModel.c(cubeListBuilder2, 86, 19, 2.0f, 3.9f, -1.4f, 0.7f, 2.8f, 2.8f);
        MavicModel.c(cubeListBuilder2, 5, 27, 1.0f, 2.4f, -0.6f, 1.2f, 1.1f, 1.2f);
        MavicModel.c(cubeListBuilder2, 144, 27, -1.6f, 2.95f, -0.4f, 2.8f, 0.35f, 0.8f);
        MavicModel.c(cubeListBuilder2, 11, 27, -2.05f, 1.7f, -0.9f, 0.3f, 0.3f, 1.8f);
        MavicModel.c(cubeListBuilder2, 153, 27, -2.05f, 1.7f, -0.9f, 0.3f, 1.3f, 0.3f);
        MavicModel.c(cubeListBuilder2, 153, 27, -2.05f, 1.7f, 0.6f, 0.3f, 1.3f, 0.3f);
        MavicModel.c(cubeListBuilder2, 11, 27, -2.05f, 2.7f, -0.9f, 0.3f, 0.3f, 1.8f);
        partDefinition2.addOrReplaceChild("gren_l_p", cubeListBuilder2, MavicFix.offRot(-3.8999999f, 0.0f, 0.67499995f, 0.0f, 1.5708f, 0.0f));
        CubeListBuilder cubeListBuilder3 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder3, 63, 19, -2.9f, 7.0f, -2.4f, 5.8f, 0.5f, 4.8f);
        MavicModel.c(cubeListBuilder3, 130, 27, -2.9f, 6.0f, -2.4f, 5.8f, 1.5f, 0.5f);
        MavicModel.c(cubeListBuilder3, 130, 27, -2.9f, 6.0f, 1.9f, 5.8f, 1.5f, 0.5f);
        MavicModel.c(cubeListBuilder3, 0, 19, 2.9f, 6.2f, -2.4f, 0.5f, 1.3f, 4.8f);
        MavicModel.c(cubeListBuilder3, 0, 19, -3.4f, 6.2f, -2.4f, 0.5f, 1.3f, 4.8f);
        MavicModel.c(cubeListBuilder3, 107, 19, 2.9f, 3.4f, -0.7f, 0.5f, 3.2f, 1.4f);
        MavicModel.c(cubeListBuilder3, 161, 0, -3.0f, 3.9f, -1.6f, 6.0f, 3.2f, 3.2f);
        MavicModel.c(cubeListBuilder3, 12, 19, 3.0f, 4.3f, -1.1f, 1.2f, 2.4f, 2.2f);
        MavicModel.c(cubeListBuilder3, 25, 19, -0.6f, 3.7f, -1.8f, 1.2f, 3.6f, 3.6f);
        MavicModel.c(cubeListBuilder3, 86, 19, -2.7f, 3.9f, -1.4f, 0.7f, 2.8f, 2.8f);
        MavicModel.c(cubeListBuilder3, 86, 19, 2.0f, 3.9f, -1.4f, 0.7f, 2.8f, 2.8f);
        MavicModel.c(cubeListBuilder3, 5, 27, -2.2f, 2.4f, -0.6f, 1.2f, 1.1f, 1.2f);
        MavicModel.c(cubeListBuilder3, 144, 27, -1.2f, 2.95f, -0.4f, 2.8f, 0.35f, 0.8f);
        MavicModel.c(cubeListBuilder3, 11, 27, 1.75f, 1.7f, -0.9f, 0.3f, 0.3f, 1.8f);
        MavicModel.c(cubeListBuilder3, 153, 27, 1.75f, 1.7f, -0.9f, 0.3f, 1.3f, 0.3f);
        MavicModel.c(cubeListBuilder3, 153, 27, 1.75f, 1.7f, 0.6f, 0.3f, 1.3f, 0.3f);
        MavicModel.c(cubeListBuilder3, 11, 27, 1.75f, 2.7f, -0.9f, 0.3f, 0.3f, 1.8f);
        partDefinition2.addOrReplaceChild("gren_r_p", cubeListBuilder3, MavicFix.offRot(3.8999999f, 0.0f, 0.67499995f, 0.0f, -1.5708f, 0.0f));
        CubeListBuilder cubeListBuilder4 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder4, 187, 19, -0.5f, -0.8f, -1.0f, 2.6f, 1.7f, 2.0f);
        MavicModel.c(cubeListBuilder4, 198, 19, 2.0f, -0.7f, -0.9f, 4.3891f, 1.4f, 1.8f);
        MavicModel.c(cubeListBuilder4, 164, 27, 3.9891f, -0.6f, -0.8f, 1.6f, 0.15f, 1.6f);
        partDefinition2.addOrReplaceChild("arm_fl", cubeListBuilder4, MavicFix.offRot(-3.4499998f, -0.97499996f, -2.5500002f, 0.0f, 2.4449f, 0.0f));
        CubeListBuilder cubeListBuilder5 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder5, 17, 27, -0.9f, -0.55f, -0.9f, 1.8f, 0.6f, 1.8f);
        PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("rotor0", cubeListBuilder5, MavicFix.off(-7.125f, -2.775f, -5.625f));
        CubeListBuilder cubeListBuilder6 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder6, 172, 27, 0.8f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder6, 26, 27, 3.0f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder6, 181, 27, 5.6f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition3.addOrReplaceChild("blade_a", cubeListBuilder6, MavicFix.offRot(0.0f, 0.0f, 0.0f, 0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder7 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder7, 172, 27, -3.0f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder7, 26, 27, -5.6f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder7, 181, 27, -7.4f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition3.addOrReplaceChild("blade_b", cubeListBuilder7, MavicFix.offRot(0.0f, 0.0f, 0.0f, -0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder8 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder8, 187, 19, -0.5f, -0.8f, -1.0f, 2.6f, 1.7f, 2.0f);
        MavicModel.c(cubeListBuilder8, 198, 19, 2.0f, -0.7f, -0.9f, 4.3891f, 1.4f, 1.8f);
        MavicModel.c(cubeListBuilder8, 164, 27, 3.9891f, -0.6f, -0.8f, 1.6f, 0.15f, 1.6f);
        partDefinition2.addOrReplaceChild("arm_fr", cubeListBuilder8, MavicFix.offRot(3.4499998f, -0.97499996f, -2.5500002f, 0.0f, 0.6967f, 0.0f));
        CubeListBuilder cubeListBuilder9 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder9, 17, 27, -0.9f, -0.55f, -0.9f, 1.8f, 0.6f, 1.8f);
        PartDefinition partDefinition4 = partDefinition2.addOrReplaceChild("rotor1", cubeListBuilder9, MavicFix.off(7.125f, -2.775f, -5.625f));
        CubeListBuilder cubeListBuilder10 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder10, 172, 27, 0.8f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder10, 26, 27, 3.0f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder10, 181, 27, 5.6f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition4.addOrReplaceChild("blade_a", cubeListBuilder10, MavicFix.offRot(0.0f, 0.0f, 0.0f, 0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder11 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder11, 172, 27, -3.0f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder11, 26, 27, -5.6f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder11, 181, 27, -7.4f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition4.addOrReplaceChild("blade_b", cubeListBuilder11, MavicFix.offRot(0.0f, 0.0f, 0.0f, -0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder12 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder12, 187, 19, -0.5f, -0.8f, -1.0f, 2.6f, 1.7f, 2.0f);
        MavicModel.c(cubeListBuilder12, 198, 19, 2.0f, -0.7f, -0.9f, 4.3891f, 1.4f, 1.8f);
        MavicModel.c(cubeListBuilder12, 164, 27, 3.9891f, -0.6f, -0.8f, 1.6f, 0.15f, 1.6f);
        partDefinition2.addOrReplaceChild("arm_rr", cubeListBuilder12, MavicFix.offRot(3.4499998f, -0.97499996f, 3.3000002f, 0.0f, -0.6967f, 0.0f));
        CubeListBuilder cubeListBuilder13 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder13, 17, 27, -0.9f, -0.55f, -0.9f, 1.8f, 0.6f, 1.8f);
        PartDefinition partDefinition5 = partDefinition2.addOrReplaceChild("rotor2", cubeListBuilder13, MavicFix.off(7.125f, -2.775f, 6.375f));
        CubeListBuilder cubeListBuilder14 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder14, 172, 27, 0.8f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder14, 26, 27, 3.0f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder14, 181, 27, 5.6f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition5.addOrReplaceChild("blade_a", cubeListBuilder14, MavicFix.offRot(0.0f, 0.0f, 0.0f, 0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder15 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder15, 172, 27, -3.0f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder15, 26, 27, -5.6f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder15, 181, 27, -7.4f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition5.addOrReplaceChild("blade_b", cubeListBuilder15, MavicFix.offRot(0.0f, 0.0f, 0.0f, -0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder16 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder16, 187, 19, -0.5f, -0.8f, -1.0f, 2.6f, 1.7f, 2.0f);
        MavicModel.c(cubeListBuilder16, 198, 19, 2.0f, -0.7f, -0.9f, 4.3891f, 1.4f, 1.8f);
        MavicModel.c(cubeListBuilder16, 164, 27, 3.9891f, -0.6f, -0.8f, 1.6f, 0.15f, 1.6f);
        partDefinition2.addOrReplaceChild("arm_rl", cubeListBuilder16, MavicFix.offRot(-3.4499998f, -0.97499996f, 3.3000002f, 0.0f, -2.4449f, 0.0f));
        CubeListBuilder cubeListBuilder17 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder17, 17, 27, -0.9f, -0.55f, -0.9f, 1.8f, 0.6f, 1.8f);
        PartDefinition partDefinition6 = partDefinition2.addOrReplaceChild("rotor3", cubeListBuilder17, MavicFix.off(-7.125f, -2.775f, 6.375f));
        CubeListBuilder cubeListBuilder18 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder18, 172, 27, 0.8f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder18, 26, 27, 3.0f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder18, 181, 27, 5.6f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition6.addOrReplaceChild("blade_a", cubeListBuilder18, MavicFix.offRot(0.0f, 0.0f, 0.0f, 0.22f, 0.0f, 0.0f));
        CubeListBuilder cubeListBuilder19 = CubeListBuilder.create();
        MavicModel.c(cubeListBuilder19, 172, 27, -3.0f, -0.15f, -0.7f, 2.2f, 0.3f, 1.4f);
        MavicModel.c(cubeListBuilder19, 26, 27, -5.6f, -0.15f, -1.0f, 2.6f, 0.3f, 2.0f);
        MavicModel.c(cubeListBuilder19, 181, 27, -7.4f, -0.15f, -0.75f, 1.8f, 0.3f, 1.5f);
        partDefinition6.addOrReplaceChild("blade_b", cubeListBuilder19, MavicFix.offRot(0.0f, 0.0f, 0.0f, -0.22f, 0.0f, 0.0f));
    }
}

