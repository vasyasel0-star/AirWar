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
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.Item$TooltipContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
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
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RemoteControlItem
extends Item {
    public RemoteControlItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        BlockPos blockPos;
        Level level = useOnContext.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(blockPos = useOnContext.getClickedPos());
        if (!(blockEntity instanceof DroneBlockEntity)) {
            return InteractionResult.PASS;
        }
        DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
        if (!level.isClientSide && com.stxmods.airwar.content.drone.LauncherBlock.groundBlocked(droneBlockEntity.getKind()) && !com.stxmods.airwar.content.drone.LauncherBlock.isOnLauncher(level, blockPos)) {
            level.playSound(null, blockPos, (SoundEvent)ModSounds.REMOTE_ERROR.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            if (useOnContext.getPlayer() != null) {
                useOnContext.getPlayer().displayClientMessage((Component)Component.translatable((String)"message.airwar.drone.need_launcher").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.CONSUME;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack heldStack = useOnContext.getItemInHand();
        if (useOnContext.getPlayer() != null && useOnContext.getPlayer().isShiftKeyDown()) {
            return RemoteControlItem.toggleInGroup(heldStack, blockPos, droneBlockEntity, useOnContext.getPlayer(), level);
        }
        SelectDrone.onLink(heldStack, blockPos);
        ModDataComponents.set(heldStack, ModDataComponents.LINKED_DRONE, blockPos);
        SelectDrone.noop(heldStack, ModDataComponents.GROUP_PADS);
        SelectDrone.noop(heldStack, ModDataComponents.LINKED_FLIGHT);
        ModDataComponents.set(heldStack, ModDataComponents.REQUIRE_TARGET, droneBlockEntity.getKind().getRole() != DroneKind.Role.RECON);
        ModDataComponents.TargetPoint targetPoint = ModDataComponents.get(heldStack, ModDataComponents.TARGET_POINT);
        if (targetPoint != null) {
            droneBlockEntity.setTarget(targetPoint.pos());
        }
        level.playSound(null, blockPos, (SoundEvent)ModSounds.REMOTE_LINK.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        if (useOnContext.getPlayer() != null) {
            useOnContext.getPlayer().displayClientMessage((Component)Component.translatable((String)"message.airwar.drone.linked", (Object[])new Object[]{Component.translatable((String)droneBlockEntity.getKind().getTranslationKey())}), true);
        }
        return InteractionResult.CONSUME;
    }

    private static InteractionResult toggleInGroup(ItemStack itemStack, BlockPos blockPos, DroneBlockEntity droneBlockEntity, Player player, Level level) {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>((Collection)com.rbxlu.airsystem.registry.ModDataComponents.getOrDefault(itemStack, (DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of()));
        boolean bl = arrayList.remove(blockPos);
        if (!bl) {
            arrayList.add(blockPos.immutable());
        }
        if (arrayList.isEmpty()) {
            com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.GROUP_PADS.get());
        } else {
            com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.GROUP_PADS.get(), (Object)List.copyOf(arrayList));
            com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.LINKED_DRONE.get());
        }
        com.rbxlu.airsystem.registry.ModDataComponents.remove(itemStack, (DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
        com.rbxlu.airsystem.registry.ModDataComponents.set(itemStack, (DataComponentType)ModDataComponents.REQUIRE_TARGET.get(), (Object)true);
        level.playSound(null, blockPos, (SoundEvent)ModSounds.REMOTE_BEEP.get(), SoundSource.PLAYERS, 1.0f, bl ? 0.9f : 1.4f);
        player.displayClientMessage((Component)Component.translatable((String)(bl ? "message.airwar.group.removed" : "message.airwar.group.added"), (Object[])new Object[]{Component.translatable((String)droneBlockEntity.getKind().getTranslationKey()), arrayList.size()}), true);
        return InteractionResult.CONSUME;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (level.isClientSide) {
            ClientHooks.openRemoteControl(interactionHand);
        }
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }

    public void appendHoverText(ItemStack itemStack, net.minecraft.world.level.Level tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        BlockPos blockPos = ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE);
        UUID uUID = (UUID)com.rbxlu.airsystem.registry.ModDataComponents.get(itemStack, (DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
        List list2 = (List)com.rbxlu.airsystem.registry.ModDataComponents.getOrDefault(itemStack, (DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of());
        List list3 = (List)com.rbxlu.airsystem.registry.ModDataComponents.getOrDefault(itemStack, (DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), List.of());
        if (!list3.isEmpty()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.group_airborne", (Object[])new Object[]{list3.size()}).withStyle(ChatFormatting.AQUA));
        } else if (!list2.isEmpty()) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.group", (Object[])new Object[]{list2.size()}).withStyle(ChatFormatting.GREEN));
        } else if (uUID != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.in_flight").withStyle(ChatFormatting.AQUA));
        } else if (blockPos != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.linked_at", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.GREEN));
        } else {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.not_linked").withStyle(ChatFormatting.RED));
        }
        ModDataComponents.TargetPoint targetPoint = (ModDataComponents.TargetPoint)com.rbxlu.airsystem.registry.ModDataComponents.get(itemStack, (DataComponentType)ModDataComponents.TARGET_POINT.get());
        if (targetPoint != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.target", (Object[])new Object[]{targetPoint.toString()}).withStyle(ChatFormatting.GOLD));
        } else {
            list.add((Component)Component.translatable((String)"tooltip.airwar.remote.no_target").withStyle(ChatFormatting.GRAY));
        }
        list.add((Component)Component.translatable((String)"tooltip.airwar.remote.hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    public void initializeClient(Consumer consumer) {
        consumer.accept(new RemoteExt());
    }
}

