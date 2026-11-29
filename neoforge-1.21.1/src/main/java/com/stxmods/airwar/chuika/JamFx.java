/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import com.stxmods.airwar.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;

/** Loads / unloads the thermal post-effect. Members are located by type so it works with any runtime mapping. */
public final class JamFx {
    private static Method load;
    private static Field chain;

    private JamFx() {
    }

    private static void resolve() throws Throwable {
        if (load == null) {
            for (Method m : GameRenderer.class.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == ResourceLocation.class && m.getReturnType() == Void.TYPE && !java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                    load = m;
                    break;
                }
            }
            if (load == null) {
                throw new NoSuchMethodException("GameRenderer.loadEffect");
            }
            load.setAccessible(true);
        }
        if (chain == null) {
            for (Field f : GameRenderer.class.getDeclaredFields()) {
                if (f.getType() == PostChain.class) {
                    chain = f;
                    break;
                }
            }
            if (chain == null) {
                throw new NoSuchFieldException("GameRenderer.postEffect");
            }
            chain.setAccessible(true);
        }
    }

    private static boolean active(GameRenderer gr) throws Throwable {
        return chain.get(gr) != null;
    }

    public static boolean fx(boolean on) {
        try {
            GameRenderer gr = Minecraft.getInstance().gameRenderer;
            if (on) {
                resolve();
                load.invoke(gr, RLOC);
                if (active(gr)) {
                    return true;
                }
                load.invoke(gr, FALLBACK);
                return active(gr);
            }
            gr.shutdownEffect();
        }
        catch (Throwable t) {
            RC.log(t);
        }
        return false;
    }

    private static final ResourceLocation RLOC = ResourceLocation.fromNamespaceAndPath("airwar", "shaders/post/thermal.json");
    private static final ResourceLocation FALLBACK = ResourceLocation.fromNamespaceAndPath("minecraft", "shaders/post/desaturate.json");
}
