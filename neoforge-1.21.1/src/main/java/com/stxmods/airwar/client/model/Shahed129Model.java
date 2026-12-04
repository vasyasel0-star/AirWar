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
 * Shahed-129: round bulbous nose with an EO ball, dorsal hump, long tapering tail boom with a pusher
 * propeller, high straight tapered wings with underwing bombs, upward V-tail and a tricycle gear.
 * Texture bands (see tools/gen_shahed129_texture.py): dark 0..127, blue 128.., dark blue, radome, olive, steel.
 */
public final class Shahed129Model {
   private static final int DARK_V = 10;
   private static final int BLUE_V = 134;
   private static final int BLUE_D_V = 204;
   private static final int NAVY_V = 274;
   private static final int OLIVE_V = 344;
   private static final int STEEL_V = 414;

   private static final float NOSE_Z = -71.0F;
   private static final float TAIL_Z = 60.0F;
   private static final float CY = -20.5F;

   private Shahed129Model() {
   }

   private static double smooth(double a, double b, double z) {
      double s = Math.min(1.0, Math.max(0.0, (z - a) / (b - a)));
      return s * s * (3.0 - 2.0 * s);
   }

   private static final double BELLY = -13.5;
   private static final double R_BODY = 7.6;

   // Circular hull radius: rounded nose, thick constant body, long taper into the tail boom.
   private static double radius(double z) {
      if (z < -50.0) {
         double t = Math.max(0.0, (z - (double)NOSE_Z) / 21.0);
         return R_BODY * Math.sqrt(Math.max(0.0, 1.0 - (1.0 - t) * (1.0 - t)));
      } else if (z < -8.0) {
         return R_BODY;
      } else {
         double s = Math.min(1.0, (z + 8.0) / 68.0);
         return 3.0 + (R_BODY - 3.0) * Math.pow(1.0 - s, 1.25);
      }
   }

   // Flat belly line, rising only under the tail boom.
   private static double centre(double z) {
      double r = radius(z);
      double lift = z < -50.0 ? 0.55 * (R_BODY - r) : 0.0; // chin rises at the nose so it is round, not a wedge
      return BELLY - r - lift - 3.5 * smooth(5.0, 60.0, z);
   }

   /** Raised radome on top of the nose (taller, not wider): bump 0..1 along Z. */
   private static void radome(RoundKit kit, PartDefinition body) {
      float z = -66.0F;
      while (z < -37.0F) {
         float zm = z + 0.8F;
         double bump = smooth(-66.0, -53.0, zm) * (1.0 - smooth(-45.0, -37.5, zm));
         double r0 = radius(zm);
         double rc = 0.85 * r0;
         double top = centre(zm) - r0 - 4.4 * bump;
         if (rc > 0.5) {
            kit.ring(body, 0.0F, (float)(top + rc), z, 1.62F, (float)rc, RoundKit.sides((float)rc), 0, BLUE_V);
         }
         z += 1.6F;
      }
   }

   private static void wing(CubeListBuilder b, float side) {
      float x = 5.0F;
      while (x < 85.0F) {
         float step = Math.min(2.5F, 85.0F - x);
         float xm = x + step / 2.0F;
         float k = (xm - 6.0F) / 79.0F;
         float chord = 15.5F - 6.5F * k;
         float zle = -16.8F + (xm - 6.0F) * 0.05F;
         float th = 3.0F - 1.4F * k;
         float yc = -27.6F - (xm - 6.0F) * 0.006F;
         float x0 = side > 0.0F ? x : -(x + step);
         b.texOffs(0, BLUE_V).addBox(x0, yc - th / 2.0F, zle, step + 0.02F, th, chord);
         x += step;
      }
      // dark leading-edge-to-tip trim and small wing-tip cap
      b.texOffs(0, BLUE_D_V).addBox(side > 0.0F ? 84.6F : -85.4F, -28.3F, -13.4F, 0.8F, 1.6F, 9.0F);
   }

   private static void bombFins(CubeListBuilder b, float x, float yc) {
      b.texOffs(0, OLIVE_V).addBox(x - 2.0F, yc - 0.15F, -5.2F, 4.0F, 0.3F, 2.6F);
      b.texOffs(0, OLIVE_V).addBox(x - 0.15F, yc - 2.0F, -5.2F, 0.3F, 4.0F, 2.6F);
      b.texOffs(0, STEEL_V).addBox(x - 0.6F, -25.9F, -12.5F, 1.2F, 5.9F, 6.0F);
   }

   private static void bomb(RoundKit kit, PartDefinition body, float x, float yc) {
      kit.run(body, -17.0F, -12.5F, 1.5F, z -> 1.75 * Math.pow(Math.max(0.0, 1.0 - Math.pow(1.0 - (z + 17.0) / 4.5, 2.0)), 0.6), z -> (double)yc, 3, 0, OLIVE_V);
      kit.run(body, -12.5F, -5.0F, 7.5F, z -> 1.75, z -> (double)yc, 3, 0, OLIVE_V);
      kit.run(body, -5.0F, -2.0F, 1.5F, z -> 1.75 - 0.8 * (z + 5.0) / 3.0, z -> (double)yc, 3, 0, OLIVE_V);
      // placed at bomb x via the part offset in the caller
   }

   private static void vTail(PartDefinition body, String name, float angle) {
      CubeListBuilder arm = CubeListBuilder.create();
      int n = 10;
      for (int i = 0; i < n; i++) {
         float m = (float)i / (float)(n - 1);
         float chord = 18.0F - 9.0F * m;
         float zle = 0.0F + 7.5F * m;
         arm.texOffs(0, BLUE_V).addBox(-0.8F, -4.0F * (float)(i + 1), zle, 1.6F, 4.02F, chord);
      }
      // ruddervator hinge line (darker band near the trailing edge)
      for (int i = 2; i < n; i++) {
         float m = (float)i / (float)(n - 1);
         float chord = 18.0F - 9.0F * m;
         float zle = 7.5F * m;
         arm.texOffs(0, BLUE_D_V).addBox(-0.85F, -4.0F * (float)(i + 1), zle + chord - 4.5F, 1.7F, 4.02F, 0.5F);
      }
      body.addOrReplaceChild(name, arm, PartPose.offsetAndRotation(0.0F, -19.0F, 46.0F, 0.0F, 0.0F, angle));
   }

   private static void gearLeg(PartDefinition body, String name, float x, float angle) {
      CubeListBuilder leg = CubeListBuilder.create()
         .texOffs(0, STEEL_V).addBox(-0.9F, 0.1F, -0.9F, 1.8F, 19.0F, 1.8F)
         .texOffs(0, STEEL_V).addBox(-0.5F, 3.0F, -4.0F, 1.0F, 1.0F, 5.0F)
         .texOffs(0, DARK_V).addBox(-1.2F, 16.6F, -1.2F, 2.4F, 2.4F, 2.4F);
      body.addOrReplaceChild(name, leg, PartPose.offsetAndRotation(x, -14.8F, 6.0F, 0.0F, 0.0F, angle));
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();

      CubeListBuilder b = CubeListBuilder.create();
      b.texOffs(0, BLUE_V).addBox(-6.5F, -29.1F, -16.8F, 13.0F, 3.0F, 15.5F);
      wing(b, 1.0F);
      wing(b, -1.0F);
      // pylons + fins of the underwing bombs (x = +-25, +-38)
      for (float x : new float[]{-38.0F, -25.0F, 25.0F, 38.0F}) {
         bombFins(b, x, -18.6F);
      }
      // nose gear strut
      b.texOffs(0, STEEL_V).addBox(-0.8F, -14.4F, -40.8F, 1.6F, 15.4F, 1.6F);
      b.texOffs(0, STEEL_V).addBox(-0.5F, -9.0F, -39.2F, 1.0F, 6.0F, 0.5F);
      PartDefinition body = root.addOrReplaceChild("body", b, PartPose.offset(0.0F, -3.0F, 0.0F));

      RoundKit kit = new RoundKit();
      // hull: rounded nose, thick body, long taper; dark-blue belly overlay on every slice
      kit.run(body, NOSE_Z, -50.0F, 1.6F, Shahed129Model::radius, Shahed129Model::centre, 6, 0, BLUE_V, 0, NAVY_V);
      kit.run(body, -50.0F, -8.0F, 3.0F, Shahed129Model::radius, Shahed129Model::centre, 6, 0, BLUE_V, 0, NAVY_V);
      kit.run(body, -8.0F, TAIL_Z, 3.4F, Shahed129Model::radius, Shahed129Model::centre, 0, 0, BLUE_V, 0, NAVY_V);
      radome(kit, body);
      for (float z : new float[]{-30.0F, 4.0F, 30.0F}) {
         kit.ring(body, 0.0F, (float)centre(z + 0.15F), z, 0.3F, (float)radius(z + 0.15F) + 0.05F, 6, 0, BLUE_D_V, 0, NAVY_V);
      }
      // pusher engine cowl and exhaust cone
      kit.run(body, TAIL_Z, 66.0F, 1.0F, z -> 3.4 + 0.5 * Math.sin(Math.PI * (z - 60.0) / 12.0), z -> -20.0, 5, 0, BLUE_V, 0, NAVY_V);
      kit.run(body, 66.0F, 71.2F, 1.0F, z -> 3.7 - 2.5 * (z - 66.0) / 5.2, z -> -20.0, 4, 0, STEEL_V);
      // rear engine air scoop on top
      kit.ring(body, 0.0F, -25.6F, 40.0F, 4.5F, 2.2F, 4, 0, BLUE_V);
      kit.ring(body, 0.0F, -25.6F, 39.6F, 0.5F, 1.7F, 4, 0, DARK_V);
      // EO / IR ball under the nose
      for (int i = -2; i <= 2; i++) {
         float r = (float)Math.sqrt(3.0 * 3.0 - (double)(i * i));
         kit.ring(body, 0.0F, -12.4F, -56.0F + (float)i - 0.5F, 1.02F, r, 4, 0, DARK_V);
      }
      // underwing bombs
      for (float x : new float[]{-38.0F, -25.0F, 25.0F, 38.0F}) {
         PartDefinition holder = body.addOrReplaceChild("bomb" + (int)x, CubeListBuilder.create(), PartPose.offset(x, 0.0F, 0.0F));
         bomb(kit, holder, x, -18.6F);
      }

      vTail(body, "tail_l", 0.85F);
      vTail(body, "tail_r", -0.85F);
      gearLeg(body, "gear1", 5.2F, -0.4F);
      gearLeg(body, "gear-1", -5.2F, 0.4F);

      CubeListBuilder prop = CubeListBuilder.create()
         .texOffs(0, DARK_V).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F)
         .texOffs(0, 40).addBox(-18.0F, -1.4F, 0.0F, 36.0F, 2.8F, 0.8F)
         .texOffs(0, 70).addBox(-1.4F, -18.0F, 0.2F, 2.8F, 36.0F, 0.8F);
      PartDefinition pp = body.addOrReplaceChild("propeller", prop, PartPose.offset(0.0F, -20.0F, 72.8F));
      kit.run(pp, 1.6F, 4.4F, 0.8F, z -> 1.8 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((z - 1.6) / 2.8, 2.0))), z -> 0.0, 4, 0, DARK_V);

      return WheelSwap.sh129(mesh, 512, 512);
   }
}
