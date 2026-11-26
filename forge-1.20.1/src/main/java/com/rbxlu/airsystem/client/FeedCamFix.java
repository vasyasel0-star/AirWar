/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.content.drone.DroneState;
import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.function.Consumer;

public final class FeedCamFix {
    private static final IdentityHashMap<Object, St> ST = new IdentityHashMap();
    private static long frameNs;
    private static boolean reg;
    private static float[] last;
    private static Method freshM;
    private static final String FEED = "com.rbxlu.airsystem.client.screen.DroneFeedScreen";

    private FeedCamFix() {
    }

    private static float wrap(float f) {
        if ((f %= 360.0f) >= 180.0f) {
            f -= 360.0f;
        }
        if (f < -180.0f) {
            f += 360.0f;
        }
        return f;
    }

    private static St upd(ClientDroneStore.ClientDrone clientDrone, float f) {
        float f2;
        Object object;
        Object object2;
        float f3;
        float f4;
        long l;
        St st = ST.get(clientDrone);
        if (st == null) {
            if (ST.size() > 64) {
                ST.clear();
            }
            st = new St();
            ST.put(clientDrone, st);
        }
        if (st.cacheNs == (l = FeedCamFix.now())) {
            return st;
        }
        float f5 = clientDrone.lerpYaw(f);
        float f6 = clientDrone.lerpPitch(f);
        float f7 = clientDrone.lerpRoll(f);
        if (!st.init || l - st.ns > 300000000L) {
            st.y = st.y1 = f5;
            st.p = st.p1 = f6;
            st.r = st.r1 = f7;
            st.init = true;
        } else {
            f4 = Math.max(0.001f, Math.min(0.1f, (float)(l - st.ns) / 1.0E9f));
            f3 = 1.0f - (float)Math.exp(-f4 / 0.07f);
            st.y1 += FeedCamFix.wrap(f5 - st.y1) * f3;
            st.p1 += FeedCamFix.wrap(f6 - st.p1) * f3;
            st.r1 += FeedCamFix.wrap(f7 - st.r1) * f3;
            st.y += FeedCamFix.wrap(st.y1 - st.y) * f3;
            st.p += FeedCamFix.wrap(st.p1 - st.p) * f3;
            st.r += FeedCamFix.wrap(st.r1 - st.r) * f3;
        }
        st.ns = l;
        st.cacheNs = l;
        f4 = st.y;
        f3 = st.p;
        try {
            object2 = FeedCamFix.mc();
            object = RC.getField(object2.getClass(), "screen").get(object2);
            if (object != null && object.getClass().getName().equals(FEED) && RC.getMethod(object.getClass(), "drone", new Class[0]).invoke(object, new Object[0]) == clientDrone && FeedCamFix.headFresh()) {
                float[] fArray = FeedCamFix.head();
                if (fArray != null) {
                    f2 = Math.max(0.001f, Math.min(0.1f, (float)(l - st.ns2) / 1.0E9f));
                    if (!st.vinit || l - st.ns2 > 300000000L) {
                        st.vy = st.y;
                        st.vp = st.p;
                        st.vinit = true;
                        f2 = 0.016f;
                    }
                    float f8 = 1.0f - (float)Math.exp(-f2 / 0.14f);
                    float f9 = FeedCamFix.wrap(fArray[0] - st.vy);
                    float f10 = FeedCamFix.wrap(fArray[1] - st.vp);
                    st.vy += Math.max(-150.0f * f2, Math.min(150.0f * f2, f9 * f8));
                    st.vp += Math.max(-110.0f * f2, Math.min(110.0f * f2, f10 * f8));
                    float f11 = 1.0f - (float)Math.exp(-f2 / 1.0f);
                    st.vy += FeedCamFix.wrap(st.y - st.vy) * f11 * 0.5f;
                    st.vp += FeedCamFix.wrap(st.p - st.vp) * f11 * 0.5f;
                    st.ns2 = l;
                    f4 = st.vy;
                    f3 = st.vp;
                }
            } else {
                st.vinit = false;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            object2 = throwable;
        }
        float f12 = 0.0f;
        try {
            if (clientDrone.state() == DroneState.FALLING) {
                if (st.fall == 0L) {
                    st.fall = l;
                }
                float f13 = (float)(l - st.fall) / 1.0E9f;
                float f14 = Math.min(f13, 1.6f);
                f2 = 90.0f * f14 + 150.0f * f14 * f14 * 0.5f;
                if (f13 > 1.6f) {
                    f2 += 330.0f * (f13 - 1.6f);
                }
                f12 = ((clientDrone.netId() & 1) == 0 ? 1.0f : -1.0f) * f2;
            } else {
                st.fall = 0L;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            object = throwable;
        }
        st.cy = f4;
        st.cp = f3;
        st.cr = st.r + f12;
        return st;
    }

    public static float sy(ClientDroneStore.ClientDrone clientDrone, float f) {
        return FeedCamFix.upd((ClientDroneStore.ClientDrone)clientDrone, (float)f).cy;
    }

    public static float sp(ClientDroneStore.ClientDrone clientDrone, float f) {
        return FeedCamFix.upd((ClientDroneStore.ClientDrone)clientDrone, (float)f).cp;
    }

    public static float sr(ClientDroneStore.ClientDrone clientDrone, float f) {
        return FeedCamFix.upd((ClientDroneStore.ClientDrone)clientDrone, (float)f).cr;
    }

    public static void frame() {
        frameNs = System.nanoTime();
    }

    public static long now() {
        long l = System.nanoTime();
        return frameNs != 0L && l - frameNs < 250000000L ? frameNs : l;
    }

    private static Object mc() throws Throwable {
        return RC.getMethod(Class.forName("net.minecraft.client.Minecraft"), "getInstance", new Class[0]).invoke(null, new Object[0]);
    }

    private static float partial(Object object) throws Throwable {
        Object object2 = null;
        for (String string : new String[]{"getTimer", "getDeltaTracker"}) {
            try {
                object2 = RC.getMethod(object.getClass(), string, new Class[0]).invoke(object, new Object[0]);
                if (object2 == null) continue;
                break;
            }
            catch (NoSuchMethodException noSuchMethodException) {
                // empty catch block
            }
        }
        Class<?> clazz = Class.forName("net.minecraft.client.DeltaTracker");
        if (object2 == null) {
            Method method;
            Method[] methodArray = object.getClass().getMethods();
            int n = methodArray.length;
            for (int i = 0; !(i >= n || (method = methodArray[i]).getParameterCount() == 0 && clazz.isAssignableFrom(method.getReturnType()) && (object2 = method.invoke(object, new Object[0])) != null); ++i) {
            }
        }
        return ((Float)RC.getMethod(clazz, "getGameTimeDeltaPartialTick", new Class[]{Boolean.TYPE}).invoke(object2, Boolean.FALSE)).floatValue();
    }

    private static float lerp(String string, float f) {
        try {
            Object object = FeedCamFix.mc();
            Object object2 = RC.getField(object.getClass(), "player").get(object);
            if (object2 == null) {
                return f;
            }
            float f2 = ((Float)RC.getField(object2.getClass(), string).get(object2)).floatValue();
            return f2 + (f - f2) * FeedCamFix.partial(object);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return f;
        }
    }

    private static float[] camAngles() {
        try {
            Object object = FeedCamFix.mc();
            Object object2 = RC.getField(object.getClass(), "screen").get(object);
            if (object2 == null || !object2.getClass().getName().equals(FEED)) {
                return null;
            }
            if (FeedCamFix.headFresh()) {
                Class<?> clazz = Class.forName("com.rbxlu.airsystem.client.FlightMode");
                Field field = RC.getDeclaredField(clazz, "headYaw");
                Field field2 = RC.getDeclaredField(clazz, "headPitch");
                field.setAccessible(true);
                field2.setAccessible(true);
                return new float[]{field.getFloat(null), field2.getFloat(null)};
            }
            Object object3 = RC.getMethod(object2.getClass(), "drone", new Class[0]).invoke(object2, new Object[0]);
            if (object3 == null) {
                return null;
            }
            float f = FeedCamFix.partial(object);
            return new float[]{FeedCamFix.sy((ClientDroneStore.ClientDrone)object3, f), FeedCamFix.sp((ClientDroneStore.ClientDrone)object3, f)};
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return null;
        }
    }

    private static void syncPlayer(float f, float f2) {
        try {
            Object object = FeedCamFix.mc();
            Object object2 = RC.getField(object.getClass(), "player").get(object);
            if (object2 == null) {
                return;
            }
            Class<?> clazz = object2.getClass();
            RC.getMethod(clazz, "setYRot", new Class[]{Float.TYPE}).invoke(object2, Float.valueOf(f));
            RC.getMethod(clazz, "setXRot", new Class[]{Float.TYPE}).invoke(object2, Float.valueOf(f2));
            RC.getField(clazz, "yRotO").setFloat(object2, f);
            RC.getField(clazz, "xRotO").setFloat(object2, f2);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static float yaw(float f) {
        float[] fArray = FeedCamFix.camAngles();
        last = fArray;
        if (fArray != null) {
            FeedCamFix.syncPlayer(fArray[0], fArray[1]);
            return fArray[0];
        }
        return FeedCamFix.lerp("yRotO", f);
    }

    public static float pitch(float f) {
        return last != null ? last[1] : FeedCamFix.lerp("xRotO", f);
    }

    public static boolean heal(Object object) {
        try {
            Class<?> clazz = object.getClass();
            if (((Boolean)RC.getMethod(clazz, "isDeadOrDying", new Class[0]).invoke(object, new Object[0])).booleanValue()) {
                return false;
            }
            float f = ((Float)RC.getMethod(clazz, "getMaxHealth", new Class[0]).invoke(object, new Object[0])).floatValue();
            RC.getMethod(clazz, "setHealth", new Class[]{Float.TYPE}).invoke(object, Float.valueOf(f));
            return true;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    private static boolean headFresh() {
        try {
            if (freshM == null) {
                freshM = RC.getDeclaredMethod(Class.forName("com.rbxlu.airsystem.client.FlightMode"), "fresh", new Class[0]);
                freshM.setAccessible(true);
            }
            return (Boolean)freshM.invoke(null, new Object[0]);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    private static float[] head() {
        try {
            Class<?> clazz = Class.forName("com.rbxlu.airsystem.client.FlightMode");
            Field field = RC.getDeclaredField(clazz, "headYaw");
            Field field2 = RC.getDeclaredField(clazz, "headPitch");
            field.setAccessible(true);
            field2.setAccessible(true);
            return new float[]{field.getFloat(null), field2.getFloat(null)};
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return null;
        }
    }

    private static void applyCam() throws Throwable {
        Object object;
        Object object2 = FeedCamFix.mc();
        Object object3 = RC.getField(object2.getClass(), "player").get(object2);
        Object object4 = RC.getField(object2.getClass(), "screen").get(object2);
        if (object3 == null || object4 == null || !object4.getClass().getName().equals(FEED)) {
            return;
        }
        Object object5 = RC.getField(object2.getClass(), "options").get(object2);
        Object object6 = RC.getMethod(object5.getClass(), "getCameraType", new Class[0]).invoke(object5, new Object[0]);
        if (((Boolean)RC.getMethod(object6.getClass(), "isFirstPerson", new Class[0]).invoke(object6, new Object[0])).booleanValue()) {
            return;
        }
        Class<?> clazz = Class.forName("com.rbxlu.airsystem.client.FeedCam");
        Method method = RC.getDeclaredMethod(clazz, "isQuad", new Class[]{Object.class});
        method.setAccessible(true);
        if (((Boolean)method.invoke(null, object4)).booleanValue()) {
            return;
        }
        Object object7 = RC.getMethod(object4.getClass(), "drone", new Class[0]).invoke(object4, new Object[0]);
        if (object7 == null) {
            return;
        }
        float f = FeedCamFix.partial(object2);
        float[] fArray = FeedCamFix.camAngles();
        if (fArray == null) {
            return;
        }
        FeedCamFix.syncPlayer(fArray[0], fArray[1]);
        ClientDroneStore.ClientDrone clientDrone = (ClientDroneStore.ClientDrone)object7;
        Object object8 = object = RC.getMethod(clientDrone.getClass(), "lerpPosition", new Class[]{Float.TYPE}).invoke(clientDrone, Float.valueOf(f));
        Class<?> clazz2 = object8.getClass();
        double d = RC.getField(clazz2, "x").getDouble(object8);
        double d2 = RC.getField(clazz2, "y").getDouble(object8);
        double d3 = RC.getField(clazz2, "z").getDouble(object8);
        d2 -= (double)((Float)RC.getMethod(object3.getClass(), "getEyeHeight", new Class[0]).invoke(object3, new Object[0])).floatValue();
        Field field = RC.getDeclaredField(clazz, "BACK");
        Field field2 = RC.getDeclaredField(clazz, "UP");
        field.setAccessible(true);
        field2.setAccessible(true);
        double d4 = field.getDouble(null);
        double d5 = field2.getDouble(null);
        double d6 = Math.toRadians(fArray[0]);
        double d7 = Math.toRadians(fArray[1]);
        double d8 = d + Math.sin(d6) * Math.cos(d7) * d4;
        double d9 = d2 + Math.sin(d7) * d4 + d5;
        double d10 = d3 - Math.cos(d6) * Math.cos(d7) * d4;
        Class<?> clazz3 = object3.getClass();
        RC.getMethod(clazz3, "setPos", new Class[]{Double.TYPE, Double.TYPE, Double.TYPE}).invoke(object3, d8, d9, d10);
        for (String string : new String[]{"xo", "xOld"}) {
            RC.getField(clazz3, string).setDouble(object3, d8);
        }
        for (String string : new String[]{"yo", "yOld"}) {
            RC.getField(clazz3, string).setDouble(object3, d9);
        }
        for (String string : new String[]{"zo", "zOld"}) {
            RC.getField(clazz3, string).setDouble(object3, d10);
        }
    }

    private static void unclip(Object object) throws Throwable {
        Object object2 = FeedCamFix.mc();
        Object object3 = RC.getField(object2.getClass(), "player").get(object2);
        Object object4 = RC.getField(object2.getClass(), "screen").get(object2);
        if (object3 == null || object4 == null || !object4.getClass().getName().equals(FEED)) {
            return;
        }
        Object object5 = RC.getField(object2.getClass(), "options").get(object2);
        Object object6 = RC.getMethod(object5.getClass(), "getCameraType", new Class[0]).invoke(object5, new Object[0]);
        if (((Boolean)RC.getMethod(object6.getClass(), "isFirstPerson", new Class[0]).invoke(object6, new Object[0])).booleanValue()) {
            return;
        }
        Class<?> clazz = Class.forName("com.rbxlu.airsystem.client.FeedCam");
        Method method = RC.getDeclaredMethod(clazz, "isQuad", new Class[]{Object.class});
        method.setAccessible(true);
        if (((Boolean)method.invoke(null, object4)).booleanValue()) {
            return;
        }
        if (RC.getMethod(object4.getClass(), "drone", new Class[0]).invoke(object4, new Object[0]) == null) {
            return;
        }
        float[] fArray = FeedCamFix.camAngles();
        if (fArray == null) {
            return;
        }
        Class<?> clazz2 = object3.getClass();
        double d = (Double)RC.getMethod(clazz2, "getX", new Class[0]).invoke(object3, new Object[0]);
        double d2 = (Double)RC.getMethod(clazz2, "getY", new Class[0]).invoke(object3, new Object[0]) + (double)((Float)RC.getMethod(clazz2, "getEyeHeight", new Class[0]).invoke(object3, new Object[0])).floatValue();
        double d3 = (Double)RC.getMethod(clazz2, "getZ", new Class[0]).invoke(object3, new Object[0]);
        double d4 = Math.toRadians(fArray[0]);
        double d5 = Math.toRadians(fArray[1]);
        double d6 = 4.0;
        double d7 = d + Math.sin(d4) * Math.cos(d5) * d6;
        double d8 = d2 + Math.sin(d5) * d6;
        double d9 = d3 - Math.cos(d4) * Math.cos(d5) * d6;
        Object object7 = RC.getMethod(object.getClass(), "getCamera", new Class[0]).invoke(object, new Object[0]);
        AccessibleObject accessibleObject = null;
        for (Class<?> clazz3 = object7.getClass(); clazz3 != null && accessibleObject == null; clazz3 = clazz3.getSuperclass()) {
            try {
                accessibleObject = RC.getDeclaredMethod(clazz3, "setPosition", new Class[]{Double.TYPE, Double.TYPE, Double.TYPE});
                continue;
            }
            catch (NoSuchMethodException noSuchMethodException) {
                // empty catch block
            }
        }
        if (accessibleObject == null) {
            return;
        }
        accessibleObject.setAccessible(true);
        ((Method)accessibleObject).invoke(object7, d7, d8, d9);
    }

    private static boolean feedOpen() {
        try {
            Object object = FeedCamFix.mc();
            Object object2 = RC.getField(object.getClass(), "screen").get(object);
            return object2 != null && object2.getClass().getName().equals(FEED);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    public static void reg() {
        if (reg) {
            return;
        }
        reg = true;
        try {
            Class<?> clazz = Class.forName("net.minecraftforge.common.MinecraftForge");
            Object object2 = RC.getField(clazz, "EVENT_BUS").get(null);
            Class<?> clazz2 = Class.forName("net.minecraftforge.client.event.RenderPlayerEvent$Pre");
            Class<?> clazz3 = Class.forName("net.minecraftforge.eventbus.api.EventPriority");
            Object object3 = RC.getField(clazz3, "HIGH").get(null);
            Consumer<Object> consumer = object -> {
                try {
                    Object ent = RC.getMethod(clazz2, "getEntity", new Class[0]).invoke(object, new Object[0]);
                    boolean bl = (Boolean)RC.getMethod(ent.getClass(), "isSpectator", new Class[0]).invoke(ent, new Object[0]);
                    Object mc = FeedCamFix.mc();
                    Object player = RC.getField(mc.getClass(), "player").get(mc);
                    if (bl || ent == player && FeedCamFix.feedOpen()) {
                        RC.getMethod(object.getClass(), "setCanceled", new Class[]{Boolean.TYPE}).invoke(object, Boolean.TRUE);
                    }
                }
                catch (Throwable throwable) {
                    RC.log(throwable);
                    Throwable throwable2 = throwable;
                }
            };
            Method method = RC.getMethod(object2.getClass(), "addListener", new Class[]{clazz3, Boolean.TYPE, Class.class, Consumer.class});
            method.setAccessible(true);
            method.invoke(object2, object3, Boolean.FALSE, clazz2, consumer);
            Class<?> clazz4 = Class.forName("net.minecraftforge.client.event.RenderFrameEvent$Pre");
            Object object4 = RC.getField(clazz3, "LOWEST").get(null);
            Consumer<Object> consumer2 = object -> {
                try {
                    FeedCamFix.applyCam();
                }
                catch (Throwable throwable) {
                    RC.log(throwable);
                    Throwable throwable2 = throwable;
                }
            };
            method.invoke(object2, object4, Boolean.FALSE, clazz4, consumer2);
            Class<?> clazz5 = Class.forName("net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles");
            Consumer<Object> consumer3 = object -> {
                try {
                    FeedCamFix.unclip(object);
                }
                catch (Throwable throwable) {
                    RC.log(throwable);
                    Throwable throwable2 = throwable;
                }
            };
            method.invoke(object2, object4, Boolean.FALSE, clazz5, consumer3);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            reg = false;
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

        private St() {
        }
    }
}

