/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.item;

import com.rbxlu.airsystem.content.alarm.AirRaidSirenBlockEntity;
import com.rbxlu.airsystem.content.alarm.AlarmButtonBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarBlockEntity;
import com.rbxlu.airsystem.content.radar.RadarScreenBlockEntity;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LinkingCableItem extends Item {
   public LinkingCableItem(Properties var1) {
      super(var1);
   }

   public InteractionResult useOn(UseOnContext var1) {
      Level var2 = var1.getLevel();
      BlockPos var3 = var1.getClickedPos();
      Player var4 = var1.getPlayer();
      ItemStack var5 = var1.getItemInHand();
      if (!var2.isClientSide && var4 != null) {
         BlockEntity var6 = var2.getBlockEntity(var3);
         if (var6 instanceof AirRaidSirenBlockEntity) {
            var5.set((DataComponentType)ModDataComponents.LINK_SOURCE.get(), var3);
            var4.displayClientMessage(
               Component.translatable("message.airwar.cable.siren_selected", new Object[]{var3.getX(), var3.getY(), var3.getZ()})
                  .withStyle(ChatFormatting.AQUA),
               true
            );
            return InteractionResult.CONSUME;
         } else if (var6 instanceof RadarBlockEntity) {
            var5.set((DataComponentType)ModDataComponents.LINK_SOURCE.get(), var3);
            var4.displayClientMessage(
               Component.translatable("message.airwar.cable.radar_selected", new Object[]{var3.getX(), var3.getY(), var3.getZ()})
                  .withStyle(ChatFormatting.AQUA),
               true
            );
            return InteractionResult.CONSUME;
         } else if (var6 instanceof RadarScreenBlockEntity var10) {
            BlockPos var11 = (BlockPos)var5.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            if (var11 != null && var2.getBlockEntity(var11) instanceof RadarBlockEntity) {
               boolean var12 = var10.toggleStation(var11);
               var5.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
               var4.displayClientMessage(
                  Component.translatable(
                        var12 ? "message.airwar.cable.radar_linked" : "message.airwar.cable.radar_unlinked", new Object[]{var10.stations().size()}
                     )
                     .withStyle(ChatFormatting.GREEN),
                  true
               );
               return InteractionResult.CONSUME;
            } else {
               var4.displayClientMessage(Component.translatable("message.airwar.cable.no_radar").withStyle(ChatFormatting.RED), true);
               var5.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
               return InteractionResult.CONSUME;
            }
         } else if (var6 instanceof AlarmButtonBlockEntity var7) {
            BlockPos var8 = (BlockPos)var5.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            if (var8 == null) {
               var4.displayClientMessage(Component.translatable("message.airwar.cable.no_siren").withStyle(ChatFormatting.RED), true);
               return InteractionResult.CONSUME;
            } else if (!(var2.getBlockEntity(var8) instanceof AirRaidSirenBlockEntity)) {
               var4.displayClientMessage(Component.translatable("message.airwar.cable.siren_gone").withStyle(ChatFormatting.RED), true);
               var5.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
               return InteractionResult.CONSUME;
            } else {
               boolean var9 = var7.toggleLink(var8);
               var5.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
               var4.displayClientMessage(
                  Component.translatable(var9 ? "message.airwar.cable.linked" : "message.airwar.cable.unlinked", new Object[]{var7.getLinkedSirens().size()})
                     .withStyle(ChatFormatting.GREEN),
                  true
               );
               return InteractionResult.CONSUME;
            }
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      BlockPos var5 = (BlockPos)var1.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
      if (var5 != null) {
         var3.add(Component.translatable("tooltip.airwar.cable.selected", new Object[]{var5.getX(), var5.getY(), var5.getZ()}).withStyle(ChatFormatting.AQUA));
      }

      var3.add(Component.translatable("tooltip.airwar.cable.hint").withStyle(ChatFormatting.DARK_GRAY));
   }
}
