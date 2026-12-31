package com.stxmods.airwar;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Autopilot task. Heights are blocks above the start point, speed is percent of maximum. */
public record Mission(List<BlockPos> points, int altitude, int speed, int radius, int homeAlt,
                      boolean homeOnLost, boolean drop, int end) {
    public static final int MAX_POINTS = 32;
    public static final int ONCE = 0, LOOP = 1, HOLD = 2, HOME = 3;

    public Mission {
        points = List.copyOf(points.size() > MAX_POINTS ? points.subList(0, MAX_POINTS) : points);
        altitude = Mth.clamp(altitude, 10, 200);
        speed = Mth.clamp(speed, 40, 100);
        radius = Mth.clamp(radius, 12, 80);
        homeAlt = Mth.clamp(homeAlt, 10, 200);
        end = Mth.clamp(end, ONCE, HOME);
    }

    public static Mission defaults(List<BlockPos> points) {
        return new Mission(points, 90, 100, 28, 85, true, false, ONCE);
    }

    public void write(FriendlyByteBuf b) {
        b.writeCollection(points, (buf, pos) -> buf.writeBlockPos(pos));
        b.writeVarInt(altitude);
        b.writeVarInt(speed);
        b.writeVarInt(radius);
        b.writeVarInt(homeAlt);
        b.writeBoolean(homeOnLost);
        b.writeBoolean(drop);
        b.writeVarInt(end);
    }

    public static Mission read(FriendlyByteBuf b) {
        return new Mission(b.readList(buf -> buf.readBlockPos()), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readVarInt());
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLongArray("Points", points.stream().mapToLong(BlockPos::asLong).toArray());
        t.putInt("Altitude", altitude);
        t.putInt("Speed", speed);
        t.putInt("Radius", radius);
        t.putInt("HomeAlt", homeAlt);
        t.putBoolean("HomeOnLost", homeOnLost);
        t.putBoolean("Drop", drop);
        t.putInt("End", end);
        return t;
    }

    public static Mission load(CompoundTag t) {
        if (!t.contains("Altitude")) return defaults(new ArrayList<>());
        return new Mission(Arrays.stream(t.getLongArray("Points")).mapToObj(BlockPos::of).toList(),
                t.getInt("Altitude"), t.getInt("Speed"), t.getInt("Radius"), t.getInt("HomeAlt"),
                t.getBoolean("HomeOnLost"), t.getBoolean("Drop"), t.getInt("End"));
    }
}
