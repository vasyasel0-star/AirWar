/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stxmods.airwar.content.drone.DroneFit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public final class ModDataComponents {
    private static final String ROOT = "AirWarData";

    public static final class DataComponentType<T> {
        final String key;
        final Function<CompoundTag, T> reader;
        final BiConsumer<CompoundTag, T> writer;

        DataComponentType(String key, Function<CompoundTag, T> reader, BiConsumer<CompoundTag, T> writer) {
            this.key = key;
            this.reader = reader;
            this.writer = writer;
        }

        public DataComponentType<T> get() {
            return this;
        }
    }

    public static final DataComponentType<BlockPos> LINKED_DRONE = posType("linked_drone");
    public static final DataComponentType<UUID> LINKED_FLIGHT = uuidType("linked_flight");
    public static final DataComponentType<UUID> LINK_ENTITY = uuidType("link_entity");
    public static final DataComponentType<TargetPoint> TARGET_POINT = targetType("target_point");
    public static final DataComponentType<TargetPoint> MAP_MARK = targetType("map_mark");
    public static final DataComponentType<List<TargetPoint>> TARGET_HISTORY = new DataComponentType<>(
            "target_history",
            tag -> {
                ListTag list = tag.getList("target_history", Tag.TAG_COMPOUND);
                List<TargetPoint> out = new ArrayList<>(list.size());
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag t = list.getCompound(i);
                    out.add(new TargetPoint(t.getInt("x"), t.getInt("y"), t.getInt("z"), t.getString("label")));
                }
                return out;
            },
            (tag, val) -> {
                ListTag list = new ListTag();
                for (TargetPoint p : val) {
                    CompoundTag t = new CompoundTag();
                    t.putInt("x", p.x());
                    t.putInt("y", p.y());
                    t.putInt("z", p.z());
                    t.putString("label", p.label() != null ? p.label() : "");
                    list.add(t);
                }
                tag.put("target_history", list);
            }
    );
    public static final DataComponentType<BlockPos> LINK_SOURCE = posType("link_source");
    public static final DataComponentType<Boolean> REQUIRE_TARGET = new DataComponentType<>(
            "require_target",
            tag -> tag.getBoolean("require_target"),
            (tag, val) -> tag.putBoolean("require_target", val)
    );
    public static final DataComponentType<Integer> STORED_AMMO = new DataComponentType<>(
            "stored_ammo",
            tag -> tag.getInt("stored_ammo"),
            (tag, val) -> tag.putInt("stored_ammo", val)
    );
    public static final DataComponentType<List<BlockPos>> GROUP_PADS = new DataComponentType<>(
            "group_pads",
            tag -> {
                ListTag list = tag.getList("group_pads", Tag.TAG_COMPOUND);
                List<BlockPos> out = new ArrayList<>(list.size());
                for (int i = 0; i < list.size(); i++) {
                    out.add(NbtUtils.readBlockPos(list.getCompound(i)));
                }
                return out;
            },
            (tag, val) -> {
                ListTag list = new ListTag();
                for (BlockPos p : val) {
                    list.add(NbtUtils.writeBlockPos(p));
                }
                tag.put("group_pads", list);
            }
    );
    public static final DataComponentType<List<UUID>> GROUP_FLIGHTS = new DataComponentType<>(
            "group_flights",
            tag -> {
                ListTag list = tag.getList("group_flights", Tag.TAG_STRING);
                List<UUID> out = new ArrayList<>(list.size());
                for (int i = 0; i < list.size(); i++) {
                    out.add(UUID.fromString(list.getString(i)));
                }
                return out;
            },
            (tag, val) -> {
                ListTag list = new ListTag();
                for (UUID u : val) {
                    list.add(StringTag.valueOf(u.toString()));
                }
                tag.put("group_flights", list);
            }
    );
    public static final DataComponentType<DroneFit> DRONE_FIT = new DataComponentType<>(
            "drone_fit",
            tag -> DroneFit.fromTag(tag.getCompound("drone_fit")),
            (tag, val) -> tag.put("drone_fit", val.toTag())
    );

    private static DataComponentType<BlockPos> posType(String key) {
        return new DataComponentType<>(
                key,
                tag -> NbtUtils.readBlockPos(tag.getCompound(key)),
                (tag, val) -> tag.put(key, NbtUtils.writeBlockPos(val))
        );
    }

    private static DataComponentType<UUID> uuidType(String key) {
        return new DataComponentType<>(
                key,
                tag -> tag.getUUID(key),
                (tag, val) -> tag.putUUID(key, val)
        );
    }

    private static DataComponentType<TargetPoint> targetType(String key) {
        return new DataComponentType<>(
                key,
                tag -> {
                    CompoundTag t = tag.getCompound(key);
                    return new TargetPoint(t.getInt("x"), t.getInt("y"), t.getInt("z"), t.getString("label"));
                },
                (tag, val) -> {
                    CompoundTag t = new CompoundTag();
                    t.putInt("x", val.x());
                    t.putInt("y", val.y());
                    t.putInt("z", val.z());
                    t.putString("label", val.label() != null ? val.label() : "");
                    tag.put(key, t);
                }
        );
    }

    public static <T> boolean has(ItemStack stack, DataComponentType<T> type) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return false;
        }
        CompoundTag root = stack.getTagElement(ROOT);
        return root != null && root.contains(type.key);
    }

    public static <T> T get(ItemStack stack, DataComponentType<T> type) {
        if (!has(stack, type)) {
            return null;
        }
        return type.reader.apply(stack.getTagElement(ROOT));
    }

    public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T defaultVal) {
        T val = get(stack, type);
        return val != null ? val : defaultVal;
    }

    public static <T> void set(ItemStack stack, DataComponentType<T> type, T val) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        if (val == null) {
            remove(stack, type);
            return;
        }
        CompoundTag root = stack.getOrCreateTagElement(ROOT);
        type.writer.accept(root, val);
    }

    public static <T> void remove(ItemStack stack, DataComponentType<T> type) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return;
        }
        CompoundTag root = stack.getTagElement(ROOT);
        if (root != null) {
            root.remove(type.key);
            if (root.isEmpty()) {
                stack.removeTagKey(ROOT);
            }
        }
    }

    public static void addTargetHistory(ItemStack stack, TargetPoint point) {
        if (stack == null || stack.isEmpty() || point == null) {
            return;
        }
        List<TargetPoint> current = getOrDefault(stack, TARGET_HISTORY, List.of());
        List<TargetPoint> next = new ArrayList<>();
        next.add(point);
        for (TargetPoint p : current) {
            if (p.x() == point.x() && p.y() == point.y() && p.z() == point.z()) {
                continue;
            }
            next.add(p);
            if (next.size() >= 8) {
                break;
            }
        }
        set(stack, TARGET_HISTORY, List.copyOf(next));
    }

    private ModDataComponents() {
    }

    public record TargetPoint(int x, int y, int z, String label) {
        public static final Codec<TargetPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("x").forGetter(TargetPoint::x),
                Codec.INT.fieldOf("y").forGetter(TargetPoint::y),
                Codec.INT.fieldOf("z").forGetter(TargetPoint::z),
                Codec.STRING.optionalFieldOf("label", "").forGetter(TargetPoint::label)
        ).apply(instance, TargetPoint::new));

        public BlockPos pos() {
            return new BlockPos(this.x, this.y, this.z);
        }

        @Override
        public String toString() {
            return this.x + " " + this.y + " " + this.z;
        }
    }
}
