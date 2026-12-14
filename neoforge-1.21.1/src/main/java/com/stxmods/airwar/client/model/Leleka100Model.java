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
 * Leleka-100 fixed-wing recon drone: round white fuselage with a blunt nose, high straight wing with
 * rounded tips, V-tail, two ventral fins, a lens fairing over the wing root and a rear pusher prop.
 * Flat colour-swatch texture (256x128, 4x4 cells of 64x32). Part names (body, propeller) are what
 * DroneModel animates, so keep them.
 */
public final class Leleka100Model {
   private static final int[] WHITE = new int[]{0, 0};
   private static final int[] LIGHT = new int[]{64, 0};
   private static final int[] GREY = new int[]{128, 0};
   private static final int[] MID = new int[]{192, 0};
   private static final int[] DARK = new int[]{0, 32};
   private static final int[] BLACK = new int[]{64, 32};
   private static final int[] GLASS = new int[]{128, 32};

   private static final float PI = (float) Math.PI;
   /** Fuselage axis height inside the body part. */
   private static final float AX = -2.0F;
   private static int uid;

   private Leleka100Model() {
   }

   private static CubeListBuilder box(CubeListBuilder b, int[] t, float x, float y, float z, float w, float h, float d) {
      return b.texOffs(t[0], t[1]).addBox(x, y, z, w, h, d);
   }

   private static CubeListBuilder box(int[] t, float x, float y, float z, float w, float h, float d) {
      return box(CubeListBuilder.create(), t, x, y, z, w, h, d);
   }

   private static PartDefinition part(PartDefinition p, CubeListBuilder b, float x, float y, float z, float rx, float ry, float rz) {
      return p.addOrReplaceChild("p" + uid++, b, PartPose.offsetAndRotation(x, y, z, rx, ry, rz));
   }

   /** Round bar along Z built from n/2 crossed slabs. */
   private static void cylZ(PartDefinition p, int[] t, float y, float r, float z0, float z1, int n) {
      float th = 2.0F * r * (float) Math.tan(Math.PI / n);
      for (int k = 0; k < n / 2; k++) {
         float in = 0.008F * k;
         part(p, box(t, -r, -th / 2.0F + in, z0 + in, 2.0F * r, th - 2.0F * in, z1 - z0 - 2.0F * in), 0.0F, y, 0.0F, 0.0F, 0.0F, k * 2.0F * PI / n);
      }
   }

   /** Flat round disc (axis up) built from n/2 slabs. */
   private static void disc(PartDefinition p, int[] t, float cx, float y, float cz, float r, float h, int n) {
      float th = 2.0F * r * (float) Math.tan(Math.PI / n);
      for (int k = 0; k < n / 2; k++) {
         float in = 0.008F * k;
         part(p, box(t, -r, in, -th / 2.0F, 2.0F * r, h - 2.0F * in, th), cx, y, cz, 0.0F, k * 2.0F * PI / n, 0.0F);
      }
   }

   private static float lerp(float[][] pts, float z) {
      for (int i = 0; i < pts.length - 1; i++) {
         if (z <= pts[i + 1][0]) {
            float t = (z - pts[i][0]) / (pts[i + 1][0] - pts[i][0]);
            return pts[i][1] + (pts[i + 1][1] - pts[i][1]) * Math.max(0.0F, t);
         }
      }
      return pts[pts.length - 1][1];
   }

   private static void blade(PartDefinition prop, float dir) {
      CubeListBuilder b = CubeListBuilder.create();
      int n = 7;
      float len = 5.0F;
      for (int i = 0; i < n; i++) {
         float t0 = (float) i / n;
         float t1 = (float) (i + 1) / n;
         float tm = (t0 + t1) / 2.0F;
         float w = 0.75F + 0.55F * (float) Math.sin(Math.PI * Math.min(1.0F, tm * 1.5F));
         if (i == n - 1) {
            w = 0.5F;
         }
         float sweep = -0.6F * tm * tm;
         float y0 = 0.7F + len * t0;
         float y1 = 0.7F + len * t1 + 0.02F;
         if (dir > 0) {
            box(b, BLACK, sweep - w / 2.0F, y0, -0.12F, w, y1 - y0, 0.24F);
         } else {
            box(b, BLACK, -sweep - w / 2.0F, -y1, -0.12F, w, y1 - y0, 0.24F);
         }
      }
      prop.addOrReplaceChild(dir > 0 ? "bladeA" : "bladeB", b, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, dir * 0.22F, 0.0F));
   }

   public static LayerDefinition create() {
      uid = 0;
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();

      // ---- small fixed details in the body part itself
      CubeListBuilder hull = CubeListBuilder.create();
      // dark intake / camera mouth in the blunt nose
      box(hull, DARK, -1.25F, AX + 0.1F, -13.18F, 2.5F, 1.1F, 0.4F);
      box(hull, GLASS, -0.8F, AX + 0.25F, -13.3F, 1.6F, 0.7F, 0.3F);
      // antenna bumps on the nose top
      box(hull, LIGHT, -0.7F, AX - 3.5F, -9.6F, 1.4F, 0.9F, 2.2F);
      box(hull, GREY, -0.4F, AX - 3.4F, 12.6F, 0.8F, 0.8F, 1.6F);
      // wing: root to tip, straight trailing edge, swept rounded leading edge
      float zte = 8.5F;
      float wy = AX - 2.5F;
      float[] xb = new float[]{0.0F, 5.5F, 11.0F, 16.5F, 22.0F, 23.8F, 25.2F, 26.3F, 27.2F, 27.9F, 28.4F, 28.8F};
      float[] ch = new float[12];
      float[] th = new float[12];
      for (int s = 0; s < 11; s++) {
         float xm = (xb[s] + xb[s + 1]) / 2.0F;
         if (xm < 22.0F) {
            ch[s] = 10.5F;
         } else {
            float u = (xm - 22.0F) / 6.8F;
            ch[s] = Math.max(3.0F, 10.5F * (float) Math.sqrt(Math.max(0.0F, 1.0F - u * u)));
         }
         th[s] = Math.max(0.42F, 1.1F - 0.68F * (float) Math.pow(xm / 28.8F, 1.6F));
      }
      for (int s = 0; s < 11; s++) {
         for (float sg : new float[]{-1.0F, 1.0F}) {
            float xa = sg > 0 ? xb[s] : -xb[s + 1];
            float xc = sg > 0 ? xb[s + 1] : -xb[s];
            box(hull, WHITE, xa, wy - th[s] / 2.0F, zte - ch[s], xc - xa, th[s], ch[s]);
         }
      }
      PartDefinition body = root.addOrReplaceChild("body", hull, PartPose.offset(0.0F, -3.8F, 0.0F));

      // rounded leading edge: diamond bar along each wing segment group
      int[][] groups = new int[][]{{0, 4}, {4, 5}, {5, 6}, {6, 7}, {7, 8}, {8, 9}, {9, 10}, {10, 11}};
      for (int[] g : groups) {
         float xa = xb[g[0]];
         float xc = xb[g[1]];
         float c = ch[g[0]];
         float q = th[g[0]] * 0.95F;
         for (float sg : new float[]{-1.0F, 1.0F}) {
            float x0 = sg > 0 ? xa : -xc;
            float x1 = sg > 0 ? xc : -xa;
            part(body, box(LIGHT, x0, -q / 2.0F, -q / 2.0F, x1 - x0, q, q), 0.0F, wy, zte - c + 0.05F, PI / 4.0F, 0.0F, 0.0F);
         }
      }

      // ---- fuselage: round sections with a smooth radius profile
      float[][] prof = new float[][]{
         {-13.0F, 1.5F}, {-12.0F, 2.3F}, {-10.0F, 2.95F}, {-7.0F, 3.3F}, {-1.0F, 3.4F},
         {5.0F, 3.25F}, {9.0F, 2.85F}, {13.0F, 2.3F}, {17.0F, 1.75F}, {21.7F, 1.25F}
      };
      float z = -13.0F;
      while (z < 21.6F) {
         float zn = Math.min(21.6F, z + 1.5F);
         float r = lerp(prof, (z + zn) / 2.0F);
         cylZ(body, WHITE, AX, r, z, zn + 0.02F, r > 1.9F ? 12 : 8);
         z = zn;
      }

      // ---- lens fairing over the wing root (stadium made of stacked round discs)
      for (float zc : new float[]{2.0F, 4.5F, 7.0F}) {
         disc(body, LIGHT, 0.0F, wy - 1.0F, zc, 2.5F, 0.6F, 8);
      }
      for (float zc : new float[]{3.2F, 5.8F}) {
         disc(body, LIGHT, 0.0F, wy - 1.45F, zc, 1.9F, 0.5F, 8);
      }

      // ---- V-tail
      for (int i = 0; i < 2; i++) {
         float sg = i == 0 ? 1.0F : -1.0F;
         CubeListBuilder fin = CubeListBuilder.create();
         int n = 11;
         float seg = 0.85F;
         for (int k = 0; k < n; k++) {
            float c = 8.0F - 5.4F * (k + 0.5F) / n;
            box(fin, WHITE, -0.3F, -(k + 1) * seg - 0.02F, -c, 0.6F, seg + 0.02F, c);
         }
         body.addOrReplaceChild("vtail" + i, fin, PartPose.offsetAndRotation(0.0F, AX - 0.3F, 22.0F, 0.0F, 0.0F, sg * 0.72F));
      }

      // ---- ventral fins
      float[][] fins = new float[][]{{3.2F, 9.5F, 0.6F, 4.3F}, {21.0F, 8.5F, -0.9F, 3.1F}};
      for (int i = 0; i < 2; i++) {
         float zt = fins[i][0];
         float root0 = fins[i][1];
         float y0 = AX + fins[i][2];
         float depth = fins[i][3];
         CubeListBuilder f = CubeListBuilder.create();
         int n = 8;
         float seg = depth / n;
         for (int k = 0; k < n; k++) {
            float c = root0 * (1.0F - 0.78F * (k + 0.5F) / n);
            box(f, LIGHT, -0.25F, y0 + k * seg, -c, 0.5F, seg + 0.02F, c);
         }
         body.addOrReplaceChild("fin" + i, f, PartPose.offset(0.0F, 0.0F, zt));
      }

      // ---- pusher propeller at the tail cone
      PartDefinition prop = body.addOrReplaceChild("propeller", CubeListBuilder.create(), PartPose.offset(0.0F, AX, 22.6F));
      cylZ(prop, DARK, 0.0F, 0.95F, -0.9F, 0.2F, 12);
      cylZ(prop, DARK, 0.0F, 0.62F, 0.2F, 0.9F, 8);
      blade(prop, 1.0F);
      blade(prop, -1.0F);

      return LayerDefinition.create(mesh, 256, 128);
   }
}
