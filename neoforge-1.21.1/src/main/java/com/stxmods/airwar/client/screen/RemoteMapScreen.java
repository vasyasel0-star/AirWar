/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.screen;

import com.rbxlu.airsystem.client.screen.WorldMapScreen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class RemoteMapScreen extends WorldMapScreen {
   private boolean requireTarget = true;
   private Button modeButton;
   private EditBox coordBox;

   public RemoteMapScreen(InteractionHand var1) {
      super(var1);
   }

   @Override
   public int mapTop() {
      return this.height < 300 ? Math.max(30, (this.height - 192) / 2) : Math.max(30, (this.height - 296) / 2 + 30);
   }

   private ItemStack remote() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return var1 == null ? ItemStack.EMPTY : var1.getItemInHand(this.hand);
   }

   private Component modeLabel() {
      return Component.translatable(this.requireTarget ? "screen.airwar.map.mode_target" : "screen.airwar.map.mode_free");
   }

   @Override
   protected void init() {
      super.init();

      try {
         ItemStack var1 = this.remote();
         Boolean var2 = (Boolean)var1.get((DataComponentType)ModDataComponents.REQUIRE_TARGET.get());
         if (var2 != null) {
            this.requireTarget = var2;
         }

         ModDataComponents.TargetPoint var3 = (ModDataComponents.TargetPoint)var1.get((DataComponentType)ModDataComponents.TARGET_POINT.get());
         if (var3 != null && this.marker == null) {
            this.marker = var3.pos();
         }
      } catch (Throwable var9) {
      }

      int var10 = this.width / 2;
      int var11 = var10 - 148;
      int var12 = this.mapTop() + 198;
      int var4 = this.mapTop() + 240;
      boolean side = this.height < 300;
      int sw = Math.max(100, Math.min(150, (this.width - 192) / 2 - 8));
      int sx = this.mapLeft() + 192 + 6;
      int var5 = 0;

      for (GuiEventListener var7 : this.children()) {
         if (var7 instanceof Button) {
            Button var8 = (Button)var7;
            if (var5 == 0) {
               var8.visible = false;
               var8.active = false;
            } else if (var5 == 1) {
               var8.setX(side ? sx : var11 + 246);
               var8.setY(side ? this.mapTop() + 44 : var12);
               var8.setWidth(side ? sw : 50);
            }

            var5++;
         }
      }

      this.coordBox = new EditBox(this.font, side ? sx : var11, side ? this.mapTop() : var12, side ? sw : 186, 20, Component.translatable("screen.airwar.remote.coordinates"));
      this.coordBox.setMaxLength(40);
      this.coordBox.setHint(Component.literal("x y z"));
      if (this.marker != null) {
         this.coordBox.setValue(this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ());
      }

      this.addRenderableWidget(this.coordBox);
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.airwar.map.apply"), var1x -> this.applyManual()).bounds(side ? sx : var11 + 188, side ? this.mapTop() + 22 : var12, side ? sw : 56, 20).build()
      );
      this.modeButton = Button.builder(this.modeLabel(), var1x -> this.toggleMode()).bounds(side ? sx : var11, side ? this.mapTop() + 68 : var4, side ? sw : 140, 20).build();
      this.addRenderableWidget(this.modeButton);
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.airwar.map.launch"), var1x -> this.launch()).bounds(side ? sx : var11 + 142, side ? this.mapTop() + 92 : var4, side ? sw : 154, 20).build()
      );
   }

   private void applyManual() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      String[] var2 = this.coordBox.getValue().trim().split("[^-0-9]+");
      int[] var3 = new int[3];
      int var4 = 0;

      for (String var8 : var2) {
         if (!var8.isEmpty() && !var8.equals("-")) {
            try {
               if (var4 < 3) {
                  var3[var4] = Integer.parseInt(var8);
               }

               var4++;
            } catch (NumberFormatException var10) {
               var4 = -100;
               break;
            }
         }
      }

      if (var4 != 2 && var4 != 3) {
         if (var1 != null) {
            var1.displayClientMessage(Component.translatable("screen.airwar.remote.bad_coordinates"), true);
         }
      } else {
         int var11 = var3[0];
         int var12 = var4 == 3 ? var3[1] : 64;
         int var13 = var4 == 3 ? var3[2] : var3[1];
         BlockPos var14 = new BlockPos(var11, var12, var13);
         this.marker = var14;
         this.centerX = var11;
         this.centerZ = var13;
         this.needsRebuild = true;
         this.coordBox.setValue(var11 + " " + var12 + " " + var13);
         PacketDistributor.sendToServer(new RemoteActionPayload(0, var14, this.hand.name()), new CustomPacketPayload[0]);
         if (var1 != null) {
            var1.displayClientMessage(Component.translatable("message.airwar.map.target_sent", new Object[]{var11, var12, var13}), true);
         }
      }
   }

   private void toggleMode() {
      this.requireTarget = !this.requireTarget;
      PacketDistributor.sendToServer(new RemoteActionPayload(3, BlockPos.ZERO, this.requireTarget ? "1" : "0"), new CustomPacketPayload[0]);
      this.modeButton.setMessage(this.modeLabel());
   }

   private void launch() {
      if (this.requireTarget && this.marker == null) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 != null) {
            var1.displayClientMessage(Component.translatable("message.airwar.remote.error_no_target"), true);
         }
      } else {
         PacketDistributor.sendToServer(new RemoteActionPayload(1, BlockPos.ZERO, this.hand.name()), new CustomPacketPayload[0]);
         this.onClose();
      }
   }

   @Override
   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0) {
         BlockPos var6 = this.toWorld(var1, var3);
         if (var6 != null) {
            this.marker = var6;
            this.coordBox.setValue(var6.getX() + " " + var6.getY() + " " + var6.getZ());
            PacketDistributor.sendToServer(new RemoteActionPayload(0, var6, this.hand.name()), new CustomPacketPayload[0]);
            return true;
         }
      }

      return super.mouseClicked(var1, var3, var5);
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if ((var1 == 257 || var1 == 335) && this.coordBox != null && this.coordBox.isFocused()) {
         this.applyManual();
         return true;
      } else {
         return super.keyPressed(var1, var2, var3);
      }
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      super.renderBackground(var1, var2, var3, var4);
      int var5 = this.mapLeft();
      int var6 = this.mapTop();
      int var7 = this.width / 2 - 154;
      int var8 = this.width / 2 + 154;
      int var9 = var6 - 30;
      int var10 = var6 + 266;
      var1.fill(var7 - 1, var9 - 1, var8 + 1, var10 + 1, Theme.map(-14535606));
      var1.fill(var7, var9, var8, var10, Theme.map(-267380958));
      var1.fill(var7, var9, var8, var9 + 3, Theme.map(-12605441));
      var1.fill(var7 + 4, var6 + 195, var8 - 4, var6 + 196, Theme.map(-14535606));
      var1.fill(var7 + 4, var6 + 237, var8 - 4, var6 + 238, Theme.map(-14535606));
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      if (this.marker == null && this.toWorld((double)var2, (double)var3) == null) {
         var1.drawCenteredString(this.font, Component.translatable("screen.airwar.map.no_target"), this.width / 2, this.mapTop() + 226, Theme.map(-3615003));
      }
   }
}
