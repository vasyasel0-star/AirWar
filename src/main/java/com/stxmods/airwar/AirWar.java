package com.stxmods.airwar;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod(AirWar.ID)
public class AirWar {
    public static final String ID = "airwar";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final Map<DroneType, RegistryObject<Item>> DRONES = new EnumMap<>(DroneType.class);
    public static final RegistryObject<Item> REMOTE = ITEMS.register("remote_control",
            () -> new RemoteItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DESIGNATOR = ITEMS.register("target_designator",
            () -> new TargetDesignatorItem(new Item.Properties().stacksTo(1)));

    static {
        for (DroneType t : DroneType.values()) {
            DRONES.put(t, ITEMS.register(t.id, () -> new DroneItem(t, new Item.Properties().stacksTo(1))));
        }
    }

    public static final RegistryObject<EntityType<DroneEntity>> DRONE = ENTITIES.register("drone",
            () -> EntityType.Builder.<DroneEntity>of(DroneEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.35f).clientTrackingRange(32).updateInterval(1).build("drone"));

    public static final RegistryObject<SoundEvent> SND_FPV = sound("fpv_engine");
    public static final RegistryObject<SoundEvent> SND_PISTON = sound("rc_piston_engine");
    public static final RegistryObject<SoundEvent> SND_JET = sound("rc_jet_engine");
    public static final RegistryObject<SoundEvent> SND_BOOM = sound("explosion_near");
    public static final RegistryObject<SoundEvent> SND_LINK = sound("remote_link");

    public static final RegistryObject<SoundEvent> SND_SHAHED = sound("shahed_engine");
    public static final RegistryObject<SoundEvent> SND_FPV_CAM = sound("fpv_cam");
    public static final RegistryObject<SoundEvent> SND_PISTON_CAM = sound("rc_piston_cam");
    public static final RegistryObject<SoundEvent> SND_JET_CAM = sound("rc_jet_cam");
    public static final RegistryObject<SoundEvent> SND_SHAHED_CAM = sound("shahed_cam");
    public static final RegistryObject<SoundEvent> SND_BOOM_FAR = sound("explosion_distant");
    public static final RegistryObject<SoundEvent> SND_DEBRIS = sound("debris_fall");
    public static final RegistryObject<SoundEvent> SND_CATAPULT = sound("launch_catapult");
    public static final RegistryObject<SoundEvent> SND_ROTOR = sound("launch_rotor");
    public static final RegistryObject<SoundEvent> SND_ERROR = sound("remote_error");

    public static final RegistryObject<SoundEvent> SND_BEEP = sound("remote_beep");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public AirWar() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.airwar"))
                .icon(() -> new ItemStack(REMOTE.get()))
                .displayItems((params, out) -> {
                    out.accept(REMOTE.get());
                    out.accept(DESIGNATOR.get());
                    DRONES.values().forEach(r -> out.accept(r.get()));
                }).build());
        ITEMS.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        Net.register();
    }
}
