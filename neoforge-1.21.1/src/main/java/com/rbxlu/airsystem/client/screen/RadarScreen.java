/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.screen;

import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.content.radar.RadarContact;
import com.rbxlu.airsystem.network.payload.RadarContactsPayload;
import com.rbxlu.airsystem.network.payload.RadarQueryPayload;
import com.stxmods.airwar.util.RadarStation;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

public class RadarScreen extends Screen {
   private static final int QUERY_INTERVAL = 10;
   private static final int PANEL_WIDTH = 168;
   private static final int BACKGROUND = -267776246;
   private static final int GRID = -14792152;
   private static final int GRID_BRIGHT = -13734340;
   private static final int TEXT = -8593268;
   private static final int HOSTILE = -2074042;
   private static final int FRIENDLY = -9514753;
   private final BlockPos screenPos;
   private BlockPos origin = BlockPos.ZERO;
   private int range = 320;
   private int stations;
   private List<RadarContact> contacts = List.of();
   private int queryCooldown;
   private float sweep;

   public RadarScreen(BlockPos var1) {
      super(Component.translatable("screen.airwar.radar.title"));
      this.screenPos = var1;
   }

   public void accept(RadarContactsPayload var1) {
      this.origin = var1.origin();
      this.range = var1.range();
      this.stations = var1.stations();
      this.contacts = var1.contacts();
   }

   protected void init() {
      this.queryCooldown = 0;

      try {
         this.addRenderableWidget(RadarStation.button(0, this.screenPos, this.width, this.height));
         this.addRenderableWidget(RadarStation.button(1, this.screenPos, this.width, this.height));
         this.addRenderableWidget(RadarStation.button(2, this.screenPos, this.width, this.height));
      } catch (Throwable var1) {
      }
   }

   public void tick() {
      if (--this.queryCooldown <= 0) {
         this.queryCooldown = 10;
         PacketDistributor.sendToServer(new RadarQueryPayload(this.screenPos), new CustomPacketPayload[0]);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      this.sweep += var4 * 1.8F;
      if (this.sweep >= 360.0F) {
         this.sweep -= 360.0F;
      }

      int var5 = Math.max(60, Math.min((this.width - 168 - 60) / 2, this.height / 2 - 30));
      int var6 = 24 + var5;
      int var7 = this.height / 2;
      var1.fill(0, 0, this.width, this.height, Theme.map(-267776246));
      this.scope(var1, var6, var7, var5);
      this.blips(var1, var6, var7, var5);
      this.panel(var1, this.width - 168 - 12, Math.max(16, var7 - var5));
   }

   private void scope(GuiGraphics var1, int var2, int var3, int var4) {
      for (int var5 = 1; var5 <= 4; var5++) {
         circle(var1, var2, var3, var4 * var5 / 4, var5 == 4 ? Theme.map(-13734340) : Theme.map(-14792152));
      }

      var1.fill(var2 - var4, var3, var2 + var4, var3 + 1, Theme.map(-14792152));
      var1.fill(var2, var3 - var4, var2 + 1, var3 + var4, Theme.map(-14792152));
      double var9 = Math.toRadians((double)this.sweep);
      int var7 = var2 + (int)(Math.sin(var9) * (double)var4);
      int var8 = var3 - (int)(Math.cos(var9) * (double)var4);
      line(var1, var2, var3, var7, var8, Theme.map(-13734340));
      var1.drawString(this.font, "N", var2 - 3, var3 - var4 - 11, Theme.map(-8593268), false);
      var1.drawString(
         this.font, Component.translatable("screen.airwar.radar.range", new Object[]{this.range}), var2 - var4, var3 + var4 + 6, Theme.map(-8593268), false
      );
   }

   private void blips(GuiGraphics var1, int var2, int var3, int var4) {
      double var5 = (double)var4 / (double)this.range;

      for (RadarContact var8 : this.contacts) {
         double var9 = (double)var8.x() - ((double)this.origin.getX() + 0.5);
         double var11 = (double)var8.z() - ((double)this.origin.getZ() + 0.5);
         int var13 = var2 + (int)(var9 * var5);
         int var14 = var3 + (int)(var11 * var5);
         if (Mth.square(var13 - var2) + Mth.square(var14 - var3) <= Mth.square(var4)) {
            int var15 = var8.friendly() ? Theme.map(-9514753) : Theme.map(-2074042);
            var1.fill(var13 - 2, var14 - 2, var13 + 3, var14 + 3, var15);
            var1.fill(var13 - 1, var14 - 1, var13 + 2, var14 + 2, -1);
            double var16 = Math.toRadians((double)var8.heading());
            int var18 = var13 + (int)(-Math.sin(var16) * 8.0);
            int var19 = var14 + (int)(Math.cos(var16) * 8.0);
            line(var1, var13, var14, var18, var19, var15);
         }
      }
   }

   private void panel(GuiGraphics var1, int var2, int var3) {
      var1.drawString(this.font, this.title.copy().withStyle(ChatFormatting.BOLD), var2, var3, Theme.map(-8593268), false);
      var1.drawString(
         this.font,
         this.stations == 0
            ? Component.translatable("message.airwar.radar.no_station")
            : Component.translatable("screen.airwar.radar.stations", new Object[]{this.stations}),
         var2,
         var3 + 12,
         this.stations == 0 ? Theme.map(-2074042) : Theme.map(-13734340),
         false
      );
      var1.drawString(
         this.font, Component.translatable("screen.airwar.radar.contacts", new Object[]{this.contacts.size()}), var2, var3 + 24, Theme.map(-8593268), false
      );
      int var4 = var3 + 42;

      for (RadarContact var6 : this.contacts) {
         if (var4 > this.height - 30) {
            break;
         }

         double var7 = (double)var6.x() - ((double)this.origin.getX() + 0.5);
         double var9 = (double)var6.z() - ((double)this.origin.getZ() + 0.5);
         int var11 = Math.floorMod((int)Math.toDegrees(Math.atan2(var7, -var9)), 360);
         int var12 = (int)Math.sqrt(var7 * var7 + var9 * var9);
         MutableComponent var13 = var6.friendly()
            ? Component.translatable(var6.droneKind().getTranslationKey())
            : Component.translatable(var6.sizeClass().key());
         var1.drawString(this.font, var13, var2, var4, var6.friendly() ? Theme.map(-9514753) : Theme.map(-2074042), false);
         var1.drawString(
            this.font, Component.translatable("screen.airwar.radar.track", new Object[]{var11, var12}), var2, var4 + 10, Theme.map(-8593268), false
         );
         var1.drawString(
            this.font,
            Component.translatable("screen.airwar.radar.altitude", new Object[]{(int)var6.y(), (int)(var6.speed() * 72.0F)}),
            var2,
            var4 + 20,
            Theme.map(-8593268),
            false
         );
         var4 += 34;
      }

      if (this.contacts.isEmpty()) {
         var1.drawString(this.font, Component.translatable("screen.airwar.radar.clear"), var2, var3 + 42, Theme.map(-13734340), false);
      }
   }

   private static void circle(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      int var5 = Math.max(48, var3 * 2);

      for (int var6 = 0; var6 < var5; var6++) {
         double var7 = (double)var6 * 2.0 * Math.PI / (double)var5;
         int var9 = var1 + (int)(Math.cos(var7) * (double)var3);
         int var10 = var2 + (int)(Math.sin(var7) * (double)var3);
         var0.fill(var9, var10, var9 + 1, var10 + 1, var4);
      }
   }

   private static void line(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      int var6 = Math.max(Math.abs(var3 - var1), Math.abs(var4 - var2));

      for (int var7 = 0; var7 <= var6; var7++) {
         float var8 = var6 == 0 ? 0.0F : (float)var7 / (float)var6;
         int var9 = Math.round(Mth.lerp(var8, (float)var1, (float)var3));
         int var10 = Math.round(Mth.lerp(var8, (float)var2, (float)var4));
         var0.fill(var9, var10, var9 + 1, var10 + 1, var5);
      }
   }
}
