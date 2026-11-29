/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.alarm;

import com.rbxlu.airsystem.registry.ModBlockEntities;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AlarmButtonBlockEntity extends BlockEntity {
   private static final int AUTO_LINK_RADIUS = 64;
   private final List<BlockPos> linkedSirens = new ArrayList<>();
   private boolean triggered;

   public AlarmButtonBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.ALARM_BUTTON.get(), var1, var2);
   }

   public List<BlockPos> getLinkedSirens() {
      return this.linkedSirens;
   }

   public boolean isTriggered() {
      return this.triggered;
   }

   public boolean toggleLink(BlockPos var1) {
      boolean var2;
      if (this.linkedSirens.contains(var1)) {
         this.linkedSirens.remove(var1);
         var2 = false;
      } else {
         this.linkedSirens.add(var1);
         var2 = true;
      }

      this.setChanged();
      return var2;
   }

   public void press(@Nullable Player var1) {
      if (this.level != null && !this.level.isClientSide) {
         List<AirRaidSirenBlockEntity> var2 = this.resolveSirens();
         boolean var3 = false;

         for (AirRaidSirenBlockEntity var5 : var2) {
            if (var5.isActive() && !var5.isAllClear()) {
               var3 = true;
               break;
            }
         }

         this.triggered = !var3;
         this.level.playSound(null, this.worldPosition, (SoundEvent)ModSounds.ALARM_BUTTON_CLICK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         if (var2.isEmpty()) {
            this.triggered = false;
            if (var1 != null) {
               var1.displayClientMessage(Component.translatable("message.airwar.alarm.no_sirens").withStyle(ChatFormatting.RED), true);
            }
         } else {
            for (AirRaidSirenBlockEntity var8 : var2) {
               var8.sound(this.triggered, null);
            }

            BlockState var7 = this.getBlockState();
            if (var7.hasProperty(AlarmButtonBlock.TRIGGERED)) {
               this.level.setBlock(this.worldPosition, (BlockState)var7.setValue(AlarmButtonBlock.TRIGGERED, this.triggered), 3);
            }

            if (var1 != null) {
               var1.displayClientMessage(
                  Component.translatable(this.triggered ? "message.airwar.alarm.raised" : "message.airwar.alarm.cleared", new Object[]{var2.size()})
                     .withStyle(this.triggered ? ChatFormatting.RED : ChatFormatting.GREEN),
                  true
               );
            }

            this.setChanged();
         }
      }
   }

   private List<AirRaidSirenBlockEntity> resolveSirens() {
      ArrayList var1 = new ArrayList();
      if (this.level == null) {
         return var1;
      } else if (!this.linkedSirens.isEmpty()) {
         this.linkedSirens.removeIf(var1x -> !(this.level.getBlockEntity(var1x) instanceof AirRaidSirenBlockEntity));

         for (BlockPos var3 : this.linkedSirens) {
            if (this.level.getBlockEntity(var3) instanceof AirRaidSirenBlockEntity var9) {
               var1.add(var9);
            }
         }

         return var1;
      } else {
         double var2 = 4096.0;

         for (BlockPos var5 : AirRaidSirenBlockEntity.registered(this.level)) {
            if (!(var5.distSqr(this.worldPosition) > var2) && this.level.getBlockEntity(var5) instanceof AirRaidSirenBlockEntity var6) {
               var1.add(var6);
            }
         }

         return var1;
      }
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      this.linkedSirens.clear();
      ListTag var3 = var1.getList("Sirens", 10);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         this.linkedSirens.add(NbtUtils.readBlockPos(var3.getCompound(var4), "pos").orElse(BlockPos.ZERO));
      }

      this.triggered = var1.getBoolean("Triggered");
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      ListTag var3 = new ListTag();

      for (BlockPos var5 : this.linkedSirens) {
         CompoundTag var6 = new CompoundTag();
         var6.put("pos", NbtUtils.writeBlockPos(var5));
         var3.add(var6);
      }

      var1.put("Sirens", var3);
      var1.putBoolean("Triggered", this.triggered);
   }
}
