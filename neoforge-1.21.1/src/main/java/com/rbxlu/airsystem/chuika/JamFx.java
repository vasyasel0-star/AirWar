/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class JamFx {
    private JamFx() {
    }

    private static boolean active(Object object) throws Throwable {
        Field field = RC.getDeclaredField(object.getClass(), "postEffect");
        Field field2 = RC.getDeclaredField(object.getClass(), "effectActive");
        field.setAccessible(true);
        field2.setAccessible(true);
        return field.get(object) != null && field2.getBoolean(object);
    }

    public static boolean fx(boolean bl) {
        try {
            Object object = RC.getField(Minecraft.class, "gameRenderer").get(Minecraft.getInstance());
            Class<?> clazz = Class.forName("net.minecraft.client.renderer.GameRenderer");
            if (bl) {
                Method method = RC.getDeclaredMethod(clazz, "loadEffect", new Class[]{ResourceLocation.class});
                method.setAccessible(true);
                method.invoke(object, ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"shaders/post/thermal.json"));
                if (JamFx.active(object)) {
                    return true;
                }
                method.invoke(object, ResourceLocation.fromNamespaceAndPath((String)"minecraft", (String)"shaders/post/desaturate.json"));
                return JamFx.active(object);
            }
            Method method = RC.getDeclaredMethod(clazz, "shutdownEffect", new Class[0]);
            method.setAccessible(true);
            method.invoke(object, new Object[0]);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
        return false;
    }
}

