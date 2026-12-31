package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

/**
 * Round canopy made of gores: each one bulges between its seams, the hem is scalloped,
 * there is a vent at the top and a line from every seam down to one point over the airframe.
 */
final class Parachute {
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "textures/effect/parachute.png");
    private static final int GORES = 18, ACROSS = 4, DOWN = 8;
    /** Where the lines meet, above the drone's origin. */
    private static final float RISER = 0.35f;

    /**
     * A point of the canopy for a canopy of radius 1: around 0..1 is one gore from seam to seam,
     * down 0 is the vent and 1 the hem.
     */
    private static Vector3f point(int gore, float around, float down) {
        double a = (gore + around) * 2 * Math.PI / GORES;
        double polar = Math.toRadians(8 + 80 * down);
        float belly = (float) Math.sin(Math.PI * around);
        float r = (float) Math.sin(polar) * (1 + 0.07f * belly);
        float y = 0.72f * (float) Math.cos(polar) + 0.075f * belly * down * down * down;
        return new Vector3f((float) Math.cos(a) * r, y, (float) Math.sin(a) * r);
    }

    static void render(PoseStack ps, VertexConsumer vc, int light, float radius) {
        float hem = RISER + radius * 1.5f; // height of the hem
        float base = hem - 0.72f * (float) Math.cos(Math.toRadians(88)) * radius;
        for (int g = 0; g < GORES; g++) {
            for (int i = 0; i < ACROSS; i++) {
                for (int j = 0; j < DOWN; j++) {
                    float a0 = (float) i / ACROSS, a1 = (float) (i + 1) / ACROSS;
                    float d0 = (float) j / DOWN, d1 = (float) (j + 1) / DOWN;
                    cloth(ps, vc, light, radius, base, g, a0, d0);
                    cloth(ps, vc, light, radius, base, g, a1, d0);
                    cloth(ps, vc, light, radius, base, g, a1, d1);
                    cloth(ps, vc, light, radius, base, g, a0, d1);
                }
            }
            Vector3f top = point(g, 0, 1).mul(radius).add(0, base, 0);
            line(ps, vc, light, top, new Vector3f(0, RISER, 0));
        }
    }

    private static void cloth(PoseStack ps, VertexConsumer vc, int light, float radius, float base,
                              int gore, float around, float down) {
        Vector3f p = point(gore, around, down);
        // normal from the surface itself, so the game's lighting shows every fold
        Vector3f side = point(gore, Math.min(1, around + 0.05f), down).sub(point(gore, Math.max(0, around - 0.05f), down));
        Vector3f fall = point(gore, around, Math.min(1, down + 0.05f)).sub(point(gore, around, Math.max(0, down - 0.05f)));
        Vector3f n = side.cross(fall).normalize();
        if (n.dot(p) < 0) n.negate();
        p.mul(radius).add(0, base, 0);
        // the left three quarters of the texture hold one gore
        vertex(ps, vc, light, p, around * 0.75f, down, n);
    }

    private static void line(PoseStack ps, VertexConsumer vc, int light, Vector3f from, Vector3f to) {
        Vector3f up = new Vector3f(0, 1, 0);
        for (int k = 0; k < 2; k++) { // two crossed ribbons stay visible from every side
            Vector3f w = k == 0 ? new Vector3f(0.008f, 0, 0) : new Vector3f(0, 0, 0.008f);
            vertex(ps, vc, light, new Vector3f(from).sub(w), 0.87f, 0, up);
            vertex(ps, vc, light, new Vector3f(from).add(w), 0.88f, 0, up);
            vertex(ps, vc, light, new Vector3f(to).add(w), 0.88f, 1, up);
            vertex(ps, vc, light, new Vector3f(to).sub(w), 0.87f, 1, up);
        }
    }

    private static void vertex(PoseStack ps, VertexConsumer vc, int light, Vector3f p, float u, float v, Vector3f n) {
        vc.addVertex(ps.last().pose(), p.x, p.y, p.z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(ps.last(), n.x, n.y, n.z);
    }
}
