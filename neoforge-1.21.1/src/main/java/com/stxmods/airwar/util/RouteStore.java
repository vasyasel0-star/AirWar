/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.util;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Stores multi-waypoint autopilot route and pre-flight configuration on a Remote Control ItemStack.
 * NeoForge 1.21.1 implementation (uses DataComponents.CUSTOM_DATA).
 */
public final class RouteStore {
    private static final String ROOT = "AirWarRoute";

    public static final int MODE_ONCE = 0;
    public static final int MODE_LOOP = 1;
    public static final int MODE_RTL = 2;

    public static final int FS_RTL = 0;
    public static final int FS_LOITER = 1;
    public static final int FS_LAND = 2;

    public static final int MAX_WAYPOINTS = 32;

    private RouteStore() {
    }

    public static final class AutopilotCfg {
        public int cruiseAlt = 90;
        public int speedPct = 100;
        public int orbitRadius = 28;
        public int routeMode = MODE_ONCE;
        public int failsafe = FS_RTL;
        public int rthAlt = 85;
        public int task = 0;
        @Nullable
        public BlockPos home = null;

        public String encode() {
            StringBuilder sb = new StringBuilder();
            sb.append("alt=").append(cruiseAlt);
            sb.append(";spd=").append(speedPct);
            sb.append(";r=").append(orbitRadius);
            sb.append(";mode=").append(routeMode);
            sb.append(";fs=").append(failsafe);
            sb.append(";rth=").append(rthAlt);
            sb.append(";task=").append(task);
            if (home != null) {
                sb.append(";home=").append(home.getX()).append(',').append(home.getY()).append(',').append(home.getZ());
            }
            return sb.toString();
        }

        public static AutopilotCfg decode(String s) {
            AutopilotCfg c = new AutopilotCfg();
            if (s == null || s.isEmpty()) {
                return c;
            }
            for (String part : s.split(";")) {
                int eq = part.indexOf('=');
                if (eq <= 0) continue;
                String k = part.substring(0, eq).trim();
                String v = part.substring(eq + 1).trim();
                try {
                    switch (k) {
                        case "alt" -> c.cruiseAlt = clamp(Integer.parseInt(v), 40, 220);
                        case "spd" -> c.speedPct = clamp(Integer.parseInt(v), 50, 130);
                        case "r" -> c.orbitRadius = clamp(Integer.parseInt(v), 16, 80);
                        case "mode" -> c.routeMode = clamp(Integer.parseInt(v), 0, 2);
                        case "fs" -> c.failsafe = clamp(Integer.parseInt(v), 0, 2);
                        case "task" -> c.task = clamp(Integer.parseInt(v), 0, 1);
                        case "rth" -> c.rthAlt = clamp(Integer.parseInt(v), 40, 220);
                        case "home" -> {
                            String[] xyz = v.split(",");
                            if (xyz.length == 3) {
                                c.home = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                            }
                        }
                        default -> {}
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return c;
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static CompoundTag readRoot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd == null) {
            return null;
        }
        CompoundTag full = cd.copyTag();
        return full.contains(ROOT, Tag.TAG_COMPOUND) ? full.getCompound(ROOT) : null;
    }

    private static void writeRoot(ItemStack stack, java.util.function.Consumer<CompoundTag> mutator) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, full -> {
            CompoundTag root = full.contains(ROOT, Tag.TAG_COMPOUND) ? full.getCompound(ROOT) : new CompoundTag();
            mutator.accept(root);
            full.put(ROOT, root);
        });
    }

    public static String encodeWaypoints(List<BlockPos> pts) {
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(pts.size(), MAX_WAYPOINTS);
        for (int i = 0; i < limit; i++) {
            BlockPos p = pts.get(i);
            if (i > 0) sb.append(';');
            sb.append(p.getX()).append(',').append(p.getY()).append(',').append(p.getZ());
        }
        return sb.toString();
    }

    public static List<BlockPos> decodeWaypoints(String s) {
        List<BlockPos> out = new ArrayList<>();
        if (s == null || s.isBlank()) {
            return out;
        }
        for (String token : s.split(";")) {
            if (token.isBlank()) continue;
            String[] xyz = token.trim().split(",");
            if (xyz.length != 3) continue;
            try {
                out.add(new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2])));
                if (out.size() >= MAX_WAYPOINTS) break;
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    public static List<BlockPos> getWaypoints(ItemStack stack) {
        List<BlockPos> out = new ArrayList<>();
        CompoundTag root = readRoot(stack);
        if (root == null || !root.contains("wps", Tag.TAG_LIST)) {
            return out;
        }
        ListTag list = root.getList("wps", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && i < MAX_WAYPOINTS; i++) {
            CompoundTag t = list.getCompound(i);
            out.add(new BlockPos(t.getInt("x"), t.getInt("y"), t.getInt("z")));
        }
        return out;
    }

    public static void setWaypoints(ItemStack stack, List<BlockPos> pts) {
        writeRoot(stack, root -> {
            ListTag list = new ListTag();
            int limit = Math.min(pts.size(), MAX_WAYPOINTS);
            for (int i = 0; i < limit; i++) {
                BlockPos p = pts.get(i);
                CompoundTag t = new CompoundTag();
                t.putInt("x", p.getX());
                t.putInt("y", p.getY());
                t.putInt("z", p.getZ());
                list.add(t);
            }
            root.put("wps", list);
        });
    }

    public static AutopilotCfg getCfg(ItemStack stack) {
        AutopilotCfg cfg = new AutopilotCfg();
        CompoundTag root = readRoot(stack);
        if (root == null) {
            return cfg;
        }
        if (root.contains("alt")) cfg.cruiseAlt = clamp(root.getInt("alt"), 40, 220);
        if (root.contains("spd")) cfg.speedPct = clamp(root.getInt("spd"), 50, 130);
        if (root.contains("r")) cfg.orbitRadius = clamp(root.getInt("r"), 16, 80);
        if (root.contains("mode")) cfg.routeMode = clamp(root.getInt("mode"), 0, 2);
        if (root.contains("fs")) cfg.failsafe = clamp(root.getInt("fs"), 0, 2);
        if (root.contains("task")) cfg.task = clamp(root.getInt("task"), 0, 1);
        if (root.contains("rth")) cfg.rthAlt = clamp(root.getInt("rth"), 40, 220);
        if (root.contains("hx")) {
            cfg.home = new BlockPos(root.getInt("hx"), root.getInt("hy"), root.getInt("hz"));
        }
        return cfg;
    }

    public static void setCfg(ItemStack stack, AutopilotCfg cfg) {
        if (cfg == null) {
            return;
        }
        writeRoot(stack, root -> {
            root.putInt("alt", clamp(cfg.cruiseAlt, 40, 220));
            root.putInt("spd", clamp(cfg.speedPct, 50, 130));
            root.putInt("r", clamp(cfg.orbitRadius, 16, 80));
            root.putInt("mode", clamp(cfg.routeMode, 0, 2));
            root.putInt("fs", clamp(cfg.failsafe, 0, 2));
            root.putInt("task", clamp(cfg.task, 0, 1));
            root.putInt("rth", clamp(cfg.rthAlt, 40, 220));
            if (cfg.home != null) {
                root.putInt("hx", cfg.home.getX());
                root.putInt("hy", cfg.home.getY());
                root.putInt("hz", cfg.home.getZ());
            } else {
                root.remove("hx");
                root.remove("hy");
                root.remove("hz");
            }
        });
    }
}
