/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.model;

import com.stxmods.airwar.client.model.AxialSpin;
import com.stxmods.airwar.client.model.MeshModel;
import com.stxmods.airwar.client.model.ShahedScale;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
   private float scale = 1.0F;
   private MeshModel mesh;
   private MeshModel extra;
   private float spinRad;

   public DroneModel(ModelPart var1) {
      this.root = var1;
      this.body = var1.getChild("body");
      this.propeller = this.body.hasChild("propeller") ? this.body.getChild("propeller") : null;
      this.rotor = this.body.hasChild("rotor") ? this.body.getChild("rotor") : null;
      ModelPart[] var2 = null;
      if (this.body.hasChild("rotor0")) {
         int var4 = 0;
         while (this.body.hasChild("rotor" + var4)) {
            var4++;
         }
         var2 = new ModelPart[var4];

         for (int var3 = 0; var3 < var4; var3++) {
            var2[var3] = this.body.getChild("rotor" + var3);
         }
      }

      this.rotors = var2;
   }

   public void setup(DroneState var1, boolean var2, float var3, float var4) {
      float var5 = var3 * (float) (Math.PI / 180.0);
      this.spinRad = var5;
      if (this.propeller != null) {
         this.propeller.zRot = var5;
      }

      if (this.rotor != null) {
         this.rotor.yRot = var5;
      }

      if (this.rotors != null) {
         for (int var6 = 0; var6 < this.rotors.length; var6++) {
            AxialSpin.spin(this.rotors[var6], (var6 & 1) == 0 ? var5 : -var5);
         }
      }

      if (var1.isAirborne()) {
         float var7 = var2 ? 0.09F : 0.018F;
         this.body.zRot = Mth.sin(var4 * 0.13F) * var7;
         this.body.xRot = Mth.cos(var4 * 0.09F) * var7 * 0.6F;
      } else {
         this.body.zRot = 0.0F;
         this.body.xRot = 0.0F;
      }
   }

   public void render(PoseStack var1, VertexConsumer var2, int var3, int var4, int var5) {
      var1.pushPose();
      var1.scale(this.scale, this.scale, this.scale);
      if (this.mesh != null) {
         this.body.translateAndRotate(var1);
         this.mesh.render(var1, var2, var3, var4, var5, this.spinRad);
      } else {
         this.root.render(var1, var2, var3, var4, var5);
         if (this.extra != null) {
             var1.pushPose();
             this.body.translateAndRotate(var1);
             this.extra.render(var1, var2, var3, var4, var5, 0.0F);
             var1.popPose();
         }
      }
      var1.popPose();
   }

   public DroneModel(ModelPart var1, DroneKind var2) {
      this(var1);
      this.mesh = MeshModel.forKind(var2);
      this.extra = MeshModel.extraFor(var2);
      float var10001 = ShahedScale.of(var2.getId());
      if (var2 == DroneKind.STRIZH) {
         var10001 *= 0.7F;
      }

      this.scale = var10001;
   }
}
