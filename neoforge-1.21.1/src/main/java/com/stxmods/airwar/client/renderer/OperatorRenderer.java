/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.renderer;

import com.stxmods.airwar.content.drone.OperatorEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class OperatorRenderer extends LivingEntityRenderer<OperatorEntity, PlayerModel<OperatorEntity>> {
   public OperatorRenderer(Context var1) {
      super(var1, new PlayerModel(var1.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
   }

   public ResourceLocation getTextureLocation(OperatorEntity var1) {
      UUID var2 = var1.owner();
      if (var2 == null) {
         return DefaultPlayerSkin.getDefaultTexture();
      } else {
         Player var4 = var1.level().getPlayerByUUID(var2);
         if (var4 instanceof AbstractClientPlayer var5) {
            return var5.getSkin().texture();
         }

         PlayerInfo var3 = Minecraft.getInstance().getConnection() == null ? null : Minecraft.getInstance().getConnection().getPlayerInfo(var2);
         return var3 != null ? var3.getSkin().texture() : DefaultPlayerSkin.get(var2).texture();
      }
   }

   protected boolean shouldShowName(OperatorEntity var1) {
      if (!super.shouldShowName(var1)) {
         return false;
      } else {
         Vec3 var2 = super.entityRenderDispatcher.camera.getPosition();
         Vec3 var3 = var1.getEyePosition();
         return !(var2.distanceToSqr(var3) <= 25.0)
            ? false
            : var1.level().clip(new ClipContext(var2, var3, Block.VISUAL, Fluid.NONE, var1)).getType() == Type.MISS;
      }
   }
}
