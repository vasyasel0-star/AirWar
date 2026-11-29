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

public final class GarpiyaModel {
    private static final int SK_V = 60;
    private static final int STEEL_U = 0;
    private static final int STEEL_V = 132;
    private static final int BLACK_U = 0;
    private static final int BLACK_V = 144;
    private static int counter;

    private GarpiyaModel() {
    }

    private static int skinV(float f) {
        return (int)(60.0f + (f + 27.0f));
    }

    private static void prism(PartDefinition partDefinition, float f, float f2, float f3, float f4, float f5, int n, int n2, int n3) {
        float f6 = (float)(2.0 * (double)f5 * Math.tan(Math.PI / (2.0 * (double)n))) + 0.03f;
        for (int i = 0; i < n; ++i) {
            CubeListBuilder cubeListBuilder = CubeListBuilder.create().texOffs(n2, n3).addBox(-f6 / 2.0f, -f5, f3, f6, 2.0f * f5, f4);
            partDefinition.addOrReplaceChild("g" + counter++, cubeListBuilder, PartPose.offsetAndRotation((float)f, (float)f2, (float)0.0f, (float)0.0f, (float)0.0f, (float)((float)(Math.PI * (double)i / (double)n))));
        }
    }

    private static void skin(PartDefinition partDefinition, float f, float f2, float f3, float f4, float f5, int n) {
        GarpiyaModel.prism(partDefinition, f, f2, f3, f4, f5, n, 0, GarpiyaModel.skinV(f3));
    }

    private static int sides(float f) {
        return f >= 1.6f ? 8 : (f >= 1.0f ? 5 : 3);
    }

    private static void rings(PartDefinition partDefinition, float f, float f2, float[][] fArray) {
        for (float[] fArray2 : fArray) {
            GarpiyaModel.skin(partDefinition, f, f2, fArray2[0], fArray2[1], fArray2[2], GarpiyaModel.sides(fArray2[2]));
        }
    }

    private static CubeListBuilder wing() {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        for (int i = 0; i < 2; ++i) {
            for (int j = 0; j < 84; ++j) {
                float f = 2.0f + (float)j * 0.25f;
                float f2 = f + 0.125f;
                float f3 = -10.0f + 1.55f * (f2 - 2.5f);
                float f4 = 3.0f - 1.8f * Math.min(1.0f, Math.max(0.0f, (f2 - 5.0f) / 18.0f));
                float f5 = i == 0 ? f : -f - 0.25f;
                cubeListBuilder.texOffs(0, GarpiyaModel.skinV(f3)).addBox(f5, -1.0f - f4, f3, 0.25f, f4, 22.0f - f3);
            }
        }
        return cubeListBuilder;
    }

    public static LayerDefinition createGarpiyaA1() {
        counter = 0;
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", GarpiyaModel.wing(), PartPose.offset((float)0.0f, (float)-3.0f, (float)0.0f));
        GarpiyaModel.skin(partDefinition2, 0.0f, -3.5f, -20.0f, 48.0f, 2.5f, 8);
        GarpiyaModel.rings(partDefinition2, 0.0f, -3.5f, new float[][]{{-21.5f, 1.5f, 2.4f}, {-23.0f, 1.5f, 2.1f}, {-24.4f, 1.4f, 1.7f}, {-25.6f, 1.2f, 1.2f}, {-26.5f, 0.9f, 0.75f}});
        float f = -7.0f;
        GarpiyaModel.skin(partDefinition2, 0.0f, f, 15.0f, 11.0f, 2.0f, 6);
        GarpiyaModel.rings(partDefinition2, 0.0f, f, new float[][]{{13.6f, 0.7f, 0.9f}, {14.3f, 0.7f, 1.6f}, {26.0f, 1.0f, 1.5f}, {27.0f, 0.8f, 1.0f}});
        GarpiyaModel.rings(partDefinition2, 0.0f, -3.5f, new float[][]{{28.0f, 1.4f, 2.3f}, {29.4f, 1.2f, 1.8f}, {30.6f, 0.9f, 1.2f}});
        partDefinition2.addOrReplaceChild("body_r0", CubeListBuilder.create().texOffs(147, 155).addBox(-1.2f, -3.0f, 0.0f, 1.0f, 3.0f, 4.5f), PartPose.offsetAndRotation((float)22.2f, (float)-1.0f, (float)17.5f, (float)0.0f, (float)0.0f, (float)0.3142f));
        partDefinition2.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(57, 171).addBox(-1.2f, -5.0f, 1.0f, 1.0f, 2.0f, 3.0f), PartPose.offsetAndRotation((float)22.2f, (float)-1.0f, (float)17.5f, (float)0.0f, (float)0.0f, (float)0.3142f));
        partDefinition2.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(166, 155).addBox(-0.8f, -3.0f, 0.0f, 1.0f, 3.0f, 4.5f), PartPose.offsetAndRotation((float)-22.2f, (float)-1.0f, (float)17.5f, (float)0.0f, (float)0.0f, (float)-0.3142f));
        partDefinition2.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(72, 171).addBox(-0.8f, -5.0f, 1.0f, 1.0f, 2.0f, 3.0f), PartPose.offsetAndRotation((float)-22.2f, (float)-1.0f, (float)17.5f, (float)0.0f, (float)0.0f, (float)-0.3142f));
        PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("propeller", CubeListBuilder.create().texOffs(141, 181).addBox(-4.0f, -1.0f, 0.0f, 8.0f, 2.0f, 1.0f).texOffs(160, 181).addBox(-8.0f, 0.0f, 0.0f, 16.0f, 1.0f, 1.0f), PartPose.offset((float)0.0f, (float)-3.5f, (float)32.8f));
        GarpiyaModel.prism(partDefinition3, 0.0f, 0.0f, -1.0f, 2.0f, 1.5f, 4, 0, 132);
        GarpiyaModel.prism(partDefinition3, 0.0f, 0.0f, 1.0f, 0.8f, 0.9f, 3, 0, 132);
        GarpiyaModel.prism(partDefinition3, 0.0f, 0.0f, -1.7f, 0.7f, 1.0f, 3, 0, 132);
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }
}

