/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DebrisModel {
   private static final int[][] SHAPES = new int[][]{
      {10, 1, 7, 0, 0},
      {14, 1, 3, 0, 9},
      {4, 3, 4, 36, 0},
      {2, 2, 3, 36, 8},
      {1, 1, 8, 48, 8},
      {5, 4, 5, 0, 14},
      {6, 1, 4, 22, 14},
      {8, 2, 5, 0, 24},
      {3, 1, 6, 30, 24},
      {7, 1, 2, 44, 20}
   };
   private final ModelPart[] pieces = new ModelPart[SHAPES.length];

   public static int shapes() {
      return SHAPES.length;
   }

   public static LayerDefinition createLayer() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();

      for (int var2 = 0; var2 < SHAPES.length; var2++) {
         int[] var3 = SHAPES[var2];
         var1.addOrReplaceChild(
            "piece_" + var2,
            CubeListBuilder.create()
               .texOffs(var3[3], var3[4])
               .addBox((float)(-var3[0]) / 2.0F, (float)(-var3[1]) / 2.0F, (float)(-var3[2]) / 2.0F, (float)var3[0], (float)var3[1], (float)var3[2]),
            PartPose.ZERO
         );
      }

      return LayerDefinition.create(var0, 64, 64);
   }

   public DebrisModel(ModelPart var1) {
      for (int var2 = 0; var2 < SHAPES.length; var2++) {
         this.pieces[var2] = var1.getChild("piece_" + var2);
      }
   }

   public ModelPart piece(int var1) {
      return this.pieces[var1];
   }

   public static boolean isSheet(int var0) {
      return SHAPES[var0][1] <= 1;
   }

   public static float halfHeight(int var0) {
      return (float)SHAPES[var0][1] / 32.0F;
   }
}
