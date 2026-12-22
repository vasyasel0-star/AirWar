/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.content.drone.DroneFlightManager;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.util.DroneFeedSessions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class JamMod {
   public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("airwar", "signal_jammer");
   public static final double FAR = 150.0;
   public static final double STRONG = 100.0;
   public static final double KILL_START = 40.0;
   private static Block block;
   private static Item item;
   private static final Map<UUID, Integer> SENT = new HashMap<>();
   private static final Set<UUID> ARMED = ConcurrentHashMap.newKeySet();

   private JamMod() {
   }

   public static void init(IEventBus var0) {
      var0.addListener(JamMod::onRegister);
      var0.addListener(JamMod::onPayloads);
      var0.addListener(JamMod::onTab);
      NeoForge.EVENT_BUS.addListener(JamMod::onLevelTick);
      NeoForge.EVENT_BUS.addListener(Collide::onTick);
   }

   private static Block theBlock() {
      if (block == null) {
         block = new JammerBlock(Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0F, 6.0F).sound(SoundType.METAL).noOcclusion());
      }

      return block;
   }

   private static void onRegister(RegisterEvent var0) {
      var0.register(Registries.BLOCK, ID, () -> theBlock());
      var0.register(Registries.ITEM, ID, () -> {
         item = new BlockItem(theBlock(), new net.minecraft.world.item.Item.Properties());
         return item;
      });
   }

   private static void onPayloads(RegisterPayloadHandlersEvent var0) {
      var0.registrar("airwar_chuika")
         .versioned("1.0")
         .playToClient(JamPayload.TYPE, JamPayload.CODEC, (var0x, var1) -> onJam(var0x))
         .playToServer(SwitchPayload.TYPE, SwitchPayload.CODEC, (var0x, var1) -> var1.enqueueWork(() -> {
               if (var1.player() instanceof ServerPlayer var2) {
                  doSwitch(var2, var0x.netId(), var0x.dir());
               }
            }));
   }

   private static void onJam(JamPayload var0) {
      if (var0.netId() == -1) {
         if (var0.level() > 0.0F) {
            ChuikaMod.ARMED_AT = System.currentTimeMillis();
         }
      } else {
         JamState.set(var0.netId(), var0.level());
      }
   }

   private static void doSwitch(ServerPlayer var0, int var1, int var2) {
      if (ChuikaMod.VIEWING.contains(var0.getUUID())) {
         ServerLevel var3 = var0.serverLevel();
         ArrayList<DroneFlight> var4 = new ArrayList<>();

         for (DroneFlight var6 : DroneFlightManager.get(var3).flights()) {
            if (var6.state().isAirborne() && !var6.state().isFinished() && flat2(var6, var0) <= 40000.0) {
               var4.add(var6);
            }
         }

         if (var4.size() >= 2) {
            var4.sort((var1x, var2x) -> Double.compare(flat2(var1x, var0), flat2(var2x, var0)));
            int var8 = 0;

            for (int var9 = 0; var9 < var4.size(); var9++) {
               if (((DroneFlight)var4.get(var9)).netId() == var1) {
                  var8 = var9;
               }
            }

            int var10 = var4.size();
            DroneFlight var7 = (DroneFlight)var4.get(((var8 + JamOrigin.off(var2)) % var10 + var10) % var10);
            DroneFeedSessions.open(var0, var7);
            ChuikaMod.VIEWING.add(var0.getUUID());
            ARMED.remove(var0.getUUID());
         }
      }
   }

   private static void onTab(BuildCreativeModeTabContentsEvent var0) {
      if (item != null && "airwar".equals(var0.getTabKey().location().getNamespace()) && "main_disabled".equals(var0.getTabKey().location().getPath())) {
         var0.accept(item);
      }
   }

   /** A pad this close to a jammer cannot get a link at all. */
   public static boolean blocksLaunch(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pad) {
      for (Long packed : JamData.get(level).positions) {
         net.minecraft.core.BlockPos jammer = net.minecraft.core.BlockPos.of(packed);
         if (jammer.distSqr(pad) <= KILL_START * KILL_START && (!level.hasChunkAt(jammer) || level.getBlockState(jammer).is(theBlock()))) {
            return true;
         }
      }
      return false;
   }

   public static float levelFor(double var0) {
      if (var0 > 150.0) {
         return 0.0F;
      } else if (var0 > 100.0) {
         return (float)(0.1 + 0.55 * (150.0 - var0) / 50.0);
      } else {
         return var0 > 40.0 ? (float)(0.65 + 0.32 * (100.0 - var0) / 60.0) : 0.97F;
      }
   }

   private static void onLevelTick(Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         long var23 = var1.getGameTime();
         if (var23 % 5L == 0L) {
            for (ServerPlayer var5 : var1.players()) {
               UUID var6 = var5.getUUID();
               boolean var7 = ChuikaMod.VIEWING.contains(var6);
               if (var7) {
                  if (ARMED.add(var6)) {
                     PacketDistributor.sendToPlayer(var5, new JamPayload(-1, 1.0F), new CustomPacketPayload[0]);
                  }
               } else {
                  ARMED.remove(var6);
               }
            }

            JamData var24 = JamData.get(var1);
            if (var23 % 100L == 0L && block != null) {
               for (Long var27 : new ArrayList<>(var24.positions)) {
                  BlockPos var29 = BlockPos.of(var27);
                  if (var1.hasChunkAt(var29) && !var1.getBlockState(var29).is(block)) {
                     var24.remove(var29);
                  }
               }
            }

            if (!var24.positions.isEmpty() || !SENT.isEmpty()) {
               DroneFlightManager var26 = DroneFlightManager.get(var1);
               HashSet var28 = new HashSet();

               for (DroneFlight var8 : var26.flights()) {
                  var28.add(var8.id());
               }

               SENT.keySet().retainAll(var28);

               for (DroneFlight var32 : new ArrayList<>(var26.flights())) {
                  if (!var32.state().isFinished() && var32.state().isAirborne()) {
                     Vec3 var9 = var32.position();
                     double var10 = Double.MAX_VALUE;

                     for (Long var13 : var24.positions) {
                        BlockPos var14 = BlockPos.of(var13);
                        double var15 = (double)var14.getX() + 0.5 - var9.x;
                        double var17 = (double)var14.getY() + 0.5 - var9.y;
                        double var19 = (double)var14.getZ() + 0.5 - var9.z;
                        double var21 = Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19);
                        if (var21 < var10) {
                           var10 = var21;
                        }
                     }

                     float var33 = levelFor(var10);
                     Integer var34 = SENT.get(var32.id());
                     if (var33 > 0.0F) {
                        SENT.put(var32.id(), 1);
                        if (var23 % 10L == 0L) {
                           send(var1, var32.netId(), var33);
                        }
                     } else if (var34 != null) {
                        SENT.remove(var32.id());
                        send(var1, var32.netId(), 0.0F);
                     }

                     if (var10 <= 40.0) {
                        kill(var1, var32);
                     }
                  } else {
                     SENT.remove(var32.id());
                  }
               }
            }
         }
      }
   }

   public static double flat2(DroneFlight var0, ServerPlayer var1) {
      Vec3 var2 = var0.position();
      Vec3 var3 = JamOrigin.pos(var1);
      double var4 = var2.x - var3.x;
      double var6 = var2.z - var3.z;
      return var4 * var4 + var6 * var6;
   }

   public static boolean cmdBlocked(DroneCommandPayload var0, IPayloadContext var1) {
      return var0.command() != 2 && viewOnly(var1);
   }

   public static boolean viewOnly(IPayloadContext var0) {
      if (var0.player() instanceof ServerPlayer var1 && ChuikaMod.VIEWING.contains(var1.getUUID())) {
         return true;
      }

      return false;
   }

   private static void kill(ServerLevel var0, DroneFlight var1) {
      var1.failEngine(var0, null);
   }

   private static void send(ServerLevel var0, int var1, float var2) {
      JamPayload var3 = new JamPayload(var1, var2);

      for (ServerPlayer var5 : var0.players()) {
         PacketDistributor.sendToPlayer(var5, var3, new CustomPacketPayload[0]);
      }
   }
}
