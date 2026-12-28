package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.RemoteItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Redesigned 3D FPV radio transmitter (RadioMaster-style) with a live illuminated OLED mini-screen:
 * - Shows LINKED + animated signal bars + drone name when newly linked
 * - Shows SIGNAL LOST + animated TV static when a drone crashes/disconnects
 * - Shows standby telemetry (TX 5.8G / READY / LINKED status) when held
 */
public final class RemoteRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation WHITE = new ResourceLocation(AirWar.ID, "textures/misc/thermal_white.png");
    private static final int FULL = 0x00F000F0;
    private static final int SCR_W = 96;
    private static final int SCR_H = 56;
    private static RemoteRenderer instance;
    private final Random rng = new Random();

    private RemoteRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static RemoteRenderer get() {
        if (instance == null) instance = new RemoteRenderer();
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        if (ctx == ItemDisplayContext.GUI) {
            ps.mulPose(Axis.XP.rotationDegrees(18));
            ps.mulPose(Axis.YP.rotationDegrees(-22));
            ps.scale(1.22f, 1.22f, 1.22f);
        } else if (ctx.firstPerson()) {
            ps.mulPose(Axis.XP.rotationDegrees(-32));
            ps.mulPose(Axis.YP.rotationDegrees(6));
            ps.translate(0.0, -0.02, 0.0);
        } else {
            ps.scale(0.72f, 0.72f, 0.72f);
        }

        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(WHITE));

        // Main chassis (matte charcoal)
        rgbBox(ps, vc, light, overlay, -0.34f, -0.17f, -0.075f, 0.34f, 0.19f, 0.045f, 0.11f, 0.12f, 0.14f);
        // Beveled upper faceplate
        rgbBox(ps, vc, light, overlay, -0.31f, -0.14f, 0.042f, 0.31f, 0.17f, 0.056f, 0.16f, 0.17f, 0.20f);
        // Side ergonomic rubberized grips
        rgbBox(ps, vc, light, overlay, -0.40f, -0.25f, -0.068f, -0.27f, 0.05f, 0.032f, 0.06f, 0.065f, 0.075f);
        rgbBox(ps, vc, light, overlay, 0.27f, -0.25f, -0.068f, 0.40f, 0.05f, 0.032f, 0.06f, 0.065f, 0.075f);
        // Grip accent strips (olive/tactical)
        rgbBox(ps, vc, light, overlay, -0.404f, -0.18f, -0.03f, -0.39f, -0.02f, 0.02f, 0.22f, 0.32f, 0.22f);
        rgbBox(ps, vc, light, overlay, 0.39f, -0.18f, -0.03f, 0.404f, -0.02f, 0.02f, 0.22f, 0.32f, 0.22f);

        // Carrying handle / top bumper rail
        rgbBox(ps, vc, light, overlay, -0.18f, 0.23f, -0.05f, 0.18f, 0.26f, -0.015f, 0.14f, 0.15f, 0.17f);
        rgbBox(ps, vc, light, overlay, -0.18f, 0.19f, -0.05f, -0.15f, 0.26f, -0.015f, 0.14f, 0.15f, 0.17f);
        rgbBox(ps, vc, light, overlay, 0.15f, 0.19f, -0.05f, 0.18f, 0.26f, -0.015f, 0.14f, 0.15f, 0.17f);

        // Dual anodized gimbals & sticks
        for (float x : new float[]{-0.195f, 0.195f}) {
            // Outer anodized ring
            rgbBox(ps, vc, light, overlay, x - 0.088f, -0.035f, 0.054f, x + 0.088f, 0.14f, 0.068f, 0.28f, 0.30f, 0.33f);
            // Recessed gimbal well
            rgbBox(ps, vc, light, overlay, x - 0.068f, -0.015f, 0.056f, x + 0.068f, 0.12f, 0.070f, 0.05f, 0.055f, 0.065f);
            // Metal stick shaft
            rgbBox(ps, vc, light, overlay, x - 0.011f, 0.041f, 0.065f, x + 0.011f, 0.063f, 0.165f, 0.72f, 0.75f, 0.78f);
            // Anodized thumb grip tip
            rgbBox(ps, vc, light, overlay, x - 0.028f, 0.025f, 0.155f, x + 0.028f, 0.079f, 0.182f, 0.85f, 0.28f, 0.16f);
        }

        // Shoulder toggle switches & trim buttons
        rgbBox(ps, vc, light, overlay, -0.31f, 0.19f, -0.045f, -0.27f, 0.245f, -0.01f, 0.65f, 0.68f, 0.72f);
        rgbBox(ps, vc, light, overlay, -0.24f, 0.19f, -0.035f, -0.205f, 0.23f, -0.005f, 0.65f, 0.68f, 0.72f);
        rgbBox(ps, vc, light, overlay, 0.205f, 0.19f, -0.035f, 0.24f, 0.23f, -0.005f, 0.65f, 0.68f, 0.72f);
        rgbBox(ps, vc, light, overlay, 0.27f, 0.19f, -0.045f, 0.31f, 0.245f, -0.01f, 0.65f, 0.68f, 0.72f);

        // Center folding dipole antenna + right stubby patch antenna
        rgbBox(ps, vc, light, overlay, -0.018f, 0.19f, -0.04f, 0.018f, 0.43f, -0.012f, 0.08f, 0.09f, 0.10f);
        rgbBox(ps, vc, light, overlay, -0.024f, 0.39f, -0.046f, 0.024f, 0.44f, -0.006f, 0.16f, 0.18f, 0.20f);
        rgbBox(ps, vc, light, overlay, 0.11f, 0.19f, -0.048f, 0.15f, 0.27f, -0.01f, 0.12f, 0.13f, 0.15f);

        // Screen bezel frame
        rgbBox(ps, vc, light, overlay, -0.145f, -0.145f, 0.055f, 0.145f, 0.035f, 0.068f, 0.04f, 0.045f, 0.055f);

        // Status LED bar above the screen
        RemoteLinkState.Mode mode = RemoteLinkState.mode();
        boolean hasTagLink = stack.hasTag() && stack.getTag().hasUUID(RemoteItem.KEY);
        float ledR = 0.2f, ledG = 0.85f, ledB = 0.95f;
        if (mode == RemoteLinkState.Mode.LOST) {
            ledR = 1.0f; ledG = 0.15f; ledB = 0.15f;
        } else if (mode == RemoteLinkState.Mode.LINKED || hasTagLink) {
            ledR = 0.18f; ledG = 1.0f; ledB = 0.48f;
        }
        TargetDesignatorRenderer.drawBox(ps, vc, FULL, overlay, -0.045f, 0.148f, 0.055f, 0.045f, 0.162f, 0.067f, ledR, ledG, ledB);

        // Power / menu mini buttons next to screen
        rgbBox(ps, vc, light, overlay, -0.08f, 0.075f, 0.055f, -0.03f, 0.105f, 0.067f, 0.30f, 0.32f, 0.36f);
        rgbBox(ps, vc, light, overlay, 0.03f, 0.075f, 0.055f, 0.08f, 0.105f, 0.067f, 0.30f, 0.32f, 0.36f);
        // Center power button (green/red accent)
        TargetDesignatorRenderer.drawBox(ps, vc, FULL, overlay, -0.02f, 0.072f, 0.055f, 0.02f, 0.108f, 0.068f, ledR * 0.7f, ledG * 0.7f, ledB * 0.7f);

        // Illuminated mini-screen surface (always visible with live telemetry/state!)
        renderMiniScreen(ps, buf, mode, hasTagLink, ctx);

        ps.popPose();
    }

    private void renderMiniScreen(PoseStack ps, MultiBufferSource buf, RemoteLinkState.Mode mode,
                                  boolean hasTagLink, ItemDisplayContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        ps.pushPose();
        // Front face of the mini-screen bezel (-0.132..+0.132, -0.132..+0.022, z = 0.070)
        ps.translate(-0.132f, 0.022f, 0.070f);
        float scaleX = 0.264f / SCR_W;
        float scaleY = 0.154f / SCR_H;
        ps.scale(scaleX, -scaleY, 0.001f);

        Matrix4f m = ps.last().pose();
        VertexConsumer out = buf.getBuffer(RenderType.textBackground());

        // Background
        rect(out, m, 0, 0, SCR_W, SCR_H, 0.0f, 0xFF060B0E);

        int accent;
        if (mode == RemoteLinkState.Mode.LOST) {
            accent = 0xFFFF4444;
        } else if (mode == RemoteLinkState.Mode.LINKED || hasTagLink) {
            accent = 0xFF38F28C;
        } else {
            accent = 0xFF42C8FF;
        }

        // Border frame
        rect(out, m, 0, 0, SCR_W, 2, 0.2f, accent);
        rect(out, m, 0, SCR_H - 2, SCR_W, SCR_H, 0.2f, accent);
        rect(out, m, 0, 2, 2, SCR_H - 2, 0.2f, accent);
        rect(out, m, SCR_W - 2, 2, SCR_W, SCR_H - 2, 0.2f, accent);

        // Top status bar separator
        rect(out, m, 2, 12, SCR_W - 2, 13, 0.2f, 0xFF1F3038);

        if (mode == RemoteLinkState.Mode.LOST) {
            // Animated TV static noise
            rng.setSeed(System.currentTimeMillis() / 45L);
            for (int i = 0; i < 28; i++) {
                int x = 3 + rng.nextInt(SCR_W - 20);
                int y = 14 + rng.nextInt(SCR_H - 18);
                int gray = 80 + rng.nextInt(150);
                int col = 0xFF000000 | (gray << 16) | (gray << 8) | gray;
                rect(out, m, x, y, x + 4 + rng.nextInt(14), y + 2, 0.3f, col);
            }
            rect(out, m, 4, 24, SCR_W - 4, 40, 0.4f, 0xEE4A0B0B);
        } else {
            // Signal bars (top right)
            int bars = (mode == RemoteLinkState.Mode.LINKED || hasTagLink) ? 4 : 1;
            for (int i = 0; i < 4; i++) {
                int col = i < bars ? accent : 0xFF203038;
                rect(out, m, SCR_W - 22 + i * 4, 9 - i * 2, SCR_W - 19 + i * 4, 10, 0.3f, col);
            }
            // Subtle bottom progress / throttle-style telemetry bar
            long t = System.currentTimeMillis();
            int barFill = hasTagLink ? 52 + (int) (Math.sin(t * 0.004) * 14) : 22;
            rect(out, m, 8, SCR_H - 11, SCR_W - 8, SCR_H - 6, 0.2f, 0xFF142228);
            rect(out, m, 8, SCR_H - 11, 8 + barFill, SCR_H - 6, 0.3f, accent);
        }

        // Only draw crisp text when held in hand or GUI (skip for distant ground drops)
        if (ctx.firstPerson() || ctx == ItemDisplayContext.GUI || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            Font font = mc.font;
            ps.translate(0, 0, 0.6f);
            Matrix4f tm = ps.last().pose();
            font.drawInBatch("TX 5.8G", 5, 3, 0xFF9AC0CE, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
            if (mode == RemoteLinkState.Mode.LOST) {
                String txt = Component.translatable("hud.airwar.remote.lost_short").getString();
                font.drawInBatch(txt, (SCR_W - font.width(txt)) / 2f, 28, 0xFFFF6666, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
            } else if (mode == RemoteLinkState.Mode.LINKED) {
                String txt = Component.translatable("hud.airwar.remote.linked_short").getString();
                font.drawInBatch(txt, (SCR_W - font.width(txt)) / 2f, 21, 0xFF38F28C, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
                String name = RemoteLinkState.label();
                if (!name.isEmpty()) {
                    if (name.length() > 14) name = name.substring(0, 14);
                    font.drawInBatch(name, (SCR_W - font.width(name)) / 2f, 32, 0xFFD9F7E6, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
                }
            } else if (hasTagLink) {
                String txt = Component.translatable("hud.airwar.remote.online").getString();
                font.drawInBatch(txt, (SCR_W - font.width(txt)) / 2f, 22, 0xFF38F28C, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
                font.drawInBatch("CH:01  VTX", 14, 33, 0xFF9AD0B4, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
            } else {
                String txt = Component.translatable("hud.airwar.remote.standby").getString();
                font.drawInBatch(txt, (SCR_W - font.width(txt)) / 2f, 22, 0xFF42C8FF, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
                font.drawInBatch("NO LINK", 26, 33, 0xFF6B8A99, false, tm, buf, Font.DisplayMode.NORMAL, 0, FULL);
            }
        }
        ps.popPose();
    }

    private static void rect(VertexConsumer out, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb) {
        int a = (argb >>> 24) & 255;
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        out.vertex(m, x0, y0, z).color(r, g, b, a).uv2(FULL).endVertex();
        out.vertex(m, x0, y1, z).color(r, g, b, a).uv2(FULL).endVertex();
        out.vertex(m, x1, y1, z).color(r, g, b, a).uv2(FULL).endVertex();
        out.vertex(m, x1, y0, z).color(r, g, b, a).uv2(FULL).endVertex();
    }

    private static void rgbBox(PoseStack ps, VertexConsumer vc, int light, int overlay,
                               float x0, float y0, float z0, float x1, float y1, float z1,
                               float r, float g, float b) {
        TargetDesignatorRenderer.drawBox(ps, vc, light, overlay, x0, y0, z0, x1, y1, z1, r, g, b);
    }
}
