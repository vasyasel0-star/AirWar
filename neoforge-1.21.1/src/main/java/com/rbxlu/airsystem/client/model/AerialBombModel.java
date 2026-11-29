/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class AerialBombModel {
   private final ModelPart root;
   private final ModelPart body;

   public AerialBombModel(ModelPart var1) {
      this.root = var1;
      this.body = var1.getChild("body");
   }

   public void setup(float var1) {
      this.body.zRot = Mth.sin(var1 * 0.35F) * 0.08F;
   }

   public void render(PoseStack var1, VertexConsumer var2, int var3, int var4, int var5) {
      this.root.render(var1, var2, var3, var4, var5);
   }
}
