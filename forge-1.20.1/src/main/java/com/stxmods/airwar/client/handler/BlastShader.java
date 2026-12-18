/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Procedural fire ball drawn by the own core shader airwar:blast_fireball (see assets/airwar/shaders/core). */
@Mod.EventBusSubscriber(modid = "airwar", bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public final class BlastShader {
    private static ShaderInstance fireball;
    private static RenderType type;
    private static final List<Ball> BALLS = new ArrayList<>();

    private BlastShader() {
    }

    private static final class Ball {
        double x, y, z, vy;
        float radius, seed, bright;
        int life, age, delay;
    }

    /** Only used to reach the protected render state constants. */
    private static final class Shards extends RenderType {
        private Shards() {
            super("airwar_fireball_shards", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 256, false, false, () -> { }, () -> { });
        }

        static RenderType make() {
            return RenderType.create("airwar_fireball", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 256, false, false,
                    RenderType.CompositeState.builder()
                            .setShaderState(new ShaderStateShard(() -> fireball))
                            .setTransparencyState(ADDITIVE_TRANSPARENCY)
                            .setWriteMaskState(COLOR_WRITE)
                            .setCullState(NO_CULL)
                            .createCompositeState(false));
        }
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent e) {
        try {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), new ResourceLocation("airwar", "blast_fireball"),
                    DefaultVertexFormat.POSITION_TEX_COLOR), s -> fireball = s);
        } catch (Throwable t) {
            System.err.println("[AirWar] fireball shader failed to load, using sprites only: " + t);
        }
    }

    /** A fire ball at (x, y, z). delay in ticks, vy = rise speed per tick (it slows down). */
    public static void spawn(double x, double y, double z, float radius, int life, int delay, double vy, float bright, float seed) {
        if (fireball == null || BALLS.size() > 24) {
            return;
        }
        Ball b = new Ball();
        b.x = x;
        b.y = y;
        b.z = z;
        b.vy = vy;
        b.radius = radius;
        b.life = Math.max(2, life);
        b.delay = delay;
        b.bright = bright;
        b.seed = seed;
        BALLS.add(b);
    }

    public static boolean available() {
        return fireball != null;
    }

    public static void tick() {
        Iterator<Ball> it = BALLS.iterator();
        while (it.hasNext()) {
            Ball b = it.next();
            if (b.delay > 0) {
                b.delay--;
                continue;
            }
            if (++b.age >= b.life) {
                it.remove();
                continue;
            }
            b.y += b.vy;
            b.vy *= 0.94;
        }
    }

    public static void clear() {
        BALLS.clear();
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    public static void render(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, float pt) {
        if (BALLS.isEmpty() || fireball == null) {
            return;
        }
        if (type == null) {
            type = Shards.make();
        }
        VertexConsumer vc = buf.getBuffer(type);
        for (Ball b : BALLS) {
            if (b.delay > 0) {
                continue;
            }
            float t = (b.age + pt) / b.life;
            float grow = 1f - (float) Math.pow(1f - Math.min(1f, t / 0.2f), 3);
            float size = b.radius * (0.3f + 0.7f * grow) * (1f + 0.2f * t);
            float alpha = smooth(t / 0.04f) * (1f - smooth((t - 0.5f) / 0.5f));
            if (alpha < 0.01f) {
                continue;
            }
            // do not white out the screen when the camera sits inside the ball
            double dx = b.x - cp.x, dy = b.y - cp.y, dz = b.z - cp.z;
            float dd = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            alpha *= 0.2f + 0.8f * smooth((dd - size * 0.3f) / Math.max(size * 0.7f, 0.5f));
            ps.pushPose();
            ps.translate(b.x - cp.x, b.y - cp.y, b.z - cp.z);
            ps.mulPose(cam.rotation());
            ps.scale(size, size, size);
            PoseStack.Pose pose = ps.last();
            float cg = b.seed, cb = b.bright;
            vc.vertex(pose.pose(), -1f, -1f, 0f).uv(0f, 1f).color(t, cg, cb, alpha).endVertex();
            vc.vertex(pose.pose(), 1f, -1f, 0f).uv(1f, 1f).color(t, cg, cb, alpha).endVertex();
            vc.vertex(pose.pose(), 1f, 1f, 0f).uv(1f, 0f).color(t, cg, cb, alpha).endVertex();
            vc.vertex(pose.pose(), -1f, 1f, 0f).uv(0f, 0f).color(t, cg, cb, alpha).endVertex();
            ps.popPose();
        }
        buf.endBatch(type);
    }
}
