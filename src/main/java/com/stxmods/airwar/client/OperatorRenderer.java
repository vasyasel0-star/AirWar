package com.stxmods.airwar.client;

import com.stxmods.airwar.OperatorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class OperatorRenderer extends LivingEntityRenderer<OperatorEntity, PlayerModel<OperatorEntity>> {
    public OperatorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(OperatorEntity body) {
        if (body.owner() == null) return DefaultPlayerSkin.getDefaultSkin();
        PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(body.owner());
        return info == null ? DefaultPlayerSkin.getDefaultSkin(body.owner()) : info.getSkinLocation();
    }
}
