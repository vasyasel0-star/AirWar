/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.screen;

import com.stxmods.airwar.client.KeyBinds;
import com.mojang.blaze3d.systems.RenderSystem;
import com.stxmods.airwar.chuika.ChuikaClient;
import com.stxmods.airwar.chuika.JamClient;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
import com.stxmods.airwar.client.FeedUi;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.HornetClient;
import com.stxmods.airwar.client.KeyboardAcroClient;
import com.stxmods.airwar.client.MouseAcro;
import com.stxmods.airwar.client.PadInput;
import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.stxmods.airwar.util.AcroQuat;
import com.rbxlu.airsystem.util.AirSystemConfig;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class DroneFeedScreen extends Screen {
   private static final int HUD_COLOR = -9444753;
   private static final int HUD_DIM = -12809156;
   private static final int WARN_COLOR = -43691;
   private final int netId;
   private Button manualButton;
   private Button lookButton;
   private Button landButton;
   private int lastInputMask = -1;
   private boolean freeLook;
   @Nullable
   private Boolean angleMode;
   private int missingTicks;
   private Button destructButton;
   private long destructArmed;

   public DroneFeedScreen(int var1) {
      super(Component.translatable("screen.airwar.drone_feed"));
      this.netId = var1;
   }

   public boolean freeLook() {
      return this.freeLook;
   }

   private boolean angleMode(ClientDroneStore.ClientDrone var1) {
      if (this.angleMode == null) {
         QuadSpec var2 = QuadSpec.of(var1.kind());
         this.angleMode = var2 != null && var2.selfLevel();
      }

      return this.angleMode;
   }

   @Nullable
   public int netId() {
       return this.netId;
   }

    private ClientDroneStore.ClientDrone lastSeen;
    private int goneTicks;
    public boolean signalLost;

    public ClientDroneStore.ClientDrone drone() {
        ClientDroneStore.ClientDrone now = ClientDroneStore.byNetId(this.netId);
        if (now != null) {
            this.lastSeen = now;
        }
        return this.lastSeen;
    }

   protected void init() {
      int var1 = this.width / 2;
      this.manualButton = com.stxmods.airwar.client.ui.FlatButton.flat(this.manualLabel(), var1x -> this.command(0)).bounds(var1 - 80, 8, 160, 20).build();
      this.addRenderableWidget(this.manualButton);
      ClientDroneStore.ClientDrone var2 = this.drone();
      boolean var3 = var2 != null && (var2.kind().hasWarhead() || var2.kind().getRole() == DroneKind.Role.STRIKE || var2.kind() == DroneKind.BABA_YAGA);
      if (var3) {
         this.addRenderableWidget(
            com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable(var2.kind() == DroneKind.BABA_YAGA ? "screen.airwar.feed.drop" : "screen.airwar.feed.strike"), var1x -> this.command(1)).bounds(var1 + 84, 8, 70, 20).build()
         );
      }

      if (var2 != null && var2.kind() == DroneKind.BABA_YAGA) {
         this.addRenderableWidget(
            com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.feed.strike"), var1x -> this.command(8)).bounds(var1 + 84, 56, 70, 20).build()
         );
      }

      this.addRenderableWidget(
         com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.feed.disconnect"), var1x -> this.pendingClose = true).bounds(var1 - 154, 8, 70, 20).build()
      );
      if (var2 != null && var2.kind().canRecover()) {
         this.landButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.feed.land"), var1x -> this.command(4)).bounds(var1 - 154, 32, 70, 20).build();
         this.addRenderableWidget(this.landButton);
      }

      this.lookButton = com.stxmods.airwar.client.ui.FlatButton.flat(this.lookLabel(), var1x -> {
         com.stxmods.airwar.client.GimbalCam.toggle(this, this.drone());
         var1x.setMessage(this.lookLabel());
      }).bounds(var1 + 84, 32, 70, 20).build();
      this.addRenderableWidget(this.lookButton);
      this.lookButton.visible = this.drone() == null || !this.drone().kind().getId().startsWith("fpv");

      this.destructButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("screen.airwar.feed.self_destruct"), var1x -> {
         long var2x = System.currentTimeMillis();
         if (this.destructArmed != 0L && var2x - this.destructArmed < 3000L) {
            this.destructArmed = 0L;
            var1x.setMessage(Component.translatable("screen.airwar.feed.self_destruct"));
            this.command(3);
         } else {
            this.destructArmed = var2x;
            var1x.setMessage(Component.translatable("screen.airwar.feed.self_destruct_confirm"));
         }
      }).bounds(var1 - 154, 56, 70, 20).build();
      this.addRenderableWidget(this.destructButton);
      FeedUi.arrange(this, super.font, super.width);
   }



   private Component manualLabel() {
      ClientDroneStore.ClientDrone var1 = this.drone();
      return Component.translatable(var1 != null && var1.manual() ? "screen.airwar.feed.manual_on" : "screen.airwar.feed.manual_off");
   }

   private Component lookLabel() {
      return Component.translatable(com.stxmods.airwar.client.GimbalCam.active() ? "screen.airwar.feed.look_free" : "screen.airwar.feed.look_locked");
   }

   private void command(int var1) {
      PacketDistributor.sendToServer(new DroneCommandPayload(this.netId, var1), new CustomPacketPayload[0]);
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   private boolean pendingClose;

   public void tick() {
        if (this.lastSeen != null && ClientDroneStore.byNetId(this.netId) == null && ++this.goneTicks > 50) {
            this.onClose();
            return;
        }
        if (this.pendingClose) {
            this.pendingClose = false;
            this.onClose();
            return;
        }
      com.stxmods.airwar.client.GimbalCam.tick(this, this.drone());
        HornetClient.tick(this.drone());
      FlightMode.screenTick();
      com.stxmods.airwar.client.PilotHud.tick(this, this.drone());
      if (this.destructArmed != 0L && System.currentTimeMillis() - this.destructArmed >= 3000L) {
         this.destructArmed = 0L;
         this.destructButton.setMessage(Component.translatable("screen.airwar.feed.self_destruct"));
      }

      ClientDroneStore.ClientDrone var1 = this.drone();
      if (var1 == null) {
         if (++this.missingTicks > 40) {
            this.onClose();
         }

         FeedUi.arrange(this, super.font, super.width);
      } else {
         this.missingTicks = 0;
         if (this.manualButton != null) {
            this.manualButton.setMessage(this.manualLabel());
            this.manualButton.active = !var1.state().isRecovering();
         }


         if (this.landButton != null) {
            this.landButton.active = !var1.state().isRecovering() && !var1.engineDead();
         }

         if (!this.freeLook && this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.setYRot(var1.lerpYaw(1.0F));
            this.minecraft.player.setXRot(var1.lerpPitch(1.0F));
         }

         this.sendInput(var1);
         FeedUi.arrange(this, super.font, super.width);
      }
   }

   private void sendInput(ClientDroneStore.ClientDrone var1) {
      if (!ChuikaClient.isChuika(this)) {
         if (var1.manual() && this.minecraft != null) {
            long var2 = this.minecraft.getWindow().getWindow();
            int var4 = 0;
            boolean quad = QuadSpec.of(var1.kind()) != null;
            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 0)))) {
               var4 |= 1;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 2)))) {
               var4 |= 4;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 1)))) {
               var4 |= 2;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 3)))) {
               var4 |= 8;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 4)))) {
               var4 |= 16;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 5)))) {
               var4 |= 32;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 6)))) {
               var4 |= 64;
            }

            if (PadInput.keyDown(var2, KeyBinds.get(KeyBinds.move(quad, 7)))) {
               var4 |= 128;
            }

            if (this.angleMode(var1)) {
               var4 |= 256;
            }

            var4 = KeyboardAcroClient.tag(FlightMode.apply(var4, var1.lerpYaw(1.0F), var1.lerpPitch(1.0F), var1.kind(), this.netId), var1);
            if (var4 != AcroQuat.force(this.lastInputMask, var4)) {
               this.lastInputMask = var4;
               PacketDistributor.sendToServer(new DroneInputPayload(this.netId, var4), new CustomPacketPayload[0]);
            }
         } else {
            if (this.lastInputMask != 0) {
               this.lastInputMask = 0;
               PacketDistributor.sendToServer(new DroneInputPayload(this.netId, 0), new CustomPacketPayload[0]);
            }
         }
      }
   }

   private static boolean isKeyDown(long var0, int var2) {
      return GLFW.glfwGetKey(var0, var2) == 1;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
        if (this.lookButton != null) this.lookButton.setMessage(this.lookLabel());
        com.stxmods.airwar.client.FeedWeather.render(var1, var4);
        com.stxmods.airwar.client.ui.SignalLost.background(var1);
        if (com.stxmods.airwar.chuika.ChuikaClient.isChuika(this)) {
            for (net.minecraft.client.gui.components.events.GuiEventListener hideChild : this.children()) {
                if (hideChild instanceof net.minecraft.client.gui.components.AbstractWidget) {
                    ((net.minecraft.client.gui.components.AbstractWidget)hideChild).visible = false;
                    ((net.minecraft.client.gui.components.AbstractWidget)hideChild).active = false;
                }
            }
        }
      com.stxmods.airwar.client.PilotHud.buttons(this);
      super.render(var1, var2, var3, var4);
        if (com.stxmods.airwar.chuika.ChuikaClient.isChuika(this)) {
            var1.drawCenteredString(this.font, net.minecraft.network.chat.Component.translatable("screen.airwar.chuika.exit_hint"), this.width / 2, this.height - 13, 0xFFFFFFFF);
        }
      ClientDroneStore.ClientDrone var5 = this.drone();
      if (var5 == null) {
         FeedUi.hint(
            var1,
            this.font,
            Component.translatable("screen.airwar.feed.no_signal").withStyle(ChatFormatting.BOLD),
            this.width / 2,
            this.height / 2,
            Theme.map(-43691)
         );
      } else {
         FlightMode.drawOverlay(var1, super.width, super.height, var5);
         this.renderFrame(var1, var5);
         this.renderTelemetry(var1, var5);
         this.renderHeading(var1, var5);
         this.renderReticle(var1);
         if (var5.manual() && com.stxmods.airwar.content.drone.QuadSpec.of(var5.kind()) != null) {
            this.renderSticks(var1, var5);
         }
         com.stxmods.airwar.client.PilotHud.draw(var1, this.font, this.width, this.height, this, var5);
      }
       com.stxmods.airwar.client.ui.SignalLost.text(var1);
    }

   private void renderSticks(GuiGraphics var1, ClientDroneStore.ClientDrone var2) {
      if (!ChuikaClient.isChuika(this)) {
         int var3 = this.width - 30 - 127;
         byte var4 = 84;
         Component hintMode = Component.translatable("screen.airwar.feed.hint_mode", KeyBinds.name(KeyBinds.get(8)));
         float hintScale = 0.75F;
         int hintW = Math.round((float)this.font.width(hintMode) * hintScale);
         int hintX = Math.min(var3 + 92, this.width - 30 - hintW);
         var1.pose().pushPose();
         var1.pose().translate((float)hintX, (float)(var4 - 11), 0.0F);
         var1.pose().scale(hintScale, hintScale, 1.0F);
         if (com.stxmods.airwar.client.PilotPrefs.hints()) {
             var1.drawString(this.font, hintMode, 0, 0, Theme.map(-1184275));
         }
         var1.pose().popPose();
         this.line(var1, var3, var4, "screen.airwar.feed.throttle", Math.round(Mth.clamp(var2.throttle(), 0.0F, 1.0F) * 100.0F) + " %");
         this.line(
            var1,
            var3,
            var4 + 11,
            "screen.airwar.feed.flight_mode",
            Component.translatable(this.angleMode(var2) ? FlightMode.angleKey() : MouseAcro.acroKey()).getString()
         );
         int var5 = this.width - 30;
         int var6 = var4 + 26;
         int var7 = var6 + 60;
         var1.fill(var5 - 4, var6, var5, var7, Theme.map(-4934476));
         int var8 = var7 - Math.round(Mth.clamp(var2.throttle(), 0.0F, 1.0F) * (float)(var7 - var6));
         var1.fill(var5 - 4, var8, var5, var7, Theme.map(-1184275));
      }
   }

   private void renderFrame(GuiGraphics var1, ClientDroneStore.ClientDrone var2) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var1.blit(
         ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/feed_vignette.png"), 0, 0, this.width, this.height, 0.0F, 0.0F, 512, 512, 512, 512
      );
      if (!JamClient.locked()) {
         byte var3 = 24;
         int var4 = this.width - var3;
         int var5 = this.height - var3;
         byte var6 = 22;
         this.drawCorner(var1, var3, var3, var6, 1, 1);
         this.drawCorner(var1, var4, var3, var6, -1, 1);
         this.drawCorner(var1, var3, var5, var6, 1, -1);
         this.drawCorner(var1, var4, var5, var6, -1, -1);
         if (var2.age() / 10 % 2 == 0) {
            var1.fill(var3 + 4, var3 - -4, var3 + 10, var3 - -10, Theme.map(-43691));
         }

         var1.drawString(this.font, Component.literal("REC"), var3 + 14, var3 - -3, Theme.map(-43691), false);
         var1.drawString(
            this.font, Component.translatable(var2.kind().getTranslationKey()).withStyle(ChatFormatting.BOLD), var3, var5 + 6, Theme.map(-1184275), false
         );
      }
   }

   private void drawCorner(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6) {
      byte var7 = 2;
      int var8 = var5 > 0 ? var2 : var2 - var4;
      int var9 = var5 > 0 ? var2 + var4 : var2;
      var1.fill(var8, var3, var9, var3 + var7, Theme.map(-1184275));
      int var10 = var6 > 0 ? var3 : var3 - var4;
      int var11 = var6 > 0 ? var3 + var4 : var3;
      var1.fill(var2, var10, var2 + var7, var11, Theme.map(-1184275));
   }

   private double shownSpeed;
   private long shownAt;

   /** Speedometer-only maximums for the jets (S-70 and TU-141 1000, Palianytsia 800, other jets 500); the numbers climb smoothly. */
   private double speedometer(DroneKind kind, double real) {
       double top = kind == DroneKind.FP_5 ? 950.0 : kind == DroneKind.S_70 || kind == DroneKind.TU_141 ? 1000.0 : kind == DroneKind.PALIANYTSIA ? 800.0
                : kind == DroneKind.GERAN_5 || kind == DroneKind.GERAN_3 || kind == DroneKind.SHAHED_238 ? 500.0 : 0.0;
       if (top == 0.0) {
           return real;
       }
       // full throttle in level flight already reads the maximum; a dive stays capped there
        double aim = Math.min(top, real * top / (kind.getCruiseSpeed() * 72.0));
       long now = System.currentTimeMillis();
       double step = Math.min(now - this.shownAt, 100L) * 0.25; // 250 km/h per second
       this.shownAt = now;
       this.shownSpeed += Math.max(-step, Math.min(step, aim - this.shownSpeed));
       return this.shownSpeed;
   }

   private void renderTelemetry(GuiGraphics var1, ClientDroneStore.ClientDrone var2) {
      if (!JamClient.locked()) {
         int var3 = com.stxmods.airwar.chuika.ChuikaClient.isChuika(this) ? 54 : 30;
         int var4 = com.stxmods.airwar.chuika.ChuikaClient.isChuika(this) ? 58 : 46;
         int rowY = var4;
         int row = 0;
         byte var5 = 11;
         Vec3 var6 = var2.position();
         double var7 = this.speedometer(var2.kind(), var2.speed() * 20.0 * 3.6 / com.rbxlu.airsystem.content.drone.DroneFlight.paceOf(var2.kind()));
         boolean var9 = ClientTelemetry.isFor(this.netId);
         BlockPos var10 = ClientTelemetry.target();
         double var11 = var6.distanceTo(Vec3.atCenterOf(var10));
         String var13 = Component.translatable("screen.airwar.feed.unit.metre").getString();
         String var14 = Component.translatable("screen.airwar.feed.unit.speed").getString();
         int var15 = var9 ? Mth.clamp(ClientTelemetry.fuel() * 100 / AirSystemConfig.droneFlightTicks(), 0, 100) : 0;
         boolean details = com.stxmods.airwar.client.PilotHud.details(var2);
         this.line(var1, var3, rowY + 11 * row++, "screen.airwar.feed.speed", "%.0f %s".formatted(var7, var14));
         this.line(var1, var3, rowY + 11 * row++, "screen.airwar.feed.position", "%.0f / %.0f / %.0f".formatted(var6.x, var6.y, var6.z));
         this.line(var1, var3, rowY + 11 * row++, "screen.airwar.feed.fuel", var9 ? var15 + " %" : "—");
         if (var9 && (var2.kind().getRole() == DroneKind.Role.STRIKE || var2.kind() == DroneKind.BABA_YAGA)) {
            this.line(var1, var3, rowY + 11 * row++, "screen.airwar.feed.munitions", String.valueOf(ClientTelemetry.munitions()));
         }

         if (var2.state().isRecovering()) {
            var1.drawString(
               this.font,
               Component.translatable(CargoStore.feedKey("screen.airwar.feed.returning", var2)).withStyle(ChatFormatting.BOLD),
               var3,
               var4 + var5 * 8,
               Theme.map(-1184275),
               true
            );
         }

         if (var2.engineDead()) {
            var1.drawString(
               this.font,
               Component.translatable("screen.airwar.feed.engine_lost").withStyle(ChatFormatting.BOLD),
               var3,
               var4 + var5 * 9,
               Theme.map(-43691),
               true
            );
         }

         if (var9 && ClientTelemetry.hitsLeft() < var2.kind().getCoreHits()) {
            var1.drawString(
               this.font,
               Component.translatable("screen.airwar.feed.damage", new Object[]{ClientTelemetry.hitsLeft()}),
               var3,
               var4 + var5 * 10,
               Theme.map(-43691),
               true
            );
         }
      }
   }

   private void line(GuiGraphics var1, int var2, int var3, String var4, String var5) {
      var1.drawString(this.font, Component.translatable(var4), var2, var3, Theme.map(-4934476), false);
      var1.drawString(this.font, Component.literal(var5), var2 + 92, var3, Theme.map(-1184275), false);
   }

   private void renderHeading(GuiGraphics var1, ClientDroneStore.ClientDrone var2) {
      if (!JamClient.locked()) {
         int var3 = this.width / 2;
         byte var4 = 34;
         byte var5 = 90;
         var1.fill(var3 - var5, var4, var3 + var5, var4 + 1, Theme.map(-4934476));
         float var6 = Mth.wrapDegrees(FlightMode.hudYaw(var2.lerpYaw(1.0F)));

         for (short var7 = -180; var7 < 180; var7 += 15) {
            float var8 = Mth.degreesDifference(var6, (float)var7);
            if (!(Math.abs(var8) > 60.0F)) {
               int var9 = var3 + (int)(var8 / 60.0F * (float)var5);
               boolean var10 = var7 % 45 == 0;
               var1.fill(var9, var4 - (var10 ? 5 : 3), var9 + 1, var4, var10 ? Theme.map(-1184275) : Theme.map(-4934476));
               if (var10) {
                  var1.drawCenteredString(this.font, Component.literal(String.valueOf((var7 + 360) % 360)), var9, var4 + 3, Theme.map(-4934476));
               }
            }
         }

         var1.fill(var3 - 1, var4 - 8, var3 + 1, var4 + 1, Theme.map(-43691));
      }
   }

   private static final int[][] RETICLE = new int[][]{
            // ring (small octagon, r=2)
            {-1,-2},{0,-2},{1,-2},{-1,2},{0,2},{1,2},{-2,-1},{-2,0},{-2,1},{2,-1},{2,0},{2,1},
            // side dots
            {-5,0},{5,0},
            // top / bottom ticks
            {0,-5},{0,5}
        };

   /** small minimalist reticle: thin octagon ring, red centre dot, side dots and top/bottom ticks, with a soft shadow */
   private void renderReticle(GuiGraphics var1) {
      if (!JamClient.locked()) {
         int var2 = this.width / 2;
         int var3 = this.height / 2;
         for (int[] var6 : RETICLE) {
            var1.fill(var2 + var6[0] + 1, var3 + var6[1] + 1, var2 + var6[0] + 2, var3 + var6[1] + 2, 0x66000000);
         }
         for (int[] var6 : RETICLE) {
            var1.fill(var2 + var6[0], var3 + var6[1], var2 + var6[0] + 1, var3 + var6[1] + 1, Theme.map(-1184275));
         }
         var1.fill(var2, var3, var2 + 1, var3 + 1, Theme.map(-1184275));
      }
   }

   private static long lastStrikeKey;

   public boolean keyPressed(int var1, int var2, int var3) {
      if (com.stxmods.airwar.client.PilotHud.keyPressed(this, this.drone(), var1, var2)) {
         return true;
      }
      ClientDroneStore.ClientDrone var4 = this.drone();
      if (var4 != null && (QuadSpec.of(var4.kind()) == null || com.stxmods.airwar.client.GimbalCam.active())
            && (var1 == KeyBinds.get(KeyBinds.PLANE_CAMERA) || KeyBinds.get(KeyBinds.PLANE_CAMERA) == 342 && var1 == 346)) {
         com.stxmods.airwar.client.GimbalCam.toggle(this, var4);
         return true;
      }
      if (var1 == KeyBinds.get(KeyBinds.MODE) && var4 != null && QuadSpec.of(var4.kind()) != null) {
         this.angleMode = FlightMode.next();
         com.stxmods.airwar.client.PilotHud.modeChanged(this.angleMode);
         return true;
      } else if (var1 == KeyBinds.get(KeyBinds.STRIKE) && var4 != null && var4.kind() == DroneKind.BABA_YAGA) {
         long strikeNow = System.currentTimeMillis();
         if (strikeNow - lastStrikeKey >= 500L) {
            lastStrikeKey = strikeNow;
            this.command(8);
         }

         return true;
      } else {
         return isControlKey(var1) || super.keyPressed(var1, var2, var3);
      }
   }

   public boolean keyReleased(int var1, int var2, int var3) {
      return isControlKey(var1) || super.keyReleased(var1, var2, var3);
   }

   private static boolean isControlKey(int var0) {
      return KeyBinds.isControl(var0);
   }

   public void onClose() {
      FlightMode.onClose();
      this.command(2);
      super.onClose();
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0 && FlightMode.swallowClicks()) {
         com.stxmods.airwar.client.PilotHud.click(this, this.drone());
      }
      return FlightMode.swallowClicks() ? true : super.mouseClicked(var1, var3, var5);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (com.stxmods.airwar.client.FeedCamExt.scrolled(scrollY)) {
         return true;
      }
      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   public void pilotCommand(int command) {
      this.command(command);
   }

   @Override
   public void removed() {
      com.stxmods.airwar.client.GimbalCam.stop();
      com.stxmods.airwar.client.PilotHud.closed();
      super.removed();
   }
}
