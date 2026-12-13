/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stxmods.airwar.content.drone.DroneFit;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
   public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "airwar");
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINKED_DRONE = COMPONENTS.register(
      "linked_drone", () -> DataComponentType.<BlockPos>builder().persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> LINKED_FLIGHT = COMPONENTS.register(
      "linked_flight", () -> DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> LINK_ENTITY = COMPONENTS.register(
      "link_entity", () -> DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ModDataComponents.TargetPoint>> TARGET_POINT = COMPONENTS.register(
      "target_point",
      () -> DataComponentType.<ModDataComponents.TargetPoint>builder().persistent(ModDataComponents.TargetPoint.CODEC).networkSynchronized(ModDataComponents.TargetPoint.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ModDataComponents.TargetPoint>> MAP_MARK = COMPONENTS.register(
      "map_mark",
      () -> DataComponentType.<ModDataComponents.TargetPoint>builder().persistent(ModDataComponents.TargetPoint.CODEC).networkSynchronized(ModDataComponents.TargetPoint.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ModDataComponents.TargetPoint>>> TARGET_HISTORY = COMPONENTS.register(
      "target_history",
      () -> DataComponentType.<List<ModDataComponents.TargetPoint>>builder().persistent(ModDataComponents.TargetPoint.CODEC.listOf()).networkSynchronized(ModDataComponents.TargetPoint.STREAM_CODEC.apply(ByteBufCodecs.list())).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINK_SOURCE = COMPONENTS.register(
      "link_source", () -> DataComponentType.<BlockPos>builder().persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> REQUIRE_TARGET = COMPONENTS.register(
      "require_target", () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_AMMO = COMPONENTS.register(
      "stored_ammo", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<BlockPos>>> GROUP_PADS = COMPONENTS.register(
      "group_pads",
      () -> DataComponentType.<List<BlockPos>>builder().persistent(BlockPos.CODEC.listOf()).networkSynchronized(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list())).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<UUID>>> GROUP_FLIGHTS = COMPONENTS.register(
      "group_flights",
      () -> DataComponentType.<List<UUID>>builder().persistent(UUIDUtil.CODEC.listOf()).networkSynchronized(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list())).build()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<DroneFit>> DRONE_FIT = COMPONENTS.register(
      "drone_fit", () -> DataComponentType.<DroneFit>builder().persistent(DroneFit.CODEC).networkSynchronized(DroneFit.STREAM_CODEC).build()
   );

   public static void register(IEventBus var0) {
      COMPONENTS.register(var0);
   }

   public static void addTargetHistory(net.minecraft.world.item.ItemStack stack, ModDataComponents.TargetPoint point) {
      if (stack == null || stack.isEmpty() || point == null) {
         return;
      }
      List<ModDataComponents.TargetPoint> current = stack.getOrDefault(TARGET_HISTORY.get(), List.of());
      java.util.List<ModDataComponents.TargetPoint> next = new java.util.ArrayList<>();
      next.add(point);
      for (ModDataComponents.TargetPoint p : current) {
         if (p.x() == point.x() && p.y() == point.y() && p.z() == point.z()) {
            continue;
         }
         next.add(p);
         if (next.size() >= 8) {
            break;
         }
      }
      stack.set(TARGET_HISTORY.get(), List.copyOf(next));
   }

   private ModDataComponents() {
   }

   public static record TargetPoint(int x, int y, int z, String label) {
      public static final Codec<ModDataComponents.TargetPoint> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
                  Codec.INT.fieldOf("x").forGetter(ModDataComponents.TargetPoint::x),
                  Codec.INT.fieldOf("y").forGetter(ModDataComponents.TargetPoint::y),
                  Codec.INT.fieldOf("z").forGetter(ModDataComponents.TargetPoint::z),
                  Codec.STRING.optionalFieldOf("label", "").forGetter(ModDataComponents.TargetPoint::label)
               )
               .apply(var0, ModDataComponents.TargetPoint::new)
      );
      public static final StreamCodec<ByteBuf, ModDataComponents.TargetPoint> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT,
         ModDataComponents.TargetPoint::x,
         ByteBufCodecs.VAR_INT,
         ModDataComponents.TargetPoint::y,
         ByteBufCodecs.VAR_INT,
         ModDataComponents.TargetPoint::z,
         ByteBufCodecs.STRING_UTF8,
         ModDataComponents.TargetPoint::label,
         ModDataComponents.TargetPoint::new
      );

      public BlockPos pos() {
         return new BlockPos(this.x, this.y, this.z);
      }

      @Override
      public String toString() {
         return this.x + " " + this.y + " " + this.z;
      }
   }
}
