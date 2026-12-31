package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stxmods.airwar.OperatorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

/** Draws the operator's stand-in as the player himself: skin, armour (modded too) and what he holds. */
public class OperatorRenderer extends LivingEntityRenderer<OperatorEntity, PlayerModel<OperatorEntity>> {
    private final PlayerModel<OperatorEntity> wide, slim;

    public OperatorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        wide = model;
        slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
        addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        addLayer(new ElytraLayer<>(this, ctx.getModelSet()));
        addLayer(new CustomHeadLayer<>(this, ctx.getModelSet(), ctx.getItemInHandRenderer()));
    }

    /** The owner as the client knows him: skin mods such as launcher skins hook into this. */
    private static AbstractClientPlayer owner(OperatorEntity body) {
        Minecraft mc = Minecraft.getInstance();
        return body.owner() != null && mc.level != null
                && mc.level.getPlayerByUUID(body.owner()) instanceof AbstractClientPlayer p ? p : null;
    }

    @Override
    public void render(OperatorEntity body, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        AbstractClientPlayer p = owner(body);
        model = p != null && p.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM ? slim : wide;
        super.render(body, yaw, partial, ps, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(OperatorEntity body) {
        AbstractClientPlayer p = owner(body);
        if (p != null) return p.getSkin().texture();
        if (body.owner() == null) return DefaultPlayerSkin.getDefaultTexture();
        PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(body.owner());
        return info == null ? DefaultPlayerSkin.get(body.owner()).texture() : info.getSkin().texture();
    }
}
