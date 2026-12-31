package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Thermal vision highlight layer: when the drone thermal shader is active,
 * living entities are painted with an additive magenta-white layer that the
 * thermal post-shader turns into a glowing white-hot silhouette.
 */
public final class ThermalLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "textures/misc/thermal_white.png");

    public ThermalLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!Pilot.isThermalOn() || entity == Minecraft.getInstance().player || entity.isSpectator() || entity.isInvisible()) {
            return;
        }
        VertexConsumer vc = buf.getBuffer(RenderType.eyes(TEX));
        this.getParentModel().renderToBuffer(ps, vc, 0x00F000F0, OverlayTexture.NO_OVERLAY, 0xFFFF00FF);
    }
}
