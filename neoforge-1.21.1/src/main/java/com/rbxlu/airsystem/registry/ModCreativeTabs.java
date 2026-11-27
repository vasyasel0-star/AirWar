package com.rbxlu.airsystem.registry;

import com.rbxlu.airsystem.content.drone.DroneKind;
import com.rbxlu.airsystem.util.Tweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "airwar");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register(
      "main",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.airwar.main"))
            .icon(() -> new ItemStack((ItemLike)ModItems.droneItem(DroneKind.SHAHED_136).get()))
            .displayItems((var0, var1) -> {
               header(var1, "itemGroup.airwar.section.drones");
               DroneKind[] var2 = Tweaks.kinds();

               for (DroneKind var6 : var2) {
                  var1.accept((ItemLike)ModItems.droneItem(var6).get());
               }

               pad(var1, (9 - var2.length % 9) % 9);
               header(var1, "itemGroup.airwar.section.equipment");
               var1.accept((ItemLike)ModItems.REMOTE_CONTROL.get());
               var1.accept((ItemLike)ModItems.ASSEMBLY_BENCH.get());
               acceptById(var1, "chuika");
               acceptById(var1, "signal_jammer");
               var1.accept((ItemLike)ModItems.SHAHED_LAUNCHER.get());
               var1.accept((ItemLike)ModItems.RADAR.get());
               var1.accept((ItemLike)ModItems.DRONE_NET.get());
               NetRoofReg.tab(var1);
               var1.accept((ItemLike)ModItems.DRONE_FUEL.get());
               var1.accept((ItemLike)ModItems.BATTERY_PACK.get());
               var1.accept((ItemLike)ModItems.DRONE_FRAME.get());
               var1.accept((ItemLike)ModItems.ENGINE_MODULE.get());
               var1.accept((ItemLike)ModItems.WARHEAD_MODULE.get());
               var1.accept((ItemLike)ModItems.CAMERA_MODULE.get());
               var1.accept((ItemLike)ModItems.GUIDANCE_MODULE.get());
            })
            .build()
   );

   private static void header(Output var0, String var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         var0.accept(SectionMark.make("hdr", var1, var2), TabVisibility.PARENT_TAB_ONLY);
      }
   }

   private static void pad(Output var0, int var1) {
      for (int var2 = 0; var2 < var1; var2++) {
         var0.accept(SectionMark.make("pad", "", var2), TabVisibility.PARENT_TAB_ONLY);
      }
   }

   private static void acceptById(Output var0, String var1) {
      Item var2 = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("airwar", var1));
      if (var2 != null && var2 != BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", "air"))) {
         var0.accept(var2);
      }
   }

   public static void register(IEventBus var0) {
      TABS.register(var0);
   }

   private ModCreativeTabs() {
   }
}
