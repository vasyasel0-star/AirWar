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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.Item$TooltipContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 */
package com.rbxlu.airsystem.content.item;

import com.rbxlu.airsystem.content.drone.DroneBlock;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.stxmods.airwar.content.drone.DroneFit;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.content.drone.LauncherBlock;
import com.rbxlu.airsystem.registry.ModBlocks;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class DroneItem
extends Item {
    private final DroneKind kind;

    public DroneItem(DroneKind droneKind, Item.Properties properties) {
        super(properties);
        this.kind = droneKind;
    }

    public DroneKind getKind() {
        return this.kind;
    }

    public static DroneFit fitOf(ItemStack itemStack, DroneKind droneKind) {
        DroneFit droneFit = (DroneFit)com.rbxlu.airsystem.registry.ModDataComponents.get(itemStack, (DataComponentType)ModDataComponents.DRONE_FIT.get());
        return droneFit == null ? DroneFit.complete(droneKind) : droneFit;
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        BlockPos blockPos;
        Level level = useOnContext.getLevel();
        if (!level.getBlockState(blockPos = (level.getBlockState(com.stxmods.airwar.content.drone.LauncherPartBlock.master(useOnContext.getLevel(), useOnContext.getClickedPos())).getBlock() instanceof com.stxmods.airwar.content.drone.LauncherBlock ? com.stxmods.airwar.content.drone.LauncherPartBlock.master(useOnContext.getLevel(), useOnContext.getClickedPos()).above() : com.stxmods.airwar.content.drone.LauncherPartBlock.master(useOnContext.getLevel(), useOnContext.getClickedPos()).relative(useOnContext.getClickedFace()))).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        if (!level.getBlockState(blockPos.below()).isSolid()) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Direction direction = useOnContext.getPlayer() != null ? useOnContext.getPlayer().getDirection().getOpposite() : Direction.NORTH;
        BlockState belowState = level.getBlockState(blockPos.below());
        if (belowState.getBlock() instanceof LauncherBlock) {
            direction = (Direction)belowState.getValue((Property)LauncherBlock.FACING);
        }
        level.setBlockAndUpdate(blockPos, (BlockState)((DroneBlock)((Object)ModBlocks.DRONE.get())).defaultBlockState().setValue((Property)DroneBlock.FACING, (Comparable)direction));
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof DroneBlockEntity) {
            DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
            droneBlockEntity.setKind(this.kind);
            droneBlockEntity.setFit(DroneItem.fitOf(useOnContext.getItemInHand(), this.kind));
        }
        level.playSound(null, blockPos, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
        useOnContext.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    public void appendHoverText(ItemStack itemStack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> list, TooltipFlag tooltipFlag) {
        list.add((Component)Component.translatable((String)("tooltip.airwar.drone.role_" + this.kind.getRole().name().toLowerCase())).withStyle(ChatFormatting.GRAY));
        list.add((Component)Component.translatable((String)"tooltip.airwar.drone.speed", (Object[])new Object[]{String.format("%.0f", Float.valueOf(this.kind.getCruiseSpeed() * 20.0f))}).withStyle(ChatFormatting.DARK_GRAY));
        list.add((Component)Component.translatable((String)"tooltip.airwar.drone.ceiling", (Object[])new Object[]{this.kind.getCeiling()}).withStyle(ChatFormatting.DARK_GRAY));
        DroneFit droneFit = DroneItem.fitOf(itemStack, this.kind);
        if (!this.kind.hasWarhead()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.drone.recon").withStyle(ChatFormatting.AQUA));
        } else if (droneFit.warhead()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.drone.warhead", (Object[])new Object[]{String.format("%.1f", Float.valueOf(this.kind.getWarheadPower()))}).withStyle(ChatFormatting.RED));
            if (this.kind.isIncendiary()) {
                list.add((Component)Component.translatable((String)"tooltip.airwar.drone.incendiary").withStyle(ChatFormatting.GOLD));
            }
        } else {
            list.add((Component)Component.translatable((String)"tooltip.airwar.drone.no_warhead").withStyle(ChatFormatting.YELLOW));
        }
        if (!droneFit.camera()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.drone.no_camera").withStyle(ChatFormatting.YELLOW));
        }
        if (!droneFit.guidance()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.drone.no_guidance").withStyle(ChatFormatting.YELLOW));
        }
        list.add((Component)(droneFit.hasFuel() ? Component.translatable((String)"tooltip.airwar.drone.fuel", (Object[])new Object[]{Math.round(droneFit.fuelFraction() * 100.0f)}).withStyle(ChatFormatting.GRAY) : Component.translatable((String)"tooltip.airwar.drone.dry").withStyle(ChatFormatting.RED)));
        list.add((Component)Component.translatable((String)"tooltip.airwar.drone.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

