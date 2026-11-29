/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pushes the drone camera out of block collision boxes. The vanilla near clip plane is 0.05 blocks, so a camera
 * that touches the ground or a wall clips the faces of nearby blocks and shows what is behind them (caves, mines).
 */
public final class CamClear {
   private static final double R = 0.3;
   private static final double MAX_PUSH = 1.0;

   private CamClear() {
   }

   public static Vec3 push(Level level, Vec3 pos) {
      if (level == null || pos == null) {
         return pos;
      }

      try {
         double x = pos.x;
         double y = pos.y;
         double z = pos.z;

         for (int pass = 0; pass < 6; pass++) {
            boolean moved = false;
            AABB box = new AABB(x - R, y - R, z - R, x + R, y + R, z + R);

            for (VoxelShape shape : level.getBlockCollisions(null, box)) {
               for (AABB b : shape.toAabbs()) {
                  box = new AABB(x - R, y - R, z - R, x + R, y + R, z + R);
                  if (!b.intersects(box)) {
                     continue;
                  }

                  double pxp = b.maxX - box.minX;
                  double pxn = box.maxX - b.minX;
                  double pyp = b.maxY - box.minY;
                  double pyn = box.maxY - b.minY;
                  double pzp = b.maxZ - box.minZ;
                  double pzn = box.maxZ - b.minZ;
                  double best = pxp;
                  int axis = 0;
                  if (pxn < best) {
                     best = pxn;
                     axis = 1;
                  }

                  if (pyp < best) {
                     best = pyp;
                     axis = 2;
                  }

                  if (pyn < best) {
                     best = pyn;
                     axis = 3;
                  }

                  if (pzp < best) {
                     best = pzp;
                     axis = 4;
                  }

                  if (pzn < best) {
                     best = pzn;
                     axis = 5;
                  }

                  switch (axis) {
                     case 0 -> x += pxp;
                     case 1 -> x -= pxn;
                     case 2 -> y += pyp;
                     case 3 -> y -= pyn;
                     case 4 -> z += pzp;
                     default -> z -= pzn;
                  }

                  moved = true;
               }
            }

            if (!moved) {
               break;
            }
         }

         double dx = x - pos.x;
         double dy = y - pos.y;
         double dz = z - pos.z;
         if (dx * dx + dy * dy + dz * dz > MAX_PUSH * MAX_PUSH) {
            return pos;
         }

         return new Vec3(x, y, z);
      } catch (Throwable t) {
         return pos;
      }
   }
}
