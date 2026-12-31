package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Glowing streaks that fly from the muzzle to the point of impact. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Tracers {
    /** Blocks per second and length of the streak. */
    private static final double SPEED = 180, LENGTH = 6;

    private record Shot(Vec3 from, Vec3 dir, double distance, long start) {}

    private static final List<Shot> SHOTS = new ArrayList<>();

    static void add(Net.Tracer m) {
        Vec3 from = new Vec3(m.ax(), m.ay(), m.az()), to = new Vec3(m.bx(), m.by(), m.bz());
        if (SHOTS.size() < 200) SHOTS.add(new Shot(from, to.subtract(from).normalize(), from.distanceTo(to), System.nanoTime()));
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SHOTS.isEmpty()) return;
        Vec3 eye = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(-eye.x, -eye.y, -eye.z);
        long now = System.nanoTime();
        for (Iterator<Shot> it = SHOTS.iterator(); it.hasNext(); ) {
            Shot s = it.next();
            double head = (now - s.start) / 1.0e9 * SPEED;
            if (head - LENGTH > s.distance) {
                it.remove();
                continue;
            }
            Vec3 a = s.from.add(s.dir.scale(Math.max(0, head - LENGTH)));
            Vec3 b = s.from.add(s.dir.scale(Math.min(s.distance, head)));
            // a ribbon turned towards the camera: a wide orange glow and a bright core
            Vec3 side = s.dir.cross(a.subtract(eye));
            if (side.lengthSqr() < 1.0e-6) side = s.dir.cross(new Vec3(0, 1, 0));
            side = side.normalize();
            ribbon(vc, ps.last().pose(), a, b, side.scale(0.06), 255, 140, 30, 110);
            ribbon(vc, ps.last().pose(), a, b, side.scale(0.018), 255, 240, 170, 255);
        }
        ps.popPose();
        buffers.endBatch(RenderType.lightning());
    }

    private static void ribbon(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 w, int r, int g, int bl, int alpha) {
        corner(vc, m, a.subtract(w), r, g, bl, 0);
        corner(vc, m, a.add(w), r, g, bl, 0);
        corner(vc, m, b.add(w), r, g, bl, alpha);
        corner(vc, m, b.subtract(w), r, g, bl, alpha);
        // and the other way round, so that it shows from both sides
        corner(vc, m, b.subtract(w), r, g, bl, alpha);
        corner(vc, m, b.add(w), r, g, bl, alpha);
        corner(vc, m, a.add(w), r, g, bl, 0);
        corner(vc, m, a.subtract(w), r, g, bl, 0);
    }

    private static void corner(VertexConsumer vc, Matrix4f m, Vec3 p, int r, int g, int b, int a) {
        vc.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).endVertex();
    }
}
