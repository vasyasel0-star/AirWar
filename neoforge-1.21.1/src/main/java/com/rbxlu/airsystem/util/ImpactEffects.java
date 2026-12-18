/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.util;

import com.stxmods.airwar.util.SbwCompat;

import com.rbxlu.airsystem.network.payload.ImpactPayload;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.registry.ModTags;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ImpactEffects {
   private static final List<ImpactEffects.Shockwave> ACTIVE_WAVES = new ArrayList<>();
   private static final List<ImpactEffects.Flare> FLARES = new ArrayList<>();

   public static void detonateWarhead(ServerLevel var0, Vec3 var1, float var2, boolean var3, int var4, @Nullable Entity var5) {
      SbwCompat.damageVehicles(var0, var1, var2, var5);
      var0.explode(
         var5,
         var0.damageSources().explosion(var5, null),
         null,
         var1.x,
         var1.y,
         var1.z,
         var2 * AirSystemConfig.blastPower(),
         var3,
         ExplosionInteraction.TNT,
         false,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         ModSounds.SILENCE
      );
      throwEntities(var0, var1, var2);
      if (AirSystemConfig.startFires()) {
         igniteArea(var0, var1, var3 ? Math.max(3, (int)(var2 * 1.6F)) : 2);
      }

      flare(var0, var1, 15, 6);
      if (var4 > 0 && AirSystemConfig.breakWindows()) {
         queueShockwave(var0, var1, var4);
      }

      broadcastImpact(var0, var1, var2, var3, false);
   }

   public static void crashWreck(ServerLevel var0, Vec3 var1, @Nullable Entity var2) {
      var0.explode(
         var2,
         var0.damageSources().explosion(var2, null),
         null,
         var1.x,
         var1.y,
         var1.z,
         1.6F,
         false,
         ExplosionInteraction.TNT,
         false,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         ModSounds.SILENCE
      );
      queueShockwave(var0, var1, 6);
      if (AirSystemConfig.startFires() && var0.random.nextBoolean()) {
         igniteArea(var0, var1, 2);
      }

      flare(var0, var1, 11, 4);
      broadcastImpact(var0, var1, 1.6F, false, true);
   }

   private static void throwEntities(ServerLevel var0, Vec3 var1, float var2) {
      double var3 = (double)var2 * 3.0;
      AABB var5 = new AABB(var1.x - var3, var1.y - var3, var1.z - var3, var1.x + var3, var1.y + var3, var1.z + var3);

      for (Entity var7 : var0.getEntities((Entity)null, var5, Entity::isPushable)) {
         Vec3 var8 = var7.position().add(0.0, (double)var7.getBbHeight() * 0.5, 0.0).subtract(var1);
         double var9 = var8.length();
         if (!(var9 > var3) && !(var9 < 1.0E-4)) {
            double var11 = 1.0 - var9 / var3;
            Vec3 var13 = var8.scale(1.0 / var9).scale(var11 * var11 * (double)var2 * 0.55);
            var7.setDeltaMovement(var7.getDeltaMovement().add(var13.x, var13.y + var11 * 0.35, var13.z));
            var7.hurtMarked = true;
         }
      }
   }

   private static void igniteArea(ServerLevel var0, Vec3 var1, int var2) {
      BlockPos var3 = BlockPos.containing(var1);
      int var4 = var2 * var2;

      for (int var5 = 0; var5 < var4; var5++) {
         BlockPos var6 = var3.offset(var0.random.nextInt(var2 * 2 + 1) - var2, var0.random.nextInt(5) - 2, var0.random.nextInt(var2 * 2 + 1) - var2);
         if (!(var6.distSqr(var3) > (double)var2 * (double)var2)
            && var0.getBlockState(var6).isAir()
            && var0.getBlockState(var6.below()).isSolidRender(var0, var6.below())) {
            var0.setBlockAndUpdate(var6, Blocks.FIRE.defaultBlockState());
         }
      }
   }

   private static void flare(ServerLevel var0, Vec3 var1, int var2, int var3) {
      BlockPos var4 = BlockPos.containing(var1);

      for (int var5 = 0; var5 < 3; var5++) {
         BlockPos var6 = var4.above(var5);
         if (var0.isLoaded(var6) && var0.getBlockState(var6).isAir()) {
            var0.setBlock(var6, (BlockState)Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, var2), 2);
            FLARES.add(new ImpactEffects.Flare(var0, var6, var0.getGameTime() + (long)var3));
            return;
         }
      }
   }

   /** Rocket start from a launcher: tells nearby clients to draw the smoke plume and lights the pad. */
   public static void launchFx(ServerLevel var0, com.rbxlu.airsystem.content.drone.DroneFlight var1, BlockPos var2) {
      if (var1 == null || !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(var0, var2)) {
         return;
      }
      com.rbxlu.airsystem.content.drone.DroneKind var3 = var1.kind();
      if (var3.getLaunch() == com.rbxlu.airsystem.content.drone.DroneKind.Launch.VERTICAL) {
         return;
      }
      Vec3 var4 = new Vec3((double)var2.getX() + 0.5, (double)var2.getY() + 0.05, (double)var2.getZ() + 0.5);
      PacketDistributor.sendToPlayersNear(var0, null, var4.x, var4.y, var4.z, 1200.0, new com.rbxlu.airsystem.network.payload.LaunchFxPayload(var1.netId(), var4.x, var4.y, var4.z, var1.yaw(), var3.getLength()));
      flare(var0, var4.add(0.0, 0.5, 0.0), 15, 45);
   }

   private static void putOut(ImpactEffects.Flare var0) {
      if (var0.level().isLoaded(var0.pos()) && var0.level().getBlockState(var0.pos()).is(Blocks.LIGHT)) {
         var0.level().setBlock(var0.pos(), Blocks.AIR.defaultBlockState(), 2);
      }
   }

   private static void queueShockwave(ServerLevel var0, Vec3 var1, int var2) {
      BlockPos var3 = BlockPos.containing(var1);
      int var4 = Math.min(var2, 16);
      ArrayList<BlockPos> var5 = new ArrayList<>();
      BlockPos.betweenClosedStream(var3.offset(-var2, -var4, -var2), var3.offset(var2, var4, var2)).forEach(var4x -> {
         if (!(var4x.distToCenterSqr(var1) > (double)var2 * (double)var2)) {
            if (isFragile(var0.getBlockState(var4x))) {
               var5.add(var4x.immutable());
            }
         }
      });
      if (!var5.isEmpty()) {
         var5.sort(Comparator.comparingDouble(var1x -> var1x.distToCenterSqr(var1)));
         ACTIVE_WAVES.add(new ImpactEffects.Shockwave(var0, var1, var2, var5));
      }
   }

   public static boolean isFragile(BlockState var0) {
      if (var0.isAir()) {
         return false;
      } else {
         return var0.is(ModTags.Blocks.SHOCKWAVE_FRAGILE)
            ? true
            : var0.getBlock() instanceof TransparentBlock
               || var0.getBlock() instanceof StainedGlassPaneBlock
               || var0.is(Blocks.GLASS_PANE)
               || var0.is(Blocks.TINTED_GLASS);
      }
   }

   private static void broadcastImpact(ServerLevel var0, Vec3 var1, float var2, boolean var3, boolean var4) {
      ImpactPayload var5 = new ImpactPayload(var1.x, var1.y, var1.z, var2, var3, var4);
      double var6 = AirSystemConfig.distantSoundRadius() * AirSystemConfig.distantSoundRadius();

      for (ServerPlayer var9 : var0.players()) {
         if (var9.position().distanceToSqr(var1) <= var6) {
            PacketDistributor.sendToPlayer(var9, var5, new CustomPacketPayload[0]);
         }
      }
   }

   public static void hitSparks(ServerLevel var0, Vec3 var1) {
      var0.sendParticles(ParticleTypes.CRIT, var1.x, var1.y, var1.z, 8, 0.15, 0.15, 0.15, 0.05);
      var0.sendParticles(ParticleTypes.SMOKE, var1.x, var1.y, var1.z, 4, 0.1, 0.1, 0.1, 0.01);
   }

   public static void tick() {
      FLARES.removeIf(var0x -> {
         if (var0x.level().getGameTime() < var0x.until()) {
            return false;
         } else {
            putOut(var0x);
            return true;
         }
      });
      Iterator var0 = ACTIVE_WAVES.iterator();

      while (var0.hasNext()) {
         if (((ImpactEffects.Shockwave)var0.next()).tick()) {
            var0.remove();
         }
      }
   }

   public static void clear() {
      FLARES.forEach(ImpactEffects::putOut);
      FLARES.clear();
      ACTIVE_WAVES.clear();
   }

   private ImpactEffects() {
   }

   private static record Flare(ServerLevel level, BlockPos pos, long until) {
   }

   private static final class Shockwave {
      private final ServerLevel level;
      private final Vec3 origin;
      private final int maxRadius;
      private final List<BlockPos> fragile;
      private int tick;
      private int cursor;
      private int soundCooldown;

      private Shockwave(ServerLevel var1, Vec3 var2, int var3, List<BlockPos> var4) {
         this.level = var1;
         this.origin = var2;
         this.maxRadius = var3;
         this.fragile = var4;
      }

      private boolean tick() {
         this.tick++;
         double var1 = (double)this.maxRadius * ((double)this.tick / (double)AirSystemConfig.shockwaveTicks());
         boolean var3 = false;

         while (this.cursor < this.fragile.size()) {
            BlockPos var4 = this.fragile.get(this.cursor);
            if (var4.distToCenterSqr(this.origin) > var1 * var1) {
               break;
            }

            this.cursor++;
            BlockState var5 = this.level.getBlockState(var4);
            if (ImpactEffects.isFragile(var5)) {
               double var6 = Math.sqrt(var4.distToCenterSqr(this.origin));
               double var8 = 1.0 - var6 / ((double)this.maxRadius + 1.0) * 0.85;
               if (!(this.level.random.nextDouble() > var8)) {
                  this.level.destroyBlock(var4, false);
                  this.level
                     .sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, var5),
                        (double)var4.getX() + 0.5,
                        (double)var4.getY() + 0.5,
                        (double)var4.getZ() + 0.5,
                        6,
                        0.25,
                        0.25,
                        0.25,
                        0.05
                     );
                  var3 = true;
               }
            }
         }

         if (var3 && --this.soundCooldown <= 0) {
            this.soundCooldown = 3;
            double var10 = Math.max(4.0, var1);
            Vec3 var11 = this.origin.add((this.level.random.nextDouble() - 0.5) * var10, 0.0, (this.level.random.nextDouble() - 0.5) * var10);
            this.level
               .playSound(
                  null,
                  var11.x,
                  var11.y,
                  var11.z,
                  (SoundEvent)ModSounds.WINDOW_SHATTER.get(),
                  SoundSource.BLOCKS,
                  1.1F,
                  0.9F + this.level.random.nextFloat() * 0.3F
               );
         }

         return this.cursor >= this.fragile.size() || this.tick > AirSystemConfig.shockwaveTicks() + 4;
      }
   }
}
