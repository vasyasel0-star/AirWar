package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.block.RadarBlockEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The antenna spinning on top of the radar mast. */
public final class RadarAntennaRenderer implements BlockEntityRenderer<RadarBlockEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(AirWar.ID, "radar_antenna"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(AirWar.ID, "textures/block/radar_steel.png");
    private final ModelPart root;

    public RadarAntennaRenderer(BlockEntityRendererProvider.Context context) {
        root = context.bakeLayer(LAYER);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        CubeListBuilder c = CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.5f, 0, -1.5f, 3, 3, 3)
                .addBox(-14, 3, -0.5f, 28, 1, 1)
                .addBox(-14, 10, -0.5f, 28, 1, 1)
                .addBox(-0.5f, 3, -0.5f, 1, 8, 1);
        for (int x = -14; x <= 13; x += 3) c.addBox(x, 3, -0.5f, 1, 8, 1);
        mesh.getRoot().addOrReplaceChild("dish", c, PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void render(RadarBlockEntity radar, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (radar.getLevel() == null) return;
        float angle = (radar.getLevel().getGameTime() % 60L + partial) / 60f * (float) (Math.PI * 2);
        pose.pushPose();
        pose.translate(0.5, 29.0 / 16.0, 0.5);
        root.getChild("dish").yRot = angle;
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(pose, out, light, overlay);
        pose.popPose();
    }
}
