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
 * Baba Yaga heavy hexacopter: six folding carbon arms, white hub, blue cargo bay, yellow sensor pod.
 * Uses a flat colour-swatch texture (256x128), same technique as CargoModel, so it is very light on memory.
 */
public final class BabaYagaModel {
   private static final int[] WHITE = new int[]{0, 0};
   private static final int[] LIGHT = new int[]{64, 0};
   private static final int[] MID = new int[]{128, 0};
   private static final int[] BLUE = new int[]{192, 0};
   private static final int[] DARKG = new int[]{0, 32};
   private static final int[] DARKER = new int[]{64, 32};
   private static final int[] BLACK = new int[]{128, 32};
   private static final int[] CARBON = new int[]{192, 32};
   private static final int[] METAL = new int[]{0, 64};
   private static final int[] GLASS = new int[]{64, 64};
   private static final int[] LEDG = new int[]{128, 64};
   private static final int[] LEDR = new int[]{192, 64};
   private static final int[] YELLOW = new int[]{0, 96};
   private static final int[] ORANGE = new int[]{64, 96};
   private static final float RADIUS = 17.0F;

   private BabaYagaModel() {
   }

   private static CubeListBuilder box(CubeListBuilder b, int[] t, float x, float y, float z, float w, float h, float d) {
      return b.texOffs(t[0], t[1]).addBox(x, y, z, w, h, d);
   }

   private static void blade(PartDefinition rotor, String name, float yaw) {
      CubeListBuilder b = CubeListBuilder.create();
      box(b, BLACK, 0.7F, -0.12F, -0.5F, 1.2F, 0.24F, 1.0F);
      box(b, BLACK, 1.9F, -0.11F, -0.45F, 1.5F, 0.22F, 0.9F);
      box(b, BLACK, 3.4F, -0.1F, -0.38F, 1.4F, 0.2F, 0.76F);
      box(b, ORANGE, 4.7F, -0.105F, -0.39F, 0.35F, 0.21F, 0.78F);
      rotor.addOrReplaceChild(name, b, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.17F, yaw, 0.0F));
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      CubeListBuilder hub = CubeListBuilder.create();

      // central hub (white shell, grey top plate, dome, antennas)
      box(hub, WHITE, -4.0F, -2.6F, -6.0F, 8.0F, 5.2F, 12.0F);
      box(hub, LIGHT, -3.4F, -3.5F, -5.2F, 6.8F, 1.0F, 10.4F);
      box(hub, DARKG, -4.15F, -0.3F, -6.15F, 8.3F, 0.5F, 12.3F);
      box(hub, BLACK, -3.3F, -6.4F, 3.6F, 0.5F, 3.0F, 0.5F);
      box(hub, BLACK, 2.8F, -6.4F, 3.6F, 0.5F, 3.0F, 0.5F);
      // front nose: camera and lights
      box(hub, DARKG, -2.0F, -1.8F, -7.2F, 4.0F, 3.4F, 1.2F);
      box(hub, GLASS, -1.2F, -1.0F, -7.6F, 2.4F, 1.8F, 0.5F);
      // rear battery bay
      box(hub, DARKER, -3.0F, -1.8F, 6.0F, 6.0F, 3.6F, 1.4F);

      // cargo bay under the hub (blue box + straps + yellow sensor pod)
      box(hub, DARKG, -4.6F, 2.5F, -4.6F, 9.2F, 0.8F, 9.2F);
      box(hub, BLUE, -5.0F, 3.3F, -5.2F, 10.0F, 3.1F, 10.4F);
      box(hub, DARKER, -5.15F, 6.3F, -5.35F, 10.3F, 0.5F, 10.7F);
            box(hub, METAL, -0.9F, 4.2F, -5.45F, 1.8F, 1.4F, 0.3F);

      // landing gear: two skids running front-to-back (like the real machine), each on two splayed struts
      for (float sx : new float[]{-1.0F, 1.0F}) {
         float x = sx * 8.4F;
         box(hub, BLACK, x - 0.7F, 9.9F, -11.0F, 1.4F, 1.1F, 22.0F);
         box(hub, DARKER, x - 0.9F, 9.7F, -11.2F, 1.8F, 1.5F, 0.9F);
         box(hub, DARKER, x - 0.9F, 9.7F, 10.3F, 1.8F, 1.5F, 0.9F);
      }
      PartDefinition body = root.addOrReplaceChild("body", hub, PartPose.offset(0.0F, -11.0F, 0.0F));

      // splayed struts: top at the hull, bottom out on the skid
      int sidx = 0;
      for (float sx : new float[]{-1.0F, 1.0F}) {
         for (float sz : new float[]{-1.0F, 1.0F}) {
            CubeListBuilder strut = CubeListBuilder.create();
            box(strut, CARBON, -0.5F, 0.0F, -0.5F, 1.0F, 11.9F, 1.0F);
            box(strut, DARKG, -0.6F, 1.6F, -0.6F, 1.2F, 0.9F, 1.2F);
            body.addOrReplaceChild("strut" + sidx, strut, PartPose.offsetAndRotation(sx * 4.5F, -1.0F, sz * 7.8F, 0.0F, 0.0F, -sx * 0.35F));
            sidx++;
         }
      }

      PartDefinition dome = body.addOrReplaceChild("dome", box(CubeListBuilder.create(), WHITE, -1.6F, -4.9F, -1.6F, 3.2F, 1.5F, 3.2F), PartPose.offset(0.0F, 0.0F, 0.0F));
      dome.addOrReplaceChild("domer", box(CubeListBuilder.create(), WHITE, -1.58F, -4.88F, -1.58F, 3.16F, 1.46F, 3.16F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F));
      body.addOrReplaceChild("cap", box(CubeListBuilder.create(), LIGHT, -1.0F, -5.4F, -1.0F, 2.0F, 0.6F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F));

      // six arms + motors + rotors; two side arms, four diagonal arms, nose sits between the front pair
      int idx = 0;
      for (int i = 0; i < 6; i++) {
         float a = (float) Math.toRadians(60.0 * i);
         float cx = RADIUS * (float) Math.cos(a);
         float cz = -RADIUS * (float) Math.sin(a);
         CubeListBuilder arm = CubeListBuilder.create();
         float tube = RADIUS - 5.5F;
         box(arm, DARKG, 2.5F, -1.1F, -1.1F, 3.0F, 2.2F, 2.2F);
         box(arm, CARBON, 5.5F, -0.6F, -0.6F, tube, 1.2F, 1.2F);
         box(arm, DARKER, 11.5F, -0.85F, -0.85F, 1.3F, 1.7F, 1.7F);
         PartDefinition armPart = body.addOrReplaceChild("arm" + i, arm, PartPose.offsetAndRotation(0.0F, -0.9F, 0.0F, 0.0F, a, 0.0F));
         armPart.addOrReplaceChild("armr" + i, box(CubeListBuilder.create(), CARBON, 5.5F, -0.58F, -0.58F, tube, 1.16F, 1.16F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F, 0.0F));

         CubeListBuilder motor = CubeListBuilder.create();
         box(motor, DARKG, -1.2F, -3.0F, -1.2F, 2.4F, 2.6F, 2.4F);
         box(motor, METAL, -0.8F, -3.4F, -0.8F, 1.6F, 0.5F, 1.6F);
         PartDefinition motorPart = body.addOrReplaceChild("motor" + i, motor, PartPose.offset(cx, -0.5F, cz));
         CubeListBuilder motor2 = CubeListBuilder.create();
         box(motor2, DARKG, -1.18F, -2.98F, -1.18F, 2.36F, 2.56F, 2.36F);
         motorPart.addOrReplaceChild("motorr" + i, motor2, PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F));

         PartDefinition rotor = body.addOrReplaceChild(
            "rotor" + idx, box(CubeListBuilder.create(), BLACK, -0.6F, -0.35F, -0.6F, 1.2F, 0.7F, 1.2F), PartPose.offset(cx, -4.6F, cz)
         );
         blade(rotor, "bl" + idx + "a", 0.0F);
         blade(rotor, "bl" + idx + "b", (float) Math.PI);
         idx++;
      }

      return LayerDefinition.create(mesh, 256, 128);
   }
}
