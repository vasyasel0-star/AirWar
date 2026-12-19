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
    private static final ResourceLocation SPHERE = new ResourceLocation("airwar", "textures/effect/blast_sphere.png");
    private static final int TEX = 256;
    private static final int LIFE = 66;

    private static final List<Glow> GLOWS = new ArrayList<>();
    private static Quaternionf camRot;
    private static Matrix4f viewM; // the exact view matrix of the frame (camera rotation + view bobbing + hurt tilt), may be null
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
    public static void capture(Camera cam, Matrix4f projection, Matrix4f view) {
        if (GLOWS.isEmpty()) {
            return;
        }
        camRot = new Quaternionf(cam.rotation());
        viewM = view == null ? null : new Matrix4f(view);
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
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition(); // the real camera (also a drone camera)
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
                blocked = eye.distanceToSqr(to) > 2.0 && mc.level.clip(new ClipContext(eye, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.BLOCK;
            }
            g.target = blocked ? 0f : 1f;
            g.vis += (g.target - g.vis) * 0.4f;
        }
    }

    /** NeoForge: the event's model-view matrix (looked up by name so it cannot break the build if an API differs). */
    public static Matrix4f reflectView(Object event) {
        try {
            Object m = event.getClass().getMethod("getModelViewMatrix").invoke(event);
            return m instanceof Matrix4f ? (Matrix4f) m : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    /** true when Iris / Oculus has a shader pack switched on. */
    public static boolean shadersOn() {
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
            if (viewM != null) {
                viewM.transformPosition(v); // exact: includes view bobbing, so the ball stays glued to the world while walking / sprinting
            } else {
                inv.transform(v);
            }
            float depth = -v.z; // camera space looks along -Z (OpenGL): in front of the camera = negative z
            if (depth < 0.5f) { // behind the camera
                continue;
            }
            float cx = w * 0.5f + (v.x / depth) * projX * w * 0.5f;
            float cy = h * 0.5f - (v.y / depth) * projY * h * 0.5f;
            float k = projY * h * 0.5f / depth;                // pixels per block at the ball
            float rb = g.radius * 1.2f * k;
            float minPx = h * 0.06f;                         // far explosions keep a readable glow on the horizon
            float dist = depth;
            float far = 1f - 0.55f * smooth((dist - 1200f) / 3500f);
            float near = smooth(dist / (g.radius * 3f));     // camera inside the ball: no white-out (the screen flash handles that)
            float cool = smooth((t - 0.12f) / 0.6f);
            float edge = 1f - 0.5f * smooth((Math.max(Math.abs(cx - w * 0.5f) / w, Math.abs(cy - h * 0.5f) / h) - 0.5f) / 0.8f);
            float pulse = 1f + 0.04f * Mth.sin((g.age + pt) * 1.7f);
            float a = e * vis * (0.25f + 0.75f * near) * boost * far * Mth.clamp(0.75f + g.power * 0.05f, 0.75f, 1.2f) * edge;
            float gg = Mth.lerp(cool, 0.95f, 0.6f), bb = Mth.lerp(cool, 0.72f, 0.24f);
            if (!started) {
                gfx.flush();
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                started = true;
            }
            // big soft layers first, white-hot core last. No hard edges: every layer is a soft radial texture
            layer(gfx, GLOW, cx, cy, Math.max(rb * 12f, minPx * 7f) * pulse, 1f, 0.55f * gg + 0.1f, 0.35f * bb, a * 0.20f);  // warm wash over the sky
            layer(gfx, GLOW, cx, cy, Math.max(rb * 6f, minPx * 4f) * pulse, 1f, gg * 0.85f, bb * 0.45f, a * 0.45f);         // orange halo
            layer(gfx, GLOW, cx, cy, Math.max(rb * 3.2f, minPx * 2.2f) * pulse, 1f, gg, bb * 0.75f, a * 0.8f);               // yellow body
            layer(gfx, SPHERE, cx, cy, Math.max(rb * 1.5f, minPx * 0.9f), 1f, Mth.lerp(cool, 1f, 0.9f), Mth.lerp(cool, 0.93f, 0.62f), a * 0.55f); // the ball itself
            layer(gfx, CORE, cx, cy, Math.max(rb * 1.8f, minPx * 1.1f), 1f, 1f, Mth.lerp(cool, 0.97f, 0.75f), a);            // white-hot core
        }
        if (started) {
            gfx.flush();
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }
}
