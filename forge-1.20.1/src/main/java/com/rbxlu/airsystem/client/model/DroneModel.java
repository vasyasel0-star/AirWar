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
import com.stxmods.airwar.client.model.AxialSpin;
import com.stxmods.airwar.client.model.MeshModel;
import com.stxmods.airwar.client.model.ShahedScale;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.content.drone.DroneState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class DroneModel {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart propeller;
    private final ModelPart rotor;
    private final ModelPart[] rotors;
    private float scale = 1.0f;
    private MeshModel mesh;
    private MeshModel extra;
    private float spinRad;

    public DroneModel(ModelPart modelPart) {
        this.root = modelPart;
        this.body = modelPart.getChild("body");
        this.propeller = this.body.hasChild("propeller") ? this.body.getChild("propeller") : null;
        this.rotor = this.body.hasChild("rotor") ? this.body.getChild("rotor") : null;
        ModelPart[] modelPartArray = null;
        if (this.body.hasChild("rotor0")) {
            int n = 0;
            while (this.body.hasChild("rotor" + n)) {
                ++n;
            }
            modelPartArray = new ModelPart[n];
            for (int i = 0; i < n; ++i) {
                modelPartArray[i] = this.body.getChild("rotor" + i);
            }
        }
        this.rotors = modelPartArray;
    }

    public void setup(DroneState droneState, boolean bl, float f, float f2) {
        float f3 = f * ((float)Math.PI / 180);
        this.spinRad = f3;
        if (this.propeller != null) {
            this.propeller.zRot = f3;
        }
        if (this.rotor != null) {
            this.rotor.yRot = f3;
        }
        if (this.rotors != null) {
            for (int i = 0; i < this.rotors.length; ++i) {
                AxialSpin.spin(this.rotors[i], (i & 1) == 0 ? f3 : -f3);
            }
        }
        if (droneState.isAirborne()) {
            float f4 = bl ? 0.09f : 0.018f;
            this.body.zRot = Mth.sin((float)(f2 * 0.13f)) * f4;
            this.body.xRot = Mth.cos((float)(f2 * 0.09f)) * f4 * 0.6f;
        } else {
            this.body.zRot = 0.0f;
            this.body.xRot = 0.0f;
        }
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int n, int n2, int n3) {
        poseStack.pushPose();
        float f = this.scale;
        poseStack.scale(f, f, f);
        if (this.mesh != null) {
            this.body.translateAndRotate(poseStack);
            this.mesh.render(poseStack, vertexConsumer, n, n2, this.spinRad);
        } else {
            this.root.render(poseStack, vertexConsumer, n, n2, 1.0f, 1.0f, 1.0f, 1.0f);
            if (this.extra != null) {
                poseStack.pushPose();
                this.body.translateAndRotate(poseStack);
                this.extra.render(poseStack, vertexConsumer, n, n2, 0.0F);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    public DroneModel(ModelPart modelPart, DroneKind droneKind) {
        this(modelPart);
        this.mesh = MeshModel.forKind(droneKind);
        this.extra = MeshModel.extraFor(droneKind);
        float f = ShahedScale.of(droneKind.getId());
        if (droneKind == DroneKind.STRIZH) {
            f = f * 0.7f;
        }
        this.scale = f;
    }
}

