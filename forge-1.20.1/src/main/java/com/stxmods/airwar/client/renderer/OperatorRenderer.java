/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.multiplayer.PlayerInfo
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.stxmods.airwar.client.renderer;

import com.stxmods.airwar.content.drone.OperatorEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class OperatorRenderer
extends LivingEntityRenderer<OperatorEntity, PlayerModel<OperatorEntity>> {
    public OperatorRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<OperatorEntity>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    public ResourceLocation getTextureLocation(OperatorEntity operatorEntity) {
        UUID uUID = operatorEntity.owner();
        if (uUID == null) {
            return DefaultPlayerSkin.getDefaultSkin();
        }
        Player player = operatorEntity.level().getPlayerByUUID(uUID);
        if (player instanceof AbstractClientPlayer clientPlayer) {
            return clientPlayer.getSkinTextureLocation();
        }
        PlayerInfo playerInfo = Minecraft.getInstance().getConnection() == null ? null : Minecraft.getInstance().getConnection().getPlayerInfo(uUID);
        return playerInfo != null ? playerInfo.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(uUID);
    }

    @Override
    protected boolean shouldShowName(OperatorEntity livingEntity) {
        Vec3 vec3;
        if (!super.shouldShowName(livingEntity)) {
            return false;
        }
        Vec3 vec32 = this.entityRenderDispatcher.camera.getPosition();
        if (!(vec32.distanceToSqr(vec3 = livingEntity.getEyePosition()) <= 25.0)) {
            return false;
        }
        return livingEntity.level().clip(new ClipContext(vec32, vec3, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, (Entity)livingEntity)).getType() == HitResult.Type.MISS;
    }
}

