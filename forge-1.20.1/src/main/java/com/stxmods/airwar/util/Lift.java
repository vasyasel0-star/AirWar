/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.util;

import net.minecraft.world.phys.Vec3;

public final class Lift {
    private static long next;
    private static int lift;
    private static int grav;
    private static int drag;
    private static int thrust;

    private Lift() {
    }

    public static int get(Object object, boolean bl, int n) {
        if (!bl || object == null) {
            return n;
        }
        try {
            return (Integer)object.getClass().getMethod("get", new Class[0]).invoke(object, new Object[0]);
        }
        catch (Throwable throwable) {
            return n;
        }
    }

    private static void refresh() {
        long l = System.nanoTime();
        if (l < next) {
            return;
        }
        next = l + 1000000000L;
        try {
            Class<?> clazz = Class.forName("com.rbxlu.airsystem.util.AirSystemConfig", true, Lift.class.getClassLoader());
            lift = (Integer)clazz.getMethod("liftAssist", new Class[0]).invoke(null, new Object[0]);
            grav = (Integer)clazz.getMethod("devGravityPercent", new Class[0]).invoke(null, new Object[0]);
            drag = (Integer)clazz.getMethod("devDragPercent", new Class[0]).invoke(null, new Object[0]);
            thrust = (Integer)clazz.getMethod("devThrustPercent", new Class[0]).invoke(null, new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static double extra(double d, float f, int n) {
        if ((n & 0x10) == 0) {
            return 0.0;
        }
        Lift.refresh();
        double d2 = (double)lift / 100.0;
        double d3 = Math.max(0.0, Math.min(1.0, (double)f));
        return d * d2 * (1.0 - d3);
    }

    public static Vec3 fixVy(Vec3 vec3, double d, int n) {
        if ((n & 0x10) == 0 || vec3.y >= d) {
            return vec3;
        }
        Lift.refresh();
        double d2 = (double)lift / 100.0;
        return new Vec3(vec3.x, vec3.y + (d - vec3.y) * d2, vec3.z);
    }

    public static double gravityScale() {
        Lift.refresh();
        return (double)grav / 100.0;
    }

    public static double dragScale() {
        Lift.refresh();
        return (double)drag / 100.0;
    }

    public static double thrustScale() {
        Lift.refresh();
        return (double)thrust / 100.0;
    }

    static {
        lift = 50;
        grav = 100;
        drag = 100;
        thrust = 100;
    }

   /** Full space power within 3 blocks of the ground, normal flight above (switches over ~0.4 block). */
   public static double spaceScale(net.minecraft.world.level.Level level, Vec3 pos) {
      try {
         if (level == null || pos == null) {
            return 1.0;
         }

         Vec3 to = pos.add(0.0, -14.0, 0.0);
         net.minecraft.world.phys.BlockHitResult hit = level.clip(
            new net.minecraft.world.level.ClipContext(
               pos, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null
            )
         );
         double agl = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 14.0 : pos.y - hit.getLocation().y;
         double f = Math.max(0.0, Math.min(1.0, (agl - 3.0) / 0.4));
         return 1.0 - f;
      } catch (Throwable t) {
         return 1.0;
      }
   }

   public static Vec3 fixVy(Vec3 v, double prevVy, int input, double scale) {
      if ((input & 16) != 0 && !(v.y >= prevVy)) {
         refresh();
         double k = (double)lift / 100.0 * scale;
         return new Vec3(v.x, v.y + (prevVy - v.y) * k, v.z);
      } else {
         return v;
      }
   }
}
