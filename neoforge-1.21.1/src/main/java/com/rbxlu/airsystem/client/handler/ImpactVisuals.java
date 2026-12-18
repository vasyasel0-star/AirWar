/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import com.stxmods.airwar.client.handler.Fireballs;

import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class ImpactVisuals {
   private static final double SHOCK_SPEED = 2.4;
   private static final int SHOCK_TICKS = 18;
   private static final int COLUMN_TICKS = 150;
   private static final List<ImpactVisuals.DelayedSound> PENDING = new ArrayList<>();
   private static final List<ImpactVisuals.Blast> BLASTS = new ArrayList<>();

   public static void spawn(Vec3 var0, float var1, boolean var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      ClientLevel var5 = var4.level;
      if (var5 != null && var4.player != null) {
         double var6 = var4.player.position().distanceTo(var0);
         ScreenShakeHandler.add(var0, var1 * (var3 ? 0.5F : 1.0F));
         queueSounds(var0, var1, var6);
         // a crashed drone gets the same full-size ball and flash as a warhead (shake and sound keep the real power)
         if (var3) {
            var1 = Math.max(var1, 4.5F);
         }

         Fireballs.spawn(var0, var1, var2, var3, var5.random);
         float var8 = (float)Mth.clamp(1.35 - var6 / 130.0, 0.0, 1.0);
         if (!(var8 <= 0.0F)) {
            flash(var4, var0, var1, var6, var3);
            fireball(var5, var0, var1, var2, var8);
            // the ball, the smoke cap and the dust skirt are drawn by BlastFx; the old ground wave / air ring
            // (BLASTS) spread dust and clouds tens of blocks over the ground, so they are not started any more
         }
      }
   }

   private static void flash(Minecraft var0, Vec3 var1, float var2, double var3, boolean var5) {
      if (var0.level != null && var0.player != null) {
         Vec3 var6 = var0.player.getEyePosition();
         boolean var7 = var0.level.clip(new ClipContext(var6, var1, Block.VISUAL, Fluid.NONE, var0.player)).getType() == Type.MISS;
         // strong warm flash that still reaches far (the reference washes the whole screen out from ~100 blocks)
         float var8 = (float)((double)var2 * 1.4 / (var3 * 0.07 + 2.6));
         if (!var7) {
            var8 *= 0.22F;
         }

         BlastOverlay.flash(Mth.clamp(var8, 0.0F, 1.0F), var1);
      }
   }

   /**
    * Vanilla part only throws a few sparks UP in a narrow cone, lava drops and ground debris.
    * (It used to fire the flames and fireworks out in a whole hemisphere, which sprayed fire across the ground,
    * and spawned the vanilla flash and explosion emitter on top of the new ball.)
    */
   private static void fireball(ClientLevel var0, Vec3 var1, float var2, boolean var3, float var4) {
      double var5 = 1.8 + (double)var2 * 0.5;
      int var7 = (int)(var2 * 1.6F * var4);

      for (int var8 = 0; var8 < var7; var8++) {
         double var9 = var0.random.nextDouble() * Math.PI * 2.0;
         double var11 = Math.toRadians(45.0 + var0.random.nextDouble() * 35.0);
         double var13 = 0.26 + var0.random.nextDouble() * 0.34;
         double var15 = Math.cos(var9) * Math.cos(var11) * var13;
         double var17 = Math.sin(var11) * var13;
         double var19 = Math.sin(var9) * Math.cos(var11) * var13;
         var0.addParticle(ParticleTypes.FLAME, var1.x, var1.y + var5 * 0.75, var1.z, var15, var17, var19);
         if (var8 % 2 == 0) {
            var0.addParticle(ParticleTypes.SMALL_FLAME, var1.x, var1.y + var5 * 0.75, var1.z, var15 * 1.2, var17 * 1.2, var19 * 1.2);
         }
      }

      if (var3) {
         int var21 = (int)(var2 * 1.5F * var4);

         for (int var22 = 0; var22 < var21; var22++) {
            double var23 = var0.random.nextDouble() * Math.PI * 2.0;
            double var25 = 0.1 + var0.random.nextDouble() * 0.25;
            var0.addParticle(
               ParticleTypes.LAVA, var1.x, var1.y + 0.6, var1.z, Math.cos(var23) * var25, 0.3 + var0.random.nextDouble() * 0.4, Math.sin(var23) * var25
            );
         }
      }

      BlockState var27 = var0.getBlockState(BlockPos.containing(var1).below());
      if (!var27.isAir()) {
         int var28 = (int)(var2 * 6.0F * var4);

         for (int var29 = 0; var29 < var28; var29++) {
            double var30 = var0.random.nextDouble() * Math.PI * 2.0;
            double var32 = 0.12 + var0.random.nextDouble() * (0.08 + (double)var2 * 0.06);
            var0.addParticle(
               new BlockParticleOption(ParticleTypes.BLOCK, var27),
               var1.x,
               var1.y + 0.2,
               var1.z,
               Math.cos(var30) * var32,
               0.4 + var0.random.nextDouble() * 0.5,
               Math.sin(var30) * var32
            );
         }
      }
   }

   private static void queueSounds(Vec3 var0, float var1, double var2) {
      int var4 = (int)(var2 / 17.0);
      if (var2 < 48.0) {
         PENDING.add(
            new ImpactVisuals.DelayedSound(
               var0, (SoundEvent)ModSounds.EXPLOSION_NEAR.get(), Math.min(2.0F + var1 * 0.6F, 8.0F), 0.9F + (float)Math.random() * 0.2F, var4
            )
         );
         PENDING.add(new ImpactVisuals.DelayedSound(var0, (SoundEvent)ModSounds.EXPLOSION_DISTANT.get(), Math.min(1.5F + var1 * 0.4F, 6.0F), 0.75F, var4 + 1));
         PENDING.add(new ImpactVisuals.DelayedSound(var0, (SoundEvent)ModSounds.DEBRIS_FALL.get(), 1.8F, 1.0F, var4 + 14));
      } else {
         float var5 = (float)Mth.clamp(6.0 - var2 / 60.0, 1.0, 6.0);
         PENDING.add(new ImpactVisuals.DelayedSound(var0, (SoundEvent)ModSounds.EXPLOSION_DISTANT.get(), var5, 0.8F, var4));
      }
   }

   public static void tick() {
      Minecraft var0 = Minecraft.getInstance();
      ClientLevel var1 = var0.level;
      if (var1 == null) {
         clear();
      } else {
         tickSounds(var1);
         Iterator var2 = BLASTS.iterator();

         while (var2.hasNext()) {
            ImpactVisuals.Blast var3 = (ImpactVisuals.Blast)var2.next();
            var3.age++;
            if (!advance(var1, var3)) {
               var2.remove();
            }
         }
      }
   }

   private static boolean advance(ClientLevel var0, ImpactVisuals.Blast var1) {
      if (var1.age <= 5) {
         expandingFire(var0, var1);
      }

      if (var1.age <= 18) {
         groundWave(var0, var1);
         airRing(var0, var1);
      }

      if (var1.age <= 150) {
         smokeColumn(var0, var1);
         return true;
      } else {
         return false;
      }
   }

   private static void expandingFire(ClientLevel var0, ImpactVisuals.Blast var1) {
      int var2 = (int)(var1.power * 4.0F * var1.detail);
      double var3 = (double)var1.power * 0.35 * (double)var1.age;

      for (int var5 = 0; var5 < var2; var5++) {
         double var6 = var0.random.nextDouble() * Math.PI * 2.0;
         double var8 = var0.random.nextDouble() * Math.PI - (Math.PI / 2);
         double var10 = var1.at.x + Math.cos(var6) * Math.cos(var8) * var3;
         double var12 = var1.at.y + 0.5 + Math.sin(var8) * var3 * 0.7;
         double var14 = var1.at.z + Math.sin(var6) * Math.cos(var8) * var3;
         var0.addParticle(var1.age < 3 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, var10, var12, var14, 0.0, 0.02, 0.0);
      }
   }

   private static void groundWave(ClientLevel var0, ImpactVisuals.Blast var1) {
      double var2 = 2.4 * (double)var1.age * Math.min(1.0, (double)var1.power / 4.0 + 0.4);
      int var4 = (int)Mth.clamp(var2 * 3.0 * (double)var1.detail, 6.0, 90.0);
      double var5 = 1.0 - (double)var1.age / 18.0;

      for (int var7 = 0; var7 < var4; var7++) {
         double var8 = (Math.PI * 2) * (double)var7 / (double)var4 + var0.random.nextDouble() * 0.1;
         double var10 = var1.at.x + Math.cos(var8) * var2;
         double var12 = var1.at.z + Math.sin(var8) * var2;
         double var14 = var1.at.y + 0.1;
         var0.addParticle(ParticleTypes.DUST_PLUME, var10, var14, var12, Math.cos(var8) * 0.12, 0.04 * var5, Math.sin(var8) * 0.12);
         if (var7 % 3 == 0) {
            var0.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, var10, var14, var12, Math.cos(var8) * 0.2, 0.02, Math.sin(var8) * 0.2);
         }
      }

      if (var1.age <= 4 && var1.detail > 0.5F) {
         for (int var16 = 0; var16 < 6; var16++) {
            double var17 = (Math.PI * 2) * (double)var16 / 6.0;
            var0.addParticle(
               ParticleTypes.GUST, var1.at.x + Math.cos(var17) * var2 * 0.6, var1.at.y + 0.4, var1.at.z + Math.sin(var17) * var2 * 0.6, 0.0, 0.0, 0.0
            );
         }
      }
   }

   private static void airRing(ClientLevel var0, ImpactVisuals.Blast var1) {
      if (var1.age <= 10 && !(var1.detail < 0.4F)) {
         double var2 = 3.36 * (double)var1.age;
         int var4 = (int)Mth.clamp(var2 * 2.0 * (double)var1.detail, 8.0, 64.0);

         for (int var5 = 0; var5 < var4; var5++) {
            double var6 = (Math.PI * 2) * (double)var5 / (double)var4;
            double var8 = (var0.random.nextDouble() - 0.3) * 0.9;
            var0.addParticle(
               ParticleTypes.CLOUD,
               var1.at.x + Math.cos(var6) * Math.cos(var8) * var2,
               var1.at.y + 0.8 + Math.sin(var8) * var2 * 0.5,
               var1.at.z + Math.sin(var6) * Math.cos(var8) * var2,
               0.0,
               0.01,
               0.0
            );
         }
      }
   }

   private static void smokeColumn(ClientLevel var0, ImpactVisuals.Blast var1) {
      int var2 = Math.max(2, (int)(var1.power * 2.4F * var1.detail));
      double var3 = (double)var1.age * 0.07;
      double var5 = (double)var1.power * (0.3 + (double)var1.age * 0.008);

      for (int var7 = 0; var7 < var2; var7++) {
         double var8 = var0.random.nextDouble() * Math.PI * 2.0;
         double var10 = var0.random.nextDouble() * var5;
         double var12 = var1.at.x + Math.cos(var8) * var10;
         double var14 = var1.at.z + Math.sin(var8) * var10;
         double var16 = var1.at.y + 0.6 + var3 * var0.random.nextDouble();
         var0.addParticle(
            ParticleTypes.LARGE_SMOKE, var12, var16, var14, Math.cos(var8) * 0.015, 0.06 + var0.random.nextDouble() * 0.05, Math.sin(var8) * 0.015
         );
         if (var7 % 2 == 0) {
            var0.addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, var12, var16, var14, 0.0, 0.02 + var0.random.nextDouble() * 0.03, 0.0);
         }
      }

      if (var1.age < 26) {
         int var18 = Math.max(1, (int)(var1.power * 0.8F * var1.detail));

         for (int var19 = 0; var19 < var18; var19++) {
            double var9 = var0.random.nextDouble() * Math.PI * 2.0;
            double var11 = var0.random.nextDouble() * var5 * 0.6;
            var0.addParticle(
               ParticleTypes.FLAME,
               var1.at.x + Math.cos(var9) * var11,
               var1.at.y + 0.4 + var0.random.nextDouble() * var3 * 0.5,
               var1.at.z + Math.sin(var9) * var11,
               0.0,
               0.05 + var0.random.nextDouble() * 0.06,
               0.0
            );
         }
      }

      if (var1.incendiary && var1.age % 3 == 0) {
         var0.addParticle(
            ParticleTypes.ASH,
            var1.at.x + (var0.random.nextDouble() - 0.5) * var5 * 2.0,
            var1.at.y + 1.0 + var3,
            var1.at.z + (var0.random.nextDouble() - 0.5) * var5 * 2.0,
            0.0,
            0.0,
            0.0
         );
      }
   }

   private static void tickSounds(ClientLevel var0) {
      if (!PENDING.isEmpty()) {
         ArrayList<ImpactVisuals.DelayedSound> var1 = new ArrayList<>();
         PENDING.removeIf(var1x -> {
            if (var1x.delay() <= 0) {
               var1.add(var1x);
               return true;
            } else {
               return false;
            }
         });

         for (ImpactVisuals.DelayedSound var3 : var1) {
            var0.playLocalSound(var3.at().x, var3.at().y, var3.at().z, var3.sound(), SoundSource.BLOCKS, var3.volume(), var3.pitch(), false);
         }

         PENDING.replaceAll(var0x -> new ImpactVisuals.DelayedSound(var0x.at(), var0x.sound(), var0x.volume(), var0x.pitch(), var0x.delay() - 1));
      }
   }

   public static void clear() {
      PENDING.clear();
      BLASTS.clear();
   }

   private ImpactVisuals() {
   }

   private static final class Blast {
      private final Vec3 at;
      private final float power;
      private final boolean incendiary;
      private final boolean wreck;
      private final float detail;
      private int age;

      private Blast(Vec3 var1, float var2, boolean var3, boolean var4, float var5) {
         this.at = var1;
         this.power = var2;
         this.incendiary = var3;
         this.wreck = var4;
         this.detail = var5;
      }
   }

   private static record DelayedSound(Vec3 at, SoundEvent sound, float volume, float pitch, int delay) {
   }
}
