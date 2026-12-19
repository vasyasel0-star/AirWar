/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Screen-space glow of the explosion ball ("second sun" from the reference video).
 * <p>
 * It is drawn from the HUD layer, i.e. AFTER the world and after every shader-pack composite pass. Shader packs
 * (Iris / Oculus) re-light, tone-map or simply drop additive world sprites, so a glow that lives in the world can vanish;
 * this one cannot. The world sprites of {@link BlastFx} stay (they give the ball its 3D look and the smoke),
 * this layer guarantees the bright blue-sky-to-orange halo is always there, with or without shaders.
 * The glow is hidden by terrain (ray cast) and fades smoothly when the ball goes behind a hill.
 */
public final class BlastGlow {
    private static final ResourceLocation GLOW = new ResourceLocation("airwar", "textures/effect/blast_glow.png");
    private static final ResourceLocation CORE = new ResourceLocation("airwar", "textures/effect/blast_core.png");
    private static final int TEX = 256;
    private static final int LIFE = 66;

    private static final List<Glow> GLOWS = new ArrayList<>();
    private static Quaternionf camRot;
    private static float projX = 1f, projY = 1f;
    private static Boolean shaders;
    private static int shaderCheck;

    private BlastGlow() {
    }

    private static final class Glow {
        double x, y, z;
        float radius, power;
        int age;
        float vis, pvis, target;
    }

    public static void spawn(Vec3 at, float radius, float power) {
        if (GLOWS.size() > 8) {
            GLOWS.remove(0);
        }
        Glow g = new Glow();
        g.x = at.x;
        g.y = at.y + radius * 0.9;
        g.z = at.z;
        g.radius = radius;
        g.power = power;
        g.target = g.vis = g.pvis = 1f;
        GLOWS.add(g);
    }

    public static void clear() {
        GLOWS.clear();
    }

    /** Called every render frame (world stage) so the HUD pass knows the real camera and projection. */
    public static void capture(Camera cam, Matrix4f projection) {
        if (GLOWS.isEmpty()) {
            return;
        }
        camRot = new Quaternionf(cam.rotation());
        if (projection != null) {
            float px = Math.abs(projection.m00()), py = Math.abs(projection.m11());
            if (px > 0.01f && py > 0.01f) {
                projX = px;
                projY = py;
            }
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (GLOWS.isEmpty() || mc.level == null || mc.player == null) {
            GLOWS.clear();
            return;
        }
        Vec3 eye = mc.player.getEyePosition();
        Iterator<Glow> it = GLOWS.iterator();
        while (it.hasNext()) {
            Glow g = it.next();
            if (++g.age >= LIFE) {
                it.remove();
                continue;
            }
            g.pvis = g.vis;
            Vec3 to = new Vec3(g.x, g.y + g.radius * 0.4, g.z);
            boolean blocked = false;
            if (eye.distanceToSqr(to) < 700.0 * 700.0) {
                blocked = mc.level.clip(new ClipContext(eye, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.BLOCK;
            }
            g.target = blocked ? 0f : 1f;
            g.vis += (g.target - g.vis) * 0.4f;
        }
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    /** true when Iris / Oculus has a shader pack switched on. */
    private static boolean shadersOn() {
        if (shaders == null || ++shaderCheck > 100) {
            shaderCheck = 0;
            boolean on = false;
            for (String cn : new String[] {"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.apiimpl.IrisApiV0Impl", "net.coderbot.iris.api.v0.IrisApi"}) {
                try {
                    Class<?> c = Class.forName(cn);
                    Object inst = c.getMethod("getInstance").invoke(null);
                    on = (Boolean) c.getMethod("isShaderPackInUse").invoke(inst);
                    break;
                } catch (Throwable ignored) {
                    // try the next known class name
                }
            }
            shaders = on;
        }
        return shaders;
    }

    private static void layer(GuiGraphics gfx, ResourceLocation tex, float cx, float cy, float rad, float r, float g, float b, float a) {
        if (a < 0.004f || rad < 1f) {
            return;
        }
        RenderSystem.setShaderColor(r, g, b, Math.min(a, 1f));
        int s = Math.max(2, Math.round(rad * 2f));
        gfx.blit(tex, Math.round(cx - rad), Math.round(cy - rad), s, s, 0f, 0f, TEX, TEX, TEX, TEX);
    }

    public static void render(GuiGraphics gfx, float pt) {
        if (GLOWS.isEmpty() || camRot == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 cp = cam.getPosition();
        Quaternionf inv = new Quaternionf(camRot).conjugate();
        float w = gfx.guiWidth(), h = gfx.guiHeight();
        float boost = shadersOn() ? 1.0f : 0.6f; // the world sprites already glow without shaders; with shaders this layer carries the look
        boolean started = false;
        for (Glow g : GLOWS) {
            float t = (g.age + pt) / LIFE;
            float vis = Mth.lerp(pt, g.pvis, g.vis);
            // swell in ~2 ticks, hold ~1.2 s, fade out; cool from white-yellow to orange
            float e = smooth(t / 0.03f) * (1f - smooth((t - 0.2f) / 0.8f));
            if (e * vis < 0.01f) {
                continue;
            }
            Vector3f v = new Vector3f((float) (g.x - cp.x), (float) (g.y - cp.y), (float) (g.z - cp.z));
            inv.transform(v);
            if (v.z < 0.5f) { // behind the camera
                continue;
            }
            float cx = w * 0.5f - (v.x / v.z) * projX * w * 0.5f;
            float cy = h * 0.5f - (v.y / v.z) * projY * h * 0.5f;
            float k = projY * h * 0.5f / v.z;                // pixels per block at the ball
            float rb = g.radius * 1.2f * k;
            float minPx = h * 0.05f;                         // far explosions keep a readable glow
            float near = smooth(v.z / (g.radius * 3f));      // camera inside the ball: no white-out (the screen flash handles that)
            float cool = smooth((t - 0.15f) / 0.6f);
            float edge = 1f - 0.5f * smooth((Math.max(Math.abs(cx - w * 0.5f) / w, Math.abs(cy - h * 0.5f) / h) - 0.5f) / 0.8f);
            float a = e * vis * (0.25f + 0.75f * near) * boost * Mth.clamp(0.7f + g.power * 0.06f, 0.7f, 1.2f) * edge;
            float gg = Mth.lerp(cool, 0.93f, 0.62f), bb = Mth.lerp(cool, 0.68f, 0.28f);
            if (!started) {
                gfx.flush();
                RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                started = true;
            }
            layer(gfx, GLOW, cx, cy, Math.max(rb * 9f, minPx * 5f), 1f, 0.66f * gg + 0.1f, 0.4f * bb, a * 0.22f);   // wash over the sky
            layer(gfx, GLOW, cx, cy, Math.max(rb * 4.5f, minPx * 3f), 1f, gg * 0.92f, bb * 0.55f, a * 0.5f);      // orange halo
            layer(gfx, GLOW, cx, cy, Math.max(rb * 2.4f, minPx * 1.7f), 1f, gg, bb * 0.8f, a * 0.8f);             // yellow body
            layer(gfx, CORE, cx, cy, Math.max(rb * 1.3f, minPx), 1f, 1f, Mth.lerp(cool, 0.95f, 0.7f), a);        // white-hot core
        }
        if (started) {
            gfx.flush();
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.defaultBlendFunc();
        }
    }
}
