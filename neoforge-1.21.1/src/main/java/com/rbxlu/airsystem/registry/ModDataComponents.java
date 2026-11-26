/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.UUIDUtil
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.resources.ResourceKey
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rbxlu.airsystem.content.drone.DroneFit;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create((ResourceKey)Registries.DATA_COMPONENT_TYPE, (String)"airwar");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINKED_DRONE = COMPONENTS.register("linked_drone", () -> DataComponentType.builder().persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> LINKED_FLIGHT = COMPONENTS.register("linked_flight", () -> DataComponentType.builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> LINK_ENTITY = COMPONENTS.register("link_entity", () -> DataComponentType.builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TargetPoint>> TARGET_POINT = COMPONENTS.register("target_point", () -> DataComponentType.builder().persistent(TargetPoint.CODEC).networkSynchronized(TargetPoint.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TargetPoint>> MAP_MARK = COMPONENTS.register("map_mark", () -> DataComponentType.builder().persistent(TargetPoint.CODEC).networkSynchronized(TargetPoint.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINK_SOURCE = COMPONENTS.register("link_source", () -> DataComponentType.builder().persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> REQUIRE_TARGET = COMPONENTS.register("require_target", () -> DataComponentType.builder().persistent((Codec)Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_AMMO = COMPONENTS.register("stored_ammo", () -> DataComponentType.builder().persistent((Codec)Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<BlockPos>>> GROUP_PADS = COMPONENTS.register("group_pads", () -> DataComponentType.builder().persistent(BlockPos.CODEC.listOf()).networkSynchronized(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list())).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<UUID>>> GROUP_FLIGHTS = COMPONENTS.register("group_flights", () -> DataComponentType.builder().persistent(UUIDUtil.CODEC.listOf()).networkSynchronized(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list())).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DroneFit>> DRONE_FIT = COMPONENTS.register("drone_fit", () -> DataComponentType.builder().persistent(DroneFit.CODEC).networkSynchronized(DroneFit.STREAM_CODEC).build());

    public static void register(IEventBus iEventBus) {
        COMPONENTS.register(iEventBus);
    }

    private ModDataComponents() {
    }

    public record TargetPoint(int x, int y, int z, String label) {
        public static final Codec<TargetPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group((App)Codec.INT.fieldOf("x").forGetter(TargetPoint::x), (App)Codec.INT.fieldOf("y").forGetter(TargetPoint::y), (App)Codec.INT.fieldOf("z").forGetter(TargetPoint::z), (App)Codec.STRING.optionalFieldOf("label", (Object)"").forGetter(TargetPoint::label)).apply((Applicative)instance, TargetPoint::new));
        public static final StreamCodec<ByteBuf, TargetPoint> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.VAR_INT, TargetPoint::x, (StreamCodec)ByteBufCodecs.VAR_INT, TargetPoint::y, (StreamCodec)ByteBufCodecs.VAR_INT, TargetPoint::z, (StreamCodec)ByteBufCodecs.STRING_UTF8, TargetPoint::label, TargetPoint::new);

        public BlockPos pos() {
            return new BlockPos(this.x, this.y, this.z);
        }

        @Override
        public String toString() {
            return this.x + " " + this.y + " " + this.z;
        }
    }
}

