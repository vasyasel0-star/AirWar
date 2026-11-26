/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.OperatorEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create((Registry)BuiltInRegistries.ENTITY_TYPE, (String)"airwar");
    public static final DeferredHolder<EntityType<?>, EntityType<OperatorEntity>> OPERATOR = ENTITIES.register("operator", () -> EntityType.Builder.of(OperatorEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).updateInterval(3).build("operator"));

    public static void register(IEventBus iEventBus) {
        ENTITIES.register(iEventBus);
    }

    private ModEntities() {
    }
}

