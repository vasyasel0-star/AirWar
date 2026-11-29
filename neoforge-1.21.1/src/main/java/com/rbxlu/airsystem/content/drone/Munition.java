/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import com.rbxlu.airsystem.util.ImpactEffects;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

public class Munition {
   private static final float POWER = 5.5F;
   private static final int WINDOW_RADIUS = 26;
   private final int netId;
   private Vec3 position;
   private Vec3 velocity;
   private float yaw;
   private float pitch;
   @Nullable
   private final Vec3 aimPoint;
   private int age;

   public Munition(int var1, Vec3 var2, Vec3 var3, float var4, float var5, @Nullable Vec3 var6) {
      this.netId = var1;
      this.position = var2;
      this.velocity = var3;
      this.yaw = var4;
      this.pitch = var5;
      this.aimPoint = var6;
   }

   public int netId() {
      return this.netId;
   }

   public Vec3 position() {
      return this.position;
   }

   public float yaw() {
      return this.yaw;
   }

   public float pitch() {
      return this.pitch;
   }

   public boolean tick(ServerLevel var1) {
      this.age++;
      Vec3 var2 = this.velocity.add(0.0, -0.055, 0.0).multiply(0.995, 0.99, 0.995);
      if (this.aimPoint != null) {
         Vec3 var3 = this.aimPoint.subtract(this.position);
         if (var3.horizontalDistance() > 0.5) {
            var2 = var2.add(new Vec3(var3.x, 0.0, var3.z).normalize().scale(0.035));
         }
      }

      this.velocity = var2;
      Vec3 var5 = this.position.add(var2);
      BlockHitResult var4 = var1.clip(new ClipContext(this.position, var5, Block.COLLIDER, Fluid.NONE, CollisionContext.empty()));
      if (var4.getType() != Type.MISS) {
         ImpactEffects.detonateWarhead(var1, var4.getLocation(), 5.5F, false, 26, null);
         return true;
      } else {
         this.position = var5;
         this.yaw = (float)(Mth.atan2(var2.z, var2.x) * (180.0 / Math.PI)) - 90.0F;
         this.pitch = (float)(-Mth.atan2(var2.y, var2.horizontalDistance()) * (180.0 / Math.PI));
         if (this.age <= 600 && !(this.position.y < (double)(var1.getMinBuildHeight() - 8))) {
            return false;
         } else {
            ImpactEffects.detonateWarhead(var1, this.position, 5.5F, false, 26, null);
            return true;
         }
      }
   }

   public CompoundTag save() {
      CompoundTag var1 = new CompoundTag();
      var1.putDouble("X", this.position.x);
      var1.putDouble("Y", this.position.y);
      var1.putDouble("Z", this.position.z);
      var1.putDouble("VX", this.velocity.x);
      var1.putDouble("VY", this.velocity.y);
      var1.putDouble("VZ", this.velocity.z);
      var1.putFloat("Yaw", this.yaw);
      var1.putFloat("Pitch", this.pitch);
      var1.putInt("Age", this.age);
      if (this.aimPoint != null) {
         var1.putDouble("AimX", this.aimPoint.x);
         var1.putDouble("AimY", this.aimPoint.y);
         var1.putDouble("AimZ", this.aimPoint.z);
      }

      return var1;
   }

   public static Munition load(CompoundTag var0, int var1) {
      Vec3 var2 = var0.contains("AimX") ? new Vec3(var0.getDouble("AimX"), var0.getDouble("AimY"), var0.getDouble("AimZ")) : null;
      Munition var3 = new Munition(
         var1,
         new Vec3(var0.getDouble("X"), var0.getDouble("Y"), var0.getDouble("Z")),
         new Vec3(var0.getDouble("VX"), var0.getDouble("VY"), var0.getDouble("VZ")),
         var0.getFloat("Yaw"),
         var0.getFloat("Pitch"),
         var2
      );
      var3.age = var0.getInt("Age");
      return var3;
   }
}
