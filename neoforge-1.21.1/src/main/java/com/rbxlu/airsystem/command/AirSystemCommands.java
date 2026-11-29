/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class AirSystemCommands {
   public static void register(RegisterCommandsEvent var0) {
      LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)Commands.literal("airwar").requires(var0x -> var0x.hasPermission(2));
      var1.then(Commands.literal("flights").executes(var0x -> listFlights((CommandSourceStack)var0x.getSource())));
      var1.then(Commands.literal("abort").executes(var0x -> abort((CommandSourceStack)var0x.getSource())));
      var1.then(Commands.literal("settlement").executes(var0x -> findSettlement((CommandSourceStack)var0x.getSource())));
      LiteralArgumentBuilder var2 = Commands.literal("launch");

      for (DroneKind var6 : Tweaks.kinds()) {
         var2.then(
            Commands.literal(var6.getId())
               .then(
                  Commands.argument("target", BlockPosArgument.blockPos())
                     .executes(var1x -> launch((CommandSourceStack)var1x.getSource(), var6, BlockPosArgument.getLoadedBlockPos(var1x, "target")))
               )
         );
      }

      var1.then(var2);
      var0.getDispatcher().register(var1);
   }

   private static int findSettlement(CommandSourceStack var0) {
      ServerLevel var1 = var0.getLevel();
      if (!RuinedWorld.isRuined(var1)) {
         var0.sendFailure(Component.translatable("command.airwar.settlement.wrong_world"));
         return 0;
      } else {
         ChunkPos var2 = new ChunkPos(BlockPos.containing(var0.getPosition()));

         for (int var3 = 0; var3 <= 48; var3++) {
            for (int var4 = -var3; var4 <= var3; var4++) {
               for (int var5 = -var3; var5 <= var3; var5++) {
                  if (Math.max(Math.abs(var4), Math.abs(var5)) == var3) {
                     ChunkPos var6 = new ChunkPos(var2.x + var4, var2.z + var5);
                     Settlement var7 = Settlement.covering(var1.getSeed(), var6);
                     if (var7 != null && var7.isCentre(var6)) {
                        BlockPos var8 = var7.centre().getMiddleBlockPosition(0);
                        var0.sendSuccess(
                           () -> Component.translatable(
                                    "command.airwar.settlement.found",
                                    new Object[]{var7.kind().name().toLowerCase(), Math.round(var7.ruin() * 100.0F), var8.getX(), var8.getZ()}
                                 )
                                 .withStyle(ChatFormatting.GOLD),
                           false
                        );
                        return 1;
                     }
                  }
               }
            }
         }

         var0.sendFailure(Component.translatable("command.airwar.settlement.none"));
         return 0;
      }
   }

   private static int listFlights(CommandSourceStack var0) {
      ServerLevel var1 = var0.getLevel();
      DroneFlightManager var2 = DroneFlightManager.get(var1);
      if (var2.flights().isEmpty()) {
         var0.sendSuccess(() -> Component.translatable("command.airwar.flights.empty"), false);
         return 0;
      } else {
         var0.sendSuccess(
            () -> Component.translatable("command.airwar.flights.header", new Object[]{var2.flights().size()}).withStyle(ChatFormatting.GOLD), false
         );

         for (DroneFlight var4 : var2.flights()) {
            BlockPos var5 = BlockPos.containing(var4.position());
            var0.sendSuccess(
               () -> Component.literal(" • ")
                     .append(Component.translatable(var4.kind().getTranslationKey()))
                     .append(
                        Component.literal(
                           " [%d %d %d] %s"
                              .formatted(
                                 var5.getX(), var5.getY(), var5.getZ(), Component.translatable("state.airwar." + var4.state().name().toLowerCase()).getString()
                              )
                        )
                     )
                     .withStyle(ChatFormatting.GRAY),
               false
            );
         }

         return var2.flights().size();
      }
   }

   private static int abort(CommandSourceStack var0) {
      int var1 = DroneFlightManager.get(var0.getLevel()).abortAll(var0.getLevel());
      var0.sendSuccess(() -> Component.translatable("command.airwar.abort", new Object[]{var1}), true);
      return var1;
   }

   private static int launch(CommandSourceStack var0, DroneKind var1, BlockPos var2) {
      ServerLevel var3 = var0.getLevel();
      Vec3 var4 = var0.getPosition().add(0.0, 12.0, 0.0);
      double var5 = (double)var2.getX() + 0.5 - var4.x;
      double var7 = (double)var2.getZ() + 0.5 - var4.z;
      float var9 = (float)(Mth.atan2(var7, var5) * (180.0 / Math.PI)) - 90.0F;
      DroneFlightManager.get(var3).launch(var3, var1, var4, var9, var2, var0.getEntity() instanceof ServerPlayer var10 ? var10 : null);
      var0.sendSuccess(
         () -> Component.translatable(
               "command.airwar.launched", new Object[]{Component.translatable(var1.getTranslationKey()), var2.getX(), var2.getY(), var2.getZ()}
            ),
         true
      );
      return 1;
   }

   private AirSystemCommands() {
   }
}
