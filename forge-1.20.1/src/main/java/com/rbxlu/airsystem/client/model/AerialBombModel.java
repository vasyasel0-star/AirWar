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
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.util.Mth
 */
package com.rbxlu.airsystem.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class AerialBombModel {
    private final ModelPart root;
    private final ModelPart body;

    public AerialBombModel(ModelPart modelPart) {
        this.root = modelPart;
        this.body = modelPart.getChild("body");
    }

    public void setup(float f) {
        this.body.zRot = Mth.sin((float)(f * 0.35f)) * 0.08f;
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int n, int n2, int n3) {
        this.root.render(poseStack, vertexConsumer, n, n2, 1.0f, 1.0f, 1.0f, 1.0f);
    }
}

