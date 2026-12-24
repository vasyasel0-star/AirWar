/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.rbxlu.airsystem.client.ClientDroneStore;

import com.rbxlu.airsystem.content.drone.DroneState;
import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.function.Consumer;

public final class FeedCamFix {
   private static final IdentityHashMap<Object, FeedCamFix.St> ST = new IdentityHashMap<>();
   private static long frameNs;
   private static boolean reg;
   private static float[] last;
   private static Method freshM;
   private static final String FEED = "com.rbxlu.airsystem.client.screen.DroneFeedScreen";

   private FeedCamFix() {
   }

   private static float wrap(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   private static FeedCamFix.St upd(ClientDroneStore.ClientDrone var0, float var1) {
      FeedCamFix.St var2 = ST.get(var0);
      if (var2 == null) {
         if (ST.size() > 64) {
            ST.clear();
         }

         var2 = new FeedCamFix.St();
         ST.put(var0, var2);
      }

      long var3 = now();
      if (var2.cacheNs == var3) {
         return var2;
      } else {
         float var5 = var0.lerpYaw(var1);
         float var6 = var0.lerpPitch(var1);
         float var7 = var0.lerpRoll(var1);
         if (var2.init && var3 - var2.ns <= 300000000L) {
            float var8 = Math.max(0.001F, Math.min(0.1F, (float)(var3 - var2.ns) / 1.0E9F));
            float var9 = 1.0F - (float)Math.exp((double)(-var8 / 0.07F));
            var2.y1 = var2.y1 + wrap(var5 - var2.y1) * var9;
            var2.p1 = var2.p1 + wrap(var6 - var2.p1) * var9;
            var2.r1 = var2.r1 + wrap(var7 - var2.r1) * var9;
            var2.y = var2.y + wrap(var2.y1 - var2.y) * var9;
            var2.p = var2.p + wrap(var2.p1 - var2.p) * var9;
            var2.r = var2.r + wrap(var2.r1 - var2.r) * var9;
         } else {
            var2.y = var2.y1 = var5;
            var2.p = var2.p1 = var6;
            var2.r = var2.r1 = var7;
            var2.init = true;
         }

         var2.ns = var3;
         var2.cacheNs = var3;
         float var20 = var2.y;
         float var21 = var2.p;

         try {
            Object var11 = net.minecraft.client.Minecraft.getInstance().screen;
            if (var11 instanceof com.rbxlu.airsystem.client.screen.DroneFeedScreen dfs
               && dfs.drone() == var0
               && headFresh()) {
               float[] var12 = head();
               if (var12 != null) {
                  float var13 = Math.max(0.001F, Math.min(0.1F, (float)(var3 - var2.ns2) / 1.0E9F));
                  if (!var2.vinit || var3 - var2.ns2 > 300000000L) {
                     var2.vy = var2.y;
                     var2.vp = var2.p;
                     var2.vinit = true;
                     var13 = 0.016F;
                  }

                  float var14 = 1.0F - (float)Math.exp((double)(-var13 / 0.14F));
                  float var15 = wrap(var12[0] - var2.vy);
                  float var16 = wrap(var12[1] - var2.vp);
                  var2.vy = var2.vy + Math.max(-150.0F * var13, Math.min(150.0F * var13, var15 * var14));
                  var2.vp = var2.vp + Math.max(-110.0F * var13, Math.min(110.0F * var13, var16 * var14));
                  float var17 = 1.0F - (float)Math.exp((double)(-var13 / 1.0F));
                  var2.vy = var2.vy + wrap(var2.y - var2.vy) * var17 * 0.5F;
                  var2.vp = var2.vp + wrap(var2.p - var2.vp) * var17 * 0.5F;
                  var2.ns2 = var3;
                  var20 = var2.vy;
                  var21 = var2.vp;
               }
            } else {
               var2.vinit = false;
            }
         } catch (Throwable var19) {
            RC.log(var19);
         }

         float var22 = 0.0F;

         try {
            if (var0.state() == DroneState.FALLING) {
               if (var2.fall == 0L) {
                  var2.fall = var3;
               }

               float var23 = (float)(var3 - var2.fall) / 1.0E9F;
               float var24 = Math.min(var23, 1.6F);
               float var25 = 90.0F * var24 + 150.0F * var24 * var24 * 0.5F;
               if (var23 > 1.6F) {
                  var25 += 330.0F * (var23 - 1.6F);
               }

               var22 = ((var0.netId() & 1) == 0 ? 1.0F : -1.0F) * var25 * com.stxmods.airwar.util.FallTune.clientSpin(var0.kind());
            } else {
               var2.fall = 0L;
            }
         } catch (Throwable var18) {
            RC.log(var18);
         }

         var2.cy = var20;
         var2.cp = var21;
         var2.cr = var2.r + var22;
         return var2;
      }
   }

   public static float sy(ClientDroneStore.ClientDrone var0, float var1) {
      return upd(var0, var1).cy;
   }

   public static float sp(ClientDroneStore.ClientDrone var0, float var1) {
      return upd(var0, var1).cp;
   }

   public static float sr(ClientDroneStore.ClientDrone var0, float var1) {
      return upd(var0, var1).cr;
   }

   public static void frame() {
      frameNs = System.nanoTime();
   }

   public static long now() {
      long var0 = System.nanoTime();
      return frameNs != 0L && var0 - frameNs < 250000000L ? frameNs : var0;
   }

   private static Object mc() throws Throwable {
      return RC.getMethod(Class.forName("net.minecraft.client.Minecraft"), "getInstance", new Class[0]).invoke(null);
   }

   private static float partial(Object var0) throws Throwable {
      Object var1 = null;

      for (String var5 : new String[]{"getTimer", "getDeltaTracker"}) {
         try {
            var1 = RC.getMethod(var0.getClass(), var5, new Class[0]).invoke(var0);
            if (var1 != null) {
               break;
            }
         } catch (NoSuchMethodException var7) {
         }
      }

      Class var8 = Class.forName("net.minecraft.client.DeltaTracker");
      if (var1 == null) {
         for (Method var6 : var0.getClass().getMethods()) {
            if (var6.getParameterCount() == 0 && var8.isAssignableFrom(var6.getReturnType())) {
               var1 = var6.invoke(var0);
               if (var1 != null) {
                  break;
               }
            }
         }
      }

      return (Float)RC.getMethod(var8, "getGameTimeDeltaPartialTick", new Class[]{boolean.class}).invoke(var1, Boolean.FALSE);
   }

   private static float lerp(String var0, float var1) {
      try {
         Object var2 = mc();
         Object var3 = RC.getField(var2.getClass(), "player").get(var2);
         if (var3 == null) {
            return var1;
         } else {
            float var4 = (Float)RC.getField(var3.getClass(), var0).get(var3);
            return var4 + (var1 - var4) * partial(var2);
         }
      } catch (Throwable var5) {
         RC.log(var5);
         return var1;
      }
   }

   private static float[] camAngles() {
      try {
         Object var0 = mc();
         Object var1 = RC.getField(var0.getClass(), "screen").get(var0);
         if (var1 == null || !var1.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen")) {
            return null;
         } else if (headFresh()) {
            Class var6 = Class.forName("com.stxmods.airwar.client.FlightMode");
            Field var7 = RC.getDeclaredField(var6, "headYaw");
            Field var4 = RC.getDeclaredField(var6, "headPitch");
            var7.setAccessible(true);
            var4.setAccessible(true);
            return new float[]{var7.getFloat(null), var4.getFloat(null)};
         } else {
            Object var2 = RC.getMethod(var1.getClass(), "drone", new Class[0]).invoke(var1);
            if (var2 == null) {
               return null;
            } else {
               float var3 = partial(var0);
               return new float[]{sy((ClientDroneStore.ClientDrone)var2, var3), sp((ClientDroneStore.ClientDrone)var2, var3)};
            }
         }
      } catch (Throwable var5) {
         RC.log(var5);
         return null;
      }
   }

   private static void syncPlayer(float var0, float var1) {
      try {
         Object var2 = mc();
         Object var3 = RC.getField(var2.getClass(), "player").get(var2);
         if (var3 == null) {
            return;
         }

         Class var4 = var3.getClass();
         RC.getMethod(var4, "setYRot", new Class[]{float.class}).invoke(var3, var0);
         RC.getMethod(var4, "setXRot", new Class[]{float.class}).invoke(var3, var1);
         RC.getField(var4, "yRotO").setFloat(var3, var0);
         RC.getField(var4, "xRotO").setFloat(var3, var1);
      } catch (Throwable var5) {
         RC.log(var5);
      }
   }

   public static float yaw(float var0) {
      float[] var1 = camAngles();
      last = var1;
      if (var1 != null) {
         syncPlayer(var1[0], var1[1]);
         return var1[0];
      } else {
         return lerp("yRotO", var0);
      }
   }

   public static float pitch(float var0) {
      return last != null ? last[1] : lerp("xRotO", var0);
   }

   public static boolean heal(Object var0) {
      try {
         Class var1 = var0.getClass();
         if ((Boolean)RC.getMethod(var1, "isDeadOrDying", new Class[0]).invoke(var0)) {
            return false;
         } else {
            float var2 = (Float)RC.getMethod(var1, "getMaxHealth", new Class[0]).invoke(var0);
            RC.getMethod(var1, "setHealth", new Class[]{float.class}).invoke(var0, var2);
            return true;
         }
      } catch (Throwable var3) {
         RC.log(var3);
         return false;
      }
   }

   private static boolean headFresh() {
      try {
         if (freshM == null) {
            freshM = RC.getDeclaredMethod(Class.forName("com.stxmods.airwar.client.FlightMode"), "fresh", new Class[0]);
            freshM.setAccessible(true);
         }

         return (Boolean)freshM.invoke(null);
      } catch (Throwable var1) {
         RC.log(var1);
         return false;
      }
   }

   private static float[] head() {
      try {
         Class var0 = Class.forName("com.stxmods.airwar.client.FlightMode");
         Field var1 = RC.getDeclaredField(var0, "headYaw");
         Field var2 = RC.getDeclaredField(var0, "headPitch");
         var1.setAccessible(true);
         var2.setAccessible(true);
         return new float[]{var1.getFloat(null), var2.getFloat(null)};
      } catch (Throwable var3) {
         RC.log(var3);
         return null;
      }
   }

   private static void applyCam() throws Throwable {
      Object var0 = mc();
      Object var1 = RC.getField(var0.getClass(), "player").get(var0);
      Object var2 = RC.getField(var0.getClass(), "screen").get(var0);
      if (var1 != null && var2 != null && var2.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen")) {
         Object var3 = RC.getField(var0.getClass(), "options").get(var0);
         Object var4 = RC.getMethod(var3.getClass(), "getCameraType", new Class[0]).invoke(var3);
         if (!(Boolean)RC.getMethod(var4.getClass(), "isFirstPerson", new Class[0]).invoke(var4)) {
            Class var5 = Class.forName("com.stxmods.airwar.client.FeedCam");
            Method var6 = RC.getDeclaredMethod(var5, "isQuad", new Class[]{Object.class});
            var6.setAccessible(true);
            if (!(Boolean)var6.invoke(null, var2)) {
               Object var7 = RC.getMethod(var2.getClass(), "drone", new Class[0]).invoke(var2);
               if (var7 != null) {
                  float var8 = partial(var0);
                  float[] var9 = camAngles();
                  if (var9 != null) {
                     syncPlayer(var9[0], var9[1]);
                     ClientDroneStore.ClientDrone var10 = (ClientDroneStore.ClientDrone)var7;
                     Object var11 = RC.getMethod(var10.getClass(), "lerpPosition", new Class[]{float.class}).invoke(var10, var8);
                     Class var13 = var11.getClass();
                     double var14 = RC.getField(var13, "x").getDouble(var11);
                     double var16 = RC.getField(var13, "y").getDouble(var11);
                     double var18 = RC.getField(var13, "z").getDouble(var11);
                     var16 -= (double)((Float)RC.getMethod(var1.getClass(), "getEyeHeight", new Class[0]).invoke(var1)).floatValue();
                     Field var20 = RC.getDeclaredField(var5, "BACK");
                     Field var21 = RC.getDeclaredField(var5, "UP");
                     var20.setAccessible(true);
                     var21.setAccessible(true);
                     double var22 = var20.getDouble(null);
                     double var24 = var21.getDouble(null);
                     double var26 = Math.toRadians((double)var9[0]);
                     double var28 = Math.toRadians((double)var9[1]);
                     double var30 = var14 + Math.sin(var26) * Math.cos(var28) * var22;
                     double var32 = var16 + Math.sin(var28) * var22 + var24;
                     double var34 = var18 - Math.cos(var26) * Math.cos(var28) * var22;
                     Class var36 = var1.getClass();
                     RC.getMethod(var36, "setPos", new Class[]{double.class, double.class, double.class}).invoke(var1, var30, var32, var34);

                     for (String var40 : new String[]{"xo", "xOld"}) {
                        RC.getField(var36, var40).setDouble(var1, var30);
                     }

                     for (String var48 : new String[]{"yo", "yOld"}) {
                        RC.getField(var36, var48).setDouble(var1, var32);
                     }

                     for (String var49 : new String[]{"zo", "zOld"}) {
                        RC.getField(var36, var49).setDouble(var1, var34);
                     }
                  }
               }
            }
         }
      }
   }

   private static Method camSet;

   public static void setCameraPos(net.minecraft.client.Camera cam, double x, double y, double z) {
        try {
            Method sp = camSet;
            if (sp == null) {
                for (String nm : new String[]{"setPosition", "m_90584_"}) {
                    for (Class<?> c = cam.getClass(); c != null && sp == null; c = c.getSuperclass()) {
                        try {
                            sp = c.getDeclaredMethod(nm, Double.TYPE, Double.TYPE, Double.TYPE);
                        }
                        catch (NoSuchMethodException ex) {
                            // next
                        }
                    }
                    if (sp != null) break;
                }
                if (sp == null) {
                    return;
                }
                sp.setAccessible(true);
                camSet = sp;
            }
            sp.invoke(cam, x, y, z);
        }
        catch (Throwable t) {
            RC.log(t);
        }
    }

    private static void unclip(Object var0) throws Throwable {
      Object var1 = mc();
      Object var2 = RC.getField(var1.getClass(), "player").get(var1);
      Object var3 = RC.getField(var1.getClass(), "screen").get(var1);
      if (var2 != null && var3 != null && var3.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen")) {
         Object var4 = RC.getField(var1.getClass(), "options").get(var1);
         Object var5 = RC.getMethod(var4.getClass(), "getCameraType", new Class[0]).invoke(var4);
         if (!(Boolean)RC.getMethod(var5.getClass(), "isFirstPerson", new Class[0]).invoke(var5)) {
            Class var6 = Class.forName("com.stxmods.airwar.client.FeedCam");
            Method var7 = RC.getDeclaredMethod(var6, "isQuad", new Class[]{Object.class});
            var7.setAccessible(true);
            if (!(Boolean)var7.invoke(null, var3)) {
               if (RC.getMethod(var3.getClass(), "drone", new Class[0]).invoke(var3) != null) {
                  float[] var8 = camAngles();
                  if (var8 != null) {
                     Class var9 = var2.getClass();
                     double var10 = (Double)RC.getMethod(var9, "getX", new Class[0]).invoke(var2);
                     double var12 = (Double)RC.getMethod(var9, "getY", new Class[0]).invoke(var2)
                        + (double)((Float)RC.getMethod(var9, "getEyeHeight", new Class[0]).invoke(var2)).floatValue();
                     double var14 = (Double)RC.getMethod(var9, "getZ", new Class[0]).invoke(var2);
                     double var16 = Math.toRadians((double)var8[0]);
                     double var18 = Math.toRadians((double)var8[1]);
                     double var20 = 4.0;
                     double var22 = var10 + Math.sin(var16) * Math.cos(var18) * var20;
                     double var24 = var12 + Math.sin(var18) * var20;
                     double var26 = var14 - Math.cos(var16) * Math.cos(var18) * var20;
                     Object var28 = RC.getMethod(var0.getClass(), "getCamera", new Class[0]).invoke(var0);
                     Method var29 = null;

                     for (Class var30 = var28.getClass(); var30 != null && var29 == null; var30 = var30.getSuperclass()) {
                        try {
                           var29 = RC.getDeclaredMethod(var30, "setPosition", new Class[]{double.class, double.class, double.class});
                        } catch (NoSuchMethodException var32) {
                        }
                     }

                     if (var29 != null) {
                        var29.setAccessible(true);
                        var29.invoke(var28, var22, var24, var26);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean feedOpen() {
      try {
         Object var0 = mc();
         Object var1 = RC.getField(var0.getClass(), "screen").get(var0);
         return var1 != null && var1.getClass().getName().equals("com.rbxlu.airsystem.client.screen.DroneFeedScreen");
      } catch (Throwable var2) {
         RC.log(var2);
         return false;
      }
   }

   public static void reg() {
      if (!reg) {
         reg = true;

         try {
            Class var0 = Class.forName("net.neoforged.neoforge.common.NeoForge");
            Object var1 = RC.getField(var0, "EVENT_BUS").get(null);
            Class var2 = Class.forName("net.neoforged.neoforge.client.event.RenderPlayerEvent$Pre");
            Class var3 = Class.forName("net.neoforged.bus.api.EventPriority");
            Object var4 = RC.getField(var3, "HIGH").get(null);
            Consumer var5 = var1x -> {
               try {
                  Object var2x = RC.getMethod(var2, "getEntity", new Class[0]).invoke(var1x);
                  boolean var3x = (Boolean)RC.getMethod(var2x.getClass(), "isSpectator", new Class[0]).invoke(var2x);
                  Object var4x = mc();
                  Object var5x = RC.getField(var4x.getClass(), "player").get(var4x);
                  if (var3x || var2x == var5x && feedOpen()) {
                     RC.getMethod(var1x.getClass(), "setCanceled", new Class[]{boolean.class}).invoke(var1x, Boolean.TRUE);
                  }
               } catch (Throwable var6x) {
                  RC.log(var6x);
               }
            };
            Method var6 = RC.getMethod(var1.getClass(), "addListener", new Class[]{var3, boolean.class, Class.class, Consumer.class});
            var6.setAccessible(true);
            var6.invoke(var1, var4, Boolean.FALSE, var2, var5);
            Class var7 = Class.forName("net.neoforged.neoforge.client.event.RenderFrameEvent$Pre");
            Object var8 = RC.getField(var3, "LOWEST").get(null);
            Consumer var9 = var0x -> {
               try {
                  applyCam();
               } catch (Throwable var2x) {
                  RC.log(var2x);
               }
            };
            var6.invoke(var1, var8, Boolean.FALSE, var7, var9);
            Class var10 = Class.forName("net.neoforged.neoforge.client.event.ViewportEvent$ComputeCameraAngles");
            Consumer var11 = var0x -> {
               try {
                  unclip(var0x);
                  GimbalCam.apply((net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles)var0x);
               } catch (Throwable var2x) {
                  RC.log(var2x);
               }
            };
            var6.invoke(var1, var8, Boolean.FALSE, var10, var11);
         } catch (Throwable var12) {
            RC.log(var12);
            reg = false;
         }
      }
   }

   private static final class St {
      float vy;
      float vp;
      boolean vinit;
      float y;
      float p;
      float r;
      float y1;
      float p1;
      float r1;
      long ns;
      long ns2;
      boolean init;
      long fall;
      long cacheNs = -1L;
      float cy;
      float cp;
      float cr;
   }
}
