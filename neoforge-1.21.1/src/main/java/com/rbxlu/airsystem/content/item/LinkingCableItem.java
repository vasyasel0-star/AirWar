/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionResult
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LinkingCableItem
extends Item {
    public LinkingCableItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        Level level = useOnContext.getLevel();
        BlockPos blockPos = useOnContext.getClickedPos();
        Player player = useOnContext.getPlayer();
        ItemStack itemStack = useOnContext.getItemInHand();
        if (level.isClientSide || player == null) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof AirRaidSirenBlockEntity) {
            itemStack.set((DataComponentType)ModDataComponents.LINK_SOURCE.get(), (Object)blockPos);
            player.displayClientMessage((Component)Component.translatable((String)"message.airwar.cable.siren_selected", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.CONSUME;
        }
        if (blockEntity instanceof RadarBlockEntity) {
            itemStack.set((DataComponentType)ModDataComponents.LINK_SOURCE.get(), (Object)blockPos);
            player.displayClientMessage((Component)Component.translatable((String)"message.airwar.cable.radar_selected", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.CONSUME;
        }
        if (blockEntity instanceof RadarScreenBlockEntity) {
            RadarScreenBlockEntity radarScreenBlockEntity = (RadarScreenBlockEntity)blockEntity;
            BlockPos blockPos2 = (BlockPos)itemStack.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            if (blockPos2 == null || !(level.getBlockEntity(blockPos2) instanceof RadarBlockEntity)) {
                player.displayClientMessage((Component)Component.translatable((String)"message.airwar.cable.no_radar").withStyle(ChatFormatting.RED), true);
                itemStack.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
                return InteractionResult.CONSUME;
            }
            boolean bl = radarScreenBlockEntity.toggleStation(blockPos2);
            itemStack.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            player.displayClientMessage((Component)Component.translatable((String)(bl ? "message.airwar.cable.radar_linked" : "message.airwar.cable.radar_unlinked"), (Object[])new Object[]{radarScreenBlockEntity.stations().size()}).withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.CONSUME;
        }
        if (blockEntity instanceof AlarmButtonBlockEntity) {
            AlarmButtonBlockEntity alarmButtonBlockEntity = (AlarmButtonBlockEntity)blockEntity;
            BlockPos blockPos3 = (BlockPos)itemStack.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            if (blockPos3 == null) {
                player.displayClientMessage((Component)Component.translatable((String)"message.airwar.cable.no_siren").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            if (!(level.getBlockEntity(blockPos3) instanceof AirRaidSirenBlockEntity)) {
                player.displayClientMessage((Component)Component.translatable((String)"message.airwar.cable.siren_gone").withStyle(ChatFormatting.RED), true);
                itemStack.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
                return InteractionResult.CONSUME;
            }
            boolean bl = alarmButtonBlockEntity.toggleLink(blockPos3);
            itemStack.remove((DataComponentType)ModDataComponents.LINK_SOURCE.get());
            player.displayClientMessage((Component)Component.translatable((String)(bl ? "message.airwar.cable.linked" : "message.airwar.cable.unlinked"), (Object[])new Object[]{alarmButtonBlockEntity.getLinkedSirens().size()}).withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public void appendHoverText(ItemStack itemStack, Item.TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        BlockPos blockPos = (BlockPos)itemStack.get((DataComponentType)ModDataComponents.LINK_SOURCE.get());
        if (blockPos != null) {
            list.add((Component)Component.translatable((String)"tooltip.airwar.cable.selected", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()}).withStyle(ChatFormatting.AQUA));
        }
        list.add((Component)Component.translatable((String)"tooltip.airwar.cable.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

