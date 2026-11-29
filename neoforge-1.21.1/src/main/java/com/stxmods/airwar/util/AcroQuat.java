/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AcroQuat {
   private static final Map<DroneFlight, AcroQuat.S> M = Collections.synchronizedMap(new WeakHashMap<>());
   private static final Map<DroneFlight, float[]> RAMP = Collections.synchronizedMap(new WeakHashMap<>());
   private static final ClassValue<Boolean> VEH = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         if (!var1.getName().startsWith("com.atsuishio.superbwarfare")) {
            return false;
         } else {
            for (Class var2 = var1; var2 != null; var2 = var2.getSuperclass()) {
               if (var2.getSimpleName().equals("VehicleEntity")) {
                  return true;
               }
            }

            return false;
         }
      }
   };
   private static final int MOUSE = 1073741824;
   private static final int STICKS = 1073740992;
   private static final Map<DroneFlight, ArrayDeque<Integer>> Q = Collections.synchronizedMap(new WeakHashMap<>());

   private AcroQuat() {
   }

   public static Quaternionf step(DroneFlight var0) {
      AcroNet.pre(var0);
      AcroQuat.S var1 = M.get(var0);
      Quaternionf var2 = new Quaternionf();
      if (var1 != null && var1.y == var0.yaw && var1.p == var0.pitch && var1.r == var0.roll) {
         var2.x = var1.q.x;
         var2.y = var1.q.y;
         var2.z = var1.q.z;
         var2.w = var1.q.w;
      } else {
         var2.rotationYXZ((float)Math.toRadians((double)(-var0.yaw)), (float)Math.toRadians((double)var0.pitch), (float)Math.toRadians((double)var0.roll));
      }

      var2.rotateY((float)Math.toRadians((double)(-var0.yawRate)))
         .rotateX((float)Math.toRadians((double)var0.pitchRate))
         .rotateZ((float)Math.toRadians((double)var0.rollRate));
      var2.normalize();
      Vector3f var3 = var2.getEulerAnglesYXZ(new Vector3f());
      var0.yaw = (float)(-Math.toDegrees((double)var3.y));
      var0.pitch = (float)Math.toDegrees((double)var3.x);
      var0.roll = (float)Math.toDegrees((double)var3.z);
      if (var1 == null) {
         var1 = new AcroQuat.S();
         M.put(var0, var1);
      }

      var1.q.x = var2.x;
      var1.q.y = var2.y;
      var1.q.z = var2.z;
      var1.q.w = var2.w;
      var1.y = var0.yaw;
      var1.p = var0.pitch;
      var1.r = var0.roll;
      return var2;
   }

   public static void assist(DroneFlight var0, Quaternionf var1, float var2) {
      int var3 = var0.input;
      if ((var3 & ~(var3 >>> 1) & 1073741824) != 0) {
         boolean var4 = (var3 & 1) != 0;
         boolean var5 = (var3 & 4) != 0;
         if (!var4) {
            float[] var6 = RAMP.get(var0);
            if (var6 != null) {
               var6[0] = 0.0F;
            }
         }

         if (var4 || var5) {
            Vec3 var17 = var0.velocity;
            double var7 = var17.x;
            double var9 = var17.y;
            double var11 = var17.z;
            if (var4) {
               float var10003 = 0.0F;
               float var10004 = 0.0F;
               float var10005 = 1.0F;
               Vector3f var13 = var1.transform(new Vector3f(0.0F, 0.34202015F, 0.9396926F));
               float[] var14 = RAMP.computeIfAbsent(var0, var0x -> new float[1]);
               var14[0] = Math.min(1.0F, var14[0] + 0.05F);
               double var15 = (double)var2 * 0.024525 * 0.4 * (double)var14[0];
               var7 += (double)var13.x * var15;
               var9 += (double)var13.y * var15;
               var11 += (double)var13.z * var15;
            }

            if (var5) {
               double var18 = 0.88;
               var7 *= var18;
               var9 *= var18;
               var11 *= var18;
            }

            var0.velocity = new Vec3(var7, var9, var11);
         }
      }
   }

   public static void vehicleHit(DroneFlight var0, ServerLevel var1) {
      try {
         if (!var1.getFluidState(BlockPos.containing(var0.position.x, var0.position.y, var0.position.z)).isEmpty()) {
            var0.detonate(var1, var0.position);
            return;
         }
      } catch (Throwable var5) {
         RC.log(var5);
      }

      if ((var1.getGameTime() & 1L) == 0L) {
         try {
            AABB var2 = var0.box().expandTowards(var0.velocity).inflate(0.3);

            for (Entity var4 : var1.getEntitiesOfClass(Entity.class, var2)) {
               if (!var4.isRemoved() && VEH.get(var4.getClass()) && var4.getBoundingBox().intersects(var2)) {
                  var0.detonate(var1, var0.position);
                  return;
               }
            }
         } catch (Throwable var6) {
            RC.log(var6);
         }
      }
   }

   public static void queue(DroneFlight var0, int var1) {
      if ((var1 & ~(var1 >>> 1) & 1073741824) == 0) {
         Q.remove(var0);
      } else {
         ArrayDeque var2 = Q.computeIfAbsent(var0, var0x -> new ArrayDeque<>());
         synchronized (var2) {
            var2.addLast(var1);

            while (var2.size() > 4) {
               var2.pollFirst();
            }
         }
      }
   }

   public static void pop(DroneFlight var0) {
      int var1 = var0.input;
      if ((var1 & ~(var1 >>> 1) & 1073741824) != 0) {
         ArrayDeque var2 = Q.get(var0);
         int var3 = 0;
         int var4 = 0;
         int var5 = 0;
         int var6 = var1;
         if (var2 != null) {
            Integer var8;
            synchronized (var2) {
               while ((var8 = (Integer)var2.pollFirst()) != null) {
                  var3++;
                  var4 += (var8 >> 10 & 0xFF) - 128;
                  var5 += (var8 >> 18 & 0xFF) - 128;
                  var6 = var8;
               }
            }
         }

         if (var3 == 0) {
            var0.input = var1 & -1073740993 | 131072 | 33554432;
         } else {
            var4 = Math.max(-127, Math.min(127, var4));
            var5 = Math.max(-127, Math.min(127, var5));
            var0.input = var6 & -67107841 | var4 + 128 << 10 | var5 + 128 << 18;
         }
      }
   }

   public static int force(int var0, int var1) {
      return (var1 & ~(var1 >>> 1) & 1073741824) != 0 ? ~var1 : var0;
   }

   public static float smooth(DroneFlight var0, float var1) {
      try {
         Vec3 var2 = var0.velocity;
         float var3 = (float)Math.sqrt(var2.x * var2.x + var2.y * var2.y + var2.z * var2.z);
         if (var1 > var3 + 0.024F) {
            return var3 + 0.024F;
         }
      } catch (Throwable var4) {
         RC.log(var4);
      }

      return var1;
   }

   public static Vec3 fixCam(Vec3 var0) {
      try {
         ClientLevel var1 = Minecraft.getInstance().level;
         if (var1 == null) {
            return var0;
         } else {
            double var2 = var0.y;

            for (int var4 = 0; var4 < 3; var4++) {
               BlockPos var5 = BlockPos.containing(var0.x, var2, var0.z);
               if (!var1.getBlockState(var5).canOcclude()) {
                  break;
               }

               var2 = Math.floor(var2) + 1.0 + 0.02;
            }

            return var2 == var0.y ? var0 : new Vec3(var0.x, var2, var0.z);
         }
      } catch (Throwable var6) {
         RC.log(var6);
         return var0;
      }
   }

   private static final class S {
      final Quaternionf q = new Quaternionf();
      float y;
      float p;
      float r;
   }
}
