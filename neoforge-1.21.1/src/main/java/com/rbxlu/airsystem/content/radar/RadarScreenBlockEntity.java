/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.radar;

import com.rbxlu.airsystem.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RadarScreenBlockEntity extends BlockEntity {
   private final List<BlockPos> stations = new ArrayList<>();

   public RadarScreenBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.RADAR_SCREEN.get(), var1, var2);
   }

   public List<BlockPos> stations() {
      return this.stations;
   }

   public boolean toggleStation(BlockPos var1) {
      if (this.stations.remove(var1)) {
         this.setChanged();
         return false;
      } else {
         this.stations.add(var1);
         this.setChanged();
         return true;
      }
   }

   public List<RadarContact> contacts() {
      if (this.level == null) {
         return List.of();
      } else {
         this.stations.removeIf(var1x -> !(this.level.getBlockEntity(var1x) instanceof RadarBlockEntity));
         LinkedHashMap var1 = new LinkedHashMap();

         for (BlockPos var3 : this.stations) {
            BlockEntity var5 = this.level.getBlockEntity(var3);
            if (var5 instanceof RadarBlockEntity) {
               RadarBlockEntity var4 = (RadarBlockEntity)var5;

               for (RadarContact var6 : var4.contacts()) {
                  var1.putIfAbsent(var6.netId(), var6);
               }
            }
         }

         return List.copyOf(var1.values());
      }
   }

   public BlockPos origin() {
      return this.stations.isEmpty() ? this.worldPosition : this.stations.get(0);
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      this.stations.clear();
      ListTag var3 = var1.getList("Stations", 10);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         this.stations.add(NbtUtils.readBlockPos(var3.getCompound(var4), "pos").orElse(BlockPos.ZERO));
      }
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      ListTag var3 = new ListTag();

      for (BlockPos var5 : this.stations) {
         CompoundTag var6 = new CompoundTag();
         var6.put("pos", NbtUtils.writeBlockPos(var5));
         var3.add(var6);
      }

      var1.put("Stations", var3);
   }
}
