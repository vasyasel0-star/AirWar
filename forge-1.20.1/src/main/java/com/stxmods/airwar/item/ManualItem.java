package com.stxmods.airwar.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Read-only pilot flight manual item. */
public class ManualItem extends Item {
    public static Runnable clientOpener = () -> {};

    public ManualItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            clientOpener.run();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
