package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 3D radio transmitter: body, two sticks, screen, antennas. */
public final class RemoteRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation WHITE = new ResourceLocation(AirWar.ID, "textures/misc/thermal_white.png");
    private static RemoteRenderer instance;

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
            ps.mulPose(Axis.XP.rotationDegrees(15));
            ps.mulPose(Axis.YP.rotationDegrees(-20));
            ps.scale(1.25f, 1.25f, 1.25f);
        } else if (ctx.firstPerson()) {
            ps.mulPose(Axis.XP.rotationDegrees(-35));
        } else {
            ps.scale(0.7f, 0.7f, 0.7f);
        }
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        box(ps, vc, light, overlay, -0.34f, -0.18f, -0.07f, 0.34f, 0.18f, 0.04f, 0.13f);   // body
        box(ps, vc, light, overlay, -0.38f, -0.24f, -0.06f, -0.26f, 0.02f, 0.02f, 0.07f);  // grips
        box(ps, vc, light, overlay, 0.26f, -0.24f, -0.06f, 0.38f, 0.02f, 0.02f, 0.07f);
        for (float x : new float[]{-0.20f, 0.20f}) {
            box(ps, vc, light, overlay, x - 0.07f, -0.02f, 0.04f, x + 0.07f, 0.12f, 0.055f, 0.25f); // gimbal
            box(ps, vc, light, overlay, x - 0.012f, 0.04f, 0.05f, x + 0.012f, 0.065f, 0.15f, 0.6f); // stick
            box(ps, vc, light, overlay, x - 0.028f, 0.025f, 0.14f, x + 0.028f, 0.08f, 0.17f, 0.08f);
        }
        TargetDesignatorRenderer.drawBox(ps, vc, 0x00F000F0, overlay, -0.11f, -0.14f, 0.04f, 0.11f, -0.03f, 0.047f, 0.1f, 0.55f, 0.35f);
        box(ps, vc, light, overlay, -0.015f, 0.18f, -0.04f, 0.015f, 0.42f, -0.01f, 0.1f); // antenna
        box(ps, vc, light, overlay, -0.30f, 0.18f, -0.04f, -0.24f, 0.22f, 0.0f, 0.4f);    // switches
        box(ps, vc, light, overlay, 0.24f, 0.18f, -0.04f, 0.30f, 0.22f, 0.0f, 0.4f);
        ps.popPose();
    }

    private static void box(PoseStack ps, VertexConsumer vc, int light, int overlay,
                            float x0, float y0, float z0, float x1, float y1, float z1, float shade) {
        TargetDesignatorRenderer.drawBox(ps, vc, light, overlay, x0, y0, z0, x1, y1, z1, shade, shade, shade * 1.1f);
    }
}
