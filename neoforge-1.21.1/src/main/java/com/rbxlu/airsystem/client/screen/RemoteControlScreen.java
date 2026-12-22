/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.screen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class RemoteControlScreen extends Screen {
   private static final int PANEL_WIDTH = 200;
   private static final int PANEL_HEIGHT = 154;
   private final InteractionHand hand;
   private EditBox coordinatesBox;
   private Button startButton;
   private Button modeButton;
   private Button pasteButton;
   private Button saveButton;
   private boolean requireTarget = true;
   @Nullable
   private Component status;
   private int statusColor = -1;

   public RemoteControlScreen(InteractionHand var1) {
      super(Component.translatable("screen.airwar.remote"));
      this.hand = var1;
   }

   private boolean compact() {
      return this.height < 164;
   }

   private int panelW() {
      return 200;
   }

   private int panelH() {
      return this.compact() ? 132 : 154;
   }

   private int ry(int normal, int compactValue) {
      return this.compact() ? compactValue : normal;
   }

   private int left() {
      return (this.width - this.panelW()) / 2;
   }

   private int top() {
      return Math.max(2, (this.height - this.panelH()) / 2);
   }

   protected void init() {
      int var1 = this.left();
      int var2 = this.top();
      Boolean var3 = (Boolean)this.remoteStack().get((DataComponentType)ModDataComponents.REQUIRE_TARGET.get());
      this.requireTarget = var3 == null || var3;
      this.modeButton = com.stxmods.airwar.client.ui.FlatButton.flat(this.modeLabel(), var1x -> this.toggleMode()).bounds(var1 + 10, var2 + this.ry(30, 26), 180, this.ry(18, 16)).build();
      this.addRenderableWidget(this.modeButton);
      this.coordinatesBox = new EditBox(this.font, var1 + 10, var2 + this.ry(72, 62), 180, this.ry(18, 16), Component.translatable("screen.airwar.remote.coordinates"));
      this.coordinatesBox.setMaxLength(48);
      this.coordinatesBox.setHint(Component.literal("x y z"));
      ModDataComponents.TargetPoint var4 = this.savedTarget();
      if (var4 != null) {
         this.coordinatesBox.setValue(var4.toString());
      }

      this.addRenderableWidget(this.coordinatesBox);
      this.pasteButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.remote.paste"), var1x -> this.pasteFromClipboard())
         .bounds(var1 + 10, var2 + this.ry(94, 80), 88, this.ry(18, 16))
         .build();
      this.addRenderableWidget(this.pasteButton);
      this.saveButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.remote.save"), var1x -> this.saveTarget())
         .bounds(var1 + 102, var2 + this.ry(94, 80), 88, this.ry(18, 16))
         .build();
      this.addRenderableWidget(this.saveButton);
      this.startButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.remote.start"), var1x -> this.start())
         .bounds(var1 + 10, var2 + this.ry(116, 98), 180, this.ry(22, 18))
         .build();
      this.addRenderableWidget(this.startButton);
      this.applyMode();
      this.setInitialFocus(this.coordinatesBox);
   }

   private Component modeLabel() {
      return Component.translatable(this.requireTarget ? "screen.airwar.remote.mode_target" : "screen.airwar.remote.mode_free");
   }

   private void toggleMode() {
      this.requireTarget = !this.requireTarget;
      PacketDistributor.sendToServer(new RemoteActionPayload(3, BlockPos.ZERO, this.requireTarget ? "1" : "0"), new CustomPacketPayload[0]);
      this.applyMode();
   }

   private void applyMode() {
      this.modeButton.setMessage(this.modeLabel());
      this.coordinatesBox.setEditable(this.requireTarget);
      this.coordinatesBox.visible = this.requireTarget;
      this.pasteButton.visible = this.requireTarget;
      this.saveButton.visible = this.requireTarget;
      this.status = null;
   }

   private ItemStack remoteStack() {
      return this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getItemInHand(this.hand) : ItemStack.EMPTY;
   }

   @Nullable
   private ModDataComponents.TargetPoint savedTarget() {
      return (ModDataComponents.TargetPoint)this.remoteStack().get((DataComponentType)ModDataComponents.TARGET_POINT.get());
   }

   private void pasteFromClipboard() {
      if (this.minecraft != null) {
         String var1 = this.minecraft.keyboardHandler.getClipboard();
         if (var1 != null && !var1.isBlank()) {
            this.coordinatesBox.setValue(var1.trim());
            this.setStatus("screen.airwar.remote.pasted", Theme.map(-11141291));
         } else {
            this.setStatus("screen.airwar.remote.clipboard_empty", Theme.map(-43691));
         }
      }
   }

   @Nullable
   private BlockPos parseCoordinates(String var1) {
      String var2 = var1.replace("/tp", " ").replace(",", " ").replace("[", " ").replace("]", " ").replace("~", " ").trim();
      String[] var3 = var2.split("\\s+");
      if (var3.length < 3) {
         return null;
      } else {
         try {
            int var4 = (int)Math.floor(Double.parseDouble(var3[var3.length - 3]));
            int var5 = (int)Math.floor(Double.parseDouble(var3[var3.length - 2]));
            int var6 = (int)Math.floor(Double.parseDouble(var3[var3.length - 1]));
            return new BlockPos(var4, var5, var6);
         } catch (NumberFormatException var7) {
            return null;
         }
      }
   }

   private boolean saveTarget() {
      BlockPos var1 = this.parseCoordinates(this.coordinatesBox.getValue());
      if (var1 == null) {
         this.setStatus("screen.airwar.remote.bad_coordinates", Theme.map(-43691));
         return false;
      } else {
         PacketDistributor.sendToServer(new RemoteActionPayload(0, var1, this.hand.name()), new CustomPacketPayload[0]);
         this.setStatus("screen.airwar.remote.saved", Theme.map(-11141291));
         return true;
      }
   }

   private void start() {
      if (!this.requireTarget || this.saveTarget()) {
         PacketDistributor.sendToServer(new RemoteActionPayload(1, BlockPos.ZERO, this.hand.name()), new CustomPacketPayload[0]);
         this.onClose();
      }
   }

   private void setStatus(String var1, int var2) {
      this.status = Component.translatable(var1);
      this.statusColor = var2;
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      // the panel is drawn with the background, so the 1.21 menu blur stays behind it
      super.renderBackground(var1, var2, var3, var4);
      this.renderPanel(var1);
   }

   private void renderPanel(GuiGraphics var1) {
      int var2 = this.left();
      int var3 = this.top();
      var1.fill(var2 - 1, var3 - 1, var2 + this.panelW() + 1, var3 + this.panelH() + 1, 0x33FFFFFF);
      var1.fill(var2, var3, var2 + this.panelW(), var3 + this.panelH(), 0xF2121418);
      var1.fill(var2 + 10, var3 + this.ry(19, 13), var2 + this.panelW() - 10, var3 + this.ry(20, 14), Theme.map(0xFF5AA9FF));
      var1.drawCenteredString(this.font, this.title, var2 + this.panelW() / 2, var3 + this.ry(6, 3), Theme.map(-2039584));
      BlockPos var4 = (BlockPos)this.remoteStack().get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
      UUID var5 = (UUID)this.remoteStack().get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
      MutableComponent var6;
      if (var5 != null) {
         var6 = Component.translatable("screen.airwar.remote.drone_in_flight").withStyle(ChatFormatting.AQUA);
      } else if (var4 != null) {
         var6 = Component.translatable("screen.airwar.remote.drone_connected").withStyle(ChatFormatting.GREEN);
      } else {
         var6 = Component.translatable("screen.airwar.remote.drone_missing").withStyle(ChatFormatting.RED);
      }

      var1.drawString(this.font, var6, var2 + 10, var3 + this.ry(22, 16), -1, false);
      ModDataComponents.TargetPoint var7 = this.savedTarget();
      MutableComponent var8 = !this.requireTarget
         ? Component.translatable("screen.airwar.remote.target_not_needed").withStyle(ChatFormatting.AQUA)
         : (
            var7 != null
               ? Component.translatable("screen.airwar.remote.current_target", new Object[]{var7.toString()}).withStyle(ChatFormatting.GOLD)
               : Component.translatable("screen.airwar.remote.no_target").withStyle(ChatFormatting.GRAY)
         );
      var1.drawString(this.font, var8, var2 + 10, var3 + this.ry(54, 44), -1, false);
      var1.drawString(
         this.font,
         Component.translatable(this.requireTarget ? "screen.airwar.remote.coordinates" : "screen.airwar.remote.manual_hint"),
         var2 + 10,
         var3 + this.ry(63, 54),
         Theme.map(-5592406),
         false
      );
      if (this.status != null) {
         var1.drawCenteredString(this.font, this.status, var2 + this.panelW() / 2, var3 + this.ry(142, 120), this.statusColor);
      } else {
         var1.drawCenteredString(
            this.font, Component.translatable("screen.airwar.remote.hint").withStyle(ChatFormatting.DARK_GRAY), var2 + this.panelW() / 2, var3 + this.ry(142, 120), Theme.map(-8947849)
         );
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
