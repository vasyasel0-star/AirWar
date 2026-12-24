/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.screen;

import com.mojang.blaze3d.platform.NativeImage;
import com.stxmods.airwar.client.MapLink;
import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.MapColor.Brightness;
import net.neoforged.neoforge.network.PacketDistributor;

public class WorldMapScreen extends Screen {
   private static final int MAP_PIXELS = 192;
   private static final int[] ZOOM_LEVELS = new int[]{1, 2, 4, 8, 16, 32};
   public final InteractionHand hand;
   private DynamicTexture texture;
   private ResourceLocation textureId;
   public int centerX;
   public int centerZ;
   private int zoomIndex = 1;
   @Nullable
   public BlockPos marker;
   private boolean dragging;
   private double dragStartX;
   private double dragStartZ;
   private double dragMouseX;
   private double dragMouseY;
   private long copiedAt;
   public boolean needsRebuild;

   public WorldMapScreen(InteractionHand var1) {
      super(Component.translatable("screen.airwar.world_map"));
      this.hand = var1;
   }

   private int blocksPerPixel() {
      return ZOOM_LEVELS[Mth.clamp(this.zoomIndex, 0, ZOOM_LEVELS.length - 1)];
   }

   public int mapLeft() {
      return (this.width - 192) / 2;
   }

   public int mapTop() {
      return (this.height - 192) / 2 - 10;
   }

   protected void init() {
      if (this.minecraft != null && this.minecraft.player != null) {
         this.centerX = this.minecraft.player.blockPosition().getX();
         this.centerZ = this.minecraft.player.blockPosition().getZ();
      }

      this.texture = new DynamicTexture(192, 192, false);
      this.textureId = this.minecraft.getTextureManager().register("airwar_world_map", this.texture);
      this.rebuildMap();
      int var1 = this.mapTop() + 192 + 8;
      this.addRenderableWidget(
         com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.map.copy"), var1x -> this.copyMarker()).bounds(this.mapLeft(), var1, 96, 20).build()
      );
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.map.center"), var1x -> {
         if (this.minecraft != null && this.minecraft.player != null) {
            this.centerX = this.minecraft.player.blockPosition().getX();
            this.centerZ = this.minecraft.player.blockPosition().getZ();
            this.rebuildMap();
         }
      }).bounds(this.mapLeft() + 100, var1, 92, 20).build());
   }

   private void rebuildMap() {
      if (this.minecraft != null && this.minecraft.level != null && this.texture != null) {
         NativeImage var1 = this.texture.getPixels();
         if (var1 != null) {
            int var2 = this.blocksPerPixel();
            byte var3 = 96;
            ClientLevel var4 = this.minecraft.level;
            MutableBlockPos var5 = new MutableBlockPos();

            for (int var6 = 0; var6 < 192; var6++) {
               for (int var7 = 0; var7 < 192; var7++) {
                  int var8 = this.centerX + (var6 - var3) * var2;
                  int var9 = this.centerZ + (var7 - var3) * var2;
                  int var10 = var4.getHeight(Types.WORLD_SURFACE, var8, var9);
                  if (var10 <= var4.getMinBuildHeight() + 1) {
                     var1.setPixelRGBA(var6, var7, Theme.map(-15064272));
                  } else {
                     var5.set(var8, var10 - 1, var9);
                     MapColor var11 = var4.getBlockState(var5).getMapColor(var4, var5);
                     if (var11 == MapColor.NONE) {
                        var1.setPixelRGBA(var6, var7, Theme.map(-15064272));
                     } else {
                        int var12 = var4.getHeight(Types.WORLD_SURFACE, var8, var9 - var2);
                        Brightness var13;
                        if (var10 > var12) {
                           var13 = Brightness.HIGH;
                        } else if (var10 < var12) {
                           var13 = Brightness.LOW;
                        } else {
                           var13 = Brightness.NORMAL;
                        }

                        var1.setPixelRGBA(var6, var7, var11.calculateRGBColor(var13));
                     }
                  }
               }
            }

            this.texture.upload();
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.needsRebuild) {
         this.needsRebuild = false;
         this.rebuildMap();
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      int var5 = this.mapLeft();
      int var6 = this.mapTop();
      var1.fill(var5 - 3, var6 - 3, var5 + 192 + 3, var6 + 192 + 3, Theme.map(-14535606));
      var1.fill(var5 - 1, var6 - 1, var5 + 192 + 1, var6 + 192 + 1, Theme.map(-16051942));
      if (this.textureId != null) {
         var1.blit(this.textureId, var5, var6, 0.0F, 0.0F, 192, 192, 192, 192);
      }

      this.drawGrid(var1, var5, var6);
      this.drawPlayerMarker(var1, var5, var6);
      this.drawTargetMarker(var1, var5, var6);
      var1.drawCenteredString(this.font, this.title, this.width / 2, var6 - 26, -1);
      var1.drawCenteredString(
         this.font, Component.translatable("screen.airwar.map.scale", new Object[]{this.blocksPerPixel()}), this.width / 2, var6 - 14, Theme.map(-3615003)
      );
      BlockPos var7 = this.toWorld((double)var2, (double)var3);
      if (var7 != null) {
         var1.drawCenteredString(
            this.font, Component.literal(var7.getX() + " " + var7.getY() + " " + var7.getZ()), this.width / 2, var6 + 192 + 34, Theme.map(-1642761)
         );
      }

      if (this.marker != null) {
         var1.drawCenteredString(
            this.font,
            Component.translatable("screen.airwar.map.marked", new Object[]{this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ()})
               .withStyle(ChatFormatting.GOLD),
            this.width / 2,
            var6 + 192 + 46,
            -22016
         );
      }

      if (System.currentTimeMillis() - this.copiedAt < 2000L) {
         var1.drawCenteredString(
            this.font,
            Component.translatable("screen.airwar.map.copied").withStyle(ChatFormatting.GREEN),
            this.width / 2,
            var6 + 192 + 58,
            Theme.map(-10690400)
         );
      } else {
         var1.drawCenteredString(
            this.font,
            Component.translatable("screen.airwar.map.hint").withStyle(ChatFormatting.DARK_GRAY),
            this.width / 2,
            var6 + 192 + 58,
            Theme.map(-7829368)
         );
      }
   }

   private void drawGrid(GuiGraphics var1, int var2, int var3) {
      int var4 = this.blocksPerPixel();
      int var5 = 64 / var4;
      if (var5 < 8) {
         var5 = 16;
      }

      for (int var6 = var5; var6 < 192; var6 += var5) {
         var1.fill(var2 + var6, var3, var2 + var6 + 1, var3 + 192, Theme.map(587202559));
         var1.fill(var2, var3 + var6, var2 + 192, var3 + var6 + 1, Theme.map(587202559));
      }
   }

   private void drawPlayerMarker(GuiGraphics var1, int var2, int var3) {
      if (this.minecraft != null && this.minecraft.player != null) {
         int var4 = this.blocksPerPixel();
         int var5 = var2 + 96 + (this.minecraft.player.blockPosition().getX() - this.centerX) / var4;
         int var6 = var3 + 96 + (this.minecraft.player.blockPosition().getZ() - this.centerZ) / var4;
         if (var5 >= var2 && var5 <= var2 + 192 && var6 >= var3 && var6 <= var3 + 192) {
            var1.fill(var5 - 2, var6 - 2, var5 + 3, var6 + 3, -1);
            var1.fill(var5 - 1, var6 - 1, var5 + 2, var6 + 2, Theme.map(-14518273));
         }
      }
   }

   private void drawTargetMarker(GuiGraphics var1, int var2, int var3) {
      if (this.marker != null) {
         int var4 = this.blocksPerPixel();
         int var5 = var2 + 96 + (this.marker.getX() - this.centerX) / var4;
         int var6 = var3 + 96 + (this.marker.getZ() - this.centerZ) / var4;
         if (var5 >= var2 && var5 <= var2 + 192 && var6 >= var3 && var6 <= var3 + 192) {
            var1.fill(var5 - 5, var6, var5 + 6, var6 + 1, Theme.map(-53200));
            var1.fill(var5, var6 - 5, var5 + 1, var6 + 6, Theme.map(-53200));
            var1.fill(var5 - 2, var6 - 2, var5 + 3, var6 + 3, Theme.map(1627336752));
         }
      }
   }

   @Nullable
   public BlockPos toWorld(double var1, double var3) {
      int var5 = this.mapLeft();
      int var6 = this.mapTop();
      if (var1 < (double)var5 || var1 >= (double)(var5 + 192) || var3 < (double)var6 || var3 >= (double)(var6 + 192)) {
         return null;
      } else if (this.minecraft != null && this.minecraft.level != null) {
         int var7 = this.blocksPerPixel();
         int var8 = this.centerX + ((int)var1 - var5 - 96) * var7;
         int var9 = this.centerZ + ((int)var3 - var6 - 96) * var7;
         int var10 = this.minecraft.level.getHeight(Types.WORLD_SURFACE, var8, var9);
         return new BlockPos(var8, var10, var9);
      } else {
         return null;
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0) {
         BlockPos var6 = this.toWorld(var1, var3);
         if (var6 != null) {
            this.marker = var6;
            PacketDistributor.sendToServer(new RemoteActionPayload(2, var6, this.hand.name()), new CustomPacketPayload[0]);
            MapLink.afterMark(this);
            return true;
         }
      }

      if (var5 == 1) {
         this.dragging = true;
         this.dragMouseX = var1;
         this.dragMouseY = var3;
         this.dragStartX = (double)this.centerX;
         this.dragStartZ = (double)this.centerZ;
         return true;
      } else {
         return super.mouseClicked(var1, var3, var5);
      }
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      if (this.dragging && var5 == 1) {
         int var10 = this.blocksPerPixel();
         this.centerX = (int)(this.dragStartX - (var1 - this.dragMouseX) * (double)var10);
         this.centerZ = (int)(this.dragStartZ - (var3 - this.dragMouseY) * (double)var10);
         this.needsRebuild = true;
         return true;
      } else {
         return super.mouseDragged(var1, var3, var5, var6, var8);
      }
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      if (var5 == 1) {
         this.dragging = false;
      }

      return super.mouseReleased(var1, var3, var5);
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      int var9 = this.zoomIndex;
      this.zoomIndex = Mth.clamp(this.zoomIndex - (int)Math.signum(var7), 0, ZOOM_LEVELS.length - 1);
      if (var9 != this.zoomIndex) {
         this.needsRebuild = true;
      }

      return true;
   }

   public void copyMarker() {
      if (this.marker != null && this.minecraft != null) {
         this.minecraft.keyboardHandler.setClipboard(this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ());
         this.copiedAt = System.currentTimeMillis();
      }
   }

   public void removed() {
      if (this.textureId != null && this.minecraft != null) {
         this.minecraft.getTextureManager().release(this.textureId);
      }

      if (this.texture != null) {
         this.texture.close();
      }

      super.removed();
   }

   public boolean isPauseScreen() {
      return false;
   }
}
