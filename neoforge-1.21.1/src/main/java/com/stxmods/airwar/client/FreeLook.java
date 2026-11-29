/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.chuika.JamClient;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.stxmods.airwar.util.RC;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

public final class FreeLook {
   public static double mouseSensitivity = 1.0;
   public static double pitchRate = 1.0;
   public static double rollRate = 1.0;
   public static double expo = 0.45;
   public static boolean invertPitch = true;
   public static double cameraTilt = 20.0;
   public static double yawSpeed = 0.4;
   public static double maxRateFraction = 1.5;
   public static double yawSmooth = 0.3;
   public static double cameraSmooth = 0.012;
   public static double precisionScale = 0.35;
   public static double padCurve = 0.7;
   public static double padMaxRate = 300.0;
   private static final long ACTIVE_NS = 700000000L;
   private static final double BACKLOG_DEG = 270.0;
   private static double qw = 1.0;
   private static double qx = 0.0;
   private static double qy = 0.0;
   private static double qz = 0.0;
   private static boolean init = false;
   private static long lastApplyNs = 0L;
   private static long lastFrameNs = 0L;
   private static int activeNetId = -1;
   private static double remRoll = 0.0;
   private static double remPitch = 0.0;
   private static double yawFrac = 0.0;
   private static int yawDir = 0;
   private static double curRate = 24.0;
   private static double curYawRate = 22.0;
   private static double speedPitch = 0.0;
   private static double speedRoll = 0.0;
   private static boolean haveLast = false;
   private static double lastX;
   private static double lastY;
   private static float srvYaw;
   private static float srvPitch;
   private static float srvRoll;
   private static int srvNetId = -1;
   private static long srvNs = 0L;
   private static double[] cv = new double[]{1.0, 0.0, 0.0, 0.0};
   private static boolean vInit = false;
   private static float outYaw;
   private static float outPitch;
   private static float outRoll;
   private static boolean configLoaded;
   private static boolean keyDownLeft;
   private static boolean keyDownRight;
   private static boolean precise;
   private static GLFWGamepadState padState;
   private static boolean padFailed;
   private static int padJid = -1;
   static double padRoll;
   static double padPitch;
   static double padYaw;
   static int padBits;
   static int padMag;
   private static double degCache = 0.15;
   private static long degCacheNs = 0L;
   private static Method degMethod;
   private static boolean degFailed;

   private FreeLook() {
   }

   static void loadConfig() {
      if (!configLoaded) {
         configLoaded = true;

         try {
            Path var0 = Path.of("config", "airwar_mouseacro_v2.properties");
            if (!Files.exists(var0)) {
               try {
                  Path var12 = Path.of("config", "airwar_mouseacro.properties");
                  if (Files.exists(var12)) {
                     Properties var13 = new Properties();

                     try (InputStream var3 = Files.newInputStream(var12)) {
                        var13.load(var3);
                     }

                     invertPitch = Boolean.parseBoolean(var13.getProperty("invertPitch", String.valueOf(invertPitch)).trim());
                     cameraTilt = num(var13, "cameraTilt", cameraTilt, 0.0, 60.0);
                  }
               } catch (Throwable var10) {
                  RC.log(var10);
               }

               saveConfig();
               return;
            }

            Properties var1 = new Properties();

            try (InputStream var2 = Files.newInputStream(var0)) {
               var1.load(var2);
            }

            mouseSensitivity = num(var1, "mouseSensitivity", mouseSensitivity, 0.05, 10.0);
            pitchRate = num(var1, "pitchRate", pitchRate, 0.05, 10.0);
            rollRate = num(var1, "rollRate", rollRate, 0.05, 10.0);
            expo = num(var1, "expo", expo, 0.0, 1.0);
            cameraTilt = num(var1, "cameraTilt", cameraTilt, 0.0, 60.0);
            yawSpeed = num(var1, "yawSpeed", yawSpeed, 0.05, 1.0);
            maxRateFraction = num(var1, "maxRateFraction", maxRateFraction, 0.2, 4.0);
            yawSmooth = num(var1, "yawSmooth", yawSmooth, 0.05, 1.0);
            cameraSmooth = num(var1, "cameraSmooth", cameraSmooth, 0.0, 0.2);
            precisionScale = num(var1, "precisionScale", precisionScale, 0.05, 1.0);
            padCurve = num(var1, "padCurve", padCurve, 0.0, 1.0);
            padMaxRate = num(var1, "padMaxRate", padMaxRate, 60.0, 1500.0);
            invertPitch = Boolean.parseBoolean(var1.getProperty("invertPitch", String.valueOf(invertPitch)).trim());
         } catch (Throwable var11) {
            RC.log(var11);
         }
      }
   }

   private static void saveConfig() {
      try {
         Path var0 = Path.of("config", "airwar_mouseacro_v2.properties");
         String var1 = "# Project AirWar - mouse acro tuning\n# mouse X = roll, mouse Y = pitch (flips), A/D = yaw, Space/Shift = throttle, W = push forward, S = brake\n# mouseSensitivity and yawSpeed are set in the AirWar settings menu now     \n# global multiplier over the vanilla mouse sensitivity slider\nmouseSensitivity="
            + round(mouseSensitivity)
            + "\n# per-axis multipliers\npitchRate="
            + pitchRate
            + "\nrollRate="
            + rollRate
            + "\n# 0 = linear, 1 = very soft centre / aggressive on fast moves\nexpo="
            + expo
            + "\n# true: mouse up = nose down (like a real FPV stick). false: mouse up = nose up\ninvertPitch="
            + invertPitch
            + "\n# top rotation speed, multiplier of the drone's base rate (about 480 deg/s at 1.0). Raise for faster flips\nmaxRateFraction="
            + maxRateFraction
            + "\n# A/D yaw speed, fraction of max yaw rate (0.05..1)\nyawSpeed="
            + yawSpeed
            + "\n# A/D yaw ramp (0.05 very soft .. 1 instant)\nyawSmooth="
            + yawSmooth
            + "\n# camera light smoothing in seconds (0 = off)\ncameraSmooth="
            + cameraSmooth
            + "\n# hold Left Ctrl = precision mode: mouse sensitivity multiplier (for tight gaps)\nprecisionScale="
            + precisionScale
            + "\n# gamepad: left stick = roll, right stick up/down = pitch, L1/R1 = yaw, RT = throttle up, LT = throttle down\n# stick curve 0 linear .. 1 cubic (fine centre) and top rotation speed in deg/s at full stick\npadCurve="
            + padCurve
            + "\npadMaxRate="
            + padMaxRate
            + "\n# camera up-tilt in degrees (0..60)\ncameraTilt="
            + cameraTilt
            + "\n";
         Files.createDirectories(var0.getParent());
         Files.writeString(var0, var1);
      } catch (Throwable var2) {
         RC.log(var2);
      }
   }

   private static double round(double var0) {
      return (double)Math.round(var0 * 1000.0) / 1000.0;
   }

   private static double num(Properties var0, String var1, double var2, double var4, double var6) {
      try {
         double var8 = Double.parseDouble(var0.getProperty(var1, String.valueOf(var2)).trim());
         return Math.max(var4, Math.min(var6, var8));
      } catch (Throwable var10) {
         RC.log(var10);
         return var2;
      }
   }

   static void tick(int var0, int var1, double var2, double var4) {
      if (!JamClient.locked()) {
         AcroSettings.apply();
         lastApplyNs = System.nanoTime();
         if (var1 != activeNetId) {
            activeNetId = var1;
            init = false;
         }

         yawDir = (var0 & 128) != 0 ? 1 : ((var0 & 64) != 0 ? -1 : 0);
         curRate = var2 > 0.0 ? var2 : 24.0;
         curYawRate = var4 > 0.0 ? var4 : 22.0;
      }
   }

   static void send(int var0) {
      if (!JamClient.locked()) {
         if (init && var0 == activeNetId && var0 >= 0) {
            double[] var1 = new double[]{qx, qy, qz, qw};
            int var2 = 0;

            for (int var3 = 1; var3 < 4; var3++) {
               if (Math.abs(var1[var3]) > Math.abs(var1[var2])) {
                  var2 = var3;
               }
            }

            double var11 = var1[var2] < 0.0 ? -1.0 : 1.0;
            int var5 = var2 << 30;
            byte var6 = 20;

            for (int var7 = 0; var7 < 4; var7++) {
               if (var7 != var2) {
                  double var8 = var1[var7] * var11 / 0.7071067811865476;
                  var8 = Math.max(-1.0, Math.min(1.0, var8));
                  int var10 = (int)Math.round((var8 * 0.5 + 0.5) * 1023.0);
                  var5 |= var10 << var6;
                  var6 -= 10;
               }
            }

            PacketDistributor.sendToServer(new DroneInputPayload(var0 | 1073741824, var5), new CustomPacketPayload[0]);
         }
      }
   }

   static void reset() {
      init = false;
      haveLast = false;
      remRoll = 0.0;
      remPitch = 0.0;
      yawFrac = 0.0;
      speedPitch = 0.0;
      speedRoll = 0.0;
      vInit = false;
   }

   public static boolean active() {
      return JamClient.locked() ? false : MouseAcro.enabled && FlightMode.mode == 1 && System.nanoTime() - lastApplyNs < 700000000L;
   }

   public static float tilt() {
      AcroSettings.apply();
      return MouseAcro.enabled && FlightMode.mode == 1 ? (float)cameraTilt : 0.0F;
   }

   public static void frame() {
      if (!JamClient.locked()) {
         try {
            long var0 = System.nanoTime();
            double var2 = lastFrameNs == 0L ? 0.0 : (double)(var0 - lastFrameNs) / 1.0E9;
            lastFrameNs = var0;
            if (var2 < 0.0) {
               var2 = 0.0;
            }

            if (var2 > 0.05) {
               var2 = 0.05;
            }

            if (!active()) {
               reset();
               return;
            }

            if (!init) {
               tryInit(var0);
               return;
            }

            double var4 = 0.0;
            double var6 = 0.0;
            long var8 = GLFW.glfwGetCurrentContext();
            if (var8 != 0L) {
               if (GLFW.glfwGetInputMode(var8, 208897) == 212995) {
                  double[] var10 = new double[1];
                  double[] var11 = new double[1];
                  GLFW.glfwGetCursorPos(var8, var10, var11);
                  if (haveLast) {
                     var4 = var10[0] - lastX;
                     var6 = var11[0] - lastY;
                     if (Math.abs(var4) >= 800.0 || Math.abs(var6) >= 800.0) {
                        var4 = 0.0;
                        var6 = 0.0;
                     }
                  }

                  lastX = var10[0];
                  lastY = var11[0];
                  haveLast = true;
               } else {
                  haveLast = false;
               }

               hotkeys(var8);
               precise = GLFW.glfwGetKey(var8, 341) == 1;
            }

            PadInput.poll();
            double var19 = degPerPixel() * mouseSensitivity * (precise ? precisionScale : 1.0);
            double var12 = curRate * 20.0 * maxRateFraction;
            double var14 = shape(var4 * var19 * rollRate, var2, var12, true);
            double var16 = shape(var6 * var19 * pitchRate * (invertPitch ? -1.0 : 1.0), var2, var12, false);
            FreeLookAssist.advance(var14, var16, var2, var12);
         } catch (Throwable var18) {
            RC.log(var18);
            FreeLookLog.report(var18);
            reset();
         }
      }
   }

   static int padBits() {
      return padBits;
   }

   static int padMag() {
      return padMag;
   }

   static boolean precise() {
      return precise;
   }

   private static double stick(float var0) {
      double var1 = (double)Math.abs(var0);
      if (var1 < 0.08) {
         return 0.0;
      } else {
         var1 = Math.min(1.0, (var1 - 0.08) / 0.92);
         double var3 = (1.0 - padCurve) * var1 + padCurve * var1 * var1 * var1;
         return var0 < 0.0F ? -var3 : var3;
      }
   }

   private static void pollPad() {
      padRoll = 0.0;
      padPitch = 0.0;
      padYaw = 0.0;
      padBits = 0;
      if (!padFailed) {
         try {
            if (padState == null) {
               padState = GLFWGamepadState.calloc();
            }

            if (padJid < 0 || !GLFW.glfwJoystickIsGamepad(padJid)) {
               padJid = -1;

               for (int var0 = 0; var0 < 16; var0++) {
                  if (GLFW.glfwJoystickIsGamepad(var0)) {
                     padJid = var0;
                     break;
                  }
               }

               if (padJid < 0) {
                  return;
               }
            }

            if (!GLFW.glfwGetGamepadState(padJid, padState)) {
               return;
            }

            padYaw = (padState.buttons(5) == 1 ? 1.0 : 0.0) - (padState.buttons(4) == 1 ? 1.0 : 0.0);
            padRoll = stickS(padState.axes(0));
            padPitch = stickS(padState.axes(3));
            double var3 = trig();
            if (Math.abs(var3) > 0.05) {
               padBits |= var3 > 0.0 ? 16 : 32;
               padMag = (int)Math.max(1L, Math.round(Math.abs(var3) * 15.0));
            }

            if (padState.axes(5) > 0.0F) {
               padBits |= 0;
            }

            if (padState.axes(4) > 0.0F) {
               padBits |= 0;
            }
         } catch (Throwable var2) {
            RC.log(var2);
            padFailed = true;
         }
      }
   }

   private static void tryInit(long var0) {
      if (srvNetId == activeNetId && var0 - srvNs < 1000000000L) {
         double[] var2 = fromEuler((double)srvYaw, (double)srvPitch, (double)srvRoll);
         qw = var2[0];
         qx = var2[1];
         qy = var2[2];
         qz = var2[3];
         init = true;
         haveLast = false;
         remRoll = 0.0;
         remPitch = 0.0;
         yawFrac = 0.0;
         vInit = false;
         toOut(0.0);
      }
   }

   private static void hotkeys(long var0) {
   }

   private static double yawTau() {
      double var0 = Math.min(yawSmooth, 0.999);
      return var0 >= 0.99 ? 0.001 : -0.05 / Math.log(1.0 - var0);
   }

   static void advance(double var0, double var2, double var4, double var6) {
      double var8 = var6 * var4;
      remRoll = clamp(remRoll + var0, 270.0);
      remPitch = clamp(remPitch + var2, 270.0);
      double var10 = clamp(remRoll, var8);
      double var12 = clamp(remPitch, var8);
      remRoll -= var10;
      remPitch -= var12;
      remRoll = clamp(remRoll, 6.0);
      remPitch = clamp(remPitch, 6.0);
      var10 += padRoll * padMaxRate * var4;
      var12 += padPitch * (invertPitch ? -1.0 : 1.0) * padMaxRate * var4;
      double var14 = Math.max(-1.0, Math.min(1.0, (double)yawDir + padYaw)) * yawSpeed;
      yawFrac = yawFrac + (var14 - yawFrac) * (1.0 - Math.exp(-var4 / yawTau()));
      if (yawDir == 0 && Math.abs(yawFrac) < 0.005) {
         yawFrac = 0.0;
      }

      double var16 = yawFrac * curYawRate * 20.0 * var4;
      rotate(1, Math.toRadians(-var16));
      rotate(0, Math.toRadians(var12));
      rotate(2, Math.toRadians(var10));
      normalize();
      toOut(var4);
   }

   private static double clamp(double var0, double var2) {
      return Math.max(-var2, Math.min(var2, var0));
   }

   private static double shape(double var0, double var2, double var4, boolean var6) {
      double var7 = Math.max(var2, 0.004);
      double var9 = 1.0 - Math.exp(-var7 / 0.05);
      double var11 = Math.abs(var0) / var7;
      double var13 = var6 ? speedRoll : speedPitch;
      var13 += (var11 - var13) * var9;
      if (var6) {
         speedRoll = var13;
      } else {
         speedPitch = var13;
      }

      double var15 = Math.min(2.0, var13 / Math.max(var4, 1.0));
      return var0 * (1.0 - expo + expo * var15 * var15);
   }

   public static float yaw(float var0, int var1) {
      srvYaw = var0;
      srvNetId = var1;
      srvNs = System.nanoTime();
      return active() && init && var1 == activeNetId ? outYaw : var0;
   }

   public static float pitch(float var0, int var1) {
      srvPitch = var0;
      srvNetId = var1;
      srvNs = System.nanoTime();
      return active() && init && var1 == activeNetId ? outPitch : var0;
   }

   public static float roll(float var0, int var1) {
      srvRoll = var0;
      srvNetId = var1;
      srvNs = System.nanoTime();
      return active() && init && var1 == activeNetId ? outRoll : var0;
   }

   private static double degPerPixel() {
      long var0 = System.nanoTime();
      if (var0 - degCacheNs < 500000000L) {
         return degCache;
      } else {
         degCacheNs = var0;
         degCache = degPerPixelSlow();
         return degCache;
      }
   }

   private static double degPerPixelSlow() {
      if (!degFailed) {
         try {
            if (degMethod == null) {
               degMethod = RC.getDeclaredMethod(FlightMode.class, "degPerPixel", new Class[0]);
               degMethod.setAccessible(true);
            }

            return ((Number)degMethod.invoke(null)).doubleValue();
         } catch (Throwable var1) {
            RC.log(var1);
            degFailed = true;
         }
      }

      return 0.15;
   }

   private static void rotate(int var0, double var1) {
      double var3 = var1 * 0.5;
      double var5 = Math.sin(var3);
      double var7 = Math.cos(var3);
      double var9 = var0 == 0 ? var5 : 0.0;
      double var11 = var0 == 1 ? var5 : 0.0;
      double var13 = var0 == 2 ? var5 : 0.0;
      double var15 = qw * var7 - qx * var9 - qy * var11 - qz * var13;
      double var17 = qw * var9 + qx * var7 + qy * var13 - qz * var11;
      double var19 = qw * var11 - qx * var13 + qy * var7 + qz * var9;
      double var21 = qw * var13 + qx * var11 - qy * var9 + qz * var7;
      qw = var15;
      qx = var17;
      qy = var19;
      qz = var21;
   }

   private static void normalize() {
      double var0 = Math.sqrt(qw * qw + qx * qx + qy * qy + qz * qz);
      if (var0 < 1.0E-9) {
         qw = 1.0;
         qx = 0.0;
         qy = 0.0;
         qz = 0.0;
      } else {
         qw /= var0;
         qx /= var0;
         qy /= var0;
         qz /= var0;
      }
   }

   static double[] fromEuler(double var0, double var2, double var4) {
      double[] var6 = new double[]{1.0, 0.0, 0.0, 0.0};
      var6 = mul(var6, axisQ(1, Math.toRadians(-var0)));
      var6 = mul(var6, axisQ(0, Math.toRadians(var2)));
      return mul(var6, axisQ(2, Math.toRadians(var4)));
   }

   private static double[] axisQ(int var0, double var1) {
      double var3 = var1 * 0.5;
      double var5 = Math.sin(var3);
      return new double[]{Math.cos(var3), var0 == 0 ? var5 : 0.0, var0 == 1 ? var5 : 0.0, var0 == 2 ? var5 : 0.0};
   }

   private static double[] mul(double[] var0, double[] var1) {
      return new double[]{
         var0[0] * var1[0] - var0[1] * var1[1] - var0[2] * var1[2] - var0[3] * var1[3],
         var0[0] * var1[1] + var0[1] * var1[0] + var0[2] * var1[3] - var0[3] * var1[2],
         var0[0] * var1[2] - var0[1] * var1[3] + var0[2] * var1[0] + var0[3] * var1[1],
         var0[0] * var1[3] + var0[1] * var1[2] - var0[2] * var1[1] + var0[3] * var1[0]
      };
   }

   private static void toOut(double var0) {
      double var2 = !(cameraSmooth <= 0.0) && !(var0 <= 0.0) ? 1.0 - Math.exp(-var0 / cameraSmooth) : 1.0;
      if (!vInit) {
         cv = new double[]{qw, qx, qy, qz};
         vInit = true;
      } else {
         double var4 = cv[0] * qw + cv[1] * qx + cv[2] * qy + cv[3] * qz < 0.0 ? -1.0 : 1.0;
         double var6 = cv[0] + (var4 * qw - cv[0]) * var2;
         double var8 = cv[1] + (var4 * qx - cv[1]) * var2;
         double var10 = cv[2] + (var4 * qy - cv[2]) * var2;
         double var12 = cv[3] + (var4 * qz - cv[3]) * var2;
         double var14 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10 + var12 * var12);
         if (var14 < 1.0E-9) {
            cv = new double[]{qw, qx, qy, qz};
         } else {
            cv = new double[]{var6 / var14, var8 / var14, var10 / var14, var12 / var14};
         }
      }

      double[] var16 = FreeLookFix.toEuler(cv[0], cv[1], cv[2], cv[3]);
      outYaw = (float)var16[0];
      outPitch = (float)var16[1];
      outRoll = (float)var16[2];
   }

   static double trig() {
      return (double)((padState.axes(5) - padState.axes(4)) / 2.0F);
   }

   static double stickS(float var0) {
      return stick(var0) * 0.55;
   }
}
