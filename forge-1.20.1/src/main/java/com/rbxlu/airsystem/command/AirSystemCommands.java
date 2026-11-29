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
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.builder.ArgumentBuilder
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.ChatFormatting
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.coordinates.BlockPosArgument
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.RegisterCommandsEvent
 */
package com.rbxlu.airsystem.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.Tweaks;
import com.stxmods.airwar.worldgen.RuinedWorld;
import com.stxmods.airwar.worldgen.Settlement;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;

public final class AirSystemCommands {
    public static void register(RegisterCommandsEvent registerCommandsEvent) {
        LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)Commands.literal((String)"airwar").requires(commandSourceStack -> commandSourceStack.hasPermission(2));
        literalArgumentBuilder.then(Commands.literal((String)"flights").executes(commandContext -> AirSystemCommands.listFlights((CommandSourceStack)commandContext.getSource())));
        literalArgumentBuilder.then(Commands.literal((String)"abort").executes(commandContext -> AirSystemCommands.abort((CommandSourceStack)commandContext.getSource())));
        literalArgumentBuilder.then(Commands.literal((String)"settlement").executes(commandContext -> AirSystemCommands.findSettlement((CommandSourceStack)commandContext.getSource())));
        LiteralArgumentBuilder literalArgumentBuilder2 = Commands.literal((String)"launch");
        for (DroneKind droneKind : Tweaks.kinds()) {
            literalArgumentBuilder2.then(Commands.literal((String)droneKind.getId()).then(Commands.argument((String)"target", (ArgumentType)BlockPosArgument.blockPos()).executes(commandContext -> AirSystemCommands.launch((CommandSourceStack)commandContext.getSource(), droneKind, BlockPosArgument.getLoadedBlockPos((CommandContext)commandContext, (String)"target")))));
        }
        literalArgumentBuilder.then((ArgumentBuilder)literalArgumentBuilder2);
        registerCommandsEvent.getDispatcher().register(literalArgumentBuilder);
    }

    private static int findSettlement(CommandSourceStack commandSourceStack) {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        if (!RuinedWorld.isRuined((Level)serverLevel)) {
            commandSourceStack.sendFailure((Component)Component.translatable((String)"command.airwar.settlement.wrong_world"));
            return 0;
        }
        ChunkPos chunkPos = new ChunkPos(BlockPos.containing((Position)commandSourceStack.getPosition()));
        for (int i = 0; i <= 48; ++i) {
            for (int j = -i; j <= i; ++j) {
                for (int k = -i; k <= i; ++k) {
                    if (Math.max(Math.abs(j), Math.abs(k)) != i) continue;
                    ChunkPos chunkPos2 = new ChunkPos(chunkPos.x + j, chunkPos.z + k);
                    Settlement settlement = Settlement.covering(serverLevel.getSeed(), chunkPos2);
                    if (settlement == null || !settlement.isCentre(chunkPos2)) continue;
                    BlockPos blockPos = settlement.centre().getMiddleBlockPosition(0);
                    commandSourceStack.sendSuccess(() -> Component.translatable((String)"command.airwar.settlement.found", (Object[])new Object[]{settlement.kind().name().toLowerCase(), Math.round(settlement.ruin() * 100.0f), blockPos.getX(), blockPos.getZ()}).withStyle(ChatFormatting.GOLD), false);
                    return 1;
                }
            }
        }
        commandSourceStack.sendFailure((Component)Component.translatable((String)"command.airwar.settlement.none"));
        return 0;
    }

    private static int listFlights(CommandSourceStack commandSourceStack) {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        DroneFlightManager droneFlightManager = DroneFlightManager.get(serverLevel);
        if (droneFlightManager.flights().isEmpty()) {
            commandSourceStack.sendSuccess(() -> Component.translatable((String)"command.airwar.flights.empty"), false);
            return 0;
        }
        commandSourceStack.sendSuccess(() -> Component.translatable((String)"command.airwar.flights.header", (Object[])new Object[]{droneFlightManager.flights().size()}).withStyle(ChatFormatting.GOLD), false);
        for (DroneFlight droneFlight : droneFlightManager.flights()) {
            BlockPos blockPos = BlockPos.containing((Position)droneFlight.position());
            commandSourceStack.sendSuccess(() -> Component.literal((String)" \u2022 ").append((Component)Component.translatable((String)droneFlight.kind().getTranslationKey())).append((Component)Component.literal((String)" [%d %d %d] %s".formatted(new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ(), Component.translatable((String)("state.airwar." + droneFlight.state().name().toLowerCase())).getString()}))).withStyle(ChatFormatting.GRAY), false);
        }
        return droneFlightManager.flights().size();
    }

    private static int abort(CommandSourceStack commandSourceStack) {
        int n = DroneFlightManager.get(commandSourceStack.getLevel()).abortAll(commandSourceStack.getLevel());
        commandSourceStack.sendSuccess(() -> Component.translatable((String)"command.airwar.abort", (Object[])new Object[]{n}), true);
        return n;
    }

    private static int launch(CommandSourceStack commandSourceStack, DroneKind droneKind, BlockPos blockPos) {
        ServerPlayer serverPlayer;
        Entity entity;
        ServerLevel serverLevel = commandSourceStack.getLevel();
        Vec3 vec3 = commandSourceStack.getPosition().add(0.0, 12.0, 0.0);
        double d = (double)blockPos.getX() + 0.5 - vec3.x;
        double d2 = (double)blockPos.getZ() + 0.5 - vec3.z;
        float f = (float)(Mth.atan2((double)d2, (double)d) * 57.29577951308232) - 90.0f;
        DroneFlightManager.get(serverLevel).launch(serverLevel, droneKind, vec3, f, blockPos, (entity = commandSourceStack.getEntity()) instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)entity) : null);
        commandSourceStack.sendSuccess(() -> Component.translatable((String)"command.airwar.launched", (Object[])new Object[]{Component.translatable((String)droneKind.getTranslationKey()), blockPos.getX(), blockPos.getY(), blockPos.getZ()}), true);
        return 1;
    }

    private AirSystemCommands() {
    }
}

