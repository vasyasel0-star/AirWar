/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import com.rbxlu.airsystem.util.AirSystemConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;

public final class ScreenShakeHandler {
   private static final List<ScreenShakeHandler.Shake> SHAKES = new ArrayList<>();
   private static final RandomSource RANDOM = RandomSource.create();

   public static void add(Vec3 var0, float var1) {
      int var2 = Mth.clamp((int)(var1 * 8.0F), 14, 60);
      SHAKES.add(new ScreenShakeHandler.Shake(var0, var1, var2));
   }

   public static void tick() {
      Iterator var0 = SHAKES.iterator();

      while (var0.hasNext()) {
         ScreenShakeHandler.Shake var1 = (ScreenShakeHandler.Shake)var0.next();
         if (++var1.age > var1.duration) {
            var0.remove();
         }
      }
   }

   public static float currentIntensity() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player != null && !SHAKES.isEmpty()) {
         Vec3 var1 = var0.player.position();
         float var2 = 0.0F;

         for (ScreenShakeHandler.Shake var4 : SHAKES) {
            double var5 = var1.distanceTo(var4.origin);
            if (!(var5 > AirSystemConfig.shakeRadius())) {
               float var7 = (float)(1.0 - var5 / AirSystemConfig.shakeRadius());
               float var8 = 1.0F - (float)var4.age / (float)var4.duration;
               var2 += var4.power * var7 * var7 * var8 * 0.9F;
            }
         }

         return Math.min(var2, 14.0F);
      } else {
         return 0.0F;
      }
   }

   public static void onCameraAngles(ComputeCameraAngles var0) {
      float var1 = currentIntensity();
      if (!(var1 <= 0.001F)) {
         var0.setYaw(var0.getYaw() + (RANDOM.nextFloat() - 0.5F) * var1);
         var0.setPitch(var0.getPitch() + (RANDOM.nextFloat() - 0.5F) * var1);
         var0.setRoll(var0.getRoll() + (RANDOM.nextFloat() - 0.5F) * var1 * 0.6F);
      }
   }

   public static void clear() {
      SHAKES.clear();
   }

   private ScreenShakeHandler() {
   }

   private static final class Shake {
      private final Vec3 origin;
      private final float power;
      private final int duration;
      private int age;

      private Shake(Vec3 var1, float var2, int var3) {
         this.origin = var1;
         this.power = var2;
         this.duration = var3;
      }
   }
}
