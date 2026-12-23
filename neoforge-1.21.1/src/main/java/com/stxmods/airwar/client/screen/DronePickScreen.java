/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.screen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.network.PacketDistributor;

public class DronePickScreen extends Screen {
   private final InteractionHand hand;
   private String sig = null;
   private int count = 0;

   public DronePickScreen(InteractionHand var1) {
      super(Component.translatable("screen.airwar.pick.title"));
      this.hand = var1;
   }

   private ItemStack stack() {
      return Minecraft.getInstance().player.getItemInHand(this.hand);
   }

   private static void send(String var0) {
      PacketDistributor.sendToServer(new RemoteActionPayload(4, BlockPos.ZERO, var0), new CustomPacketPayload[0]);
   }

   protected void init() {
      send("0");
      this.sig = null;
   }

   private List<Object[]> entries() {
      ItemStack var1 = this.stack();
      ArrayList<Object[]> var2 = new ArrayList<>();
      LinkedHashSet<UUID> var3 = new LinkedHashSet<>();
      UUID var4 = (UUID)var1.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      if (var4 != null) {
         var3.add(var4);
      }

      var3.addAll((List<UUID>)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), List.of()));
      CustomData var5 = (CustomData)var1.get(DataComponents.CUSTOM_DATA);
      CompoundTag var6 = var5 == null ? null : var5.copyTag();

      for (UUID var8 : var3) {
         String var9 = var6 == null ? "" : var6.getString("air_" + var8);
         MutableComponent var10 = var9.isEmpty() ? Component.translatable("screen.airwar.pick.drone") : Component.translatable(var9);
         var2.add(new Object[]{Component.literal("").append(var10).append(Component.translatable("screen.airwar.pick.in_flight")), "F" + var8});
      }

      LinkedHashSet<String> var17 = new LinkedHashSet<>();
      ArrayList<BlockPos> var18 = new ArrayList<>();
      BlockPos var19 = (BlockPos)var1.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
      if (var19 != null) {
         var18.add(var19);
      }

      var18.addAll((List<BlockPos>)var1.getOrDefault((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of()));

      for (BlockPos var11 : var18) {
         String var12 = var11.getX() + " " + var11.getY() + " " + var11.getZ();
         if (var17.add(var12)) {
            MutableComponent var13 = Component.translatable("screen.airwar.pick.drone");

            try {
               if (Minecraft.getInstance().level.getBlockEntity(var11) instanceof DroneBlockEntity var15) {
                  var13 = Component.translatable(var15.getKind().getTranslationKey());
               }
            } catch (Exception var16) {
            }

            var2.add(new Object[]{Component.literal("").append(var13).append(Component.literal("  (" + var12.replace(' ', '/') + ")")), "P" + var12});
         }
      }

      return var2;
   }

   private void open() {
      Minecraft.getInstance().setScreen(new RemoteMapScreen(this.hand));
   }

   private void rebuild(List<Object[]> var1) {
      this.clearWidgets();
      short var2 = 260;
      int var3 = this.width / 2 - var2 / 2;
      int var4 = this.height / 2 - 40;
      int var5 = Math.min(var1.size(), 6);

      for (int var6 = 0; var6 < var5; var6++) {
         String var7 = (String)((Object[])var1.get(var6))[1];
         this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(var6 + 1 + ".  ").append((Component)((Object[])var1.get(var6))[0]), var2x -> {
            send(var7);
            this.open();
         }).bounds(var3, var4 + var6 * 24, var7.startsWith("F") ? var2 - 64 : var2, 20).build());
            if (var7.startsWith("F")) {
                this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Домой", "Home")),
                        b -> {
                            send("H" + var7.substring(1));
                            this.onClose();
                        }).bounds(var3 + var2 - 60, var4 + var6 * 24, 60, 20).build());
            }
      }

      int var8 = var4 + Math.max(var5, 1) * 24 + 8;

      this.addRenderableWidget(
         com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.pick.close"), var1x -> this.onClose())
            .bounds(var3, var8, var2, 20)
            .build()
      );
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      super.renderBackground(var1, var2, var3, var4);
      short var5 = 280;
      int var6 = this.width / 2 - var5 / 2;
      int var7 = Math.max(1, Math.min(this.count, 6));
      int var8 = this.height / 2 - 80;
      int var9 = this.height / 2 - 40 + var7 * 24 + 40;
      var1.fill(var6, var8, var6 + var5, var9, 0xF2121418);
      var1.fill(var6, var8, var6 + var5, var8 + 2, Theme.map(-12605441));
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      List<Object[]> var5 = this.entries();
      StringBuilder var6 = new StringBuilder();

      for (Object[] var8 : var5) {
         var6.append(var8[1]).append('|').append(((Component)var8[0]).getString()).append(';');
      }

      if (!var6.toString().equals(this.sig)) {
         this.sig = var6.toString();
         this.count = var5.size();
         this.rebuild(var5);
      }

      super.render(var1, var2, var3, var4);
      var1.drawCenteredString(this.font, Component.translatable("screen.airwar.pick.question"), this.width / 2, this.height / 2 - 68, -1);
      if (var5.isEmpty()) {
         var1.drawCenteredString(this.font, Component.translatable("screen.airwar.pick.none"), this.width / 2, this.height / 2 - 48, Theme.map(-36752));
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
