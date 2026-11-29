/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 */
package com.rbxlu.airsystem.util;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class TaczCompat {
    public static boolean isGunProjectile(@Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        String string = entity.getClass().getName();
        if (string.startsWith("com.tacz.guns")) {
            return true;
        }
        ResourceLocation resourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        String string2 = resourceLocation.getPath().toLowerCase(Locale.ROOT);
        return "tacz".equals(resourceLocation.getNamespace()) || string2.contains("bullet") || string2.contains("projectile");
    }

    private TaczCompat() {
    }
}

