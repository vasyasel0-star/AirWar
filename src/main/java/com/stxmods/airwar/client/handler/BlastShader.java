/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.Camera
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderStateShard$ShaderStateShard
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.RenderType$CompositeState
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterShadersEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="airwar", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class BlastShader {
    private static ShaderInstance fireball;
    private static RenderType type;
    private static final List<Ball> BALLS;

    private BlastShader() {
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent e) {
        try {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), new ResourceLocation("airwar", "blast_fireball"), DefaultVertexFormat.f_85819_), s -> {
                fireball = s;
            });
        }
        catch (Throwable t) {
            System.err.println("[AirWar] fireball shader failed to load, using sprites only: " + String.valueOf(t));
        }
    }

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
                --b.delay;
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
        x = Mth.m_14036_((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    public static void render(PoseStack ps, MultiBufferSource.BufferSource buf, Camera cam, Vec3 cp, float pt) {
        if (BALLS.isEmpty() || fireball == null) {
            return;
        }
        if (type == null) {
            type = Shards.make();
        }
        VertexConsumer vc = buf.m_6299_(type);
        for (Ball b : BALLS) {
            if (b.delay > 0) continue;
            float t = ((float)b.age + pt) / (float)b.life;
            float grow = 1.0f - (float)Math.pow(1.0f - Math.min(1.0f, t / 0.2f), 3.0);
            float size = b.radius * (0.3f + 0.7f * grow) * (1.0f + 0.2f * t);
            float alpha = BlastShader.smooth(t / 0.04f) * (1.0f - BlastShader.smooth((t - 0.5f) / 0.5f));
            if (alpha < 0.01f) continue;
            double dx = b.x - cp.f_82479_;
            double dy = b.y - cp.f_82480_;
            double dz = b.z - cp.f_82481_;
            float dd = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            alpha *= 0.2f + 0.8f * BlastShader.smooth((dd - size * 0.3f) / Math.max(size * 0.7f, 0.5f));
            ps.m_85836_();
            ps.m_85837_(b.x - cp.f_82479_, b.y - cp.f_82480_, b.z - cp.f_82481_);
            ps.m_252781_(cam.m_253121_());
            ps.m_85841_(size, size, size);
            PoseStack.Pose pose = ps.m_85850_();
            float cg = b.seed;
            float cb = b.bright;
            vc.m_252986_(pose.m_252922_(), -1.0f, -1.0f, 0.0f).m_7421_(0.0f, 1.0f).m_85950_(t, cg, cb, alpha).m_5752_();
            vc.m_252986_(pose.m_252922_(), 1.0f, -1.0f, 0.0f).m_7421_(1.0f, 1.0f).m_85950_(t, cg, cb, alpha).m_5752_();
            vc.m_252986_(pose.m_252922_(), 1.0f, 1.0f, 0.0f).m_7421_(1.0f, 0.0f).m_85950_(t, cg, cb, alpha).m_5752_();
            vc.m_252986_(pose.m_252922_(), -1.0f, 1.0f, 0.0f).m_7421_(0.0f, 0.0f).m_85950_(t, cg, cb, alpha).m_5752_();
            ps.m_85849_();
        }
        buf.m_109912_(type);
    }

    static {
        BALLS = new ArrayList<Ball>();
    }

    private static final class Ball {
        double x;
        double y;
        double z;
        double vy;
        float radius;
        float seed;
        float bright;
        int life;
        int age;
        int delay;

        private Ball() {
        }
    }

    private static final class Shards
    extends RenderType {
        private Shards() {
            super("airwar_fireball_shards", DefaultVertexFormat.f_85814_, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
        }

        static RenderType make() {
            return RenderType.m_173215_((String)"airwar_fireball", (VertexFormat)DefaultVertexFormat.f_85819_, (VertexFormat.Mode)VertexFormat.Mode.QUADS, (int)256, (boolean)false, (boolean)false, (RenderType.CompositeState)RenderType.CompositeState.m_110628_().m_173292_(new RenderStateShard.ShaderStateShard(() -> fireball)).m_110685_(f_110135_).m_110687_(f_110115_).m_110661_(f_110110_).m_110691_(false));
        }
    }
}

