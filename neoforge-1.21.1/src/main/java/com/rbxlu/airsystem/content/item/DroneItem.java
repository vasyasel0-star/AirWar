/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.item;

import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DroneItem extends Item {
   private final DroneKind kind;

   public DroneItem(DroneKind var1, Properties var2) {
      super(var2);
      this.kind = var1;
   }

   public DroneKind getKind() {
      return this.kind;
   }

   public static DroneFit fitOf(ItemStack var0, DroneKind var1) {
      DroneFit var2 = (DroneFit)var0.get((DataComponentType)ModDataComponents.DRONE_FIT.get());
      return var2 == null ? DroneFit.complete(var1) : var2;
   }

   public InteractionResult useOn(UseOnContext var1) {
      Level var2 = var1.getLevel();
      BlockPos var3 = (var2.getBlockState(com.stxmods.airwar.content.drone.LauncherPartBlock.master(var1.getLevel(), var1.getClickedPos())).getBlock() instanceof com.stxmods.airwar.content.drone.LauncherBlock ? com.stxmods.airwar.content.drone.LauncherPartBlock.master(var1.getLevel(), var1.getClickedPos()).above() : com.stxmods.airwar.content.drone.LauncherPartBlock.master(var1.getLevel(), var1.getClickedPos()).relative(var1.getClickedFace()));
      if (!var2.getBlockState(var3).canBeReplaced()) {
         return InteractionResult.FAIL;
      } else if (!var2.getBlockState(var3.below()).isSolid()) {
         return InteractionResult.FAIL;
      } else if (var2.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         Direction var4 = var1.getPlayer() != null ? var1.getPlayer().getDirection().getOpposite() : Direction.NORTH;
         BlockState var4b = var2.getBlockState(var3.below());
         if (var4b.getBlock() instanceof com.stxmods.airwar.content.drone.LauncherBlock) {
            var4 = (Direction)var4b.getValue(com.stxmods.airwar.content.drone.LauncherBlock.FACING);
         }
         var2.setBlockAndUpdate(var3, (BlockState)((DroneBlock)ModBlocks.DRONE.get()).defaultBlockState().setValue(DroneBlock.FACING, var4));
         if (var2.getBlockEntity(var3) instanceof DroneBlockEntity var5) {
            var5.setKind(this.kind);
            var5.setFit(fitOf(var1.getItemInHand(), this.kind));
         }

         var2.playSound(null, var3, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
         var1.getItemInHand().shrink(1);
         return InteractionResult.CONSUME;
      }
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable("tooltip.airwar.drone.role_" + this.kind.getRole().name().toLowerCase()).withStyle(ChatFormatting.GRAY));
      var3.add(
         Component.translatable("tooltip.airwar.drone.speed", new Object[]{String.format("%.0f", this.kind.getCruiseSpeed() * 20.0F)})
            .withStyle(ChatFormatting.DARK_GRAY)
      );
      var3.add(Component.translatable("tooltip.airwar.drone.ceiling", new Object[]{this.kind.getCeiling()}).withStyle(ChatFormatting.DARK_GRAY));
      DroneFit var5 = fitOf(var1, this.kind);
      if (!this.kind.hasWarhead()) {
         var3.add(Component.translatable("tooltip.airwar.drone.recon").withStyle(ChatFormatting.AQUA));
      } else if (var5.warhead()) {
         var3.add(
            Component.translatable("tooltip.airwar.drone.warhead", new Object[]{String.format("%.1f", this.kind.getWarheadPower())})
               .withStyle(ChatFormatting.RED)
         );
         if (this.kind.isIncendiary()) {
            var3.add(Component.translatable("tooltip.airwar.drone.incendiary").withStyle(ChatFormatting.GOLD));
         }
      } else {
         var3.add(Component.translatable("tooltip.airwar.drone.no_warhead").withStyle(ChatFormatting.YELLOW));
      }

      if (!var5.camera()) {
         var3.add(Component.translatable("tooltip.airwar.drone.no_camera").withStyle(ChatFormatting.YELLOW));
      }

      if (!var5.guidance()) {
         var3.add(Component.translatable("tooltip.airwar.drone.no_guidance").withStyle(ChatFormatting.YELLOW));
      }

      var3.add(
         var5.hasFuel()
            ? Component.translatable("tooltip.airwar.drone.fuel", new Object[]{Math.round(var5.fuelFraction() * 100.0F)}).withStyle(ChatFormatting.GRAY)
            : Component.translatable("tooltip.airwar.drone.dry").withStyle(ChatFormatting.RED)
      );
      var3.add(Component.translatable("tooltip.airwar.drone.hint").withStyle(ChatFormatting.DARK_GRAY));
   }
}
