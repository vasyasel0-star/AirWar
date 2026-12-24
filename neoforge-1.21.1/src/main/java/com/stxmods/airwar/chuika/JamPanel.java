/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

public final class JamPanel {
   private static final int CW = 78;
   private static final int CH = 74;
   private static final int MAXC = 6;
   private static final int MAXN = 18;
   private static final Set<String> ICONS = new HashSet<>(
      Arrays.asList(
         "bayraktar_tb2", "tb_01",
         "bober",
         "eleron_3",
         "fpv_10",
         "fpv_7",
         "fpv_scout",
         "furia",
         "garpiya_a1",
         "geran_2",
         "geran_3",
         "gerbera",
         "granat_4",
         "kub_bla",
         "lancet_1",
         "lancet_3",
         "leleka_100",
         "liutyi", "molniya",
         "orion",
         "orlan_10",
         "orlan_30",
         "ram_ii",
         "s_70",
         "shahed_101",
         "shahed_107",
         "shahed_129",
         "shahed_131",
         "shahed_136",
         "shahed_238",
         "shark",
         "supercam_s350",
         "tu_141",
         "fp_5",
         "uj_22",
         "vampire",
         "zala_421_08",
         "zala_421_16e"
      )
   );
   private static boolean open;
   private static boolean picked;
   private static Screen last;
   private static long switchUntil;
   private static final List<ClientDroneStore.ClientDrone> list = new ArrayList<>();
   private static int lx;
   private static int ly;
   private static int lw;
   private static int lh;
   private static int shown;
   private static Field thermalF;
   private static Method fovM;

   private JamPanel() {
   }

   public static boolean switching() {
      return System.currentTimeMillis() < switchUntil;
   }

   public static void beforeClosing() {
      if (switching()) {
         try {
            Field var0 = RC.getDeclaredField(ChuikaClient.class, "bound");
            var0.setAccessible(true);
            var0.set(null, null);
         } catch (Throwable var1) {
            RC.log(var1);
         }
      }
   }

   public static boolean eligible(ClientDroneStore.ClientDrone var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.kind().getId();
         return !var0.kind().hasWarhead() || "fpv_10".equals(var1) || "fpv_scout".equals(var1) || "fpv_7".equals(var1) || "tu_141".equals(var1);
      }
   }

   private static boolean active(Screen var0) {
      return var0 instanceof DroneFeedScreen && ChuikaClient.isChuika(var0);
   }

   private static double dist2(ClientDroneStore.ClientDrone var0) {
      double var1 = var0.position().x - JamOrigin.cx;
      double var3 = var0.position().z - JamOrigin.cz;
      return var1 * var1 + var3 * var3;
   }

   private static void collect(Minecraft var0, DroneFeedScreen var1) {
      list.clear();
      if (!JamOrigin.has && var0.player != null) {
         JamOrigin.cx = var0.player.getX();
         JamOrigin.cz = var0.player.getZ();
      }

      for (ClientDroneStore.ClientDrone var3 : ClientDroneStore.drones()) {
         if (var3.state() != null && var3.state().isAirborne() && !var3.state().isFinished() && dist2(var3) <= 40000.0) {
            list.add(var3);
         }
      }

      Collections.sort(list, (var0x, var1x) -> Integer.compare(var0x.netId(), var1x.netId()));
      shown = Math.min(list.size(), 18);
      int var4 = Math.max(1, Math.min(6, Math.max(shown, 3)));
      int var5 = Math.max(1, (shown + var4 - 1) / var4);
      lw = var4 * 78 + 16;
      lh = var5 * 74 + 44;
      lx = (var1.width - lw) / 2;
      ly = Math.max(8, (var1.height - lh) / 2 - 20);
   }

   private static int cellX(int var0, int var1) {
      return lx + 8 + var0 % var1 * 78;
   }

   private static int cellY(int var0, int var1) {
      return ly + 28 + var0 / var1 * 74;
   }

   private static int cols() {
      return Math.max(1, Math.min(6, Math.max(shown, 3)));
   }

   private static String name(ClientDroneStore.ClientDrone var0) {
      return var0.kind().getId().toUpperCase().replace('_', ' ');
   }

   public static void onKey(Pre var0) {
      try {
         if (var0.getKeyCode() == 258 && active(var0.getScreen())) {
            open = !open;
            var0.setCanceled(true);
         }
      } catch (Throwable var2) {
         RC.log(var2);
      }
   }

   public static void onMouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre var0) {
      try {
         Screen var1 = var0.getScreen();
         if (!open || var0.getButton() != 0 || !(var1 instanceof DroneFeedScreen) || !active(var1)) {
            return;
         }

         double var2 = var0.getMouseX();
         double var4 = var0.getMouseY();
         if (var2 < (double)lx || var2 > (double)(lx + lw) || var4 < (double)ly || var4 > (double)(ly + lh)) {
            return;
         }

         var0.setCanceled(true);
         DroneFeedScreen var6 = (DroneFeedScreen)var1;
         ClientDroneStore.ClientDrone var7 = var6.drone();
         int var8 = cols();

         for (int var9 = 0; var9 < shown; var9++) {
            int var10 = cellX(var9, var8);
            int var11 = cellY(var9, var8);
            if (var2 >= (double)var10 && var2 < (double)(var10 + 78 - 4) && var4 >= (double)var11 && var4 < (double)(var11 + 74 - 4)) {
               ClientDroneStore.ClientDrone var12 = list.get(var9);
               if (var7 != null && var7.netId() == var12.netId()) {
                  open = false;
                  return;
               }

               picked = true;
               open = false;
               long var13 = System.currentTimeMillis();
               switchUntil = var13 + 4000L;
               ChuikaMod.ARMED_AT = var13;
               PacketDistributor.sendToServer(new SwitchPayload(var12.netId(), 2), new CustomPacketPayload[0]);
               return;
            }
         }
      } catch (Throwable var15) {
         RC.log(var15);
      }
   }

   private static boolean thermalOn() {
      try {
         if (thermalF == null) {
            thermalF = RC.getDeclaredField(JamClient.class, "thermal");
            thermalF.setAccessible(true);
         }

         return thermalF.getBoolean(null);
      } catch (Throwable var1) {
         RC.log(var1);
         return false;
      }
   }

   private static void blob(
      GuiGraphics var0,
      Vec3 var1,
      Vector3f var2,
      Vector3f var3,
      Vector3f var4,
      double var5,
      int var7,
      int var8,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17
   ) {
      double var19 = var9 - var1.x;
      double var21 = var11 - var1.y;
      double var23 = var13 - var1.z;
      double var25 = var19 * (double)var2.x + var21 * (double)var2.y + var23 * (double)var2.z;
      if (!(var25 < 1.0) && !(var25 > 180.0)) {
         double var27 = -(var19 * (double)var4.x + var21 * (double)var4.y + var23 * (double)var4.z);
         double var29 = var19 * (double)var3.x + var21 * (double)var3.y + var23 * (double)var3.z;
         double var31 = (double)var8 / 2.0 / var5 / var25;
         double var33 = (double)var7 / 2.0 + var27 * var31;
         double var35 = (double)var8 / 2.0 - var29 * var31;
         double var37 = Math.max(2.5, var15 * 0.5 * var31 * 1.15);
         double var39 = Math.max(3.5, var17 * 0.5 * var31 * 1.1);
         if (!(var33 < -var37) && !(var33 > (double)var7 + var37) && !(var35 < -var39) && !(var35 > (double)var8 + var39)) {
            double[] var41 = new double[]{1.0, 0.68, 0.38};
            int[] var42 = new int[]{Theme.map(-1862328320), Theme.map(-1325434368), Theme.map(-788541376)};

            for (int var43 = 0; var43 < 3; var43++) {
               double var44 = var39 * var41[var43];
               double var46 = var37 * var41[var43];
               int var48 = (int)var44;

               for (int var49 = -var48; var49 <= var48; var49++) {
                  double var50 = var44 <= 0.0 ? 0.0 : (double)var49 / var44;
                  int var52 = (int)(var46 * Math.sqrt(Math.max(0.0, 1.0 - var50 * var50)));
                  int var53 = (int)var35 + var49;
                  var0.fill((int)var33 - var52, var53, (int)var33 + var52 + 1, var53 + 1, var42[var43]);
               }
            }
         }
      }
   }

   private static void heat(Minecraft var0, DroneFeedScreen var1, GuiGraphics var2) {
      if (var0.level != null && var0.player != null) {
         Camera var3 = var0.gameRenderer.getMainCamera();
         Vec3 var4 = var3.getPosition();
         Vector3f var5 = var3.getLookVector();
         Vector3f var6 = var3.getUpVector();
         Vector3f var7 = var3.getLeftVector();
         double var8 = 70.0;

         try {
            if (fovM == null) {
               fovM = RC.getDeclaredMethod(GameRenderer.class, "getFov", new Class[]{Camera.class, float.class, boolean.class});
               fovM.setAccessible(true);
            }

            var8 = (Double)fovM.invoke(var0.gameRenderer, var3, 1.0F, true);
         } catch (Throwable var18) {
            RC.log(var18);
         }

         double var10 = Math.tan(Math.toRadians(var8) / 2.0);
         int var12 = var1.width;
         int var13 = var1.height;

         for (Entity var15 : var0.level.entitiesForRendering()) {
            if (var15 instanceof LivingEntity && var15 != var0.player && !var15.getClass().getSimpleName().equals("ArmorStand")) {
               blob(
                  var2,
                  var4,
                  var5,
                  var6,
                  var7,
                  var10,
                  var12,
                  var13,
                  var15.getX(),
                  var15.getY() + (double)var15.getBbHeight() * 0.5,
                  var15.getZ(),
                  (double)var15.getBbWidth(),
                  (double)var15.getBbHeight()
               );
            }
         }

         ClientDroneStore.ClientDrone var19 = var1.drone();

         for (ClientDroneStore.ClientDrone var16 : ClientDroneStore.drones()) {
            if ((var19 == null || var16.netId() != var19.netId()) && var16.state() != null && var16.state().isAirborne()) {
               Vec3 var17 = var16.position();
               blob(var2, var4, var5, var6, var7, var10, var12, var13, var17.x, var17.y, var17.z, 1.2, 0.6);
            }
         }
      }
   }

   public static void render(Post var0) {
      try {
         Screen var1 = var0.getScreen();
         if (!(var1 instanceof DroneFeedScreen)) {
            return;
         }

         Minecraft var2 = Minecraft.getInstance();
         DroneFeedScreen var3 = (DroneFeedScreen)var1;
         if (thermalOn()) {
            try {
               // orange heat markers removed: thermal view is drawn by the post shader and ThermalLayer
            } catch (Throwable var20) {
               RC.log(var20);
            }
         }

         if (!active(var1)) {
            return;
         }

         if (var1 != last) {
            last = var1;
            switchUntil = 0L;
            open = !picked;
            picked = false;
         }

         if (!open) {
            return;
         }

         collect(var2, var3);
         GuiGraphics var4 = var0.getGuiGraphics();
         Font var5 = var2.font;
         var4.fill(0, 0, var3.width, var3.height, Theme.map(-1342177280));
         var4.fill(lx - 2, ly - 2, lx + lw + 2, ly + lh + 2, Theme.map(-12624065));
         var4.fill(lx, ly, lx + lw, ly + lh, Theme.map(-267381488));
         var4.fill(lx, ly, lx + lw, ly + 20, Theme.map(-14996709));
         var4.drawString(var5, net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.panel_title"), lx + 8, ly + 6, Theme.map(-6297441));
         String var6 = shown + " / 200 m";
         var4.drawString(var5, var6, lx + lw - 8 - var5.width(var6), ly + 6, Theme.map(-7362417));
         ClientDroneStore.ClientDrone var7 = var3.drone();
         if (shown == 0) {
            String var8 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.no_drones");
            var4.drawString(var5, var8, lx + (lw - var5.width(var8)) / 2, ly + 40, Theme.map(-4144960));
         }

         int var22 = cols();
         int var9 = var0.getMouseX();
         int var10 = var0.getMouseY();

         for (int var11 = 0; var11 < shown; var11++) {
            ClientDroneStore.ClientDrone var12 = list.get(var11);
            int var13 = cellX(var11, var22);
            int var14 = cellY(var11, var22);
            boolean var15 = var9 >= var13 && var9 < var13 + 78 - 4 && var10 >= var14 && var10 < var14 + 74 - 4;
            boolean var16 = var7 != null && var7.netId() == var12.netId();
            var4.fill(var13, var14, var13 + 78 - 4, var14 + 74 - 4, var16 ? Theme.map(-13673937) : (var15 ? Theme.map(-14009814) : Theme.map(-15196136)));
            if (var15 || var16) {
               int var17 = var16 ? Theme.map(-8586116) : Theme.map(-5189456);
               var4.fill(var13, var14, var13 + 78 - 4, var14 + 1, var17);
               var4.fill(var13, var14 + 74 - 5, var13 + 78 - 4, var14 + 74 - 4, var17);
               var4.fill(var13, var14, var13 + 1, var14 + 74 - 4, var17);
               var4.fill(var13 + 78 - 5, var14, var13 + 78 - 4, var14 + 74 - 4, var17);
            }

            String var24 = var12.kind().getId();
            if (ICONS.contains(var24)) {
               var4.blit(
                  ResourceLocation.fromNamespaceAndPath("airwar", "textures/item/" + var24 + ".png"), var13 + 17, var14 + 3, 40, 40, 0.0F, 0.0F, 64, 64, 64, 64
               );
            } else {
               var4.fill(var13 + 17, var14 + 6, var13 + 53, var14 + 40, Theme.map(-12957126));
            }

            String var18 = name(var12);

            while (var18.length() > 3 && var5.width(var18) > 70) {
               var18 = var18.substring(0, var18.length() - 1);
            }

            var4.drawString(var5, var18, var13 + (74 - var5.width(var18)) / 2, var14 + 46, Theme.map(-2039584));
            String var19 = (int)Math.sqrt(dist2(var12)) + " m";
            var4.drawString(var5, var19, var13 + (74 - var5.width(var19)) / 2, var14 + 57, var16 ? Theme.map(-6297441) : Theme.map(-7362417));
         }

         String var23 = net.minecraft.client.resources.language.I18n.get("screen.airwar.chuika.tab_hint");
         var4.drawString(var5, var23, lx + (lw - var5.width(var23)) / 2, ly + lh - 12, Theme.map(-9404304));
      } catch (Throwable var21) {
         RC.log(var21);
      }
   }
}
