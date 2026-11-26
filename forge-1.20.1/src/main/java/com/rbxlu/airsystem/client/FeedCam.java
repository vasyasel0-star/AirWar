/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.minecraftforge.client.event.RenderFrameEvent$Post
 *  net.minecraftforge.client.event.RenderFrameEvent$Pre
 *  net.minecraftforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.FeedCamExt;
import com.rbxlu.airsystem.client.FeedCamFix;
import com.rbxlu.airsystem.content.drone.CargoStore;
import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.Method;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;

@Mod.EventBusSubscriber(modid="airwar", value={Dist.CLIENT})
public final class FeedCam {
    private static final String FEED = "com.rbxlu.airsystem.client.screen.DroneFeedScreen";
    private static double BACK = FeedCam.prop("airwar.cam.back", 8.0);
    private static double UP = FeedCam.prop("airwar.cam.up", 3.0);
    private static final String[] F = new String[]{"xo", "yo", "zo", "xOld", "yOld", "zOld"};
    private static long last;
    private static double[] saved;

    private FeedCam() {
    }

    private static double prop(String string, double d) {
        try {
            return Double.parseDouble(System.getProperty(string, String.valueOf(d)));
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return d;
        }
    }

    private static Object mc() throws Throwable {
        return RC.getMethod(Class.forName("net.minecraft.client.Minecraft"), "getInstance", new Class[0]).invoke(null, new Object[0]);
    }

    private static Object feedScreen() {
        try {
            Object object = FeedCam.mc();
            Object object2 = RC.getField(object.getClass(), "screen").get(object);
            return object2 != null && object2.getClass().getName().equals(FEED) ? object2 : null;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return null;
        }
    }

    private static boolean isQuad(Object object) {
        try {
            Method method = RC.getMethod(object.getClass(), "drone", new Class[0]);
            method.setAccessible(true);
            Object object2 = method.invoke(object, new Object[0]);
            if (object2 == null) {
                return false;
            }
            Method method2 = RC.getDeclaredMethod(object2.getClass(), "kind", new Class[0]);
            method2.setAccessible(true);
            Object object3 = method2.invoke(object2, new Object[0]);
            if (object3 instanceof Enum) {
                String string = CargoStore.alias(((Enum)object3).name());
                return string.equals("FPV_SCOUT") || string.equals("FPV_7") || string.equals("FPV_10") || string.equals("STRIZH") || string.equals("QUEEN_HORNET") || string.equals("VAMPIRE");
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
        return false;
    }

    private static Object opts() throws Throwable {
        Object object = FeedCam.mc();
        return RC.getField(object.getClass(), "options").get(object);
    }

    private static boolean isFirst() throws Throwable {
        Object object = FeedCam.opts();
        Object object2 = RC.getMethod(object.getClass(), "getCameraType", new Class[0]).invoke(object, new Object[0]);
        return (Boolean)RC.getMethod(((Enum)object2).getDeclaringClass(), "isFirstPerson", new Class[0]).invoke(object2, new Object[0]);
    }

    private static void setFirst(boolean bl) throws Throwable {
        Object object = FeedCam.opts();
        Object object2 = RC.getMethod(object.getClass(), "getCameraType", new Class[0]).invoke(object, new Object[0]);
        Class clazz = ((Enum)object2).getDeclaringClass();
        if ((Boolean)RC.getMethod(clazz, "isFirstPerson", new Class[0]).invoke(object2, new Object[0]) == bl) {
            return;
        }
        String string = bl ? "FIRST_PERSON" : "THIRD_PERSON_BACK";
        for (Object e : clazz.getEnumConstants()) {
            if (!((Enum)e).name().equals(string)) continue;
            RC.getMethod(object.getClass(), "setCameraType", new Class[]{clazz}).invoke(object, e);
            return;
        }
    }

    private static void hint(String string) {
        try {
            Object object = FeedCam.mc();
            Object object2 = RC.getField(object.getClass(), "player").get(object);
            Class<?> clazz = Class.forName("net.minecraft.network.chat.Component");
            Object object3 = RC.getMethod(clazz, "literal", new Class[]{String.class}).invoke(null, string);
            RC.getMethod(object2.getClass(), "displayClientMessage", new Class[]{clazz, Boolean.TYPE}).invoke(object2, object3, true);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        try {
            int n = pre.getKeyCode();
            Screen screen = pre.getScreen();
            if (screen == null || !screen.getClass().getName().equals(FEED)) {
                return;
            }
            if (n == 91 || n == 93 || n == 59 || n == 39) {
                if (n == 91) {
                    BACK = Math.max(0.0, BACK - 2.0);
                }
                if (n == 93) {
                    BACK += 2.0;
                }
                if (n == 59) {
                    UP = Math.max(0.0, UP - 1.0);
                }
                if (n == 39) {
                    UP += 1.0;
                }
                pre.setCanceled(true);
                FeedCam.hint("Camera: back " + BACK + "  up " + UP);
                return;
            }
            if (n != 294) {
                return;
            }
            pre.setCanceled(true);
            long l = System.nanoTime();
            if (l - last < 250000000L) {
                return;
            }
            last = l;
            if (FeedCam.isQuad(screen)) {
                FeedCam.setFirst(true);
                return;
            }
            FeedCam.setFirst(!FeedCam.isFirst());
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static void cam(ViewportEvent.ComputeCameraAngles computeCameraAngles) {
        try {
            Object object = FeedCam.feedScreen();
            if (object != null && !FeedCam.isFirst() && FeedCam.isQuad(object)) {
                FeedCam.setFirst(true);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onFramePre(TickEvent.RenderTickEvent pre) {
        if (pre.phase != TickEvent.Phase.START) {
            return;
        }
        FeedCamFix.reg();
        FeedCamExt.pre();
        saved = null;
        try {
            Object object = FeedCam.feedScreen();
            if (object == null || FeedCam.isFirst() || FeedCam.isQuad(object)) {
                return;
            }
            Object object2 = FeedCam.mc();
            Object object3 = RC.getField(object2.getClass(), "player").get(object2);
            if (object3 == null) {
                return;
            }
            Class<?> clazz = object3.getClass();
            double d = (Double)RC.getMethod(clazz, "getX", new Class[0]).invoke(object3, new Object[0]);
            double d2 = (Double)RC.getMethod(clazz, "getY", new Class[0]).invoke(object3, new Object[0]);
            double d3 = (Double)RC.getMethod(clazz, "getZ", new Class[0]).invoke(object3, new Object[0]);
            float f = ((Float)RC.getMethod(clazz, "getYRot", new Class[0]).invoke(object3, new Object[0])).floatValue();
            f = FeedCamFix.yaw(f);
            float f2 = ((Float)RC.getMethod(clazz, "getXRot", new Class[0]).invoke(object3, new Object[0])).floatValue();
            f2 = FeedCamFix.pitch(f2);
            double[] dArray = new double[9];
            dArray[0] = d;
            dArray[1] = d2;
            dArray[2] = d3;
            for (int i = 0; i < 6; ++i) {
                dArray[3 + i] = (Double)RC.getField(clazz, F[i]).get(object3);
            }
            double d4 = Math.toRadians(f);
            double d5 = Math.toRadians(f2);
            double d6 = -Math.sin(d4) * Math.cos(d5);
            double d7 = -Math.sin(d5);
            double d8 = Math.cos(d4) * Math.cos(d5);
            double d9 = -d6 * BACK;
            double d10 = -d7 * BACK + UP;
            double d11 = -d8 * BACK;
            RC.getMethod(clazz, "setPos", new Class[]{Double.TYPE, Double.TYPE, Double.TYPE}).invoke(object3, d + d9, d2 + d10, d3 + d11);
            for (int i = 0; i < 6; ++i) {
                double d12 = i % 3 == 0 ? d9 : (i % 3 == 1 ? d10 : d11);
                RC.getField(clazz, F[i]).set(object3, dArray[3 + i] + d12);
            }
            saved = dArray;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            saved = null;
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onFramePost(TickEvent.RenderTickEvent post) {
        if (post.phase != TickEvent.Phase.END) {
            return;
        }
        FeedCamExt.post();
        double[] dArray = saved;
        if (dArray == null) {
            return;
        }
        saved = null;
        try {
            Object object = FeedCam.mc();
            Object object2 = RC.getField(object.getClass(), "player").get(object);
            if (object2 == null) {
                return;
            }
            Class<?> clazz = object2.getClass();
            RC.getMethod(clazz, "setPos", new Class[]{Double.TYPE, Double.TYPE, Double.TYPE}).invoke(object2, dArray[0], dArray[1], dArray[2]);
            for (int i = 0; i < 6; ++i) {
                RC.getField(clazz, F[i]).set(object2, dArray[3 + i]);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }
}

