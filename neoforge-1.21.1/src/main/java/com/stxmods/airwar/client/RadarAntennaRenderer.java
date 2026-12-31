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
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The antenna spinning on top of the radar mast. */
public final class RadarAntennaRenderer implements BlockEntityRenderer<RadarBlockEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AirWar.ID, "radar_antenna"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "textures/entity/radar_antenna.png");
    private final ModelPart root;

    public RadarAntennaRenderer(BlockEntityRendererProvider.Context context) {
        root = context.bakeLayer(LAYER);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition dish = mesh.getRoot().addOrReplaceChild("dish", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-5, -3, -5, 10, 3, 10)
                .texOffs(40, 22).addBox(-3, -7, -3, 6, 4, 6), PartPose.offset(0, -24, 0));
        PartDefinition antenna = dish.addOrReplaceChild("antenna", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.5f, -8, -3.5f, 3, 19, 3)
                .texOffs(46, 0).addBox(-1, -1, 0, 2, 2, 12)
                .texOffs(74, 0).addBox(-2, -2, 11.5f, 4, 4, 4), PartPose.offsetAndRotation(0, -14, 0, 0.1f, 0, 0));
        // seven panels bent into a dish: x, z and turn of each
        float[][] panels = {{-12, 2.5714f, .4049f}, {-8, 1.1429f, .2783f}, {-4, .2857f, .1419f}, {0, 0, 0},
                {4, .2857f, -.1419f}, {8, 1.1429f, -.2783f}, {12, 2.5714f, -.4049f}};
        for (int i = 0; i < panels.length; i++) {
            antenna.addOrReplaceChild("seg" + i, CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-2, -7, -0.5f, 4, 14, 1)
                    .texOffs(10, 0).addBox(-2, -8, -1, 4, 2, 2)
                    .texOffs(10, 0).addBox(-2, 6, -1, 4, 2, 2)
                    .texOffs(22, 0).addBox(-2, -0.5f, -2.5f, 4, 1, 2)
                    .texOffs(22, 0).addBox(-2, -4.5f, -2.5f, 4, 1, 2)
                    .texOffs(22, 0).addBox(-2, 3.5f, -2.5f, 4, 1, 2),
                    PartPose.offsetAndRotation(panels[i][0], 0, panels[i][1], 0, panels[i][2], 0));
        }
        antenna.addOrReplaceChild("strut_top", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -0.5f, 0, 1, 1, 14),
                PartPose.offsetAndRotation(0, -7.5f, 0.5f, -0.559f, 0, 0));
        antenna.addOrReplaceChild("strut_bot", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -0.5f, 0, 1, 1, 14),
                PartPose.offsetAndRotation(0, 7.5f, 0.5f, 0.559f, 0, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(RadarBlockEntity radar) {
        return new net.minecraft.world.phys.AABB(radar.getBlockPos()).inflate(2, 4, 2);
    }

    @Override
    public void render(RadarBlockEntity radar, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (radar.getLevel() == null) return;
        float degrees = (radar.getLevel().getGameTime() % 120L + partial) * 3f;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.scale(-1.2f, -1.2f, 1.2f);
        root.getChild("dish").yRot = degrees * ((float) Math.PI / 180);
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(pose, out, light, overlay);
        pose.popPose();
    }
}
