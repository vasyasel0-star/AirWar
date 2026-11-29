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

public final class WheelSwap {
    private static final float OCT = 0.7853982f;

    private WheelSwap() {
    }

    private static void blank(PartDefinition partDefinition, String string) {
        partDefinition.addOrReplaceChild(string, CubeListBuilder.create(), PartPose.ZERO);
    }

    private static void wheel(PartDefinition partDefinition, String string, float f, float f2, float f3, float f4, float f5, int n, int n2, int n3, int n4) {
        float f6 = f4 / 2.0f;
        partDefinition.addOrReplaceChild(string + "_w1", CubeListBuilder.create().texOffs(n, n2).addBox(-f5 / 2.0f, -f6, -f6, f5, f4, f4), PartPose.offset((float)f, (float)f2, (float)f3));
        partDefinition.addOrReplaceChild(string + "_w2", CubeListBuilder.create().texOffs(n, n2).addBox(-f5 / 2.0f, -f6, -f6, f5, f4, f4), PartPose.offsetAndRotation((float)f, (float)f2, (float)f3, (float)0.7853982f, (float)0.0f, (float)0.0f));
        float f7 = Math.max(0.8f, f4 * 0.34f);
        float f8 = f5 + 0.3f;
        partDefinition.addOrReplaceChild(string + "_hub", CubeListBuilder.create().texOffs(n3, n4).addBox(-f8 / 2.0f, -f7 / 2.0f, -f7 / 2.0f, f8, f7, f7), PartPose.offset((float)f, (float)f2, (float)f3));
    }

    public static LayerDefinition orion(MeshDefinition meshDefinition, int n, int n2) {
        PartDefinition partDefinition = meshDefinition.getRoot().getChild("body");
        if (partDefinition != null) {
            for (int i = 0; i < 4; ++i) {
                WheelSwap.blank(partDefinition, "podr8_" + i);
                WheelSwap.blank(partDefinition, "podl8_" + i);
                WheelSwap.blank(partDefinition, "turret8_" + i);
            }
            WheelSwap.wheel(partDefinition, "gear_r", 2.5f, 1.9f, -3.5f, 3.2f, 1.5f, 165, 21, 248, 20);
            WheelSwap.wheel(partDefinition, "gear_l", -2.5f, 1.9f, -3.5f, 3.2f, 1.5f, 165, 21, 248, 20);
            WheelSwap.wheel(partDefinition, "gear_n", 0.0f, 0.9f, -26.5f, 3.2f, 1.5f, 165, 21, 248, 20);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)n, (int)n2);
    }

    private static void s70Leg(PartDefinition partDefinition, String string, float f, float f2) {
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(string, CubeListBuilder.create().texOffs(300, 160).addBox(-0.75f, -2.0f, -0.75f, 1.5f, 10.95f, 1.5f), PartPose.offset((float)f, (float)0.0f, (float)f2));
        WheelSwap.wheel(partDefinition2, string, 0.0f, 8.7f, 0.0f, 5.6f, 3.0f, 432, 1, 452, 1);
    }

    public static LayerDefinition s70(MeshDefinition meshDefinition, int n, int n2) {
        PartDefinition partDefinition = meshDefinition.getRoot().getChild("body");
        if (partDefinition != null) {
            WheelSwap.s70Leg(partDefinition, "gear_r", 18.0f, 14.0f);
            WheelSwap.s70Leg(partDefinition, "gear_l", -18.0f, 14.0f);
            WheelSwap.s70Leg(partDefinition, "gear_n", 0.0f, -26.0f);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)n, (int)n2);
    }

    private static void uj(PartDefinition partDefinition, String string, float f, float f2, float f3, float f4, float f5) {
        float f6 = f4 / 2.0f;
        partDefinition.addOrReplaceChild(string, CubeListBuilder.create().texOffs(1, 136).addBox(-f5 / 2.0f, -f6, -f6, f5, f4, f4), PartPose.offsetAndRotation((float)f, (float)f2, (float)f3, (float)0.7853982f, (float)0.0f, (float)0.0f));
        float f7 = Math.max(0.8f, f4 * 0.34f);
        float f8 = f5 + 0.6f;
        partDefinition.addOrReplaceChild(string + "_hub", CubeListBuilder.create().texOffs(12, 136).addBox(-f8 / 2.0f, -f7 / 2.0f, -f7 / 2.0f, f8, f7, f7), PartPose.offset((float)f, (float)f2, (float)f3));
    }

    public static LayerDefinition uj22(MeshDefinition meshDefinition, int n, int n2) {
        PartDefinition partDefinition = meshDefinition.getRoot().getChild("body");
        if (partDefinition != null) {
            WheelSwap.uj(partDefinition, "x17", 5.15f, 1.7f, -2.3f, 3.2f, 1.1f);
            WheelSwap.uj(partDefinition, "x21", -5.15f, 1.7f, -2.3f, 3.2f, 1.1f);
            WheelSwap.uj(partDefinition, "x22", 0.0f, 1.7f, -15.0f, 2.8f, 1.1f);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)n, (int)n2);
    }

    public static LayerDefinition sh129(MeshDefinition meshDefinition, int n, int n2) {
        PartDefinition partDefinition = meshDefinition.getRoot().getChild("body");
        if (partDefinition != null) {
            WheelSwap.blank(partDefinition, "wheel1");
            WheelSwap.blank(partDefinition, "wheel-1");
            WheelSwap.wheel(partDefinition, "wheel1", 12.52f, 1.5f, 6.0f, 7.0f, 4.0f, 203, 95, 489, 70);
            WheelSwap.wheel(partDefinition, "wheel-1", -12.52f, 1.5f, 6.0f, 7.0f, 4.0f, 203, 95, 489, 70);
            WheelSwap.wheel(partDefinition, "nosew", 0.0f, 2.2f, -40.0f, 6.0f, 3.0f, 203, 95, 489, 70);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)n, (int)n2);
    }

    private static void boberLeg(PartDefinition partDefinition, String string, int n, int n2, float f, float f2, float f3, float f4, float f5, float f6) {
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(string, CubeListBuilder.create().texOffs(n, n2).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 3.8f, 0.8f), PartPose.offsetAndRotation((float)f, (float)0.0f, (float)f2, (float)0.0f, (float)0.0f, (float)f3));
        WheelSwap.wheel(partDefinition2, string, 0.0f, f4, 0.0f, f5, f6, 1, 1, 29, 1);
    }

    public static LayerDefinition bober(MeshDefinition meshDefinition, int n, int n2) {
        PartDefinition partDefinition = meshDefinition.getRoot().getChild("body");
        if (partDefinition != null) {
            WheelSwap.boberLeg(partDefinition, "gear_n", 91, 58, 0.0f, -9.0f, 0.0f, 2.1f, 2.4f, 1.2f);
            WheelSwap.boberLeg(partDefinition, "gear_r", 95, 58, 3.0f, 4.0f, -0.28f, 2.0f, 2.6f, 1.5f);
            WheelSwap.boberLeg(partDefinition, "gear_l", 99, 58, -3.0f, 4.0f, 0.28f, 2.0f, 2.6f, 1.5f);
        }
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)n, (int)n2);
    }
}

