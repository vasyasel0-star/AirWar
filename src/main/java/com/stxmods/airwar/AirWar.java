package com.stxmods.airwar;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Predicate;
import java.util.Map;

@Mod(AirWar.ID)
public class AirWar {
    public static final String ID = "airwar";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final RegistryObject<Block> LAUNCHER = BLOCKS.register("shahed_launcher", () -> new LauncherBlock(false, rail()));
    public static final RegistryObject<Block> HEAVY_LAUNCHER = BLOCKS.register("heavy_launcher", () -> new LauncherBlock(true, rail()));
    public static final RegistryObject<Item> LAUNCHER_ITEM = ITEMS.register("shahed_launcher", () -> new BlockItem(LAUNCHER.get(), new Item.Properties()));
    public static final RegistryObject<Item> HEAVY_ITEM = ITEMS.register("heavy_launcher", () -> new BlockItem(HEAVY_LAUNCHER.get(), new Item.Properties()));
    /** Filler of the creative tab section rows. */
    public static final RegistryObject<Item> SECTION = ITEMS.register("section", () -> new Item(new Item.Properties()));

    private static BlockBehaviour.Properties rail() { return BlockBehaviour.Properties.of().strength(2f).noOcclusion(); }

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

    public static final RegistryObject<EntityType<OperatorEntity>> OPERATOR = ENTITIES.register("operator",
            () -> EntityType.Builder.<OperatorEntity>of(OperatorEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("operator"));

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

    private static List<Item> drones(Predicate<DroneType> filter) {
        return DRONES.entrySet().stream().filter(e -> filter.test(e.getKey())).map(e -> e.getValue().get()).toList();
    }

    /** A title row of 9 fillers, the items, then fillers up to the end of the row. */
    private static void section(CreativeModeTab.Output out, String title, List<Item> items) {
        for (int i = 0; i < 9; i++) out.accept(filler(title, i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        items.forEach(out::accept);
        for (int i = items.size() % 9; i > 0 && i < 9; i++) out.accept(filler(title + ".pad", i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
    }

    private static ItemStack filler(String title, int i) {
        ItemStack s = new ItemStack(SECTION.get());
        s.getOrCreateTag().putString("title", title);
        s.getOrCreateTag().putInt("i", i);
        return s;
    }

    public AirWar() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.airwar"))
                .icon(() -> new ItemStack(REMOTE.get()))
                .displayItems((params, out) -> {
                    section(out, "airwar.section.gear", List.of(REMOTE.get(), DESIGNATOR.get(), LAUNCHER_ITEM.get(), HEAVY_ITEM.get()));
                    section(out, "airwar.section.fpv", drones(t -> t.quad));
                    section(out, "airwar.section.strike", drones(t -> !t.quad && t.warhead > 0));
                    section(out, "airwar.section.recon", drones(t -> !t.quad && t.warhead == 0));
                }).build());
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(OPERATOR.get(), OperatorEntity.attributes().build()));
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        Net.register();
    }
}
