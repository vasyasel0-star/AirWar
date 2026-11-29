/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.level.ItemLike
 */
package com.stxmods.airwar.registry;

import com.rbxlu.airsystem.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class SectionMark {
    public static final String KEY = "airwar_sec";

    public static ItemStack make(String string, String string2, int n) {
        ItemStack itemStack = new ItemStack((ItemLike)ModItems.DRONE_FRAME.get());
        CompoundTag compoundTag = itemStack.getOrCreateTagElement(KEY);
        compoundTag.putString(KEY, string);
        compoundTag.putString("t", string2);
        compoundTag.putString("i", String.valueOf(n));
        return itemStack;
    }

    private static CompoundTag tag(ItemStack itemStack) {
        try {
            if (itemStack == null || !itemStack.hasTag()) {
                return null;
            }
            CompoundTag compoundTag = itemStack.getTagElement(KEY);
            return compoundTag != null && compoundTag.contains(KEY) ? compoundTag : null;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    public static String kind(ItemStack itemStack) {
        CompoundTag compoundTag = SectionMark.tag(itemStack);
        return compoundTag == null ? null : compoundTag.getString(KEY);
    }

    public static String title(ItemStack itemStack) {
        CompoundTag compoundTag = SectionMark.tag(itemStack);
        return compoundTag == null ? "" : compoundTag.getString("t");
    }

    public static String idx(ItemStack itemStack) {
        CompoundTag compoundTag = SectionMark.tag(itemStack);
        return compoundTag == null ? "" : compoundTag.getString("i");
    }

    private SectionMark() {
    }
}

