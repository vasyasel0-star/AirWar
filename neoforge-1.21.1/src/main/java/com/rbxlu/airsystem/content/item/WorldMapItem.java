/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class WorldMapItem extends Item {
   public WorldMapItem(Properties var1) {
      super(var1);
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      if (var1.isClientSide) {
         ClientHooks.openWorldMap(var3);
      }

      return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide);
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      ModDataComponents.TargetPoint var5 = (ModDataComponents.TargetPoint)var1.get((DataComponentType)ModDataComponents.MAP_MARK.get());
      if (var5 != null) {
         var3.add(Component.translatable("tooltip.airwar.map.mark", new Object[]{var5.toString()}).withStyle(ChatFormatting.GOLD));
      }

      var3.add(Component.translatable("tooltip.airwar.map.hint").withStyle(ChatFormatting.DARK_GRAY));
   }
}
