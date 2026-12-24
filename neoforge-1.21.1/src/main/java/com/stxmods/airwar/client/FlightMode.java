/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;

import com.mojang.blaze3d.systems.RenderSystem;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import org.lwjgl.glfw.GLFW;

public final class FlightMode {
   public static int mode = 2;
   public static boolean cursorHidden = false;
   /** True after the player released the cursor by hand; stops the automatic capture. */
   public static boolean userFree;

   static void grab(boolean on) {
      long w = GLFW.glfwGetCurrentContext();
      if (w != 0L && (GLFW.glfwGetInputMode(w, 208897) == 212995) != on) {
         GLFW.glfwSetInputMode(w, 208897, on ? 212995 : 212993);
         haveLast = false;
      }
      cursorHidden = on;
   }
   public static float cameraPitch = 0.0F;
   public static final int INPUT_ANGLE = 256;
   public static final int INPUT_ARCADE = 512;
   public static final int HEAD_FLAG = Integer.MIN_VALUE;
   public static final int YAW_SHIFT = 10;
   public static final int PITCH_SHIFT = 21;
   public static final float PITCH_LIMIT = 85.0F;
   private static final int GLFW_CURSOR = 208897;
   private static final int CURSOR_NORMAL = 212993;
   private static final int CURSOR_DISABLED = 212995;
   private static final long FRESH_NS = 300000000L;
   private static boolean wasAltDown;
   private static boolean haveLast;
   private static double lastX;
   private static double lastY;
   static float headYaw;
   static float headPitch;
   private static boolean headInit;
   private static boolean headActive;
   private static double pendingDx;
   public static int feedNetId = -1;
   private static Method netIdMethod;
   private static long lastApplyNs;
   private static long lastScreenNs;
   private static Method sensMethod;
   private static Method mcGet;
   private static Field optionsField;
   private static Method optGet;
   private static boolean sensFailed;
   private static ResourceLocation texBladeL;
   private static ResourceLocation texBladeR;
   private static ResourceLocation texWarhead;

   private FlightMode() {
   }

   public static boolean next() {
      if (mode == 2) {
         mode = 1;
      }

      if (!MouseAcro.enabled) {
         MouseAcro.enabled = true;
         MouseAcro.reset();
         return false;
      } else {
         MouseAcro.enabled = false;
         mode = 2;
         return true;
      }
   }

   public static float getCameraPitch(float var0) {
      return mode == 2 ? 0.0F : var0;
   }

   public static String angleKey() {
      return mode == 2 ? "screen.airwar.feed.mode_arcade" : "screen.airwar.feed.mode_acro";
   }

   private static boolean fresh() {
      long var0 = System.nanoTime();
      return headInit && headActive && mode == 2 && var0 - lastApplyNs < 300000000L && var0 - lastScreenNs < 300000000L;
   }

   private static float wrap360(float var0) {
      var0 %= 360.0F;
      return var0 < 0.0F ? var0 + 360.0F : var0;
   }

   private static double degPerPixel() {
      double var0 = 0.5;
      if (!sensFailed) {
         try {
            if (sensMethod == null) {
               Class var2 = Class.forName("net.minecraft.client.Minecraft");
               mcGet = RC.getMethod(var2, "getInstance", new Class[0]);
               optionsField = RC.getField(var2, "options");
               sensMethod = RC.getMethod(optionsField.getType(), "sensitivity", new Class[0]);
               optGet = RC.getMethod(sensMethod.getReturnType(), "get", new Class[0]);
            }

            Object var5 = optionsField.get(mcGet.invoke(null));
            var0 = ((Number)optGet.invoke(sensMethod.invoke(var5))).doubleValue();
         } catch (Throwable var4) {
            RC.log(var4);
            sensFailed = true;
         }
      }

      double var6 = var0 * 0.6 + 0.2;
      return var6 * var6 * var6 * 8.0 * 0.15;
   }

   private static void poll(long var0) {
      if (!GimbalCam.active() && !FeedCamExt.skipPoll(var0)) {
         if (!JamClient.locked()) {
            boolean var2 = GLFW.glfwGetInputMode(var0, 208897) == 212995;
            boolean var3 = GLFW.glfwGetKey(var0, KeyBinds.get(KeyBinds.CURSOR)) == 1 || KeyBinds.get(KeyBinds.CURSOR) == 342 && GLFW.glfwGetKey(var0, 346) == 1;
            if (var3 && !wasAltDown) {
               var2 = !var2;
               GLFW.glfwSetInputMode(var0, 208897, var2 ? 212995 : 212993);
               userFree = !var2;
               haveLast = false;
            }

            wasAltDown = var3;
            cursorHidden = var2;
            if (!var2) {
               haveLast = false;
            } else {
               double[] var4 = new double[1];
               double[] var5 = new double[1];
               GLFW.glfwGetCursorPos(var0, var4, var5);
               if (haveLast) {
                  double var6 = var4[0] - lastX;
                  double var8 = var5[0] - lastY;
                  if (Math.abs(var6) < 800.0 && Math.abs(var8) < 800.0 && !headActive) {
                     pendingDx += var6;
                     MouseAcro.add(var6, var8);
                  }

                  if (Math.abs(var6) < 800.0 && Math.abs(var8) < 800.0 && headActive && mode == 2) {
                     double var10 = degPerPixel();
                     headYaw = wrap360(headYaw + (float)(var6 * var10));
                     headPitch += (float)(var8 * var10);
                     if (headPitch > 85.0F) {
                        headPitch = 85.0F;
                     }

                     if (headPitch < -85.0F) {
                        headPitch = -85.0F;
                     }

                     cameraPitch = headPitch;
                  }
               }

               lastX = var4[0];
               lastY = var5[0];
               haveLast = true;
            }
         }
      }
   }

   public static void screenTick() {
      if (!JamClient.locked()) {
         lastScreenNs = System.nanoTime();
         long var0 = GLFW.glfwGetCurrentContext();
         if (var0 != 0L) {
            poll(var0);
         }
      }
   }

   private static boolean isQuad(Object var0) {
      if (!(var0 instanceof Enum)) {
         return false;
      } else {
         String var1 = CargoStore.alias(((Enum)var0).name());
         return var1.equals("FPV_SCOUT")
            || var1.equals("FPV_7")
            || var1.equals("FPV_10")
            || var1.equals("STRIZH")
            || var1.equals("QUEEN_HORNET")
            || var1.equals("VAMPIRE");
      }
   }

   public static int apply(int var0, float var1, float var2, Object var3, int var4) {
      long var5 = GLFW.glfwGetCurrentContext();
      if (var5 == 0L) {
         return var0;
      } else {
         feedNetId = var4;
         long var7 = System.nanoTime();
         lastScreenNs = var7;
         if (!isQuad(var3)) {
            headActive = false;
            headInit = false;
            poll(var5);
            double var15 = pendingDx;
            pendingDx = 0.0;
            if (cursorHidden) {
               if (var15 > 0.3) {
                  var0 |= 136;
               } else if (var15 < -0.3) {
                  var0 |= 66;
               }
            }

            return var0;
         } else {
            if (!headInit || var7 - lastApplyNs > 1000000000L) {
               headYaw = wrap360(var1);
               headPitch = Math.max(-85.0F, Math.min(85.0F, var2));
               cameraPitch = headPitch;
               headInit = true;
               haveLast = false;
            }

            lastApplyNs = var7;
            headActive = mode == 2;
            poll(var5);
            pendingDx = 0.0;
            if (mode == 1 && MouseAcro.enabled) {
               var0 = MouseAcro.apply(var0, cursorHidden);
            }

            if (mode != 2) {
               return var0;
            } else {
               var0 &= -193;
               var0 &= 1023;
               ArcadeBank.keys(var0);
               var0 |= -2147482880;
               int var9 = Math.round(wrap360(headYaw) / 360.0F * 2048.0F) & 2047;
               int var10 = Math.round((headPitch + 90.0F) / 180.0F * 1023.0F);
               var10 = Math.max(0, Math.min(1023, var10));
               var0 |= var9 << 10;
               return var0 | var10 << 21;
            }
         }
      }
   }

   private static boolean firstPerson() {
      try {
         Class var0 = Class.forName("net.minecraft.client.Minecraft");
         Object var1 = RC.getMethod(var0, "getInstance", new Class[0]).invoke(null);
         Object var2 = RC.getField(var0, "options").get(var1);
         Object var3 = RC.getMethod(var2.getClass(), "getCameraType", new Class[0]).invoke(var2);
         return (Boolean)RC.getMethod(var3.getClass(), "isFirstPerson", new Class[0]).invoke(var3);
      } catch (Throwable var4) {
         RC.log(var4);
         return true;
      }
   }

   private static boolean ownFirstPerson(Object var0) {
      if (fresh() && firstPerson()) {
         try {
            if (netIdMethod == null) {
               netIdMethod = RC.getMethod(var0.getClass(), "netId", new Class[0]);
            }

            return (Integer)netIdMethod.invoke(var0) == feedNetId;
         } catch (Throwable var2) {
            RC.log(var2);
            return false;
         }
      } else {
         return false;
      }
   }

   public static float rYaw(float var0, Object var1) {
      return ownFirstPerson(var1) ? headYaw : var0;
   }

   public static float rPitch(float var0, Object var1) {
      return ownFirstPerson(var1) ? headPitch : var0;
   }

   public static float rRoll(float var0, Object var1) {
      return ownFirstPerson(var1) ? 0.0F : var0;
   }

   public static boolean keepDrone(boolean var0, Object var1) {
      if (var1 instanceof ClientDroneStore.ClientDrone own && GimbalCam.hides(own.netId())) {
         return false;
      }
      if (mode != mode) {
         return var0;
      } else if (var0 && freshAny()) {
         try {
            if (netIdMethod == null) {
               netIdMethod = RC.getMethod(var1.getClass(), "netId", new Class[0]);
            }

            return (Integer)netIdMethod.invoke(var1) != feedNetId;
         } catch (Throwable var3) {
            RC.log(var3);
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static void cameraPost(ComputeCameraAngles var0) {
      if (fresh()) {
         long var1 = GLFW.glfwGetCurrentContext();
         if (var1 != 0L) {
            poll(var1);
         }

         var0.setYaw(headYaw);
         var0.setPitch(headPitch);
         var0.setRoll(0.0F);
         ArcadeBank.cam(var0);
      }
   }

   public static float hudYaw(float var0) {
      return fresh() ? headYaw : var0;
   }

   public static boolean swallowClicks() {
      return cursorHidden;
   }

   public static void onClose() {
      userFree = false;
      headInit = false;
      headActive = false;
      haveLast = false;
      wasAltDown = false;
      cursorHidden = false;
      long var0 = GLFW.glfwGetCurrentContext();
      if (var0 != 0L && GLFW.glfwGetInputMode(var0, 208897) == 212995) {
         GLFW.glfwSetInputMode(var0, 208897, 212993);
      }
   }

   public static void drawOverlay(GuiGraphics var0, int var1, int var2, ClientDroneStore.ClientDrone var3) {
      if (!JamClient.locked()) {
         if (mode == mode) {
            if (var3 != null && blades(var3.kind())) {
               if (texBladeL == null) {
                  texBladeL = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/fpv_blade_left.png");
                  texBladeR = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/fpv_blade_right.png");
                  texWarhead = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/fpv_warhead.png");
               }

               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               double var4 = (double)System.nanoTime() / 1.0E9;
               int var6 = (int)((float)var1 * 0.26F);
               int var7 = var6 * 160 / 512;
               int var8 = (int)Math.round(Math.sin(var4 * 61.0) * 1.5);
               int var9 = (int)Math.round(Math.sin(var4 * 53.0 + 1.0) * 1.5);
               int var10 = (int)((float)var2 * 0.3F);
               var0.blit(texBladeL, 0, var10 + var8, var6, var7, 0.0F, (float)((int)(System.nanoTime() / 20000000L) % 12 * 160), 512, 160, 512, 1920);
               var0.blit(
                  texBladeR,
                  var1 - var6,
                  var10 + (int)((float)var2 * 0.03F) + var9,
                  var6,
                  var7,
                  0.0F,
                  (float)(((int)(System.nanoTime() / 20000000L) + 5) % 12 * 160),
                  512,
                  160,
                  512,
                  1920
               );
               boolean var11 = ovl(var3.kind())
                  && (var3.kind().hasWarhead()
                  || var3.kind().getRole() == DroneKind.Role.STRIKE && ClientTelemetry.isFor(var3.netId()) && ClientTelemetry.munitions() > 0);
               if (var11) {
                  int var12 = (int)((float)var2 * 0.206F);
                  int var13 = var12 * 620 / 412;
                  int var14 = var2 - (int)((float)var13 * 1.0F);
                  // no warhead picture over the camera
               }

               RenderSystem.disableBlend();
            }
         }
      }
   }

   private static boolean freshAny() {
      long var0 = System.nanoTime();
      return var0 - lastApplyNs < 300000000L && var0 - lastScreenNs < 300000000L;
   }

   /** Drones that get the spinning-blade overlay in the camera view (FPV, Mavic 3, Queen Hornet, cargo). */
   private static final java.util.Set<String> WITH_BLADES = java.util.Set.of("FPV_7", "FPV_10", "FPV_SCOUT", "VAMPIRE", "QUEEN_HORNET", "CARGO", "BABA_YAGA");

   private static boolean blades(Object var0) {
      return var0 instanceof Enum && WITH_BLADES.contains(((Enum)var0).name());
   }

   private static boolean ovl(Object var0) {
      if (var0 instanceof Enum) {
         String var1 = ((Enum)var0).name();
         if (var1.equals("FPV_7") || var1.equals("FPV_10")) {
            return true;
         }
      }

      return false;
   }
}
