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

public final class QuadModels {
    private static final int[] WHITE = new int[]{0, 0};
    private static final int[] DARK = new int[]{128, 0};
    private static final int[] BLACK = new int[]{0, 128};
    private static final int[] ACCENT = new int[]{128, 128};
    private static final int[] LIGHT = new int[]{192, 192};

    private QuadModels() {
    }

    private static CubeListBuilder box(int[] nArray, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return CubeListBuilder.create().texOffs(nArray[0], nArray[1]).addBox(f2 * f, f3 * f, f4 * f, f5 * f, f6 * f, f7 * f);
    }

    private static CubeListBuilder add(CubeListBuilder cubeListBuilder, int[] nArray, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return cubeListBuilder.texOffs(nArray[0], nArray[1]).addBox(f2 * f, f3 * f, f4 * f, f5 * f, f6 * f, f7 * f);
    }

    public static LayerDefinition create(float f) {
        return QuadModels.build(f, false);
    }

    public static LayerDefinition createWarhead(float f) {
        return QuadModels.build(f, true);
    }

    private static void warhead(CubeListBuilder cubeListBuilder, float f) {
        QuadModels.add(cubeListBuilder, ACCENT, f, -1.5f, 0.7f, -6.0f, 3.0f, 3.0f, 11.7f);
        QuadModels.add(cubeListBuilder, ACCENT, f, -1.25f, 0.95f, -7.4f, 2.5f, 2.5f, 1.4f);
        QuadModels.add(cubeListBuilder, ACCENT, f, -0.9f, 1.3f, -8.5f, 1.8f, 1.8f, 1.1f);
        QuadModels.add(cubeListBuilder, BLACK, f, -0.45f, 1.65f, -9.3f, 0.9f, 1.1f, 0.8f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.58f, 0.62f, -3.6f, 3.16f, 3.16f, 0.45f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.58f, 0.62f, 0.0f, 3.16f, 3.16f, 0.45f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.1f, 1.1f, 5.7f, 2.2f, 2.2f, 1.0f);
        QuadModels.add(cubeListBuilder, ACCENT, f, -2.8f, 2.1f, 4.9f, 5.6f, 0.2f, 1.7f);
        QuadModels.add(cubeListBuilder, ACCENT, f, -0.1f, 0.3f, 4.9f, 0.2f, 3.8f, 1.7f);
        QuadModels.add(cubeListBuilder, BLACK, f, -0.6f, 0.2f, -2.2f, 1.2f, 0.6f, 0.9f);
        QuadModels.add(cubeListBuilder, BLACK, f, -0.6f, 0.2f, 1.2f, 1.2f, 0.6f, 0.9f);
    }

    private static LayerDefinition build(float f, boolean bl) {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        QuadModels.add(cubeListBuilder, WHITE, f, -2.6f, -1.6f, -4.2f, 5.2f, 3.0f, 8.4f);
        QuadModels.add(cubeListBuilder, WHITE, f, -2.0f, -2.6f, -3.0f, 4.0f, 1.0f, 5.0f);
        QuadModels.add(cubeListBuilder, LIGHT, f, -0.6f, -2.85f, -3.2f, 1.2f, 0.25f, 6.4f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.4f, -1.2f, -5.4f, 2.8f, 2.0f, 1.4f);
        QuadModels.add(cubeListBuilder, BLACK, f, -0.8f, -0.8f, -5.75f, 1.6f, 1.2f, 0.4f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.6f, -2.0f, 1.5f, 3.2f, 1.2f, 2.6f);
        QuadModels.add(cubeListBuilder, DARK, f, -1.2f, 1.4f, -3.5f, 2.4f, 0.8f, 3.0f);
        QuadModels.add(cubeListBuilder, LIGHT, f, -0.2f, -4.4f, 3.4f, 0.4f, 2.0f, 0.4f);
        if (bl) {
            QuadModels.warhead(cubeListBuilder, f);
        }
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offset((float)0.0f, (float)(-3.0f * f), (float)0.0f));
        float f2 = 4.8f * f;
        float f3 = 6.8f;
        float[] fArray = new float[]{0.7853982f, 2.3561945f, 3.926991f, 5.497787f};
        float[] fArray2 = new float[]{f2, -f2, -f2, f2};
        float[] fArray3 = new float[]{f2, f2, -f2, -f2};
        for (int i = 0; i < 4; ++i) {
            partDefinition2.addOrReplaceChild("arm" + i, QuadModels.box(DARK, f, -0.6f, -0.4f, -f3, 1.2f, 0.8f, f3), PartPose.offsetAndRotation((float)0.0f, (float)(-0.2f * f), (float)0.0f, (float)0.0f, (float)fArray[i], (float)0.0f));
            partDefinition2.addOrReplaceChild("motor" + i, QuadModels.box(BLACK, f, -1.1f, -1.5f, -1.1f, 2.2f, 1.6f, 2.2f), PartPose.offset((float)fArray2[i], (float)0.0f, (float)fArray3[i]));
            CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
            QuadModels.add(cubeListBuilder2, DARK, f, -0.5f, -0.45f, -0.5f, 1.0f, 0.45f, 1.0f);
            QuadModels.add(cubeListBuilder2, DARK, f, -3.6f, -0.1f, -0.45f, 7.2f, 0.2f, 0.9f);
            QuadModels.add(cubeListBuilder2, DARK, f, -0.45f, -0.1f, -3.6f, 0.9f, 0.2f, 7.2f);
            partDefinition2.addOrReplaceChild("rotor" + i, cubeListBuilder2, PartPose.offset((float)fArray2[i], (float)(-1.6f * f), (float)fArray3[i]));
            partDefinition2.addOrReplaceChild("leg" + i, QuadModels.box(DARK, f, -0.4f, 0.0f, -0.4f, 0.8f, 1.6f, 0.8f), PartPose.offset((float)(fArray2[i] * 0.6f), (float)(1.4f * f), (float)(fArray3[i] * 0.72f)));
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }
}

