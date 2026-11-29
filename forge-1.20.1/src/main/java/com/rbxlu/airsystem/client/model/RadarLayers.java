/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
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
package com.rbxlu.airsystem.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RadarLayers {
    private RadarLayers() {
    }

    public static LayerDefinition createRadar() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("dish", CubeListBuilder.create().texOffs(0, 22).addBox(-5.0f, -3.0f, -5.0f, 10.0f, 3.0f, 10.0f).texOffs(40, 22).addBox(-3.0f, -7.0f, -3.0f, 6.0f, 4.0f, 6.0f), PartPose.offsetAndRotation((float)0.0f, (float)-24.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("antenna", CubeListBuilder.create().texOffs(34, 0).addBox(-1.5f, -8.0f, -3.5f, 3.0f, 19.0f, 3.0f).texOffs(46, 0).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 12.0f).texOffs(74, 0).addBox(-2.0f, -2.0f, 11.5f, 4.0f, 4.0f, 4.0f), PartPose.offsetAndRotation((float)0.0f, (float)-14.0f, (float)0.0f, (float)0.1f, (float)0.0f, (float)0.0f));
        PartDefinition partDefinition4 = partDefinition3.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)-12.0f, (float)0.0f, (float)2.5714f, (float)0.0f, (float)0.4049f, (float)0.0f));
        PartDefinition partDefinition5 = partDefinition3.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)-8.0f, (float)0.0f, (float)1.1429f, (float)0.0f, (float)0.2783f, (float)0.0f));
        PartDefinition partDefinition6 = partDefinition3.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)-4.0f, (float)0.0f, (float)0.2857f, (float)0.0f, (float)0.1419f, (float)0.0f));
        PartDefinition partDefinition7 = partDefinition3.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.0f, (float)0.0f));
        PartDefinition partDefinition8 = partDefinition3.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)4.0f, (float)0.0f, (float)0.2857f, (float)0.0f, (float)-0.1419f, (float)0.0f));
        PartDefinition partDefinition9 = partDefinition3.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)8.0f, (float)0.0f, (float)1.1429f, (float)0.0f, (float)-0.2783f, (float)0.0f));
        PartDefinition partDefinition10 = partDefinition3.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -7.0f, -0.5f, 4.0f, 14.0f, 1.0f).texOffs(10, 0).addBox(-2.0f, -8.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(10, 0).addBox(-2.0f, 6.0f, -1.0f, 4.0f, 2.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -0.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, -4.5f, -2.5f, 4.0f, 1.0f, 2.0f).texOffs(22, 0).addBox(-2.0f, 3.5f, -2.5f, 4.0f, 1.0f, 2.0f), PartPose.offsetAndRotation((float)12.0f, (float)0.0f, (float)2.5714f, (float)0.0f, (float)-0.4049f, (float)0.0f));
        PartDefinition partDefinition11 = partDefinition3.addOrReplaceChild("strut_top", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 14.0f), PartPose.offsetAndRotation((float)0.0f, (float)-7.5f, (float)0.5f, (float)-0.559f, (float)0.0f, (float)0.0f));
        PartDefinition partDefinition12 = partDefinition3.addOrReplaceChild("strut_bot", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 14.0f), PartPose.offsetAndRotation((float)0.0f, (float)7.5f, (float)0.5f, (float)0.559f, (float)0.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)128, (int)128);
    }
}

