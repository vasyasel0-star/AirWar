package com.stxmods.airwar.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.util.RC;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.client.event.ViewportEvent;

/** Feed-only effects: camera sway and water drops in rain / snow, thermal pass on top of shader packs. */
public final class FeedWeather {
    private static final ResourceLocation THERMAL = new ResourceLocation("airwar", "shaders/post/thermal.json");
    private static final Random RND = new Random();
    private static final List<float[]> DROPS = new ArrayList<>(); // x, y (0..1), size, born, life
    private static PostChain chain;
    private static int chainW, chainH;
    private static boolean chainFailed;

    private FeedWeather() {
    }

    private static float wet(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return 0.0f;
        }
        float rain = mc.level.getRainLevel(partial);
        if (rain <= 0.01f) {
            return 0.0f;
        }
        BlockPos pos = BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        if (!mc.level.canSeeSky(pos) || mc.level.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.NONE) {
            return 0.0f;
        }
        return rain * (1.0f + 0.6f * mc.level.getThunderLevel(partial));
    }

    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        if (!(Minecraft.getInstance().screen instanceof DroneFeedScreen)) {
            return;
        }
        float wet = wet((float) event.getPartialTick());
        if (wet <= 0.0f) {
            return;
        }
        double t = System.nanoTime() / 1.0e9;
        event.setRoll(event.getRoll() + wet * (float) (1.3 * Math.sin(t * 1.9) + 0.6 * Math.sin(t * 4.3 + 1.0)));
        event.setPitch(event.getPitch() + wet * (float) (0.45 * Math.sin(t * 2.6 + 2.0) + 0.2 * Math.sin(t * 6.1)));
        event.setYaw(event.getYaw() + wet * (float) (0.5 * Math.sin(t * 1.3 + 4.0)));
    }

    public static void render(GuiGraphics gfx, float partial) {
        thermal(gfx, partial);
        drops(gfx, wet(partial));
    }

    /** Vanilla post effects are lost under shader packs, so the chain is run here, on the finished picture. */
    private static void thermal(GuiGraphics gfx, float partial) {
        if (chainFailed || !JamClient.isThermalOn()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        try {
            RenderTarget main = mc.getMainRenderTarget();
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), main, THERMAL);
                chainW = 0;
            }
            if (chainW != main.width || chainH != main.height) {
                chainW = main.width;
                chainH = main.height;
                chain.resize(chainW, chainH);
            }
            gfx.flush();
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            chain.process(partial);
            main.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        } catch (Throwable t) {
            chainFailed = true;
            mc.getMainRenderTarget().bindWrite(true);
            RC.log(t);
        }
    }

    public static boolean thermalBroken() {
        return chainFailed;
    }

    private static TextureTarget copy;

    /** Real drops on glass: each one is a small lens that shows an inverted piece of the picture behind it. */
    private static void drops(GuiGraphics gfx, float wet) {
        float now = (System.nanoTime() / 1000000L % 10000000L) / 1000.0f;
        float W = gfx.guiWidth(), H = gfx.guiHeight();
        DROPS.removeIf(d -> now - d[3] > d[4] || now < d[3]);
        if (wet > 0.0f) {
            int big = 0, small = 0;
            for (float[] d : DROPS) {
                if (d[2] > 4.0f) {
                    big++;
                } else {
                    small++;
                }
            }
            if (big < 9 * Math.min(1.0f, wet) && RND.nextFloat() < 0.05f) {
                add(6.0f + RND.nextFloat() * 8.0f, now, 3.0f + RND.nextFloat() * 4.0f, RND.nextFloat() < 0.35f ? 0.25f : 0.0f);
            }
            if (small < 45 * Math.min(1.0f, wet) && RND.nextFloat() < 0.3f) {
                add(1.4f + RND.nextFloat() * 2.0f, now, 2.0f + RND.nextFloat() * 5.0f, 0.0f);
            }
        }
        if (DROPS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        gfx.flush();
        if (copy == null || copy.width != main.width || copy.height != main.height) {
            if (copy != null) {
                copy.destroyBuffers();
            }
            copy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
            copy.setFilterMode(9729);
        }
        GlStateManager._glBindFramebuffer(36008, main.frameBufferId);
        GlStateManager._glBindFramebuffer(36009, copy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, 16384, 9728);
        copy.bindWrite(false);
        RenderSystem.colorMask(false, false, false, true); // make the copy opaque
        RenderSystem.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
        RenderSystem.clear(16384, Minecraft.ON_OSX);
        RenderSystem.colorMask(true, true, true, true);
        main.bindWrite(false);

        Matrix4f m = gfx.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        for (float[] d : DROPS) {
            float age = now - d[3];
            float alpha = Math.min(1.0f, age * 8.0f) * Math.min(1.0f, (d[4] - age) * 1.2f);
            if (alpha <= 0.12f) {
                continue;
            }
            float cx = d[0] * W;
            float cy = d[1] * H + d[5] * age * age * 9.0f; // heavy drops start to slide
            lens(m, cx, cy, d[2], d[6], alpha, W, H);
            if (d[5] > 0.0f && age > 1.0f) {
                for (int i = 1; i <= 3; i++) {
                    float ty = d[1] * H + (cy - d[1] * H) * i / 4.0f;
                    lens(m, cx + (float) Math.sin(d[6] + i * 2.1f) * 1.5f, ty, d[2] * (0.14f + 0.05f * i), d[6] + i, alpha, W, H);
                }
            }
            if (d[2] > 2.5f) {
                glint(m, cx - d[2] * 0.32f, cy - d[2] * 0.45f, d[2] * 0.17f, alpha * 0.75f);
            }
        }
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    private static void add(float radius, float now, float life, float slide) {
        float x = RND.nextFloat(), y = RND.nextFloat();
        // keep the middle of the picture clear
        if (Math.abs(x - 0.5f) > 0.2f || Math.abs(y - 0.5f) > 0.2f) {
            DROPS.add(new float[]{x, y, radius, now, life, slide, RND.nextFloat() * 6.28f});
        }
    }

    /** Point i of the drop's irregular outline, scaled by k: {x, y}. */
    private static float[] rim(float cx, float cy, float r, float seed, int i, float k) {
        double a = i * Math.PI * 2.0 / 20.0;
        double wobble = 1.0 + 0.09 * Math.sin(3.0 * a + seed) + 0.05 * Math.sin(5.0 * a + seed * 2.0f);
        double sin = Math.sin(a);
        return new float[]{cx + (float) (Math.cos(a) * r * wobble * k), cy + (float) (sin * r * wobble * k * (sin > 0 ? 1.3 : 1.05))};
    }

    private static void lens(Matrix4f m, float cx, float cy, float r, float seed, float alpha, float W, float H) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, copy.getColorTextureId());
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
        float[] rings = {0.0f, 0.72f, 1.0f, 1.12f};
        for (int ring = 0; ring < 3; ring++) {
            for (int i = 0; i < 20; i++) {
                int[][] quad = {{ring, i}, {ring + 1, i}, {ring + 1, i + 1}, {ring, i}, {ring + 1, i + 1}, {ring, i + 1}};
                for (int[] q : quad) {
                    float[] p = rim(cx, cy, r, seed, q[1], rings[q[0]]);
                    float low = (p[1] - cy) / (r * 1.3f); // -1 top .. 1 bottom
                    float shade = q[0] < 2 ? 1.0f : Math.max(0.3f, 0.6f + 0.3f * low);
                    float a = q[0] == 3 ? alpha * 0.14f : alpha;
                    float u = clamp01((cx - (p[0] - cx) * 1.7f) / W);
                    float v = 1.0f - clamp01((cy - (p[1] - cy) * 1.7f) / H);
                    bb.vertex(m, p[0], p[1], 0.0f).uv(u, v).color(shade, shade, Math.min(1.0f, shade * 1.04f), a).endVertex();
                }
            }
        }
        BufferUploader.drawWithShader(bb.end());
    }

    private static void glint(Matrix4f m, float cx, float cy, float r, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 20; i++) {
            float[] p = rim(cx, cy, r, 0.0f, i, 1.0f);
            float[] q = rim(cx, cy, r, 0.0f, i + 1, 1.0f);
            bb.vertex(m, cx, cy, 0.0f).color(1.0f, 1.0f, 1.0f, alpha).endVertex();
            bb.vertex(m, p[0], p[1], 0.0f).color(1.0f, 1.0f, 1.0f, 0.15f * alpha).endVertex();
            bb.vertex(m, q[0], q[1], 0.0f).color(1.0f, 1.0f, 1.0f, 0.15f * alpha).endVertex();
        }
        BufferUploader.drawWithShader(bb.end());
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }
}
