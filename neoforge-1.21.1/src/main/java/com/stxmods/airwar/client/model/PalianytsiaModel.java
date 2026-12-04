/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Palianytsia: smooth round fuselage (16-gon sections, ogive nose, boat-tail, dark nozzle),
 * swept tapered wings and tail built from thin strips instead of blocky boxes.
 */
public final class PalianytsiaModel {
   private static final float R = 2.7F;
   // plain brushed-metal area of the texture (no panel lines), panel-line tile and the dark nozzle patch
   private static final int PLAIN_U = 60;
   private static final int PLAIN_V = 60;
   private static final int DARK_U = 0;
   private static final int DARK_V = 64;
   // dark-grey nozzle lip and the pure-black exhaust hole (patches painted into palianytsia.png)
   private static final int LIP_U = 0;
   private static final int LIP_V = 80;
   private static final int HOLE_U = 0;
   private static final int HOLE_V = 92;

   private PalianytsiaModel() {
   }

   private static double radius(double z) {
      if (z < -4.0) {
         double t = Math.max(0.0, (z + 19.0) / 15.0);
         return (double)R * Math.pow(Math.max(0.0, 1.0 - (1.0 - t) * (1.0 - t)), 0.62);
      } else if (z < 11.0) {
         return R;
      } else {
         double s = (z - 11.0) / 7.0;
         return (double)R - 0.75 * s * s;
      }
   }

   /** Swept, tapered, flat wing made of thin strips along +X (mirror = -1 builds towards -X). */
   private static void strips(CubeListBuilder b, float side, float length, float chord0, float chord1, float sweep, float z0, float thick0, float thick1, int u, int v) {
      int n = Math.max(1, Math.round(length / 1.0F));
      float step = length / (float)n;
      for (int i = 0; i < n; i++) {
         float x = (float)i * step;
         float m = (x + step / 2.0F) / length;
         float chord = chord0 + (chord1 - chord0) * m;
         float th = thick0 + (thick1 - thick0) * m;
         float zle = z0 + sweep * (x + step / 2.0F);
         float x0 = side > 0.0F ? x : -(x + step);
         b.texOffs(u, v).addBox(x0, -th / 2.0F, zle, step + 0.02F, th, chord);
      }
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();

      // dorsal fin: swept, tapered, thin
      CubeListBuilder fin = CubeListBuilder.create();
      for (int i = 0; i < 6; i++) {
         float y = -2.0F - 1.2F * (float)(i + 1);
         float m = (float)i / 5.0F;
         fin.texOffs(PLAIN_U, PLAIN_V).addBox(-0.35F, y, 9.3F + 1.1F * (float)i + 0.4F * m, 0.7F, 1.22F, 5.8F - 2.6F * m);
      }
      PartDefinition body = root.addOrReplaceChild("body", fin, PartPose.offset(0.0F, -6.5F, 0.0F));

      RoundKit kit = new RoundKit();
      // ogive nose + cylinder + boat-tail (16-gon: 8 rotated slabs per slice)
      kit.run(body, -19.0F, -9.0F, 0.6F, PalianytsiaModel::radius, z -> 0.0, 8, PLAIN_U, PLAIN_V);
      kit.run(body, -9.0F, 11.0F, 2.0F, PalianytsiaModel::radius, z -> 0.0, 8, PLAIN_U, PLAIN_V);
      kit.run(body, 11.0F, 17.0F, 1.0F, PalianytsiaModel::radius, z -> 0.0, 8, PLAIN_U, PLAIN_V);
      // panel seams
      kit.ring(body, 0.0F, 0.0F, -3.0F, 0.25F, R + 0.04F, 8, 0, 0);
      kit.ring(body, 0.0F, 0.0F, 5.0F, 0.25F, R + 0.04F, 8, 0, 0);
      kit.ring(body, 0.0F, 0.0F, 11.0F, 0.25F, R + 0.04F, 8, 0, 0);
      // nozzle: dark rim + dark throat
      kit.ring(body, 0.0F, 0.0F, 16.9F, 0.7F, 1.95F, 8, LIP_U, LIP_V);
      kit.ring(body, 0.0F, 0.0F, 17.5F, 0.6F, 1.5F, 8, DARK_U, DARK_V);
      // small black circle in the centre of the nozzle: the exhaust hole
      kit.ring(body, 0.0F, 0.0F, 17.6F, 0.54F, 0.95F, 8, HOLE_U, HOLE_V);

      for (int s = -1; s <= 1; s += 2) {
         CubeListBuilder wing = CubeListBuilder.create();
         strips(wing, (float)s, 11.0F, 5.6F, 4.4F, 0.16F, -2.8F, 0.5F, 0.4F, PLAIN_U, PLAIN_V);
         CubeListBuilder tip = CubeListBuilder.create();
         strips(tip, (float)s, 3.2F, 4.2F, 2.6F, 0.2F, -1.04F, 0.4F, 0.3F, PLAIN_U, PLAIN_V);
         CubeListBuilder tail = CubeListBuilder.create();
         strips(tail, (float)s, 5.6F, 3.0F, 1.9F, 0.18F, -1.5F, 0.6F, 0.4F, PLAIN_U, PLAIN_V);

         PartDefinition w = body.addOrReplaceChild(s > 0 ? "wingR" : "wingL", wing, PartPose.offset((float)s * 2.2F, 0.3F, -3.0F));
         w.addOrReplaceChild(s > 0 ? "tipR" : "tipL", tip, PartPose.offsetAndRotation((float)s * 11.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float)(-s) * 0.6F));
         body.addOrReplaceChild(s > 0 ? "tailR" : "tailL", tail, PartPose.offset((float)s * 2.1F, 0.0F, 13.5F));
      }
      return LayerDefinition.create(mesh, 128, 128);
   }
}
