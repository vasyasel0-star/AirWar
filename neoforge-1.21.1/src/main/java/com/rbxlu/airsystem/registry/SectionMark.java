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
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;

public final class SectionMark {
    public static final String KEY = "airwar_sec";

    public static ItemStack make(String string, String string2, int n) {
        ItemStack itemStack = new ItemStack((ItemLike)ModItems.DRONE_FRAME.get());
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString(KEY, string);
        compoundTag.putString("t", string2);
        compoundTag.putString("i", String.valueOf(n));
        itemStack.set(DataComponents.CUSTOM_DATA, (Object)CustomData.of((CompoundTag)compoundTag));
        return itemStack;
    }

    private static CompoundTag tag(ItemStack itemStack) {
        try {
            if (itemStack == null) {
                return null;
            }
            CustomData customData = (CustomData)itemStack.get(DataComponents.CUSTOM_DATA);
            if (customData == null) {
                return null;
            }
            CompoundTag compoundTag = customData.copyTag();
            return compoundTag.contains(KEY) ? compoundTag : null;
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

