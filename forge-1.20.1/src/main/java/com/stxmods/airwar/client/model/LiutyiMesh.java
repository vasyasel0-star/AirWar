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

public final class LiutyiMesh {
    private static final float[][] REST = new float[][]{{0.0f, 0.0f, -2.5f, -2.0f, -25.0f, 5.0f, 5.0f, 5.0f}, {0.0f, 128.0f, -1.5f, 3.0f, -24.0f, 3.0f, 1.5f, 3.0f}, {60.0f, 17.0f, 5.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {60.0f, 17.0f, -6.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {61.0f, 17.0f, 6.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {61.0f, 17.0f, -7.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {62.0f, 17.0f, 7.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {62.0f, 17.0f, -8.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {63.0f, 17.0f, 8.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {63.0f, 17.0f, -9.0f, -12.0f, -13.0f, 1.0f, 3.0f, 15.0f}, {65.0f, 17.0f, 9.0f, -12.0f, -13.0f, 1.0f, 3.0f, 14.0f}, {65.0f, 17.0f, -10.0f, -12.0f, -13.0f, 1.0f, 3.0f, 14.0f}, {66.0f, 17.0f, 10.0f, -12.0f, -13.0f, 1.0f, 3.0f, 14.0f}, {66.0f, 17.0f, -11.0f, -12.0f, -13.0f, 1.0f, 3.0f, 14.0f}, {68.0f, 18.0f, 11.0f, -12.0f, -12.0f, 1.0f, 3.0f, 13.0f}, {68.0f, 18.0f, -12.0f, -12.0f, -12.0f, 1.0f, 3.0f, 13.0f}, {69.0f, 18.0f, 12.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {69.0f, 18.0f, -13.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {70.0f, 18.0f, 13.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {70.0f, 18.0f, -14.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {71.0f, 18.0f, 14.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {71.0f, 18.0f, -15.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {72.0f, 18.0f, 15.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {72.0f, 18.0f, -16.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {73.0f, 18.0f, 16.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {73.0f, 18.0f, -17.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {74.0f, 18.0f, 17.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {74.0f, 18.0f, -18.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {75.0f, 18.0f, 18.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {75.0f, 18.0f, -19.0f, -11.0f, -12.0f, 1.0f, 2.0f, 13.0f}, {77.0f, 19.0f, 19.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {77.0f, 19.0f, -20.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {78.0f, 19.0f, 20.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {78.0f, 19.0f, -21.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {79.0f, 19.0f, 21.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {79.0f, 19.0f, -22.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {80.0f, 19.0f, 22.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {80.0f, 19.0f, -23.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {81.0f, 19.0f, 23.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {81.0f, 19.0f, -24.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {82.0f, 19.0f, 24.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {82.0f, 19.0f, -25.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {83.0f, 19.0f, 25.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {83.0f, 19.0f, -26.0f, -11.0f, -11.0f, 1.0f, 2.0f, 12.0f}, {85.0f, 20.0f, 26.0f, -11.0f, -10.0f, 1.0f, 2.0f, 11.0f}, {85.0f, 20.0f, -27.0f, -11.0f, -10.0f, 1.0f, 2.0f, 11.0f}, {86.0f, 20.0f, 27.0f, -11.0f, -10.0f, 1.0f, 2.0f, 11.0f}, {86.0f, 20.0f, -28.0f, -11.0f, -10.0f, 1.0f, 2.0f, 11.0f}, {88.0f, 20.0f, 28.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {88.0f, 20.0f, -29.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {89.0f, 20.0f, 29.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {89.0f, 20.0f, -30.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {90.0f, 20.0f, 30.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {90.0f, 20.0f, -31.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {91.0f, 20.0f, 31.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {91.0f, 20.0f, -32.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {92.0f, 20.0f, 32.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {92.0f, 20.0f, -33.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {93.0f, 20.0f, 33.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {93.0f, 20.0f, -34.0f, -11.0f, -10.0f, 1.0f, 2.0f, 10.0f}, {128.0f, 128.0f, 16.5f, -9.2f, -8.0f, 1.0f, 0.9f, 40.0f}, {128.0f, 128.0f, 16.5f, -6.4f, -8.0f, 1.0f, 0.9f, 40.0f}, {128.0f, 128.0f, 16.6f, -8.3f, -6.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, -2.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 2.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 6.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 10.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 14.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 18.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 22.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 26.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.6f, -8.3f, 30.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, 16.4f, -4.0f, 24.0f, 1.2f, 1.0f, 9.0f}, {128.0f, 128.0f, 16.4f, -5.0f, 24.0f, 1.2f, 1.0f, 9.0f}, {128.0f, 128.0f, 16.4f, -6.0f, 25.0f, 1.2f, 1.0f, 8.0f}, {128.0f, 128.0f, 16.4f, -7.0f, 25.0f, 1.2f, 1.0f, 8.0f}, {128.0f, 128.0f, 16.4f, -8.0f, 26.0f, 1.2f, 1.0f, 7.0f}, {128.0f, 128.0f, 16.4f, -9.0f, 26.0f, 1.2f, 1.0f, 7.0f}, {128.0f, 128.0f, 16.4f, -10.0f, 27.0f, 1.2f, 1.0f, 6.0f}, {128.0f, 128.0f, 16.4f, -11.0f, 27.0f, 1.2f, 1.0f, 6.0f}, {128.0f, 128.0f, 16.4f, -12.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, 16.4f, -13.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, 16.4f, -14.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, 16.4f, -15.0f, 29.0f, 1.2f, 1.0f, 4.0f}, {128.0f, 128.0f, 16.4f, -16.0f, 29.0f, 1.2f, 1.0f, 4.0f}, {128.0f, 128.0f, 16.4f, -17.0f, 30.0f, 1.2f, 1.0f, 3.0f}, {128.0f, 128.0f, 16.4f, -18.0f, 30.0f, 1.2f, 1.0f, 3.0f}, {128.0f, 128.0f, 16.4f, -19.0f, 31.0f, 1.2f, 1.0f, 2.0f}, {128.0f, 128.0f, 16.4f, -20.0f, 31.0f, 1.2f, 1.0f, 2.0f}, {128.0f, 128.0f, -17.5f, -9.2f, -8.0f, 1.0f, 0.9f, 40.0f}, {128.0f, 128.0f, -17.5f, -6.4f, -8.0f, 1.0f, 0.9f, 40.0f}, {128.0f, 128.0f, -17.4f, -8.3f, -6.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, -2.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 2.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 6.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 10.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 14.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 18.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 22.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 26.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.4f, -8.3f, 30.0f, 0.8f, 1.9f, 0.7f}, {128.0f, 128.0f, -17.6f, -4.0f, 24.0f, 1.2f, 1.0f, 9.0f}, {128.0f, 128.0f, -17.6f, -5.0f, 24.0f, 1.2f, 1.0f, 9.0f}, {128.0f, 128.0f, -17.6f, -6.0f, 25.0f, 1.2f, 1.0f, 8.0f}, {128.0f, 128.0f, -17.6f, -7.0f, 25.0f, 1.2f, 1.0f, 8.0f}, {128.0f, 128.0f, -17.6f, -8.0f, 26.0f, 1.2f, 1.0f, 7.0f}, {128.0f, 128.0f, -17.6f, -9.0f, 26.0f, 1.2f, 1.0f, 7.0f}, {128.0f, 128.0f, -17.6f, -10.0f, 27.0f, 1.2f, 1.0f, 6.0f}, {128.0f, 128.0f, -17.6f, -11.0f, 27.0f, 1.2f, 1.0f, 6.0f}, {128.0f, 128.0f, -17.6f, -12.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, -17.6f, -13.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, -17.6f, -14.0f, 28.0f, 1.2f, 1.0f, 5.0f}, {128.0f, 128.0f, -17.6f, -15.0f, 29.0f, 1.2f, 1.0f, 4.0f}, {128.0f, 128.0f, -17.6f, -16.0f, 29.0f, 1.2f, 1.0f, 4.0f}, {128.0f, 128.0f, -17.6f, -17.0f, 30.0f, 1.2f, 1.0f, 3.0f}, {128.0f, 128.0f, -17.6f, -18.0f, 30.0f, 1.2f, 1.0f, 3.0f}, {128.0f, 128.0f, -17.6f, -19.0f, 31.0f, 1.2f, 1.0f, 2.0f}, {128.0f, 128.0f, -17.6f, -20.0f, 31.0f, 1.2f, 1.0f, 2.0f}, {128.0f, 128.0f, -17.0f, -14.5f, 28.5f, 34.0f, 1.5f, 5.0f}};
    private static final float[][] PROP = new float[][]{{128.0f, 128.0f, -3.5f, -1.0f, 0.0f, 7.0f, 2.0f, 1.0f}, {128.0f, 128.0f, -9.0f, 0.0f, 0.0f, 18.0f, 1.0f, 1.0f}, {128.0f, 128.0f, -1.5f, -1.5f, -1.0f, 3.0f, 3.0f, 2.0f}};
    private static final float CY = -6.0f;
    private static final int STRIPS = 7;
    private static final float A = 5.5f;
    private static final float B = 6.0f;
    private static final float N = 2.4f;
    private static final int BASE_U = 80;
    private static final int BASE_V = 212;
    private static final int SEAM_U = 80;
    private static final int SEAM_V = 235;

    private LiutyiMesh() {
    }

    private static void slice(CubeListBuilder cubeListBuilder, float f, float f2, float f3, float f4, boolean bl) {
        float f5 = 2.0f * f4 / 7.0f;
        for (int i = 0; i < 7; ++i) {
            float f6 = -f4 + (float)i * f5;
            float f7 = Math.abs((f6 + f5 * 0.5f) / f4);
            if (f6 + f5 * 0.5f > 0.0f) {
                f7 = (float)Math.pow(f7, 3.0);
            }
            float f8 = f3 * (float)Math.pow(Math.max(1.0E-4, 1.0 - Math.pow(f7, 2.4f)), 0.41666665010982157);
            cubeListBuilder.texOffs(bl ? 80 : 80, bl ? 235 : 212).addBox(-f8, -f4 + f6, f, 2.0f * f8, f5, f2);
        }
    }

    /*
     * WARNING - void declaration
     */
    public static LayerDefinition create() {
        float f;
        float f2;
        float f3;
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        for (int i = 0; i < 26; ++i) {
            f3 = ((float)i + 0.5f) / 26.0f;
            float f4 = (float)Math.pow(1.0 - Math.pow(1.0 - (double)f3, 1.8), 0.5555555555555556);
            LiutyiMesh.slice(cubeListBuilder, -40.0f + (float)i * 1.0f, 1.0f, 5.5f * f4, 6.0f * f4, i % 5 == 4);
        }
        float[] fArray = new float[]{-11.0f, -8.0f, -4.0f, 0.0f, 1.6f};
        f3 = -14.0f;
        int object = 0;
        while (object < fArray.length) {
            f2 = fArray[object];
            if (f2 > f3 + 0.01f) {
                LiutyiMesh.slice(cubeListBuilder, f3, f2 - f3, 5.5f, 6.0f, false);
                f3 = f2;
            }
            if ((f = Math.min(0.4f, 2.0f - f3)) > 0.01f) {
                LiutyiMesh.slice(cubeListBuilder, f3, f, 5.5f, 6.0f, true);
                f3 += f;
            }
            ++object;
        }
        if (f3 < 1.99f) {
            LiutyiMesh.slice(cubeListBuilder, f3, 2.0f - f3, 5.5f, 6.0f, false);
        }
        cubeListBuilder.texOffs(0, 0).addBox(-5.5f, -12.0f, -13.0f, 11.0f, 3.0f, 15.0f);
        int var5_10 = 0;
        while (var5_10 < 16) {
            f2 = ((float)var5_10 + 0.5f) / 16.0f;
            f = 0.45f * f2 + 0.55f * f2 * f2;
            LiutyiMesh.sliceTail(cubeListBuilder, 2.0f + (float)var5_10 * 0.75f, 0.75f, 5.5f + -3.2f * f, 6.0f + -3.3f * f, var5_10 % 5 == 4);
            ++var5_10;
        }
        for (float[] fArray2 : REST) {
            cubeListBuilder.texOffs((int)fArray2[0], (int)fArray2[1]).addBox(fArray2[2], fArray2[3], fArray2[4], fArray2[5], fArray2[6], fArray2[7]);
        }
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offsetAndRotation((float)0.0f, (float)-3.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f));
        CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
        for (float[] fArray3 : PROP) {
            cubeListBuilder2.texOffs((int)fArray3[0], (int)fArray3[1]).addBox(fArray3[2], fArray3[3], fArray3[4], fArray3[5], fArray3[6], fArray3[7]);
        }
        partDefinition2.addOrReplaceChild("propeller", cubeListBuilder2, PartPose.offsetAndRotation((float)0.0f, (float)-6.0f, (float)15.0f, (float)0.0f, (float)0.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }

    static {
        LiutyiMesh.REST[0][2] = -1.8f;
        LiutyiMesh.REST[0][3] = -1.0f;
        LiutyiMesh.REST[0][4] = -25.0f;
        LiutyiMesh.REST[0][5] = 3.6f;
        LiutyiMesh.REST[0][6] = 3.6f;
        LiutyiMesh.REST[0][7] = 3.6f;
        LiutyiMesh.REST[1][2] = -1.0f;
        LiutyiMesh.REST[1][3] = 0.0f;
        LiutyiMesh.REST[1][4] = -24.0f;
        LiutyiMesh.REST[1][5] = 2.0f;
        LiutyiMesh.REST[1][6] = 1.0f;
        LiutyiMesh.REST[1][7] = 2.0f;
    }

    private static void sliceTail(CubeListBuilder cubeListBuilder, float f, float f2, float f3, float f4, boolean bl) {
        float f5 = 2.0f * f4 / 7.0f;
        for (int i = 0; i < 7; ++i) {
            float f6 = -f4 + (float)i * f5;
            float f7 = Math.abs((f6 + f5 * 0.5f) / f4);
            float f8 = f3 * (float)Math.pow(Math.max(1.0E-4, 1.0 - Math.pow(f7, 2.4f)), 0.41666665010982157);
            cubeListBuilder.texOffs(bl ? 80 : 80, bl ? 235 : 212).addBox(-f8, -6.0f + f6, f, 2.0f * f8, f5, f2);
        }
    }
}

