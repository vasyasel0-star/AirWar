/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PadScreen extends Screen {
   private static final String[] FIELD = new String[]{"BIND_ROLL", "BIND_PITCH", "BIND_YAW", "BIND_THROTTLE", "BIND_FORWARD", "BIND_BRAKE"};
   private static final String[] KEY = new String[]{"roll", "pitch", "yaw", "throttle", "forward", "brake"};
   private static final boolean[] AXIS = new boolean[]{true, true, true, true, false, false};
   private static final String[] DEF = new String[]{"RIGHT_STICK_X", "RIGHT_STICK_Y", "LEFT_STICK_X", "LEFT_STICK_Y", "RT", "LT"};
   private static final PadAxis[] SCAN_AXES = new PadAxis[]{
      PadAxis.LEFT_STICK_X,
      PadAxis.LEFT_STICK_Y,
      PadAxis.RIGHT_STICK_X,
      PadAxis.RIGHT_STICK_Y,
      PadAxis.TRIGGERS,
      PadAxis.BUMPERS,
      PadAxis.DPAD_X,
      PadAxis.DPAD_Y
   };
   private final Screen parent;
   private final Runnable openAll;
   private final Button[] bind = new Button[6];
   private final Button[] reset = new Button[6];
   private Button layoutBtn;
   private int listening = -1;
   private boolean armed;
   private int rowY0 = 128;
   private int rowStep = 22;

   public PadScreen(Screen var1, Runnable var2) {
      super(Component.translatable("airwar.pad.title"));
      this.parent = var1;
      this.openAll = var2;
   }

   private static Object value(String var0) throws Exception {
      Field var1 = AirSystemClientConfig.class.getDeclaredField(var0);
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static String current(int var0) {
      try {
         Object var1 = value(FIELD[var0]);
         Method var2 = var1.getClass().getMethod("get");
         var2.setAccessible(true);
         Object var3 = var2.invoke(var1);
         return ((Enum)var3).name();
      } catch (Throwable var4) {
         return DEF[var0];
      }
   }

   private static void store(int var0, String var1) {
      try {
         Object var2 = value(FIELD[var0]);
         Object var3 = AXIS[var0] ? PadAxis.valueOf(var1) : PadButton.valueOf(var1);
         Method var4 = var2.getClass().getMethod("set", Object.class);
         var4.setAccessible(true);
         var4.invoke(var2, var3);

         try {
            Method var5 = var2.getClass().getMethod("save");
            var5.setAccessible(true);
            var5.invoke(var2);
         } catch (Throwable var6) {
         }
      } catch (Throwable var7) {
         System.err.println("[AirWar] could not store gamepad binding: " + var7);
      }
   }

   protected void init() {
      int var1 = this.width / 2;
      this.rowStep = Math.max(20, Math.min(22, (this.height - 128 - 40) / 6));

      for (int var2 = 0; var2 < 6; var2++) {
         int var3 = var2;
         int var4 = this.rowY0 + var2 * this.rowStep;
         this.bind[var2] = (Button)this.addRenderableWidget(
            com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(""), var2x -> this.start(var3)).bounds(var1 - 20, var4, 130, 20).build()
         );
         this.reset[var2] = (Button)this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.reset"), var2x -> {
            this.listening = -1;
            store(var3, DEF[var3]);
         }).bounds(var1 + 114, var4, 56, 20).build());
      }

      this.layoutBtn = (Button)this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(""), var0 -> cycleLayout()).bounds(var1 - 90, 78, 180, 20).build());
      int var5 = this.rowY0 + 6 * this.rowStep + 8;
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.resetall"), var1x -> {
         this.listening = -1;

         for (int var2x = 0; var2x < 6; var2x++) {
            store(var2x, DEF[var2x]);
         }
      }).bounds(var1 - 170, var5, 100, 20).build());
      this.addRenderableWidget(
         com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.more"), var1x -> Minecraft.getInstance().setScreen(new PadTuneScreen(this)))
            .bounds(var1 - 66, var5, 130, 20)
            .build()
      );
      this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.pad.done"), var1x -> this.onClose()).bounds(var1 + 70, var5, 100, 20).build());
   }

   private static void cycleLayout() {
      try {
         Object var0 = value("PAD_LAYOUT");
         int var1 = (PadNames.layout() + 1) % 4;
         Method var2 = var0.getClass().getMethod("set", Object.class);
         var2.setAccessible(true);
         var2.invoke(var0, var1);

         try {
            Method var3 = var0.getClass().getMethod("save");
            var3.setAccessible(true);
            var3.invoke(var0);
         } catch (Throwable var4) {
         }
      } catch (Throwable var5) {
         System.err.println("[AirWar] could not store gamepad layout: " + var5);
      }
   }

   private void start(int var1) {
      this.listening = this.listening == var1 ? -1 : var1;
      this.armed = false;
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (this.listening >= 0 && var1 == 256) {
         this.listening = -1;
         return true;
      } else {
         return super.keyPressed(var1, var2, var3);
      }
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }

   private static boolean anyActive() {
      for (PadAxis var3 : SCAN_AXES) {
         if (Math.abs(PadInput.raw(var3)) > 0.4) {
            return true;
         }
      }

      for (PadButton var7 : PadButton.values()) {
         if (var7 != PadButton.NONE && PadInput.pressed(var7)) {
            return true;
         }
      }

      return false;
   }

   private void capture() {
      if (this.listening >= 0 && PadNames.gamepad && PadInput.refresh()) {
         if (!this.armed) {
            this.armed = !anyActive();
         } else {
            if (AXIS[this.listening]) {
               PadAxis var1 = null;
               double var2 = 0.6;

               for (PadAxis var7 : SCAN_AXES) {
                  double var8 = Math.abs(PadInput.raw(var7));
                  if (var8 > var2) {
                     var2 = var8;
                     var1 = var7;
                  }
               }

               if (var1 != null) {
                  store(this.listening, var1.name());
                  this.listening = -1;
               }
            } else {
               for (PadButton var12 : PadButton.values()) {
                  if (var12 != PadButton.NONE && PadInput.pressed(var12)) {
                     store(this.listening, var12.name());
                     this.listening = -1;
                     break;
                  }
               }
            }
         }
      }
   }

   private void stick(GuiGraphics var1, int var2, int var3, double var4, double var6, String var8) {
      byte var9 = 22;
      var1.fill(var2 - var9, var3 - var9, var2 + var9, var3 + var9, Theme.map(-14803426));
      var1.fill(var2 - var9, var3 - var9, var2 + var9, var3 - var9 + 1, Theme.map(-9408400));
      var1.fill(var2 - var9, var3 + var9 - 1, var2 + var9, var3 + var9, Theme.map(-9408400));
      var1.fill(var2 - var9, var3 - var9, var2 - var9 + 1, var3 + var9, Theme.map(-9408400));
      var1.fill(var2 + var9 - 1, var3 - var9, var2 + var9, var3 + var9, Theme.map(-9408400));
      var1.fill(var2 - var9, var3, var2 + var9, var3 + 1, Theme.map(-12961222));
      var1.fill(var2, var3 - var9, var2 + 1, var3 + var9, Theme.map(-12961222));
      int var10 = (int)(Math.max(-1.0, Math.min(1.0, var4)) * (double)(var9 - 4));
      int var11 = (int)(-Math.max(-1.0, Math.min(1.0, var6)) * (double)(var9 - 4));
      var1.fill(var2 + var10 - 3, var3 + var11 - 3, var2 + var10 + 4, var3 + var11 + 4, Theme.map(-11141291));
      var1.drawString(this.font, var8, var2 - this.font.width(var8) / 2, var3 + var9 + 3, Theme.map(-5592406));
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      PadNames.scan();
      this.capture();

      for (int var5 = 0; var5 < 6; var5++) {
         if (this.bind[var5] != null) {
            if (this.listening == var5) {
               this.bind[var5].setMessage(Component.translatable(AXIS[var5] ? "airwar.pad.listen.axis" : "airwar.pad.listen.button"));
            } else {
               this.bind[var5].setMessage(PadNames.bind(current(var5)));
            }
         }
      }

      if (this.layoutBtn != null) {
         int var11 = PadNames.layout();
         this.layoutBtn
            .setMessage(
               Component.translatable(
                  "airwar.pad.layout",
                  new Object[]{
                     Component.translatable(
                        var11 == 0
                           ? "airwar.pad.layout.auto"
                           : (var11 == 1 ? "airwar.pad.layout.xbox" : (var11 == 2 ? "airwar.pad.layout.ps" : "airwar.pad.layout.neutral"))
                     )
                  }
               )
            );
      }

      super.render(var1, var2, var3, var4);
      int var12 = this.width / 2;
      var1.drawCenteredString(this.font, this.title(), var12, 10, -1);
      var1.drawCenteredString(this.font, PadNames.status(), var12, 25, -1);
      if (PadNames.gamepad && PadInput.refresh()) {
         this.stick(var1, var12 - 120, 66, PadInput.raw(PadAxis.LEFT_STICK_X), PadInput.raw(PadAxis.LEFT_STICK_Y), "L");
         this.stick(var1, var12 + 120, 66, PadInput.raw(PadAxis.RIGHT_STICK_X), PadInput.raw(PadAxis.RIGHT_STICK_Y), "R");
         StringBuilder var6 = new StringBuilder();

         for (PadButton var10 : PadButton.values()) {
            if (var10 != PadButton.NONE && PadInput.pressed(var10)) {
               if (var6.length() > 0) {
                  var6.append(", ");
               }

               var6.append(PadNames.bind(var10.name()).getString());
            }
         }

         String var14 = var6.length() == 0
            ? Component.translatable("airwar.pad.idle").getString()
            : Component.translatable("airwar.pad.pressed", new Object[]{var6.toString()}).getString();

         while (this.font.width(var14) > 190 && var14.length() > 4) {
            var14 = var14.substring(0, var14.length() - 2);
         }

         var1.drawCenteredString(this.font, Component.literal(var14), var12, 64, -1);
      } else {
         var1.drawCenteredString(this.font, Component.translatable("airwar.pad.nopad.live"), var12, 64, Theme.map(-6710887));
      }

      var1.drawCenteredString(this.font, Component.translatable("airwar.pad.hint"), var12, 106, Theme.map(-4473925));

      for (int var13 = 0; var13 < 6; var13++) {
         int var15 = this.rowY0 + var13 * this.rowStep + 6;
         var1.drawString(this.font, Component.translatable("airwar.pad.row." + KEY[var13]), var12 - 170, var15, -1, true);
      }
   }

   private Component title() {
      return Component.translatable("airwar.pad.title");
   }
}
