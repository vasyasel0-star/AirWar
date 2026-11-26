/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.Item$TooltipContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 */
package com.rbxlu.airsystem.content.item;

import com.rbxlu.airsystem.client.ClientHooks;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class WorldMapItem
extends Item {
    public WorldMapItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (level.isClientSide) {
            ClientHooks.openWorldMap(interactionHand);
        }
        return InteractionResultHolder.sidedSuccess((Object)itemStack, (boolean)level.isClientSide);
    }

    public void appendHoverText(ItemStack itemStack, Item.TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        ModDataComponents.TargetPoint targetPoint = (ModDataComponents.TargetPoint)itemStack.get((DataComponentType)ModDataComponents.MAP_MARK.get());
        if (targetPoint != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.map.mark", (Object[])new Object[]{targetPoint.toString()}).withStyle(ChatFormatting.GOLD));
        }
        list.add((Component)Component.translatable((String)"tooltip.airwar.map.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

