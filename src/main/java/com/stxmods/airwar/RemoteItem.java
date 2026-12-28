package com.stxmods.airwar;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Remote with a tablet: quads are flown directly, planes (or Shift) open the map. */
public class RemoteItem extends Item {
    public static final String KEY = "Drone";

    public RemoteItem(Properties props) {
        super(props);
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(com.stxmods.airwar.client.RemoteExtensions.INSTANCE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            DroneEntity d = Orders.linked(sp, stack);
            boolean empty = stack.getTag() == null || !stack.getTag().hasUUID(KEY);
            if (empty && !sp.isShiftKeyDown() && Orders.linkNearest(sp, stack) != null) {
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            if (d != null && d.droneType().quad && !d.isAuto() && !sp.isShiftKeyDown()) d.startPilot(sp);
            else Orders.open(sp, hand, false, null);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
