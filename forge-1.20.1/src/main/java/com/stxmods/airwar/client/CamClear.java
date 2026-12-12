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
 * Keeps the drone camera slightly away from block faces (the near clip plane would otherwise show what is behind a
 * wall or under the floor). The push is small, per-axis and low-pass filtered, so flying through a one-block gap
 * never makes the camera jump to the other side.
 */
public final class CamClear {
   private static final double R = 0.14;
   private static final double MAX_OFF = 0.2;
   private static double ox;
   private static double oy;
   private static double oz;
   private static long lastNs;

   private CamClear() {
   }

   public static Vec3 push(Level level, Vec3 pos) {
      if (level == null || pos == null) {
         return pos;
      }

      double tx = 0.0;
      double ty = 0.0;
      double tz = 0.0;
      try {
         AABB box = new AABB(pos.x - R, pos.y - R, pos.z - R, pos.x + R, pos.y + R, pos.z + R);
         // per axis: how far the box intrudes into a block from the positive / negative side (largest intrusion wins)
         double pxp = 0.0;
         double pxn = 0.0;
         double pyp = 0.0;
         double pyn = 0.0;
         double pzp = 0.0;
         double pzn = 0.0;
         for (VoxelShape shape : level.getBlockCollisions(null, box)) {
            for (AABB b : shape.toAabbs()) {
               if (!b.intersects(box)) {
                  continue;
               }
               double ix = Math.min(b.maxX, box.maxX) - Math.max(b.minX, box.minX);
               double iy = Math.min(b.maxY, box.maxY) - Math.max(b.minY, box.minY);
               double iz = Math.min(b.maxZ, box.maxZ) - Math.max(b.minZ, box.minZ);
               // push only along the axis of shallowest penetration of this block
               if (ix <= iy && ix <= iz) {
                  if (pos.x >= (b.minX + b.maxX) * 0.5) { pxp = Math.max(pxp, ix); } else { pxn = Math.max(pxn, ix); }
               } else if (iy <= iz) {
                  if (pos.y >= (b.minY + b.maxY) * 0.5) { pyp = Math.max(pyp, iy); } else { pyn = Math.max(pyn, iy); }
               } else {
                  if (pos.z >= (b.minZ + b.maxZ) * 0.5) { pzp = Math.max(pzp, iz); } else { pzn = Math.max(pzn, iz); }
               }
            }
         }
         // opposite walls (one-block gap): they cancel out instead of throwing the camera to one side
         tx = pxp - pxn;
         ty = pyp - pyn;
         tz = pzp - pzn;
      } catch (Throwable t) {
         tx = 0.0;
         ty = 0.0;
         tz = 0.0;
      }

      tx = Math.max(-MAX_OFF, Math.min(MAX_OFF, tx));
      ty = Math.max(-MAX_OFF, Math.min(MAX_OFF, ty));
      tz = Math.max(-MAX_OFF, Math.min(MAX_OFF, tz));
      long now = System.nanoTime();
      double dt = lastNs == 0L ? 1.0 : Math.min(0.25, (now - lastNs) / 1.0E9);
      lastNs = now;
      // low-pass the offset: fast enough to hide the wall, slow enough to never "teleport"
      double k = 1.0 - Math.exp(-dt / 0.03);
      if (dt >= 0.25) {
         k = 1.0;
      }
      ox += (tx - ox) * k;
      oy += (ty - oy) * k;
      oz += (tz - oz) * k;
      return new Vec3(pos.x + ox, pos.y + oy, pos.z + oz);
   }
}
