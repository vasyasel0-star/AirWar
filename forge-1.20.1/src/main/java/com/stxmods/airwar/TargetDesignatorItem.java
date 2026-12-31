package com.stxmods.airwar;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class TargetDesignatorItem extends Item {
    public TargetDesignatorItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            if (stack.getTag() == null || !stack.getTag().hasUUID(RemoteItem.KEY)) {
                sp.displayClientMessage(Component.translatable("msg.airwar.not_linked"), true);
                sp.playNotifySound(AirWar.SND_ERROR.get(), SoundSource.PLAYERS, 0.8f, 0.9f);
            } else {
                Vec3 eye = player.getEyePosition();
                BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(240)),
                        ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
                BlockPos aimed = hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
                if (aimed != null) {
                    Orders.saveTarget(stack, aimed);
                    sp.playNotifySound(AirWar.SND_BEEP.get(), SoundSource.PLAYERS, 0.8f, 1.3f);
                }
                Orders.open(sp, hand, true, aimed);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.stxmods.airwar.client.DesignatorExtensions.INSTANCE);
    }
}
