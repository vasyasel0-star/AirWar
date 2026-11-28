package com.rbxlu.airsystem.chuika;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Thermal vision: while the drone thermal mode is on, every living entity gets a bright magenta-white layer
 *  that the thermal post-shader turns into a white-hot body. Client side only; independent of vanilla outlines. */
public final class ThermalLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("airwar", "textures/misc/thermal_white.png");

    public ThermalLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!JamClient.isThermalOn() || entity == Minecraft.getInstance().player || entity.isSpectator()) {
            return;
        }
        VertexConsumer vc = buf.getBuffer(RenderType.eyes(TEX));
        this.getParentModel().renderToBuffer(ps, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFF00FF);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        try {
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                try {
                    EntityRenderer r = event.getRenderer((EntityType) type);
                    if (r instanceof LivingEntityRenderer lr) {
                        lr.addLayer(new ThermalLayer(lr));
                    }
                }
                catch (Throwable ignored) {
                }
            }
            for (String skin : new String[]{"default", "slim"}) {
                EntityRenderer s = event.getSkin(skin);
                if (s instanceof LivingEntityRenderer lr) {
                    lr.addLayer(new ThermalLayer(lr));
                }
            }
        }
        catch (Throwable t) {
            com.rbxlu.airsystem.util.RC.log(t);
        }
    }
}
