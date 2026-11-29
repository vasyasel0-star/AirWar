/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.item;

import com.rbxlu.airsystem.client.ClientHooks;
import com.stxmods.airwar.client.RemoteExt;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.network.SelectDrone;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.registry.ModSounds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class RemoteControlItem extends Item {
   public RemoteControlItem(Properties var1) {
      super(var1);
   }

   public InteractionResult useOn(UseOnContext var1) {
      Level var2 = var1.getLevel();
      BlockPos var3 = var1.getClickedPos();
      if (var2.getBlockEntity(var3) instanceof DroneBlockEntity var4) {
         if (!var2.isClientSide && com.stxmods.airwar.content.drone.LauncherBlock.groundBlocked(var4.getKind()) && !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(var2, var3)) {
            var2.playSound(null, var3, (SoundEvent)ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            if (var1.getPlayer() != null) {
               var1.getPlayer().displayClientMessage(Component.translatable("message.airwar.drone.need_launcher").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.CONSUME;
         }
         if (var2.isClientSide) {
            return InteractionResult.SUCCESS;
         } else {
            ItemStack var7 = var1.getItemInHand();
            if (var1.getPlayer() != null && var1.getPlayer().isShiftKeyDown()) {
               return toggleInGroup(var7, var3, var4, var1.getPlayer(), var2);
            } else {
               SelectDrone.onLink(var7, var3);
               var7.set((DataComponentType)ModDataComponents.LINKED_DRONE.get(), var3);
               SelectDrone.noop(var7, (DataComponentType)ModDataComponents.GROUP_PADS.get());
               SelectDrone.noop(var7, (DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
               var7.set((DataComponentType)ModDataComponents.REQUIRE_TARGET.get(), var4.getKind().getRole() != DroneKind.Role.RECON);
               ModDataComponents.TargetPoint var6 = (ModDataComponents.TargetPoint)var7.get((DataComponentType)ModDataComponents.TARGET_POINT.get());
               if (var6 != null) {
                  var4.setTarget(var6.pos());
               }

               var2.playSound(null, var3, (SoundEvent)ModSounds.REMOTE_LINK.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
               if (var1.getPlayer() != null) {
                  var1.getPlayer()
                     .displayClientMessage(
                        Component.translatable("message.airwar.drone.linked", new Object[]{Component.translatable(var4.getKind().getTranslationKey())}), true
                     );
               }

               return InteractionResult.CONSUME;
            }
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private static InteractionResult toggleInGroup(ItemStack var0, BlockPos var1, DroneBlockEntity var2, Player var3, Level var4) {
      ArrayList var5 = new ArrayList((Collection)var0.getOrDefault((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of()));
      boolean var6 = var5.remove(var1);
      if (!var6) {
         var5.add(var1.immutable());
      }

      if (var5.isEmpty()) {
         var0.remove((DataComponentType)ModDataComponents.GROUP_PADS.get());
      } else {
         var0.set((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.copyOf(var5));
         var0.remove((DataComponentType)ModDataComponents.LINKED_DRONE.get());
      }

      var0.remove((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      var0.set((DataComponentType)ModDataComponents.REQUIRE_TARGET.get(), true);
      var4.playSound(null, var1, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.PLAYERS, 1.0F, var6 ? 0.9F : 1.4F);
      var3.displayClientMessage(
         Component.translatable(
            var6 ? "message.airwar.group.removed" : "message.airwar.group.added",
            new Object[]{Component.translatable(var2.getKind().getTranslationKey()), var5.size()}
         ),
         true
      );
      return InteractionResult.CONSUME;
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      if (var1.isClientSide) {
         ClientHooks.openRemoteControl(var3);
      }

      return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide);
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      BlockPos var5 = (BlockPos)var1.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
      UUID var6 = (UUID)var1.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      List var7 = (List)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of());
      List var8 = (List)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), List.of());
      if (!var8.isEmpty()) {
         var3.add(Component.translatable("tooltip.airwar.remote.group_airborne", new Object[]{var8.size()}).withStyle(ChatFormatting.AQUA));
      } else if (!var7.isEmpty()) {
         var3.add(Component.translatable("tooltip.airwar.remote.group", new Object[]{var7.size()}).withStyle(ChatFormatting.GREEN));
      } else if (var6 != null) {
         var3.add(Component.translatable("tooltip.airwar.remote.in_flight").withStyle(ChatFormatting.AQUA));
      } else if (var5 != null) {
         var3.add(
            Component.translatable("tooltip.airwar.remote.linked_at", new Object[]{var5.getX(), var5.getY(), var5.getZ()}).withStyle(ChatFormatting.GREEN)
         );
      } else {
         var3.add(Component.translatable("tooltip.airwar.remote.not_linked").withStyle(ChatFormatting.RED));
      }

      ModDataComponents.TargetPoint var9 = (ModDataComponents.TargetPoint)var1.get((DataComponentType)ModDataComponents.TARGET_POINT.get());
      if (var9 != null) {
         var3.add(Component.translatable("tooltip.airwar.remote.target", new Object[]{var9.toString()}).withStyle(ChatFormatting.GOLD));
      } else {
         var3.add(Component.translatable("tooltip.airwar.remote.no_target").withStyle(ChatFormatting.GRAY));
      }

      var3.add(Component.translatable("tooltip.airwar.remote.hint").withStyle(ChatFormatting.DARK_GRAY));
   }

   public void initializeClient(Consumer var1) {
      var1.accept(new RemoteExt());
   }
}
