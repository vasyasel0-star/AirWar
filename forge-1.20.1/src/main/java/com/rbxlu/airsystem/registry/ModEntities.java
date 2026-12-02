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
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.stxmods.airwar.content.drone.OperatorEntity;
import com.stxmods.airwar.content.drone.ProxyEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, (String)"airwar");
    public static final RegistryObject<EntityType<OperatorEntity>> OPERATOR = ENTITIES.register("operator", () -> EntityType.Builder.of(OperatorEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).updateInterval(3).build("operator"));

    public static final RegistryObject<EntityType<ProxyEntity>> PROXY = ENTITIES.register("drone_proxy", () -> EntityType.Builder.of(ProxyEntity::new, (MobCategory)MobCategory.MISC).sized(0.7f, 0.6f).clientTrackingRange(8).updateInterval(1).noSave().build("drone_proxy"));

    public static void register(IEventBus iEventBus) {
        ENTITIES.register(iEventBus);
    }

    private ModEntities() {
    }
}

