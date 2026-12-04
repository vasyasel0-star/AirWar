/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import java.util.function.DoubleUnaryOperator;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Builds smooth round (2n-gon) cross-sections along the Z axis out of n rotated slabs.
 * Shared by the Palianytsia and Shahed-129 models.
 */
public final class RoundKit {
   private int count;

   /** One round slice: apothem r, centre (cx, cy), from z to z+d, 2n facets. */
   public void ring(PartDefinition parent, float cx, float cy, float z, float d, float r, int n, int u, int v) {
      if (r < 0.12F) {
         return;
      }
      float w = (float)(2.0 * (double)r * Math.tan(Math.PI / (2.0 * (double)n))) + 0.03F;
      for (int i = 0; i < n; i++) {
         parent.addOrReplaceChild(
            "k" + count++,
            CubeListBuilder.create().texOffs(u, v).addBox(-w / 2.0F, -r, z, w, 2.0F * r, d),
            PartPose.offsetAndRotation(cx, cy, 0.0F, 0.0F, 0.0F, (float)(Math.PI * (double)i / (double)n))
         );
      }
   }

   /** Same as ring, plus a thin overlay on the lower arc (belly) with its own texture (bv < 0 = none). */
   public void ring(PartDefinition parent, float cx, float cy, float z, float d, float r, int n, int u, int v, int bu, int bv) {
      ring(parent, cx, cy, z, d, r, n, u, v);
      if (bv < 0 || r < 0.5F) {
         return;
      }
      float ro = r + 0.04F;
      float ws = (float)(2.0 * (double)ro * Math.tan(Math.PI / (2.0 * (double)n))) + 0.03F;
      for (int k = 0; k < 2 * n; k++) {
         double phi = Math.PI * (double)k / (double)n;
         if (Math.cos(phi) > -0.5) {
            continue;
         }
         parent.addOrReplaceChild(
            "b" + count++,
            CubeListBuilder.create().texOffs(bu, bv).addBox(-ws / 2.0F, -ro, z, ws, 0.5F, d),
            PartPose.offsetAndRotation(cx, cy, 0.0F, 0.0F, 0.0F, (float)phi)
         );
      }
   }

   /** Facet count that keeps small sections cheap and big ones round. */
   public static int sides(float r) {
      return r >= 5.0F ? 6 : (r >= 2.6F ? 5 : 4);
   }

   /** A run of slices with a belly overlay. */
   public void run(PartDefinition parent, float z0, float z1, float depth, DoubleUnaryOperator radius, DoubleUnaryOperator centreY, int n, int u, int v, int bu, int bv) {
      int slices = Math.max(1, Math.round((z1 - z0) / depth));
      float step = (z1 - z0) / (float)slices;
      for (int i = 0; i < slices; i++) {
         float z = z0 + (float)i * step;
         float zm = z + step / 2.0F;
         float r = (float)radius.applyAsDouble((double)zm);
         int facets = n > 0 ? n : sides(r);
         ring(parent, 0.0F, (float)centreY.applyAsDouble((double)zm), z, step + 0.02F, r, facets, u, v, bu, bv);
      }
   }

   /** A run of slices from z0 to z1 with a radius / centre-height profile. */
   public void run(PartDefinition parent, float z0, float z1, float depth, DoubleUnaryOperator radius, DoubleUnaryOperator centreY, int n, int u, int v) {
      int slices = Math.max(1, Math.round((z1 - z0) / depth));
      float step = (z1 - z0) / (float)slices;
      for (int i = 0; i < slices; i++) {
         float z = z0 + (float)i * step;
         float zm = z + step / 2.0F;
         float r = (float)radius.applyAsDouble((double)zm);
         int facets = n > 0 ? n : sides(r);
         ring(parent, 0.0F, (float)centreY.applyAsDouble((double)zm), z, step + 0.02F, r, facets, u, v);
      }
   }
}
