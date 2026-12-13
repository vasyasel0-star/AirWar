/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.item;

import com.rbxlu.airsystem.client.ClientHooks;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModSounds;
import com.stxmods.airwar.client.renderer.TargetDesignatorRenderer;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class TargetDesignatorItem extends RemoteControlItem {
    public TargetDesignatorItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean linked = ModDataComponents.get(stack, ModDataComponents.LINKED_DRONE) != null
                || ModDataComponents.get(stack, ModDataComponents.LINKED_FLIGHT) != null
                || !ModDataComponents.getOrDefault(stack, ModDataComponents.GROUP_PADS, List.of()).isEmpty()
                || !ModDataComponents.getOrDefault(stack, ModDataComponents.GROUP_FLIGHTS, List.of()).isEmpty();
        if (!linked) {
            if (!level.isClientSide) {
                level.playSound(null, player.blockPosition(), ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 0.8f, 0.9f);
                player.displayClientMessage(Component.translatable("message.airwar.designator.need_link").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        Vec3 eye = player.getEyePosition(1.0f);
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(240.0));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        BlockPos aimed = hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;

        if (!level.isClientSide && aimed != null) {
            ModDataComponents.TargetPoint pt = new ModDataComponents.TargetPoint(aimed.getX(), aimed.getY(), aimed.getZ(), "AIM");
            ModDataComponents.set(stack, ModDataComponents.TARGET_POINT, pt);
            ModDataComponents.addTargetHistory(stack, pt);
            ModDataComponents.set(stack, ModDataComponents.REQUIRE_TARGET, true);
            BlockPos pad = ModDataComponents.get(stack, ModDataComponents.LINKED_DRONE);
            if (pad != null) {
                BlockEntity be = level.getBlockEntity(pad);
                if (be instanceof DroneBlockEntity droneBe) {
                    droneBe.setTarget(aimed);
                }
            }
            level.playSound(null, player.blockPosition(), ModSounds.REMOTE_BEEP.get(), SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        if (level.isClientSide) {
            ClientHooks.openTargetDesignator(hand, aimed);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(stack, level, list, flag);
        list.add(Component.translatable("tooltip.airwar.designator.hint").withStyle(ChatFormatting.DARK_AQUA));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void initializeClient(Consumer consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return TargetDesignatorRenderer.getInstance();
            }
        });
    }
}
