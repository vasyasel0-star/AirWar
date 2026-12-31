/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * All rights reserved.
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.Entity;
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
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/blast_glow.png");
    private static final ResourceLocation CORE = ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/blast_core.png");
    private static final ResourceLocation SPHERE = ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/blast_sphere.png");
    private static final int TEX = 256;
    private static final int LIFE = 66;
    /** Size of the whole ball (core + body + halo + sky wash): 1.0 = the old 100 %, 0.65 = 65 %. */
    private static final float BALL_SCALE = 0.65f;

    private static final List<Glow> GLOWS = new ArrayList<>();
    private static Quaternionf camRot;
    private static Matrix4f viewM; // the exact view matrix of the frame (camera rotation + view bobbing + hurt tilt), may be null
    private static float projX = 1f, projY = 1f;
    private static Boolean shaders;
    private static int shaderCheck;
    private static final org.slf4j.Logger LOG = LogUtils.getLogger();
    // Camera conventions, calibrated every frame from the player's REAL look direction, so no guess about the axes can be wrong
    private static float fwdSign = -1f, rightSign = 1f, upSign = 1f;
    private static boolean useView;
    private static boolean conjMode = true; // true: view = conj(camera.rotation()); false: view = camera.rotation()
    private static Camera lastCam;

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
        g.y = at.y + radius * 0.9 * BALL_SCALE; // smaller ball keeps sitting on the ground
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
        camRot = new Quaternionf(cam.rotation());
        viewM = view == null ? null : new Matrix4f(view);
        lastCam = cam;
        if (projection != null) {
            float px = Math.abs(projection.m00()), py = Math.abs(projection.m11());
            if (px > 0.01f && py > 0.01f) {
                projX = px;
                projY = py;
            }
        }
        calibrate(cam);
    }

    private static void calibrate(Camera cam) {
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.getCameraEntity();
        if (e == null || e != mc.player || cam.isDetached()) {
            return;
        }
        Vec3 f = e.getViewVector(1.0F);
        Vector3f vf = new Vector3f((float) f.x, (float) f.y, (float) f.z);
        Vector3f vr = new Vector3f(vf).cross(0f, 1f, 0f);
        if (vr.lengthSquared() < 0.04f) {
            return; // looking straight up / down: right vector undefined
        }
        vr.normalize();
        Vector3f vu = new Vector3f(vr).cross(vf).normalize(); // true camera up = right x forward ... sign fixed below by the check
        if (vu.y < 0f) {
            vu.negate();
        }
        // Try both conventions (view = conj(R) and view = R): the right one maps forward / right / up of the REAL camera onto the
        // three view axes cleanly (z, x, y); the wrong one smears them over several axes.
        float bestScore = -1f;
        for (int mode = 0; mode < 2; mode++) {
            Quaternionf q = mode == 0 ? new Quaternionf(camRot).conjugate() : new Quaternionf(camRot);
            Vector3f a = new Vector3f(vf), r = new Vector3f(vr), u = new Vector3f(vu);
            q.transform(a);
            q.transform(r);
            q.transform(u);
            float score = Math.abs(a.z) + Math.abs(r.x) + Math.abs(u.y);
            if (score > bestScore) {
                bestScore = score;
                conjMode = mode == 0;
                fwdSign = a.z < 0f ? -1f : 1f;
                rightSign = r.x > 0f ? 1f : -1f;
                upSign = u.y > 0f ? 1f : -1f;
            }
        }
        if (viewM != null) {
            Vector3f t = viewM.transformDirection(new Vector3f(vf));
            Vector3f tr = viewM.transformDirection(new Vector3f(vr));
            useView = t.z < -0.8f && tr.x > 0.8f; // forward -> -Z and right -> +X: it is a real GL view matrix, use it (includes view bobbing)
        } else {
            useView = false;
        }
    }

    /**
     * World point -> GUI coordinates. o = {screenX, screenY, depth (blocks in front of the camera), pixels per block}.
     * Returns false when the point is behind the camera.
     */
    public static boolean project(double wx, double wy, double wz, Vec3 cp, float w, float h, float[] o) {
        if (camRot == null) {
            return false;
        }
        Vector3f v = new Vector3f((float) (wx - cp.x), (float) (wy - cp.y), (float) (wz - cp.z));
        float depth, xr, yu;
        if (useView && viewM != null) {
            viewM.transformPosition(v);
            depth = -v.z;
            xr = v.x;
            yu = v.y;
        } else {
            (conjMode ? new Quaternionf(camRot).conjugate() : new Quaternionf(camRot)).transform(v);
            depth = fwdSign * v.z;
            xr = rightSign * v.x;
            yu = upSign * v.y;
        }
        if (depth < 0.3f) {
            return false;
        }
        o[0] = w * 0.5f + (xr / depth) * projX * w * 0.5f;
        o[1] = h * 0.5f - (yu / depth) * projY * h * 0.5f;
        o[2] = depth;
        o[3] = projY * h * 0.5f / depth;
        return true;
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

    /** true when Iris / Oculus has a shader pack switched on (several detection routes; logged when it changes). */
    public static boolean shadersOn() {
        if (shaders == null || ++shaderCheck > 60) {
            shaderCheck = 0;
            String how = "none";
            boolean on = false;
            ClassLoader[] loaders = {BlastGlow.class.getClassLoader(), Thread.currentThread().getContextClassLoader(), ClassLoader.getSystemClassLoader()};
            outer:
            for (ClassLoader cl : loaders) {
                if (cl == null) {
                    continue;
                }
                for (String cn : new String[] {"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.api.v0.IrisApi"}) {
                    try {
                        Class<?> c = Class.forName(cn, false, cl);
                        Object inst = c.getMethod("getInstance").invoke(null);
                        on = (Boolean) c.getMethod("isShaderPackInUse").invoke(inst);
                        how = cn;
                        break outer;
                    } catch (Throwable ignored) {
                        // next route
                    }
                }
                for (String cn : new String[] {"net.irisshaders.iris.Iris", "net.coderbot.iris.Iris"}) {
                    try {
                        Class<?> c = Class.forName(cn, false, cl);
                        Object cfg = c.getMethod("getIrisConfig").invoke(null);
                        on = (Boolean) cfg.getClass().getMethod("areShadersEnabled").invoke(cfg);
                        how = cn + "#areShadersEnabled";
                        break outer;
                    } catch (Throwable ignored) {
                        // next route
                    }
                }
            }
            if (shaders == null || shaders != on) {
                LOG.info("[AirWar] shader pack in use: {} (detected via {})", on, how);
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
        if (camRot == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (shadersOn()) {
            BlastFx.renderHud(gfx, pt); // with a shader pack the smoke / fire / sparks are drawn here, after the pack's composite passes
        }
        if (GLOWS.isEmpty()) {
            return;
        }
        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 cp = cam.getPosition();
        float w = gfx.guiWidth(), h = gfx.guiHeight();
        float boost = 1.0f; // same ball with and without shader packs (one code path, always at the impact point)
        boolean started = false;
        for (Glow g : GLOWS) {
            float t = (g.age + pt) / LIFE;
            float vis = Mth.lerp(pt, g.pvis, g.vis);
            // swell in ~2 ticks, hold ~1.2 s, fade out; cool from white-yellow to orange
            float e = smooth(t / 0.03f) * (1f - smooth((t - 0.2f) / 0.8f));
            if (e * vis < 0.01f) {
                continue;
            }
            float[] o = new float[4];
            if (!project(g.x, g.y, g.z, cp, w, h, o)) {
                continue; // behind the camera
            }
            double away = cp.distanceTo(new Vec3(g.x, g.y, g.z));
            if (away >= 384.0) {
                continue; // the ball is visible within 24 chunks only
            }
            float cx = o[0], cy = o[1], depth = o[2];
            float k = o[3];                                  // pixels per block at the ball
            float rb = g.radius * 1.2f * k * BALL_SCALE;
            float minPx = h * 0.06f * BALL_SCALE;                         // far explosions keep a readable glow on the horizon
            float dist = depth;
            float far = 1f - 0.55f * smooth((dist - 1200f) / 3500f);
            float near = smooth(dist / (g.radius * 3f));     // camera inside the ball: no white-out (the screen flash handles that)
            float cool = smooth((t - 0.12f) / 0.6f);
            float edge = 1f - 0.5f * smooth((Math.max(Math.abs(cx - w * 0.5f) / w, Math.abs(cy - h * 0.5f) / h) - 0.5f) / 0.8f);
            float pulse = 1f + 0.04f * Mth.sin((g.age + pt) * 1.7f);
            float a = e * vis * (0.25f + 0.75f * near) * boost * far * Mth.clamp(0.75f + g.power * 0.05f, 0.75f, 1.2f) * edge * (1f - smooth((float)(away - 352.0) / 32f));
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
