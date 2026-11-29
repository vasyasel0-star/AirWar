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
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class SmoothFin {
    private SmoothFin() {
    }

    private static float chord(float f) {
        float f2 = 0.47f;
        if (f < f2) {
            float f3 = f / f2;
            return 0.38f + 0.62f * (float)Math.sin((double)f3 * Math.PI / 2.0);
        }
        float f4 = (f - f2) / (1.0f - f2);
        return 0.6f + 0.4f * (float)Math.cos((double)f4 * Math.PI / 2.0);
    }

    private static CubeListBuilder slices(CubeListBuilder cubeListBuilder, float f, float f2, float f3, float f4, float f5, float f6, int n, int n2) {
        int n3 = Math.max(12, Math.min(40, Math.round(f5 / 0.33f)));
        float f7 = f5 / (float)n3;
        for (int i = 0; i < n3; ++i) {
            float f8 = ((float)i + 0.5f) / (float)n3;
            float f9 = f3 + f6 * (1.0f - SmoothFin.chord(f8));
            float f10 = Math.max(0.0f, (0.28f - f8) / 0.28f);
            float f11 = f3 + f6 - f6 * 0.14f * f10 * f10;
            float f12 = Math.max(0.3f, f11 - f9);
            float f13 = Math.min(f8, 1.0f - f8);
            float f14 = f4 * (0.5f + 0.5f * Math.min(1.0f, (float)Math.sqrt(f13 / 0.1f)));
            cubeListBuilder.texOffs(n, Math.max(0, n2 - Math.round(f12)));
            cubeListBuilder.addBox(f + (f4 - f14) / 2.0f, f2 + (float)i * f7, f9, f14, f7, f12);
        }
        return cubeListBuilder;
    }

    public static CubeListBuilder add(CubeListBuilder cubeListBuilder, float f, float f2, float f3, float f4, float f5, float f6) {
        return SmoothFin.slices(cubeListBuilder, f, f2, f3, f4, f5, f6, 200, 240);
    }

    public static void geran(PartDefinition partDefinition, float f) {
        CubeListBuilder cubeListBuilder = SmoothFin.slices(CubeListBuilder.create(), f, -6.6f, 9.2f, 1.0f, 5.3f, 4.8f, 420, 490);
        partDefinition.addOrReplaceChild("sfin_" + Float.floatToIntBits(f), cubeListBuilder, PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
    }
}

