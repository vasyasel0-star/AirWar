/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.airsbw;

import com.stxmods.airwar.util.RC;
import com.stxmods.airwar.content.drone.ProxyEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class AirLockPlace {
   private AirLockPlace() {
   }

   static void place(ProxyEntity var0, Vec3 var1, Vec3 var2, AABB var3) {
      double var4 = var1.x;
      double var6 = var1.y;
      double var8 = var1.z;

      try {
         double var10 = var3.getXsize();
         double var12 = var3.getYsize();
         double var14 = var3.getZsize();
         double var16 = 0.5 * Math.sqrt(var10 * var10 + var12 * var12 + var14 * var14);
         double var18 = var16 + 0.57 + 0.2 + 0.4;
         double var20 = Math.sqrt(var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
         double var22;
         double var24;
         double var26;
         if (var20 > 1.0E-4) {
            var22 = -var2.x / var20;
            var24 = -var2.y / var20;
            var26 = -var2.z / var20;
         } else {
            var22 = 0.0;
            var24 = -1.0;
            var26 = 0.0;
         }

         var4 = var1.x + var22 * var18;
         var6 = var1.y + var24 * var18 - 0.3;
         var8 = var1.z + var26 * var18;
      } catch (Throwable var28) {
         RC.log(var28);
         var6 = var1.y - 4.0;
      }

      var0.setPos(var4, var6, var8);
   }
}
