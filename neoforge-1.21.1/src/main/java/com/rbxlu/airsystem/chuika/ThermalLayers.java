package com.rbxlu.airsystem.chuika;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Adds the thermal layer to every living-entity renderer. */
public final class ThermalLayers {
    private ThermalLayers() {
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
            for (net.minecraft.world.entity.player.PlayerSkin.Model skin : new net.minecraft.world.entity.player.PlayerSkin.Model[]{net.minecraft.world.entity.player.PlayerSkin.Model.WIDE, net.minecraft.world.entity.player.PlayerSkin.Model.SLIM}) {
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
