/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.chuika;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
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
            for (PlayerSkin.Model skin : PlayerSkin.Model.values()) {
                EntityRenderer s = event.getSkin(skin);
                if (s instanceof LivingEntityRenderer lr) {
                    lr.addLayer(new ThermalLayer(lr));
                }
            }
        }
        catch (Throwable t) {
            com.stxmods.airwar.util.RC.log(t);
        }
    }
}
