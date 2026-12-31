package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * Analog video interference. The snow is painted into a few small textures once and then only
 * drawn, so a frame costs a handful of draw calls however strong the jamming is.
 */
final class Static {
    private static final int W = 256, H = 144, FRAMES = 6;
    private static final ResourceLocation[] SNOW = new ResourceLocation[FRAMES];
    private static final Random RNG = new Random();

    private Static() {}

    private static void build() {
        Random r = new Random(7);
        for (int f = 0; f < FRAMES; f++) {
            NativeImage image = new NativeImage(W, H, false);
            for (int y = 0; y < H; y++) {
                int line = r.nextInt(70) - 35; // whole scan lines are lighter or darker
                int streak = 0;
                for (int x = 0; x < W; x++) {
                    if (r.nextInt(90) == 0) streak = 3 + r.nextInt(18); // short bright dashes
                    int grey = Math.max(0, Math.min(255, 110 + line + (int) (r.nextGaussian() * 55) + (streak > 0 ? 110 : 0)));
                    if (streak > 0) streak--;
                    image.setPixelRGBA(x, y, 0xFF000000 | grey << 16 | grey << 8 | grey);
                }
            }
            SNOW[f] = Minecraft.getInstance().getTextureManager().register("airwar_static_" + f, new DynamicTexture(image));
        }
    }

    /** jam: about 0.3 light, 0.7 heavy, 1 the link is gone. */
    static void draw(GuiGraphics g, int w, int h, float jam) {
        if (jam <= 0.08f) return;
        if (SNOW[0] == null) build();
        long now = System.currentTimeMillis();
        RNG.setSeed(now / 45L); // the picture changes about 22 times a second
        float strength = Math.min(1f, jam);

        // the picture loses contrast first
        g.fill(0, 0, w, h, (int) (strength * 70) << 24 | 0x777C80);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ResourceLocation snow = SNOW[RNG.nextInt(FRAMES)];
        g.setColor(1f, 1f, 1f, strength * strength * 0.8f + 0.04f);
        g.blit(snow, 0, 0, w, h, 0f, 0f, W, H, W, H);

        // torn lines: a few strips of the picture that lost sync
        int bands = 1 + (int) (strength * 5);
        for (int i = 0; i < bands; i++) {
            if (RNG.nextFloat() > strength + 0.15f) continue;
            int y = RNG.nextInt(Math.max(1, h)), tall = 1 + RNG.nextInt(2 + (int) (strength * 10));
            g.setColor(1f, 1f, 1f, Math.min(1f, 0.25f + strength * 0.7f));
            g.blit(SNOW[RNG.nextInt(FRAMES)], RNG.nextInt(17) - 8, y, w, tall, 0f, RNG.nextInt(H - 16), W, 12, W, H);
        }
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();

        // a dim bar slowly rolling down the screen
        int bar = h / 7, at = (int) (now / 9L % (h + bar)) - bar;
        g.fill(0, at, w, at + bar, (int) (strength * 60) << 24);

        // nearly no signal: the frame drops out now and then
        if (jam > 0.9f && RNG.nextInt(14) == 0) g.fill(0, 0, w, h, 0xB0000000);
    }
}
