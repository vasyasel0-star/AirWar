package com.stxmods.airwar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Drone camera in bad weather: water drops on the lens and a swaying picture. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class RainFx {
    private static final Random RND = new Random();
    private static final List<float[]> DROPS = new ArrayList<>(); // x, y (0..1), size, born, life, slide, seed

    private RainFx() {
    }

    private static float wet(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!Settings.rainFx || mc.level == null) return 0.0f;
        float rain = mc.level.getRainLevel(partial);
        if (rain <= 0.01f) return 0.0f;
        BlockPos pos = BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        if (!mc.level.canSeeSky(pos)
                || mc.level.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.NONE) {
            return 0.0f;
        }
        return rain * (1.0f + 0.6f * mc.level.getThunderLevel(partial));
    }

    /** Runs after the pilot camera has set its angles, and only adds to them. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (!Pilot.flying()) return;
        float wet = wet((float) event.getPartialTick());
        if (wet <= 0.0f) return;
        double t = System.nanoTime() / 1.0e9;
        event.setRoll(event.getRoll() + wet * (float) (1.3 * Math.sin(t * 1.9) + 0.6 * Math.sin(t * 4.3 + 1.0)));
        event.setPitch(event.getPitch() + wet * (float) (0.45 * Math.sin(t * 2.6 + 2.0) + 0.2 * Math.sin(t * 6.1)));
        event.setYaw(event.getYaw() + wet * (float) (0.5 * Math.sin(t * 1.3 + 4.0)));
    }

    static void clear() {
        DROPS.clear();
        last = 0;
    }

    private static long last;

    /** Call before the rest of the flight HUD: the drops bend the picture that is already drawn. */
    static void render(GuiGraphics gfx, float partial) {
        drops(gfx, wet(partial));
    }

    // a drop: x, y (gui pixels), radius, age, life, slides (0 or 1), seed, speed, distance since the last bead
    private static void drops(GuiGraphics gfx, float wet) {
        long nano = System.nanoTime();
        float dt = last == 0 ? 0f : Math.min(0.05f, (nano - last) / 1.0e9f);
        last = nano;
        float W = gfx.guiWidth(), H = gfx.guiHeight();
        float amount = Math.min(1.0f, wet);
        if (amount > 0.0f) {
            if (RND.nextFloat() < dt * 3f * amount) add(W, H, 5f + RND.nextFloat() * 5f, 4f + RND.nextFloat() * 5f, RND.nextFloat() < 0.45f);
            if (RND.nextFloat() < dt * 18f * amount) add(W, H, 1.2f + RND.nextFloat() * 2f, 2f + RND.nextFloat() * 5f, false);
        }
        List<float[]> beads = new ArrayList<>();
        for (float[] d : DROPS) {
            d[3] += dt;
            if (d[5] > 0 && d[3] > 0.8f) {
                // water runs in jerks: it sticks, collects itself and slides on
                boolean moving = Math.sin(d[3] * 3.1f + d[6]) > -0.1;
                d[7] = moving ? Math.min(70f, d[7] + 90f * dt) : d[7] * (float) Math.pow(0.02, dt);
                float step = d[7] * dt;
                d[1] += step;
                d[0] += (float) Math.sin(d[1] * 0.11f + d[6]) * step * 0.18f;
                d[8] += step;
                if (d[8] > d[2] * 1.7f && DROPS.size() + beads.size() < 90) { // a bead is left on the trail
                    d[8] = 0;
                    beads.add(new float[]{d[0] + (RND.nextFloat() - 0.5f) * 2f, d[1] - d[2] * 1.5f,
                            d[2] * (0.18f + RND.nextFloat() * 0.14f), 0.2f, 1.5f + RND.nextFloat() * 1.5f, 0, RND.nextFloat() * 6.28f, 0, 0});
                    d[2] *= 0.985f;
                }
            }
        }
        DROPS.addAll(beads);
        DROPS.removeIf(d -> d[3] > d[4] || d[1] > H + 12);
        if (DROPS.stream().noneMatch(d -> alpha(d) > 0.12f)) return; // an empty buffer must never be started

        int texture = ScreenCopy.grab(gfx);
        Matrix4f m = gfx.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        // all lenses in one draw call, all reflections in a second one
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (float[] d : DROPS) {
            float alpha = alpha(d);
            if (alpha <= 0.12f) continue;
            lens(bb, m, d[0], d[1], d[2], d[6], alpha, W, H);
        }
        BufferUploader.drawWithShader(bb.end());
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder light = Tesselator.getInstance().getBuilder();
        light.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (float[] d : DROPS) {
            float alpha = alpha(d), r = d[2];
            if (alpha <= 0.12f) continue;
            spot(light, m, d[0] - r * 0.34f, d[1] - r * 0.42f, r * 0.26f, r * 0.18f, alpha * 0.85f);
            spot(light, m, d[0] + r * 0.12f, d[1] + r * 0.82f, r * 0.62f, r * 0.24f, alpha * 0.38f); // light gathered at the bottom
            if (r > 4f) spot(light, m, d[0] + r * 0.4f, d[1] + r * 0.3f, r * 0.1f, r * 0.1f, alpha * 0.6f);
        }
        BufferUploader.drawWithShader(light.end());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    private static float alpha(float[] d) {
        return Math.min(1.0f, d[3] * 8.0f) * Math.min(1.0f, (d[4] - d[3]) * 1.2f);
    }

    private static void add(float W, float H, float radius, float life, boolean slides) {
        if (DROPS.size() >= 80) return;
        float x = RND.nextFloat(), y = RND.nextFloat();
        // keep the middle of the picture clear
        if (Math.abs(x - 0.5f) > 0.18f || Math.abs(y - 0.5f) > 0.18f) {
            DROPS.add(new float[]{x * W, y * H, radius, 0, life, slides ? 1 : 0, RND.nextFloat() * 6.28f, 0, 0});
        }
    }

    /** Point i of n on the drop's irregular outline, scaled by k: {x, y}. */
    private static float[] rim(float cx, float cy, float r, float seed, int i, int n, float k) {
        double a = i * Math.PI * 2.0 / n;
        double wobble = 1.0 + 0.09 * Math.sin(3.0 * a + seed) + 0.05 * Math.sin(5.0 * a + seed * 2.0f);
        double sin = Math.sin(a);
        return new float[]{cx + (float) (Math.cos(a) * r * wobble * k), cy + (float) (sin * r * wobble * k * (sin > 0 ? 1.28 : 1.04))};
    }

    private static void lens(BufferBuilder bb, Matrix4f m, float cx, float cy, float r, float seed, float alpha, float W, float H) {
        int n = r > 3f ? 20 : 10;
        float[] rings = {0.0f, 0.68f, 1.0f, 1.14f};
        for (int ring = 0; ring < 3; ring++) {
            for (int i = 0; i < n; i++) {
                int[][] quad = {{ring, i}, {ring + 1, i}, {ring + 1, i + 1}, {ring, i}, {ring + 1, i + 1}, {ring, i + 1}};
                for (int[] q : quad) {
                    float[] p = rim(cx, cy, r, seed, q[1], n, rings[q[0]]);
                    float low = (p[1] - cy) / (r * 1.28f); // -1 top .. 1 bottom
                    // clear in the middle, a dark edge that is heaviest at the top, then a soft shadow
                    float shade = q[0] < 2 ? 1.06f - 0.06f * q[0] : Math.max(0.28f, 0.62f + 0.32f * low);
                    float a = q[0] == 3 ? 0.0f : alpha;
                    float u = clamp01((cx - (p[0] - cx) * 1.8f) / W);
                    float v = 1.0f - clamp01((cy - (p[1] - cy) * 1.8f) / H);
                    float c = Math.min(1.0f, shade);
                    bb.vertex(m, p[0], p[1], 0.0f).uv(u, v).color(c, c, Math.min(1.0f, shade * 1.04f), a).endVertex();
                }
            }
        }
    }

    /** A soft white oval. */
    private static void spot(BufferBuilder bb, Matrix4f m, float cx, float cy, float rx, float ry, float alpha) {
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5, b = (i + 1) * Math.PI / 5;
            bb.vertex(m, cx, cy, 0.0f).color(1.0f, 1.0f, 1.0f, alpha).endVertex();
            bb.vertex(m, cx + (float) Math.cos(a) * rx, cy + (float) Math.sin(a) * ry, 0.0f).color(1.0f, 1.0f, 1.0f, 0.0f).endVertex();
            bb.vertex(m, cx + (float) Math.cos(b) * rx, cy + (float) Math.sin(b) * ry, 0.0f).color(1.0f, 1.0f, 1.0f, 0.0f).endVertex();
        }
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }
}
