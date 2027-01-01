package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Analog video interference. The snow is painted into a few textures once; a frame then costs
 * a few draw calls and, under heavy jamming, one copy of the picture.
 */
final class Static {
    private static final int W = 640, H = 360, FRAMES = 4;
    private static final ResourceLocation[] SNOW = new ResourceLocation[FRAMES];
    private static final Random RNG = new Random();

    private Static() {}

    /** Called when a flight starts, so the textures are not built in the middle of it. */
    static void prepare() {
        if (SNOW[0] != null) return;
        Random r = new Random(7);
        for (int f = 0; f < FRAMES; f++) {
            NativeImage image = new NativeImage(W, H, false);
            for (int y = 0; y < H; y++) {
                float line = (float) r.nextGaussian() * 14, smear = 0;
                int streak = 0;
                for (int x = 0; x < W; x++) {
                    // analog video has little horizontal bandwidth: the grain runs sideways
                    smear = smear * 0.55f + (float) r.nextGaussian() * 48;
                    if (r.nextInt(700) == 0) streak = 4 + r.nextInt(30);
                    int grey = (int) (112 + line + smear + (streak > 0 ? 100 : 0));
                    if (streak > 0) streak--;
                    int tint = r.nextInt(40) == 0 ? r.nextInt(70) - 35 : 0; // stray colour dots
                    image.setPixelRGBA(x, y, 0xFF000000 | clamp(grey - tint) << 16 | clamp(grey) << 8 | clamp(grey + tint));
                }
            }
            SNOW[f] = Minecraft.getInstance().getTextureManager().register("airwar_static_" + f, new DynamicTexture(image));
        }
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

    /** jam: about 0.3 light, 0.7 heavy, 1 the link is gone. */
    static void draw(GuiGraphics g, int w, int h, float jam) {
        if (jam <= 0.08f) return;
        prepare();
        long now = System.currentTimeMillis();
        RNG.setSeed(now / 40L); // 25 changes a second, like the video itself
        float s = Math.min(1f, jam);

        if (s > 0.45f) tear(g, w, h, s);

        g.fill(0, 0, w, h, (int) (s * s * 90) << 24 | 0x80858A); // colour and contrast wash out

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1f, 1f, 1f, Math.min(0.95f, s * s * s * 0.75f + s * 0.12f));
        int rw = W * 3 / 4, rh = H * 3 / 4;
        g.blit(SNOW[RNG.nextInt(FRAMES)], 0, 0, w, h, RNG.nextInt(W - rw), RNG.nextInt(H - rh), rw, rh, W, H);

        // bright bursts across single lines
        int bursts = (int) (s * s * 9);
        for (int i = 0; i < bursts; i++) {
            g.setColor(1f, 1f, 1f, 0.35f + RNG.nextFloat() * 0.5f);
            g.blit(SNOW[RNG.nextInt(FRAMES)], 0, RNG.nextInt(Math.max(1, h)), w, 1 + RNG.nextInt(2), 0f, RNG.nextInt(H - 4), W / 3, 2, W, H);
        }
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();

        // a dim bar slowly rolling down the screen
        int bar = h / 6, at = (int) (now / 7L % (h + bar)) - bar;
        for (int i = 0; i < 4; i++) g.fill(0, at + i * bar / 10, w, at + bar - i * bar / 10, (int) (s * 20) << 24);

        // nearly no signal: the frame drops out now and then
        if (jam > 0.9f && RNG.nextInt(9) == 0) g.fill(0, 0, w, h, 0xC0000000);
    }

    /** Lines lose sync: strips of the real picture jump sideways. */
    private static void tear(GuiGraphics g, int w, int h, float s) {
        int texture = ScreenCopy.grab(g);
        Matrix4f m = g.pose().last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
        int bands = 2 + (int) (s * 7);
        for (int i = 0; i < bands; i++) {
            float y0 = RNG.nextInt(Math.max(1, h)), y1 = Math.min(h, y0 + 2 + RNG.nextInt(3 + (int) (s * 14)));
            float off = (float) RNG.nextGaussian() * s * s * 18;
            float v0 = 1f - y0 / h, v1 = 1f - y1 / h;
            bb.vertex(m, off, y0, 0.0f).uv(0f, v0).endVertex();
            bb.vertex(m, off, y1, 0.0f).uv(0f, v1).endVertex();
            bb.vertex(m, w + off, y1, 0.0f).uv(1f, v1).endVertex();
            bb.vertex(m, off, y0, 0.0f).uv(0f, v0).endVertex();
            bb.vertex(m, w + off, y1, 0.0f).uv(1f, v1).endVertex();
            bb.vertex(m, w + off, y0, 0.0f).uv(1f, v0).endVertex();
        }
        BufferUploader.drawWithShader(bb.end());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }
}
