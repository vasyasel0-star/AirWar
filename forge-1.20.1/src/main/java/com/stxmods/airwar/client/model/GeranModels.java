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

import com.stxmods.airwar.client.model.GeranData;
import com.stxmods.airwar.client.model.SmoothFin;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class GeranModels {
    private static final int STEEL_U = 0;
    private static final int STEEL_V = 400;
    private static final int BLACK_U = 0;
    private static final int BLACK_V = 420;
    private static int counter;

    private GeranModels() {
    }

    private static CubeListBuilder cubes(float[][] fArray, int n, int n2) {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        for (int i = n; i < n2; ++i) {
            float[] fArray2 = fArray[i];
            cubeListBuilder.texOffs((int)fArray2[0], (int)fArray2[1]).addBox(fArray2[2], fArray2[3], fArray2[4], fArray2[5], fArray2[6], fArray2[7]);
        }
        return cubeListBuilder;
    }

    private static CubeListBuilder cubes(float[][] fArray) {
        return GeranModels.cubes(fArray, 0, fArray.length);
    }

    private static void plain(PartDefinition partDefinition, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, int n, int n2) {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create().texOffs(n, n2).addBox(f, f2, f3, f4, f5, f6);
        partDefinition.addOrReplaceChild("r" + counter++, cubeListBuilder, PartPose.offsetAndRotation((float)f7, (float)f8, (float)0.0f, (float)0.0f, (float)0.0f, (float)f9));
    }

    private static void prism(PartDefinition partDefinition, float f, float f2, float f3, float f4, float f5, int n) {
        GeranModels.prism(partDefinition, f, f2, f3, f4, f5, n, 0, (int)(300.0f + (f3 + 33.0f)));
    }

    private static void prism(PartDefinition partDefinition, float f, float f2, float f3, float f4, float f5, int n, int n2, int n3) {
        float f6 = (float)(2.0 * (double)f5 * Math.tan(Math.PI / (2.0 * (double)n))) + 0.03f;
        for (int i = 0; i < n; ++i) {
            GeranModels.plain(partDefinition, -f6 / 2.0f, -f5, f3, f6, 2.0f * f5, f4, f, f2, (float)(Math.PI * (double)i / (double)n), n2, n3);
        }
    }

    private static int sides(float f) {
        return f >= 2.5f ? 8 : (f >= 1.5f ? 5 : (f >= 0.9f ? 4 : 2));
    }

    private static void rings(PartDefinition partDefinition, float f, float[][] fArray) {
        for (float[] fArray2 : fArray) {
            GeranModels.prism(partDefinition, 0.0f, f, fArray2[0], fArray2[1] + 0.02f, fArray2[2], GeranModels.sides(fArray2[2]));
        }
    }

    // Каждому срезу крыла выдана своя группа колонок атласа (8 px = 2 ед. UV на срез),
    // поэтому текстура крыла рисуется в реальных координатах: см. tools/gen_geran_textures.py
    // (константы WING_V / WING_U0 там должны совпадать с этими).
    static final int WING_V = 353;
    static final int WING_U0 = 40;

    private static CubeListBuilder wing() {
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        for (int i = -96; i < 96; ++i) {
            float f = (float)i * 0.25f;
            float f2 = Math.abs(f + 0.125f);
            float f3 = -26.0f + 1.57f * f2;
            float f4 = 2.0f - Math.min(1.0f, Math.max(0.0f, (f2 - 6.0f) / 18.0f));
            float depth = 14.0f - f3;
            int u = WING_U0 + 2 * (i + 96) - (int)Math.floor(depth);
            cubeListBuilder.texOffs(u, WING_V).addBox(f, -4.0f - f4 / 2.0f, f3, 0.25f, f4, depth);
            // solid cap on the trailing edge: the back face of a slice otherwise samples other slices' top texels (glitchy rim)
            cubeListBuilder.texOffs(1, 1).addBox(f, -4.0f - f4 / 2.0f, 14.0f, 0.25f, f4, 0.03f);
        }
        return cubeListBuilder;
    }

    private static void fin(PartDefinition partDefinition, float f) {
        SmoothFin.geran(partDefinition, f);
    }

    public static LayerDefinition create(boolean bl) {
        counter = 0;
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        float[][] fArray = bl ? GeranData.G3_BODY : GeranData.G2_BODY;
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", GeranModels.wing(), PartPose.offset((float)0.0f, (float)-3.0f, (float)0.0f));
        GeranModels.prism(partDefinition2, 0.0f, -4.0f, -26.0f, 40.02f, 3.0f, 8);
        GeranModels.rings(partDefinition2, -4.0f, new float[][]{{-27.5f, 1.5f, 2.92f}, {-29.0f, 1.5f, 2.65f}, {-30.2f, 1.2f, 2.25f}, {-31.3f, 1.1f, 1.75f}, {-32.2f, 0.9f, 1.15f}, {-32.8f, 0.6f, 0.6f}});
        if (!bl) {
            GeranModels.rings(partDefinition2, -4.0f, new float[][]{{14.0f, 1.6f, 2.9f}, {15.6f, 1.3f, 2.5f}});
        }
        if (bl) {
        } else {
            GeranModels.rings(partDefinition2, -4.0f, new float[][]{{16.9f, 1.0f, 1.9f}, {17.9f, 0.7f, 1.2f}});
        }
        GeranModels.fin(partDefinition2, 24.0f);
        GeranModels.fin(partDefinition2, -25.0f);
        if (bl) {
            // Geran-3: smooth snorkel intake (tall at the front opening, sloping down into the engine), engine continues the fuselage tube
            float f = -4.7f;
            GeranModels.prism(partDefinition2, 0.0f, -7.7f, 1.9f, 0.35f, 2.1f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -7.7f, 1.88f, 0.5f, 1.7f, 16, 0, 420);
            GeranModels.prism(partDefinition2, 0.0f, -7.7f, 2.2f, 0.85f, 2.1f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -7.63f, 3.0f, 0.85f, 2.11f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -7.49f, 3.8f, 0.85f, 2.12f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -7.32f, 4.6f, 0.85f, 2.15f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -7.11f, 5.4f, 0.85f, 2.19f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -6.87f, 6.2f, 0.85f, 2.23f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -6.61f, 7.0f, 0.85f, 2.29f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -6.33f, 7.8f, 0.85f, 2.36f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -6.03f, 8.6f, 0.85f, 2.44f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -5.7f, 9.4f, 0.85f, 2.54f, 16);
            GeranModels.prism(partDefinition2, 0.0f, -5.36f, 10.2f, 0.85f, 2.64f, 16);
            GeranModels.prism(partDefinition2, 0.0f, f, 11.0f, 3.02f, 2.8f, 16, 0, 440);
            GeranModels.prism(partDefinition2, 0.0f, f, 14.0f, 0.52f, 3.05f, 16, 0, 400);
            GeranModels.prism(partDefinition2, 0.0f, f, 14.5f, 2.42f, 2.8f, 16, 0, 440);
            GeranModels.prism(partDefinition2, 0.0f, f, 16.9f, 1.32f, 2.5f, 16, 0, 400);
            GeranModels.prism(partDefinition2, 0.0f, f, 18.2f, 1.12f, 2.15f, 16, 0, 400);
            GeranModels.prism(partDefinition2, 0.0f, f, 19.3f, 0.92f, 1.8f, 16, 0, 400);
            GeranModels.prism(partDefinition2, 0.0f, f, 20.2f, 0.42f, 1.5f, 16, 0, 400);
            GeranModels.prism(partDefinition2, 0.0f, f, 20.6f, 0.3f, 1.15f, 12, 0, 420);
        } else {
            PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("propeller", GeranModels.cubes(GeranData.G2_PROP, 0, 2), PartPose.offset((float)0.0f, (float)-4.0f, (float)20.0f));
            GeranModels.prism(partDefinition3, 0.0f, 0.0f, -1.0f, 1.4f, 1.5f, 4, 0, 400);
            GeranModels.prism(partDefinition3, 0.0f, 0.0f, 0.7f, 1.0f, 0.9f, 3, 0, 400);
            GeranModels.prism(partDefinition3, 0.0f, 0.0f, -1.7f, 0.7f, 1.0f, 3, 0, 400);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)512, (int)512);
    }
}

