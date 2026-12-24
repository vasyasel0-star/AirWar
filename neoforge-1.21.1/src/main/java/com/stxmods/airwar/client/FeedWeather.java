package com.stxmods.airwar.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.stxmods.airwar.chuika.JamClient;
import com.stxmods.airwar.client.handler.BlastGlow;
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
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Feed-only effects: camera sway and water drops in rain / snow, thermal pass on top of shader packs. */
public final class FeedWeather {
    private static final ResourceLocation DROP = ResourceLocation.fromNamespaceAndPath("airwar", "textures/gui/raindrop.png");
    private static final ResourceLocation THERMAL = ResourceLocation.fromNamespaceAndPath("airwar", "shaders/post/thermal.json");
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

    /** A shader pack replaces the world pipeline, so the thermal chain is run here, on the finished picture. */
    private static void thermal(GuiGraphics gfx, float partial) {
        if (chainFailed || !JamClient.isThermalOn() || !BlastGlow.shadersOn()) {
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

    private static void drops(GuiGraphics gfx, float wet) {
        float now = (System.nanoTime() / 1000000L % 10000000L) / 1000.0f;
        DROPS.removeIf(d -> now - d[3] > d[4] || now < d[3]);
        if (wet > 0.0f && DROPS.size() < (int) (14 * Math.min(1.0f, wet)) && RND.nextFloat() < 0.08f) {
            // keep the middle of the picture mostly clear
            float x = RND.nextFloat(), y = RND.nextFloat();
            if (Math.abs(x - 0.5f) > 0.18f || Math.abs(y - 0.5f) > 0.18f) {
                DROPS.add(new float[]{x, y, 7 + RND.nextInt(12), now, 2.0f + RND.nextFloat() * 3.0f});
            }
        }
        if (DROPS.isEmpty()) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (float[] d : DROPS) {
            float age = (now - d[3]) / d[4];
            float alpha = Math.min(1.0f, age * 12.0f) * Math.min(1.0f, (1.0f - age) * 2.5f);
            int size = (int) d[2];
            int x = (int) (d[0] * gfx.guiWidth());
            int y = (int) (d[1] * gfx.guiHeight() + age * age * size);
            gfx.setColor(1.0f, 1.0f, 1.0f, alpha * 0.8f);
            gfx.blit(DROP, x, y, size, size * 5 / 4, 0.0f, 0.0f, 32, 40, 32, 40);
        }
        gfx.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
