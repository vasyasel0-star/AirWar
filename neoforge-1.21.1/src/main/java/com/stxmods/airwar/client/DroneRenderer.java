package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DroneRenderer extends EntityRenderer<DroneEntity> {
    public DroneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    private static org.joml.Quaternionf pose(float yaw, float pitch, float roll) {
        return new org.joml.Quaternionf().rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
    }

    @Override
    public void render(DroneEntity d, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (Watch.isWatching(d)) return;
        DroneType t = d.droneType();
        ps.pushPose();
        // a warhead slung under a quad hangs below its origin: raise the model so it rests on the ground
        org.joml.Quaternionf now = pose(d.yRotO, d.xRotO, d.rollO).slerp(pose(d.getYRot(), d.getXRot(), d.roll), pt);
        float lift = t.quad && d.grounded() ? Math.max(0f, Mesh.get(t.mesh).depth(now) * t.scale - 0.125f) : 0f;
        ps.translate(0, 0.125 + lift, 0);
        int broken = d.broken();
        float since = (d.tickCount - d.brokeTick + pt) / 20f;
        if (broken != 0 && since < 3f) { // the torn-off part tumbles away and falls behind
            if (d.brokePose == null) d.brokePose = pose(d.getYRot(), d.getXRot(), d.roll);
            org.joml.Vector3f away = d.brokePose.transform(new org.joml.Vector3f(
                    broken == DroneEntity.RIGHT_WING ? 1 : broken == DroneEntity.LEFT_WING ? -1 : 0, 0,
                    broken == DroneEntity.TAIL ? -1 : 0));
            ps.pushPose();
            ps.translate(away.x * since * 2.5f, since * since * 1.2f, away.z * since * 2.5f);
            ps.mulPose(d.brokePose);
            ps.mulPose(Axis.XP.rotationDegrees(since * 260));
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.scale(-t.scale, -t.scale, t.scale);
            Mesh.get(t.mesh).render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(d))), light, 0, broken, true);
            ps.popPose();
        }
        // blend whole orientations: angle by angle the model would flip for a frame at the top of a loop
        ps.mulPose(now);
        ps.mulPose(Axis.YP.rotationDegrees(180));
        ps.scale(-t.scale, -t.scale, t.scale);
        float power = d.droneType().quad ? 1f : d.throttle();
        boolean turning = d.isPiloted() && !(d.droneType().wheeled() && power < 0.01f);
        float spin = turning ? (d.tickCount + pt) * 1.75f : 0;
        Mesh.get(t.mesh).render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(d))), light, spin, broken, false);
        ps.popPose();
        if (d.chute()) {
            float radius = t == DroneType.TU_141 ? 2.8f : 1.4f;
            Parachute.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(Parachute.TEXTURE)), light, radius);
        }
        super.render(d, yaw, pt, ps, buf, light);
    }

    /** The canopy is far above the drone's box, so do not cull it with the box. */
    @Override
    public boolean shouldRender(DroneEntity d, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return d.chute() || super.shouldRender(d, frustum, x, y, z);
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity d) {
        return ResourceLocation.fromNamespaceAndPath(AirWar.ID, "textures/entity/drone/" + d.droneType().id + ".png");
    }
}
