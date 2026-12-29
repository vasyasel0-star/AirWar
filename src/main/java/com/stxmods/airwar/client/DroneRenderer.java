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

    @Override
    public void render(DroneEntity d, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (Watch.isWatching(d)) return;
        DroneType t = d.droneType();
        ps.pushPose();
        ps.translate(0, 0.125, 0);
        ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(pt, d.yRotO, d.getYRot())));
        ps.mulPose(Axis.XP.rotationDegrees(-Mth.rotLerp(pt, d.xRotO, d.getXRot())));
        ps.mulPose(Axis.ZP.rotationDegrees(-Mth.rotLerp(pt, d.rollO, d.roll)));
        ps.scale(-t.scale, -t.scale, t.scale);
        float power = d.droneType().quad ? 1f : d.throttle();
        boolean turning = d.isPiloted() && !(d.droneType().wheeled() && power < 0.01f);
        float spin = turning ? (d.tickCount + pt) * 1.75f : 0;
        Mesh.get(t.mesh).render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(d))), light, spin);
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
        return new ResourceLocation(AirWar.ID, "textures/entity/drone/" + d.droneType().id + ".png");
    }
}
