/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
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
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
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
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }

    public void appendHoverText(ItemStack itemStack, net.minecraft.world.level.Level tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        ModDataComponents.TargetPoint targetPoint = ModDataComponents.get(itemStack, ModDataComponents.MAP_MARK);
        if (targetPoint != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.map.mark", (Object[])new Object[]{targetPoint.toString()}).withStyle(ChatFormatting.GOLD));
        }
        list.add((Component)Component.translatable((String)"tooltip.airwar.map.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

