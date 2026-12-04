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

public final class HqModels {
    private HqModels() {
    }

    private static void oct(CubeListBuilder cubeListBuilder, int n, int n2, float f, float f2, float f3, float f4, float f5) {
        cubeListBuilder.texOffs(n, n2).addBox(-f3 / 2.0f, f5 - 0.31f * f4, f, f3, 0.62f * f4, f2);
        cubeListBuilder.texOffs(n, n2).addBox(-0.31f * f3, f5 - f4 / 2.0f, f, 0.62f * f3, f4, f2);
    }

    private static void bx(CubeListBuilder cubeListBuilder, int n, int n2, float f, float f2, float f3, float f4, float f5, float f6) {
        cubeListBuilder.texOffs(n, n2).addBox(f, f2, f3, f4, f5, f6);
    }

    public static LayerDefinition gerbera() {
        int n;
        float[][] fArrayArray;
        float f;
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        float f2 = -27.0f;
        float f3 = -14.0f;
        for (float f4 = f2; f4 < f3 - 0.01f; f4 += 1.0f) {
            float f5 = (f4 + 0.5f - f2) / (f3 - f2);
            float f6 = (float)Math.sqrt(1.0 - Math.pow(1.0 - (double)f5, 2.2));
            float f7 = Math.max(1.4f, 6.0f * f6);
            float f8 = Math.max(1.4f, 5.0f * f6);
            f = -3.5f - 0.3f * (1.0f - f5);
            boolean bl = f4 < -23.9f;
            HqModels.oct(cubeListBuilder, bl ? 0 : 0, bl ? 200 : 0, f4, 1.0f, f7, f8, f);
        }
        for (float[] fArray : fArrayArray = new float[][]{{-14.0f, -9.0f, 0.0f}, {-9.0f, -7.8f, 1.0f}, {-7.8f, 2.0f, 0.0f}, {2.0f, 3.4f, 1.0f}, {3.4f, 14.0f, 0.0f}}) {
            HqModels.oct(cubeListBuilder, (int)fArray[2] == 1 ? 50 : 0, (int)fArray[2] == 1 ? 200 : 0, fArray[0], fArray[1] - fArray[0], 6.0f, 5.0f, -3.5f);
        }
        for (float f9 = 14.0f; f9 < 18.99f; f9 += 1.0f) {
            float f10 = (f9 + 0.5f - 14.0f) / 5.0f;
            float f11 = (float)Math.sqrt(Math.max(0.0, 1.0 - (double)(f10 * f10)));
            float f12 = 2.4f + 3.6f * f11;
            f = 2.4f + 2.6f * f11;
            float f13 = -3.5f - 1.1f * f10;
            HqModels.oct(cubeListBuilder, 0, 0, f9, 1.0f, f12, f, f13);
        }
        HqModels.oct(cubeListBuilder, 0, 200, 19.0f, 2.3f, 2.2f, 2.2f, -4.6f);
        for (int i = -1; i <= 1; i += 2) {
            for (float f14 = 0.5f; f14 < 18.99f; f14 += 0.5f) {
                float f15;
                float f16 = f14 + 0.25f;
                float f17 = -10.0f + 1.0f * f16;
                f = 16.0f - 0.1f * f16;
                float f18 = 1.2f;
                float f19 = 19.0f - f18;
                if (f16 > f19) {
                    f15 = (float)(1.0 - Math.sqrt(Math.max(0.0, 1.0 - Math.pow((f16 - f19) / f18, 2.0))));
                    f17 += f18 * f15;
                    f -= f18 * f15;
                }
                if (f - f17 < 0.8f) continue;
                f15 = f - f17;
                int n2 = Math.round(65.0f - f15);
                int n3 = Math.round(70.0f - f15);
                float f20 = i > 0 ? f14 : -(f14 + 0.5f);
                cubeListBuilder.texOffs(n2, n3).addBox(f20, -2.6f, f17, 0.5f, 1.2f, f15);
            }
        }
        float[] fArray = new float[]{-13.0f, -9.5f, -6.0f, -2.5f, 1.0f, 4.5f};
        for (int i = -1; i <= 1; i += 2) {
            for (float f21 : fArray) {
                HqModels.bx(cubeListBuilder, 0, 200, (float)i * 1.6f - 0.25f, -6.15f, f21, 0.5f, 0.15f, 2.4f);
            }
        }
        float[][] fArrayArray2 = new float[][]{{-6.0f, 3.0f}, {-1.0f, 3.0f}, {4.0f, 3.0f}, {9.0f, 3.0f}};
        for (n = -1; n <= 1; n += 2) {
            for (float[] fArray2 : fArrayArray2) {
                HqModels.bx(cubeListBuilder, 0, 200, (float)n * 3.5f - 0.25f, -2.75f, fArray2[0], 0.5f, 0.15f, fArray2[1]);
            }
        }
        for (n = -1; n <= 1; n += 2) {
            HqModels.bx(cubeListBuilder, 0, 200, (float)n * 9.0f - 0.8f, -2.75f, 9.5f, 1.6f, 0.15f, 2.2f);
            HqModels.bx(cubeListBuilder, 0, 200, (float)n * 14.0f - 0.8f, -2.75f, 9.0f, 1.6f, 0.15f, 2.2f);
        }
        for (n = 0; n < 22; ++n) {
            float f22 = (float)n / 21.0f;
            float f23 = -5.6f - 0.5f * (float)n;
            float f24 = 3.5f + 7.2f * f22;
            float f25 = 14.0f - 0.4f * f22;
            boolean bl = n >= 20;
            cubeListBuilder.texOffs(bl ? 100 : 0, bl ? 200 : 0).addBox(-0.4f, f23 - 0.5f, f24, 0.8f, 0.5f, f25 - f24);
        }
        PartDefinition gerberaBody = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offset((float)0.0f, (float)-3.0f, (float)0.0f));
        CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
        HqModels.bx(cubeListBuilder2, 150, 200, -3.5f, -0.6f, -0.3f, 7.0f, 1.2f, 0.5f);
        HqModels.bx(cubeListBuilder2, 0, 200, -0.9f, -0.9f, -1.0f, 1.8f, 1.8f, 2.0f);
        gerberaBody.addOrReplaceChild("propeller", cubeListBuilder2, PartPose.offset(0.0f, -4.6f, 21.9f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }

    public static LayerDefinition bayraktar() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        float f = -43.0f;
        float f2 = -18.0f;
        for (float f3 = f; f3 < f2 - 0.01f; f3 += 1.0f) {
            float f4 = (f3 + 0.5f - f) / (f2 - f);
            float f5 = (float)Math.pow(f4, 0.5);
            f5 = f5 * 0.75f + 0.25f;
            float f6 = Math.max(1.6f, 8.8f * f5);
            float f7 = Math.max(1.6f, 10.8f * f5);
            float f8 = -5.0f - f7 * 0.5f;
            boolean bl = (int)(f3 + 43.0f) % 6 == 5;
            HqModels.oct(cubeListBuilder, bl ? 70 : 0, bl ? 130 : 130, f3, 1.0f, f6, f7, f8);
        }
        HqModels.bx(cubeListBuilder, 204, 0, -4.5f, -16.0f, -18.0f, 9.0f, 11.0f, 16.0f);
        HqModels.bx(cubeListBuilder, 44, 51, -3.5f, -15.0f, -2.0f, 7.0f, 10.0f, 14.0f);
        HqModels.bx(cubeListBuilder, 214, 51, -2.5f, -14.0f, 12.0f, 5.0f, 7.0f, 8.0f);
        HqModels.bx(cubeListBuilder, 52, 89, -2.0f, -14.0f, -20.0f, 4.0f, 2.0f, 2.0f);
        HqModels.bx(cubeListBuilder, 146, 75, -1.0f, -9.0f, -30.0f, 2.0f, 1.0f, 2.0f);
        HqModels.bx(cubeListBuilder, 208, 101, -1.0f, -6.0f, -31.0f, 2.0f, 1.0f, 2.0f);
        HqModels.bx(cubeListBuilder, 81, 90, -1.25f, -5.5f, -33.0f, 2.5f, 2.5f, 2.5f);
        HqModels.bx(cubeListBuilder, 86, 51, 4.0f, -15.5f, -17.0f, 18.0f, 2.0f, 14.0f);
        HqModels.bx(cubeListBuilder, 26, 75, 22.0f, -15.5f, -17.0f, 18.0f, 2.0f, 12.0f);
        HqModels.bx(cubeListBuilder, 178, 75, 40.0f, -15.5f, -17.0f, 16.0f, 2.0f, 10.0f);
        HqModels.bx(cubeListBuilder, 96, 89, 56.0f, -15.5f, -17.0f, 12.0f, 2.0f, 8.0f);
        HqModels.bx(cubeListBuilder, 150, 51, -22.0f, -15.5f, -17.0f, 18.0f, 2.0f, 14.0f);
        HqModels.bx(cubeListBuilder, 86, 75, -40.0f, -15.5f, -17.0f, 18.0f, 2.0f, 12.0f);
        HqModels.bx(cubeListBuilder, 0, 89, -56.0f, -15.5f, -17.0f, 16.0f, 2.0f, 10.0f);
        HqModels.bx(cubeListBuilder, 136, 89, -68.0f, -15.5f, -17.0f, 12.0f, 2.0f, 8.0f);
        HqModels.bx(cubeListBuilder, 84, 101, 25.0f, -13.5f, -13.0f, 2.0f, 3.0f, 6.0f);
        HqModels.bx(cubeListBuilder, 100, 101, 36.0f, -13.5f, -12.0f, 2.0f, 3.0f, 6.0f);
        HqModels.bx(cubeListBuilder, 116, 101, -27.0f, -13.5f, -13.0f, 2.0f, 3.0f, 6.0f);
        HqModels.bx(cubeListBuilder, 132, 101, -38.0f, -13.5f, -12.0f, 2.0f, 3.0f, 6.0f);
        HqModels.bx(cubeListBuilder, 0, 0, 16.5f, -13.5f, -16.0f, 3.0f, 3.0f, 48.0f);
        HqModels.bx(cubeListBuilder, 102, 0, -19.5f, -13.5f, -16.0f, 3.0f, 3.0f, 48.0f);
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offset((float)0.0f, (float)-3.0f, (float)0.0f));
        HqModels.gear(partDefinition2, "gear_nose", 0.0f, -22.0f, 0.0f, 140, 130, 210, 130);
        HqModels.gear(partDefinition2, "gear_r", 4.6f, -7.5f, -0.13f, 140, 130, 210, 130);
        HqModels.gear(partDefinition2, "gear_l", -4.6f, -7.5f, 0.13f, 140, 130, 210, 130);
        CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
        HqModels.bx(cubeListBuilder2, 216, 101, -8.0f, -1.0f, 0.0f, 16.0f, 2.0f, 1.0f);
        HqModels.bx(cubeListBuilder2, 188, 101, -1.5f, -1.5f, -1.0f, 3.0f, 3.0f, 3.0f);
        partDefinition2.addOrReplaceChild("propeller", cubeListBuilder2, PartPose.offset((float)0.0f, (float)-10.5f, (float)22.0f)); // child of body (was root -> never spun)
        CubeListBuilder cubeListBuilder3 = CubeListBuilder.create();
        HqModels.bx(cubeListBuilder3, 176, 89, -21.0f, -0.5f, -4.5f, 24.0f, 1.0f, 9.0f);
        partDefinition.addOrReplaceChild("tail_r", cubeListBuilder3, PartPose.offsetAndRotation((float)18.0f, (float)-12.0f, (float)29.0f, (float)0.0f, (float)0.0f, (float)0.5235988f));
        CubeListBuilder cubeListBuilder4 = CubeListBuilder.create();
        HqModels.bx(cubeListBuilder4, 0, 101, -3.0f, -0.5f, -4.5f, 24.0f, 1.0f, 9.0f);
        partDefinition.addOrReplaceChild("tail_l", cubeListBuilder4, PartPose.offsetAndRotation((float)-18.0f, (float)-12.0f, (float)29.0f, (float)0.0f, (float)0.0f, (float)-0.5235988f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }

    private static void gear(PartDefinition partDefinition, String string, float f, float f2, float f3, int n, int n2, int n3, int n4) {
        float f4 = f >= 0.0f ? 1.0f : -1.0f;
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        cubeListBuilder.texOffs(n3, n4).addBox(-1.3f, -1.0f, -2.0f, 2.6f, 1.4f, 4.0f);
        partDefinition.addOrReplaceChild(string + "_fair", cubeListBuilder, PartPose.offset((float)(f * 0.75f), (float)-5.2f, (float)f2));
        CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
        cubeListBuilder2.texOffs(n3, n4).addBox(-0.45f, 0.0f, -0.45f, 0.9f, 4.0f, 0.9f);
        partDefinition.addOrReplaceChild(string + "_strut", cubeListBuilder2, PartPose.offsetAndRotation((float)(f * 0.75f), (float)-5.2f, (float)f2, (float)0.0f, (float)0.0f, (float)f3));
        float f5 = f * 0.75f + (float)Math.sin(-f3) * 0.0f + (f == 0.0f ? 0.0f : f4 * 0.45f * 0.0f);
        float f6 = f * 0.75f - (float)Math.sin(f3) * 4.0f;
        float f7 = -5.2f + (float)Math.cos(f3) * 4.0f;
        CubeListBuilder cubeListBuilder3 = CubeListBuilder.create();
        cubeListBuilder3.texOffs(n, n2).addBox(-0.8f, -1.45f, -1.45f, 1.6f, 2.9f, 2.9f);
        partDefinition.addOrReplaceChild(string + "_w1", cubeListBuilder3, PartPose.offset((float)f6, (float)(f7 - 0.2f), (float)f2));
        CubeListBuilder cubeListBuilder4 = CubeListBuilder.create();
        cubeListBuilder4.texOffs(n, n2).addBox(-0.8f, -1.45f, -1.45f, 1.6f, 2.9f, 2.9f);
        partDefinition.addOrReplaceChild(string + "_w2", cubeListBuilder4, PartPose.offsetAndRotation((float)f6, (float)(f7 - 0.2f), (float)f2, (float)0.7853982f, (float)0.0f, (float)0.0f));
        CubeListBuilder cubeListBuilder5 = CubeListBuilder.create();
        cubeListBuilder5.texOffs(n3, n4).addBox(-0.95f, -0.5f, -0.5f, 1.9f, 1.0f, 1.0f);
        partDefinition.addOrReplaceChild(string + "_hub", cubeListBuilder5, PartPose.offset((float)f6, (float)(f7 - 0.2f), (float)f2));
    }
}

