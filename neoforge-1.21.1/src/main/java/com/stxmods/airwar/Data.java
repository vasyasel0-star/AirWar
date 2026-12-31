package com.stxmods.airwar;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** The mod's own values on an item. get() returns a copy: after changing it, call set(). */
public final class Data {
    private Data() {}

    public static CompoundTag get(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    public static CompoundTag orNew(ItemStack stack) {
        CompoundTag tag = get(stack);
        return tag == null ? new CompoundTag() : tag;
    }

    public static void set(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }
}
