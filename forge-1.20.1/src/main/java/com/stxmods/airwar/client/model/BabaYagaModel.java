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
 * Baba Yaga heavy hexacopter, all-black: round bolted hub, six carbon arms with folding clamps,
 * motors with a ring skirt, long thin two-blade props, side battery packs, tall splayed gear with
 * skids, camera gimbal and a rack of four olive bombs under the belly.
 * Flat colour-swatch texture (256x128, 4x4 cells of 64x32), so it is very light on memory.
 * Part names (body, rotor0..rotor5) are what DroneModel animates, so keep them.
 */
public final class BabaYagaModel {
   private static final int[] HULL = new int[]{0, 0};
   private static final int[] PLATE = new int[]{64, 0};
   private static final int[] GREY = new int[]{128, 0};
   private static final int[] OLIVE = new int[]{192, 0};
   private static final int[] DARKG = new int[]{0, 32};
   private static final int[] DARKER = new int[]{64, 32};
   private static final int[] BLACK = new int[]{128, 32};
   private static final int[] CARBON = new int[]{192, 32};
   private static final int[] METAL = new int[]{0, 64};
   private static final int[] GLASS = new int[]{64, 64};
   private static final int[] LEDG = new int[]{128, 64};
   private static final int[] LEDR = new int[]{192, 64};
   private static final int[] OLIVE2 = new int[]{0, 96};

   private static final float PI = (float) Math.PI;
   private static final float RADIUS = 17.0F;
   /** Distance from the body pivot down to the ground (skid bottom). */
   private static final float GROUND = 12.5F;
   private static int uid;

   private BabaYagaModel() {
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

   /** Round-ish disc: n-gon prism built from n/2 crossed slabs (n = 8 gives an octagon, 16 gives a near circle). */
   private static void plate(PartDefinition p, int[] t, float cx, float y, float cz, float inR, float h, int n) {
      float th = 2.0F * inR * (float) Math.tan(Math.PI / n);
      for (int k = 0; k < n / 2; k++) {
         float in = 0.012F * k;
         part(p, box(t, -inR, in, -th / 2.0F, 2.0F * inR, h - 2.0F * in, th), cx, y, cz, 0.0F, k * 2.0F * PI / n, 0.0F);
      }
   }

   /** Round bar along Z built from n/2 crossed slabs (n = 12 gives a 12-sided section). */
   private static void cylZ(PartDefinition p, int[] t, float r, float z0, float z1, int n) {
      float th = 2.0F * r * (float) Math.tan(Math.PI / n);
      for (int k = 0; k < n / 2; k++) {
         float in = 0.01F * k;
         part(p, box(t, -r, -th / 2.0F + in, z0 + in, 2.0F * r, th - 2.0F * in, z1 - z0 - 2.0F * in), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, k * 2.0F * PI / n);
      }
   }

   /** Square bar along an axis, plus a copy turned 45 degrees about that axis so the section is an octagon. */
   private static void tubeZ(PartDefinition p, int[] t, float x, float y, float z0, float z1, float s) {
      part(p, box(t, -s / 2.0F, -s / 2.0F, z0, s, s, z1 - z0), x, y, 0.0F, 0.0F, 0.0F, 0.0F);
      part(p, box(t, -s / 2.0F + 0.02F, -s / 2.0F + 0.02F, z0 + 0.01F, s - 0.04F, s - 0.04F, z1 - z0 - 0.02F), x, y, 0.0F, 0.0F, 0.0F, PI / 4.0F);
   }

   private static void blade(PartDefinition rotor, String name, float yaw) {
      CubeListBuilder b = CubeListBuilder.create();
      int n = 9;
      float x0 = 0.5F;
      float len = 8.5F;
      for (int i = 0; i < n; i++) {
         float t0 = (float) i / n;
         float t1 = (float) (i + 1) / n;
         float tm = (t0 + t1) / 2.0F;
         // chord: narrow root, widest near 30 %, rounded narrow tip
         float w = 0.85F + 0.65F * (float) Math.sin(Math.PI * Math.min(1.0F, tm * 1.55F)) * (1.0F - 0.35F * tm);
         if (i == n - 1) {
            w = 0.45F;
         }
         float th = 0.24F - 0.11F * tm;
         float sweep = -0.9F * tm * tm;
         box(b, BLACK, x0 + len * t0, -th / 2.0F, sweep - w / 2.0F, len / n + 0.02F, th, w);
      }
      rotor.addOrReplaceChild(name, b, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.17F, yaw, 0.0F));
   }

   private static void bomb(PartDefinition body, float x, float y, float z) {
      PartDefinition bomb = part(body, CubeListBuilder.create(), x, y, z, 0.0F, 0.0F, 0.0F);
      // the rocket itself is a smooth mesh: meshes/baba_yaga_rockets.mesh
      // two clamp rings around the bomb, each hung on a cradle bar
      CubeListBuilder clamp = CubeListBuilder.create();
      for (float cz : new float[]{-1.0F, 1.8F}) {
         box(clamp, BLACK, -1.18F, -1.22F, cz, 2.36F, 0.24F, 0.5F);
         box(clamp, BLACK, -1.18F, 0.98F, cz, 2.36F, 0.24F, 0.5F);
         box(clamp, BLACK, -1.2F, -1.2F, cz + 0.01F, 0.22F, 2.4F, 0.48F);
         box(clamp, BLACK, 0.98F, -1.2F, cz + 0.01F, 0.22F, 2.4F, 0.48F);
         box(clamp, BLACK, -0.25F, -1.6F, cz + 0.05F, 0.5F, 0.45F, 0.4F);
      }
      bomb.addOrReplaceChild("clamp", clamp, PartPose.ZERO);
      // shackle holding it to the rack
      bomb.addOrReplaceChild("clip", box(BLACK, -0.45F, -1.6F, -0.5F, 0.9F, 0.7F, 1.0F), PartPose.ZERO);
   }

   public static LayerDefinition create() {
      uid = 0;
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      CubeListBuilder hub = CubeListBuilder.create();

      // ---- batteries hanging under the two side arms (+ straps, charge LEDs)
      for (float sx : new float[]{-1.0F, 1.0F}) {
         float x0 = sx > 0 ? 5.3F : -8.3F;
         box(hub, GREY, x0, 0.0F, -3.4F, 3.0F, 4.2F, 6.8F);
         box(hub, DARKER, x0 - 0.1F, 1.1F, -3.5F, 3.2F, 0.5F, 7.0F);
         box(hub, LEDG, sx > 0 ? 8.3F : -8.6F, 2.9F, -2.4F, 0.3F, 0.5F, 0.5F);
      }
      // ---- underside: two cross rails joining the leg tops, bolt ring
      for (float sz : new float[]{-1.0F, 1.0F}) {
         box(hub, CARBON, -4.7F, 1.9F, sz * 4.8F - 0.5F, 9.4F, 1.0F, 1.0F);
      }
      for (int i = 0; i < 12; i++) {
         float a = (float) (i * Math.PI / 6.0);
         box(hub, METAL, 4.4F * (float) Math.cos(a) - 0.3F, 2.4F, 4.4F * (float) Math.sin(a) - 0.3F, 0.6F, 0.35F, 0.6F);
      }
      // ---- mast antenna, nav lights
      box(hub, BLACK, -0.3F, -8.3F, 3.2F, 0.6F, 5.8F, 0.6F);
      box(hub, LEDR, -2.2F, -0.8F, -5.3F, 0.8F, 0.8F, 0.4F);
      box(hub, LEDG, 1.4F, -0.8F, -5.3F, 0.8F, 0.8F, 0.4F);
      // ---- gimbal under the nose
      box(hub, DARKG, -1.6F, 2.4F, -5.2F, 3.2F, 0.7F, 3.0F);
      box(hub, HULL, -1.3F, 3.1F, -5.8F, 2.6F, 2.5F, 2.8F);
      // ---- bomb rack: bar on two posts
      box(hub, CARBON, -5.4F, 3.1F, 1.2F, 10.8F, 0.9F, 1.0F);
      box(hub, DARKG, -4.9F, 2.4F, 1.2F, 0.9F, 0.8F, 1.0F);
      box(hub, DARKG, 4.0F, 2.4F, 1.2F, 0.9F, 0.8F, 1.0F);

      PartDefinition body = root.addOrReplaceChild("body", hub, PartPose.offset(0.0F, -GROUND, 0.0F));

      // ---- round hub: top disc, octagon shell, bottom disc, GPS puck
      plate(body, PLATE, 0.0F, -2.6F, 0.0F, 5.6F, 1.0F, 16);
      plate(body, HULL, 0.0F, -1.6F, 0.0F, 5.0F, 3.2F, 16);
      plate(body, PLATE, 0.0F, 1.6F, 0.0F, 5.6F, 0.8F, 16);
      plate(body, GREY, 0.0F, -3.3F, 1.6F, 1.7F, 0.75F, 12);

      // ---- bomb cradle: two cross bars on posts that carry the clamps of every bomb
      CubeListBuilder cradle = CubeListBuilder.create();
      for (float z : new float[]{0.45F, 3.25F}) {
         box(cradle, CARBON, -5.3F, 3.2F, z, 10.6F, 0.7F, 0.7F);
         box(cradle, DARKG, -5.25F, 2.0F, z + 0.05F, 0.6F, 1.25F, 0.6F);
         box(cradle, DARKG, 4.65F, 2.0F, z + 0.05F, 0.6F, 1.25F, 0.6F);
      }
      part(body, cradle, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

      // ---- bombs
      for (int i = 0; i < 4; i++) {
         bomb(body, -3.9F + 2.6F * i, 5.3F, 1.7F);
      }

      // ---- landing gear: skids run front-to-back, legs splay outwards
      for (float sx : new float[]{-1.0F, 1.0F}) {
         float skidX = sx * 9.2F;
         float skidY = GROUND - 0.9F;
         tubeZ(body, BLACK, skidX, skidY, -10.0F, 10.0F, 1.8F);
         for (float sz : new float[]{-1.0F, 1.0F}) {
            // upturned skid tips
            part(body, box(BLACK, -0.8F, -0.8F, 0.0F, 1.6F, 1.6F, 3.0F), skidX, skidY, sz * 10.0F, sz * 0.5F, 0.0F, 0.0F);
            // leg: top at the rail end, bottom lands on the skid
            PartDefinition leg = part(body, box(CARBON, -0.55F, 0.0F, -0.55F, 1.1F, 10.65F, 1.1F), sx * 4.6F, 2.0F, sz * 4.8F, 0.0F, 0.0F, -sx * 0.447F);
            leg.addOrReplaceChild("legr", box(CARBON, -0.53F, 0.1F, -0.53F, 1.06F, 10.45F, 1.06F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, PI / 4.0F, 0.0F));
            leg.addOrReplaceChild("joint", box(DARKG, -0.8F, -0.2F, -0.8F, 1.6F, 1.6F, 1.6F), PartPose.ZERO);
            leg.addOrReplaceChild("foot", box(DARKG, -0.8F, 9.3F, -0.8F, 1.6F, 1.4F, 1.6F), PartPose.ZERO);
         }
      }

      // ---- six arms, motors and props; two arms point sideways, four diagonal
      float tube = RADIUS - 7.0F;
      for (int i = 0; i < 6; i++) {
         float a = (float) Math.toRadians(60.0 * i);
         float cx = RADIUS * (float) Math.cos(a);
         float cz = -RADIUS * (float) Math.sin(a);

         CubeListBuilder arm = CubeListBuilder.create();
         box(arm, DARKG, 4.8F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F);
         box(arm, CARBON, 7.0F, -0.6F, -0.6F, tube, 1.2F, 1.2F);
         box(arm, DARKG, 8.2F, -1.0F, -1.0F, 1.7F, 2.0F, 2.0F);
         box(arm, DARKG, 10.4F, -0.85F, -0.85F, 1.0F, 1.7F, 1.7F);
         box(arm, METAL, 8.6F, -1.2F, -0.4F, 0.9F, 0.25F, 0.8F);
         PartDefinition armPart = body.addOrReplaceChild("arm" + i, arm, PartPose.offsetAndRotation(0.0F, -0.9F, 0.0F, 0.0F, a, 0.0F));
         CubeListBuilder armr = CubeListBuilder.create();
         box(armr, CARBON, 7.0F, -0.58F, -0.58F, tube, 1.16F, 1.16F);
         box(armr, DARKG, 8.22F, -0.98F, -0.98F, 1.66F, 1.96F, 1.96F);
         box(armr, DARKG, 10.42F, -0.83F, -0.83F, 0.96F, 1.66F, 1.66F);
         armPart.addOrReplaceChild("armr" + i, armr, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, PI / 4.0F, 0.0F, 0.0F));

         // motor: round mount plate, bell with metal cap, ring skirt under the arm
         PartDefinition motorPart = body.addOrReplaceChild("motor" + i, CubeListBuilder.create(), PartPose.offset(cx, 0.0F, cz));
         plate(motorPart, DARKER, 0.0F, -2.0F, 0.0F, 1.7F, 0.5F, 8);
         plate(motorPart, DARKG, 0.0F, -4.2F, 0.0F, 1.4F, 2.2F, 12);
         plate(motorPart, METAL, 0.0F, -4.5F, 0.0F, 0.8F, 0.3F, 8);
         plate(motorPart, DARKER, 0.0F, -0.3F, 0.0F, 1.5F, 1.1F, 12);

         CubeListBuilder hubBox = CubeListBuilder.create();
         box(hubBox, BLACK, -0.6F, -0.25F, -0.6F, 1.2F, 0.5F, 1.2F);
         box(hubBox, METAL, -0.3F, -0.55F, -0.3F, 0.6F, 0.3F, 0.6F);
         PartDefinition rotor = body.addOrReplaceChild("rotor" + i, hubBox, PartPose.offset(cx, -4.75F, cz));
         blade(rotor, "bl" + i + "a", 0.0F);
         blade(rotor, "bl" + i + "b", PI);
      }

      return LayerDefinition.create(mesh, 256, 128);
   }
}
