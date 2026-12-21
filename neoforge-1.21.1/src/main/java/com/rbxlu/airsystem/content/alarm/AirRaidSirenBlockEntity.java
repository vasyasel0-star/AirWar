/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.alarm;

import com.rbxlu.airsystem.network.payload.AlarmPayload;
import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.util.AlarmHide;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

public class AirRaidSirenBlockEntity extends BlockEntity {
   private static final int ALERT_PERIOD = 200;
   private static final int ALL_CLEAR_PERIOD = 140;
   private static final int ALL_CLEAR_DURATION = 420;
   private static final Map<ResourceKey<Level>, Set<BlockPos>> REGISTRY = new HashMap<>();
   private boolean active;
   private boolean allClear;
   private int timer;
   private int remaining;
   public boolean virtualFlag;

   public AirRaidSirenBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.AIR_RAID_SIREN.get(), var1, var2);
   }

   public static Set<BlockPos> registered(Level var0) {
      return REGISTRY.getOrDefault(var0.dimension(), Set.of());
   }

   public void onLoad() {
      super.onLoad();
      if (this.level != null && !this.level.isClientSide) {
         REGISTRY.computeIfAbsent(this.level.dimension(), var0 -> new HashSet<>()).add(this.worldPosition.immutable());
      }
   }

   public void setRemoved() {
      if (this.level != null && !this.level.isClientSide) {
         Set var1 = REGISTRY.get(this.level.dimension());
         if (var1 != null) {
            var1.remove(this.worldPosition);
         }
      }

      super.setRemoved();
   }

   public boolean isActive() {
      return this.active;
   }

   public boolean isAllClear() {
      return this.allClear;
   }

   public void toggle(@Nullable Player var1) {
      if (this.active) {
         this.sound(false, var1);
      } else {
         this.sound(true, var1);
      }
   }

   public void sound(boolean var1, @Nullable Player var2) {
      if (this.level != null && !this.level.isClientSide) {
         this.active = true;
         this.allClear = !var1;
         this.timer = 0;
         this.remaining = var1 ? wholeSignals(AirSystemConfig.alertDurationTicks(), 200) : 420;
         this.updateBlockState(true);
         this.broadcast(var1);
         this.playSignal();
         if (var2 != null) {
            var2.displayClientMessage(Component.translatable(var1 ? "message.airwar.alarm.on" : "message.airwar.alarm.off"), true);
         }

         this.setChanged();
      }
   }

   public void silence() {
      this.stop(true);
   }

   private void stop(boolean var1) {
      if (this.level != null && !this.level.isClientSide && this.active) {
         this.active = false;
         this.allClear = false;
         this.timer = 0;
         this.remaining = 0;
         this.updateBlockState(false);
         if (var1) {
            this.send(2);
         }

         this.setChanged();
      }
   }

   private static int wholeSignals(int var0, int var1) {
      return var0 <= 0 ? 0 : Math.max(1, Math.round((float)var0 / (float)var1)) * var1;
   }

   public void serverTick() {
      if (this.active && this.level != null) {
         if (this.remaining > 0 && --this.remaining == 0) {
            this.stop(false);
         } else {
            this.timer++;
            if (!this.allClear && this.timer == 100) {
                AlarmHide.apply(this.level, this.worldPosition, false); // держим жителей в домах всю тревогу
            }
            int var1 = this.allClear ? 140 : 200;
            if (this.timer >= var1) {
               this.timer = 0;
               this.playSignal();
               this.broadcast(!this.allClear);
            }
         }
      }
   }

   private void playSignal() {
      AlarmHide.apply(this.level, this.worldPosition, this.allClear);
      if (this.level != null) {
         SoundEvent var1 = this.allClear ? (SoundEvent)ModSounds.SIREN_ALL_CLEAR.get() : (SoundEvent)ModSounds.SIREN_ALERT.get();
         float var2 = (float)AirSystemConfig.sirenRadius() / 16.0F;
         this.level
            .playSound(
               null,
               (double)this.worldPosition.getX() + 0.5,
               (double)this.worldPosition.getY() + 0.5,
               (double)this.worldPosition.getZ() + 0.5,
               var1,
               SoundSource.BLOCKS,
               var2,
               1.0F
            );
      }
   }

   private void broadcast(boolean var1) {
      this.send(var1 ? 0 : 1);
   }

   private void send(int var1) {
      if (this.level instanceof ServerLevel var2) {
         AlarmPayload var8 = new AlarmPayload(var1, this.worldPosition);
         double var4 = (double)AirSystemConfig.sirenRadius() * (double)AirSystemConfig.sirenRadius();

         for (ServerPlayer var7 : var2.players()) {
            if (var7.blockPosition().distSqr(this.worldPosition) <= var4) {
               PacketDistributor.sendToPlayer(var7, var8, new CustomPacketPayload[0]);
            }
         }
      }
   }

   private void updateBlockState(boolean var1) {
      if (!this.virtualFlag) {
         if (this.level != null) {
            BlockState var2 = this.getBlockState();
            if (var2.hasProperty(AirRaidSirenBlock.ACTIVE) && (Boolean)var2.getValue(AirRaidSirenBlock.ACTIVE) != var1) {
               this.level.setBlock(this.worldPosition, (BlockState)var2.setValue(AirRaidSirenBlock.ACTIVE, var1), 3);
            }
         }
      }
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      this.active = var1.getBoolean("Active");
      this.allClear = var1.getBoolean("AllClear");
      this.timer = var1.getInt("Timer");
      this.remaining = var1.contains("Remaining") ? var1.getInt("Remaining") : AirSystemConfig.alertDurationTicks();
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      var1.putBoolean("Active", this.active);
      var1.putBoolean("AllClear", this.allClear);
      var1.putInt("Timer", this.timer);
      var1.putInt("Remaining", this.remaining);
   }

   public CompoundTag getUpdateTag(Provider var1) {
      CompoundTag var2 = super.getUpdateTag(var1);
      this.saveAdditional(var2, var1);
      return var2;
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
