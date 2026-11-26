package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.OperatorEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, "airwar");
   public static final DeferredHolder<EntityType<?>, EntityType<OperatorEntity>> OPERATOR = ENTITIES.register(
      "operator", () -> Builder.of(OperatorEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).clientTrackingRange(8).updateInterval(3).build("operator")
   );

   public static void register(IEventBus var0) {
      ENTITIES.register(var0);
   }

   private ModEntities() {
   }
}
