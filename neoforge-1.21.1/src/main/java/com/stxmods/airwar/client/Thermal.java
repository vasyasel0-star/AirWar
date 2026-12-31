package com.stxmods.airwar.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * Runs the thermal shader on the finished world picture, just before the HUD. The vanilla post
 * effect slot is not used: the game empties it whenever the camera entity changes.
 */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Thermal {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "shaders/post/thermal.json");
    private static PostChain chain;
    private static int width, height;
    private static boolean failed;

    /** Called on resource reload, so that a failed or stale chain is built again. */
    static void reset() {
        if (chain != null) chain.close();
        chain = null;
        failed = false;
    }

    static boolean broken() { return failed; }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void render(RenderGuiEvent.Pre e) {
        if (failed || !Pilot.isThermalOn()) return;
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        try {
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), main, SHADER);
                width = 0;
            }
            if (width != main.width || height != main.height) {
                width = main.width;
                height = main.height;
                chain.resize(width, height);
            }
            e.getGuiGraphics().flush();
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            chain.process(e.getPartialTick().getGameTimeDeltaTicks());
        } catch (Exception ex) {
            failed = true;
            System.err.println("[AirWar] thermal shader failed: " + ex);
        }
        main.bindWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }
}
