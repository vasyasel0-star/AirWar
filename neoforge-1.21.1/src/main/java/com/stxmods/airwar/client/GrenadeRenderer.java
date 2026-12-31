package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.GrenadeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A finned drop grenade that noses over as it falls. */
public class GrenadeRenderer extends EntityRenderer<GrenadeEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "textures/entity/grenade.png");
    /** Outline of the body: height and radius from the tail to the nose (nose is down the -y axis). */
    private static final float[][] PROFILE = {{0.22f, 0.03f}, {0.13f, 0.045f}, {0.07f, 0.11f}, {-0.07f, 0.12f},
            {-0.16f, 0.085f}, {-0.21f, 0.035f}, {-0.23f, 0.001f}};

    public GrenadeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(GrenadeEntity g, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        Vec3 v = g.getDeltaMovement();
        ps.pushPose();
        ps.translate(0, 0.12, 0);
        if (v.horizontalDistanceSqr() > 1.0e-4) {
            ps.mulPose(Axis.YP.rotation((float) Mth.atan2(v.x, v.z)));
            ps.mulPose(Axis.XN.rotation((float) Mth.atan2(v.horizontalDistance(), -v.y)));
        }
        ps.scale(1.3f, 1.3f, 1.3f);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        int sides = 10;
        for (int s = 0; s < sides; s++) {
            double a = s * 2 * Math.PI / sides, b = (s + 1) * 2 * Math.PI / sides;
            for (int i = 0; i + 1 < PROFILE.length; i++) {
                float[] p = PROFILE[i], n = PROFILE[i + 1];
                corner(ps, vc, light, a, p, i / 6f * 0.75f);
                corner(ps, vc, light, b, p, i / 6f * 0.75f);
                corner(ps, vc, light, b, n, (i + 1) / 6f * 0.75f);
                corner(ps, vc, light, a, n, (i + 1) / 6f * 0.75f);
            }
        }
        for (int f = 0; f < 4; f++) { // tail fins
            float x = (float) Math.cos(f * Math.PI / 2), z = (float) Math.sin(f * Math.PI / 2);
            vertex(ps, vc, light, x * 0.04f, 0.12f, z * 0.04f, 0.2f, 0.9f, z, x);
            vertex(ps, vc, light, x * 0.13f, 0.19f, z * 0.13f, 0.8f, 0.9f, z, x);
            vertex(ps, vc, light, x * 0.13f, 0.27f, z * 0.13f, 0.8f, 0.98f, z, x);
            vertex(ps, vc, light, x * 0.03f, 0.23f, z * 0.03f, 0.2f, 0.98f, z, x);
        }
        ps.popPose();
        super.render(g, yaw, partial, ps, buffers, light);
    }

    private static void corner(PoseStack ps, VertexConsumer vc, int light, double angle, float[] ring, float v) {
        float x = (float) Math.cos(angle), z = (float) Math.sin(angle);
        vertex(ps, vc, light, x * ring[1], ring[0], z * ring[1], 0.5f, v, x, z);
    }

    private static void vertex(PoseStack ps, VertexConsumer vc, int light, float x, float y, float z, float u, float v,
                               float nx, float nz) {
        vc.addVertex(ps.last().pose(), x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(ps.last(), nx, 0, nz);
    }

    @Override
    public ResourceLocation getTextureLocation(GrenadeEntity g) {
        return TEXTURE;
    }
}
