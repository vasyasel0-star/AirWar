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

public final class CargoModel {
    private static final int[] BODY = new int[]{0, 0};
    private static final int[] CARGO = new int[]{64, 0};
    private static final int[] LIGHT = new int[]{128, 0};
    private static final int[] MID = new int[]{192, 0};
    private static final int[] DARKG = new int[]{0, 32};
    private static final int[] DARKER = new int[]{64, 32};
    private static final int[] BLACK = new int[]{128, 32};
    private static final int[] RUBBER = new int[]{192, 32};
    private static final int[] METAL = new int[]{0, 64};
    private static final int[] GLASS = new int[]{64, 64};
    private static final int[] LEDG = new int[]{128, 64};
    private static final int[] LEDR = new int[]{192, 64};
    private static final int[] ORANGE = new int[]{0, 96};
    private static final int[] WHITE = new int[]{64, 96};
    private static final float GROUND = 11.0f;
    private static final float ARM = 9.0f;
    private static final float PI = (float)Math.PI;
    private static int uid;

    private CargoModel() {
    }

    private static CubeListBuilder box(CubeListBuilder cubeListBuilder, int[] nArray, float f, float f2, float f3, float f4, float f5, float f6) {
        return cubeListBuilder.texOffs(nArray[0], nArray[1]).addBox(f, f2, f3, f4, f5, f6);
    }

    private static void octa(PartDefinition partDefinition, int[] nArray, float f, float f2, float f3, float f4, float f5) {
        partDefinition.addOrReplaceChild("oa" + uid++, CargoModel.box(CubeListBuilder.create(), nArray, -f4, f2, -f4, 2.0f * f4, f5, 2.0f * f4), PartPose.offset((float)f, (float)0.0f, (float)f3));
        partDefinition.addOrReplaceChild("ob" + uid++, CargoModel.box(CubeListBuilder.create(), nArray, -f4, f2 + 0.02f, -f4, 2.0f * f4, f5 - 0.04f, 2.0f * f4), PartPose.offsetAndRotation((float)f, (float)0.0f, (float)f3, (float)0.0f, (float)0.7853982f, (float)0.0f));
    }

    private static void blade(PartDefinition partDefinition, String string, float f) {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        CargoModel.box(cubeListBuilder, BLACK, 0.7f, -0.12f, -0.5f, 1.2f, 0.24f, 1.0f);
        CargoModel.box(cubeListBuilder, BLACK, 1.9f, -0.11f, -0.45f, 1.5f, 0.22f, 0.9f);
        CargoModel.box(cubeListBuilder, BLACK, 3.4f, -0.1f, -0.38f, 1.2f, 0.2f, 0.76f);
        CargoModel.box(cubeListBuilder, WHITE, 4.5f, -0.105f, -0.39f, 0.35f, 0.21f, 0.78f);
        partDefinition.addOrReplaceChild(string, cubeListBuilder, PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.17f, (float)f, (float)0.0f));
    }

    public static LayerDefinition create() {
        float f;
        uid = 0;
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        CargoModel.box(cubeListBuilder, BODY, -3.5f, -2.2f, -5.5f, 7.0f, 4.4f, 11.0f);
        CargoModel.box(cubeListBuilder, MID, -2.8f, -3.4f, -4.6f, 5.6f, 1.3f, 9.2f);
        CargoModel.box(cubeListBuilder, DARKG, -3.1f, -2.25f, -4.9f, 6.2f, 0.28f, 9.8f);
        CargoModel.box(cubeListBuilder, DARKG, -2.8f, -1.4f, -6.5f, 5.6f, 2.8f, 1.0f);
        CargoModel.box(cubeListBuilder, BLACK, -2.0f, 0.1f, -7.4f, 4.0f, 2.6f, 1.0f);
        CargoModel.box(cubeListBuilder, GLASS, -1.1f, 0.7f, -8.0f, 2.2f, 1.4f, 0.6f);
        CargoModel.box(cubeListBuilder, METAL, -0.45f, 1.15f, -8.15f, 0.9f, 0.5f, 0.2f);
        CargoModel.box(cubeListBuilder, LEDR, -2.6f, -0.9f, -6.62f, 0.9f, 0.6f, 0.2f);
        CargoModel.box(cubeListBuilder, LEDG, 1.7f, -0.9f, -6.62f, 0.9f, 0.6f, 0.2f);
        for (float f2 : new float[]{-1.0f, 1.0f}) {
            f = f2 < 0.0f ? -4.4f : 3.5f;
            CargoModel.box(cubeListBuilder, DARKG, f, -2.0f, -4.2f, 0.9f, 4.0f, 8.4f);
            for (int i = 0; i < 4; ++i) {
                CargoModel.box(cubeListBuilder, BLACK, f2 < 0.0f ? f - 0.08f : f + 0.88f, -1.2f, -3.4f + (float)i * 1.9f, 0.2f, 2.4f, 0.7f);
            }
            CargoModel.box(cubeListBuilder, LIGHT, f + (f2 < 0.0f ? 0.15f : 0.0f), -2.35f, -4.6f, 0.75f, 0.35f, 9.2f);
        }
        CargoModel.box(cubeListBuilder, DARKG, -4.0f, 2.5f, -4.2f, 8.0f, 0.8f, 8.4f);
        CargoModel.box(cubeListBuilder, CARGO, -4.5f, 3.3f, -5.0f, 9.0f, 7.1f, 10.0f);
        CargoModel.box(cubeListBuilder, DARKG, -4.65f, 10.4f, -5.15f, 9.3f, 0.55f, 10.3f);
        float[] fArray = new float[]{-1.0f, 1.0f};
        int n = fArray.length;
        for (int i = 0; i < n; ++i) {
            float f2;
            f2 = fArray[i];
            f = f2 * 6.0f;
            for (float f3 : new float[]{-4.3f, 3.5f}) {
                CargoModel.box(cubeListBuilder, DARKG, f - 0.5f, 3.0f, f3, 1.0f, 7.4f, 0.8f);
            }
            CargoModel.box(cubeListBuilder, DARKG, f - 0.5f, 2.6f, -4.6f, 1.0f, 0.9f, 9.6f);
            CargoModel.box(cubeListBuilder, METAL, f - 0.6f, 9.9f, -6.0f, 1.2f, 1.1f, 12.0f);
            CargoModel.box(cubeListBuilder, DARKER, f - 0.7f, 9.7f, -6.2f, 1.4f, 1.5f, 0.6f);
            CargoModel.box(cubeListBuilder, DARKER, f - 0.7f, 9.7f, 5.6f, 1.4f, 1.5f, 0.6f);
            CargoModel.box(cubeListBuilder, DARKG, f2 < 0.0f ? -5.5f : 4.5f, 6.4f, -2.0f, 1.0f, 1.0f, 4.0f);
            CargoModel.box(cubeListBuilder, DARKG, f2 < 0.0f ? -5.6f : 4.65f, 9.5f, -5.0f, 0.95f, 1.3f, 10.0f);
            CargoModel.box(cubeListBuilder, DARKG, f2 < 0.0f ? -5.5f : 4.5f, 2.6f, -1.0f, 1.0f, 0.7f, 2.0f);
        }
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offset((float)0.0f, (float)-11.0f, (float)0.0f));
        for (n = 0; n < 2; ++n) {
            float f4 = n == 0 ? 0.7853982f : -0.7853982f;
            CubeListBuilder cubeListBuilder2 = CubeListBuilder.create();
            CargoModel.box(cubeListBuilder2, DARKG, -3.0f, -1.9f, -1.3f, 6.0f, 2.6f, 2.6f);
            CargoModel.box(cubeListBuilder2, MID, -13.5f, -1.4f, -0.75f, 27.0f, 1.5f, 1.5f);
            CargoModel.box(cubeListBuilder2, DARKER, -10.2f, -1.7f, -1.05f, 1.0f, 2.1f, 2.1f);
            CargoModel.box(cubeListBuilder2, DARKER, 9.2f, -1.7f, -1.05f, 1.0f, 2.1f, 2.1f);
            partDefinition2.addOrReplaceChild("arm" + n, cubeListBuilder2, PartPose.offsetAndRotation((float)0.0f, (float)-0.4f, (float)0.0f, (float)0.0f, (float)f4, (float)0.0f));
        }
        n = 0;
        for (float f5 : new float[]{-1.0f, 1.0f}) {
            for (float f6 : new float[]{-1.0f, 1.0f}) {
                float f7 = f5 * 9.0f;
                float f8 = f6 * 9.0f;
                CargoModel.octa(partDefinition2, DARKG, f7, -4.3f, f8, 1.5f, 2.2f);
                CargoModel.octa(partDefinition2, RUBBER, f7, -4.8f, f8, 1.2f, 0.5f);
                CargoModel.octa(partDefinition2, METAL, f7, -5.2f, f8, 0.7f, 0.4f);
                CargoModel.box_part(partDefinition2, "led" + n, f6 < 0.0f ? (f5 < 0.0f ? LEDR : LEDG) : WHITE, f7 - 0.5f, -2.7f, f8 - 0.5f, 1.0f, 0.5f, 1.0f);
                PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("rotor" + n, CargoModel.box(CubeListBuilder.create(), BLACK, -0.6f, -0.35f, -0.6f, 1.2f, 0.7f, 1.2f), PartPose.offset((float)f7, (float)-5.5f, (float)f8));
                CargoModel.blade(partDefinition3, "bl" + n + "a", 0.0f);
                CargoModel.blade(partDefinition3, "bl" + n + "b", (float)Math.PI);
                ++n;
            }
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)256, (int)256);
    }

    private static void box_part(PartDefinition partDefinition, String string, int[] nArray, float f, float f2, float f3, float f4, float f5, float f6) {
        partDefinition.addOrReplaceChild(string, CargoModel.box(CubeListBuilder.create(), nArray, f, f2, f3, f4, f5, f6), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
    }
}

