package com.stxmods.airwar;

import com.stxmods.airwar.block.AlarmRadarBlock;
import com.stxmods.airwar.block.DroneNetBlock;
import com.stxmods.airwar.block.JammerBlock;
import com.stxmods.airwar.item.ChuikaItem;
import com.stxmods.airwar.item.ManualItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.function.Supplier;
import java.util.List;
import java.util.Map;

@Mod(AirWar.ID)
public class AirWar {
    public static final String ID = "airwar";

    private static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, "airwar");
    public static final Supplier<net.minecraft.world.inventory.MenuType<com.stxmods.airwar.block.BenchMenu>> BENCH_MENU =
            MENUS.register("bench", () -> new net.minecraft.world.inventory.MenuType<>(
                    com.stxmods.airwar.block.BenchMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final java.util.List<Supplier<Item>> PARTS = new java.util.ArrayList<>();
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);

    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);

    // Launchers
    public static final Supplier<Block> LAUNCHER = BLOCKS.register("shahed_launcher", () -> new LauncherBlock(false, rail()));
    public static final Supplier<Block> HEAVY_LAUNCHER = BLOCKS.register("heavy_launcher", () -> new LauncherBlock(true, rail()));
    public static final Supplier<Item> LAUNCHER_ITEM = ITEMS.register("shahed_launcher", () -> new BlockItem(LAUNCHER.get(), new Item.Properties()));
    public static final Supplier<Item> HEAVY_ITEM = ITEMS.register("heavy_launcher", () -> new BlockItem(HEAVY_LAUNCHER.get(), new Item.Properties()));

    // AirWar Tactical Blocks
    public static final Supplier<Block> SIGNAL_JAMMER = BLOCKS.register("signal_jammer",
            () -> new JammerBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Supplier<Item> SIGNAL_JAMMER_ITEM = ITEMS.register("signal_jammer",
            () -> new BlockItem(SIGNAL_JAMMER.get(), new Item.Properties()));

    public static final Supplier<Block> RADAR = BLOCKS.register("radar",
            () -> new AlarmRadarBlock(BlockBehaviour.Properties.of().strength(3.0f).noOcclusion().sound(SoundType.METAL)));
    public static final Supplier<Item> RADAR_ITEM = ITEMS.register("radar",
            () -> new BlockItem(RADAR.get(), new Item.Properties()));

    public static final Supplier<Block> DRONE_NET = BLOCKS.register("drone_net_roof",
            () -> new DroneNetBlock(BlockBehaviour.Properties.of().strength(0.6f).noOcclusion().noCollission().sound(SoundType.WOOL)));
    public static final Supplier<Item> DRONE_NET_ITEM = ITEMS.register("drone_net_roof",
            () -> new com.stxmods.airwar.item.NetItem(DRONE_NET.get(), new Item.Properties(), false));

    public static final Supplier<Block> DRONE_NET_WALL = BLOCKS.register("drone_net",
            () -> new com.stxmods.airwar.block.VerticalNetBlock(BlockBehaviour.Properties.of().strength(0.6f).noOcclusion().sound(SoundType.WOOL)));
    public static final Supplier<Item> DRONE_NET_WALL_ITEM = ITEMS.register("drone_net",
            () -> new com.stxmods.airwar.item.NetItem(DRONE_NET_WALL.get(), new Item.Properties(), true));
    public static final Supplier<Block> BENCH = BLOCKS.register("assembly_bench",
            () -> new com.stxmods.airwar.block.BenchBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().sound(SoundType.WOOD)));
    public static final Supplier<Item> BENCH_ITEM = ITEMS.register("assembly_bench",
            () -> new BlockItem(BENCH.get(), new Item.Properties()));
    public static final Supplier<Item> FUEL = ITEMS.register("drone_fuel",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final Supplier<net.minecraft.world.level.block.entity.BlockEntityType<com.stxmods.airwar.block.JammerBlockEntity>> JAMMER_BE =
            BLOCK_ENTITIES.register("signal_jammer", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                    .of(com.stxmods.airwar.block.JammerBlockEntity::new, SIGNAL_JAMMER.get()).build(null));
    public static final Supplier<net.minecraft.world.level.block.entity.BlockEntityType<com.stxmods.airwar.block.RadarBlockEntity>> RADAR_BE =
            BLOCK_ENTITIES.register("radar", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                    .of(com.stxmods.airwar.block.RadarBlockEntity::new, RADAR.get()).build(null));

    /** Filler of the creative tab section rows. */
    public static final Supplier<Item> SECTION = ITEMS.register("section", () -> new Item(new Item.Properties()));

    private static BlockBehaviour.Properties rail() {
        return BlockBehaviour.Properties.of().strength(2f).noOcclusion();
    }

    public static final Map<DroneType, Supplier<Item>> DRONES = new EnumMap<>(DroneType.class);
    public static final Supplier<Item> REMOTE = ITEMS.register("remote_control",
            () -> new RemoteItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> DESIGNATOR = ITEMS.register("target_designator",
            () -> new TargetDesignatorItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> CHUIKA = ITEMS.register("chuika",
            () -> new ChuikaItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> MANUAL = ITEMS.register("flight_manual",
            () -> new ManualItem(new Item.Properties().stacksTo(1)));

    static {
        for (DroneType t : DroneType.values()) {
            DRONES.put(t, ITEMS.register(t.id, () -> new DroneItem(t, new Item.Properties().stacksTo(1))));
        }
    }

    public static final Supplier<EntityType<DroneEntity>> DRONE = ENTITIES.register("drone",
            () -> EntityType.Builder.<DroneEntity>of(DroneEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.35f).eyeHeight(0.18f).clientTrackingRange(32).updateInterval(1).build("drone"));

    public static final Supplier<EntityType<OperatorEntity>> OPERATOR = ENTITIES.register("operator",
            () -> EntityType.Builder.<OperatorEntity>of(OperatorEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("operator"));

    public static final Supplier<EntityType<GrenadeEntity>> GRENADE = ENTITIES.register("grenade",
            () -> EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(2).build("grenade"));

    // Sounds
    public static final Supplier<SoundEvent> SND_SHARP = sound("fpv_sharp_engine");
    public static final Supplier<SoundEvent> SND_SHARP_CAM = sound("fpv_sharp_cam");
    public static final Supplier<SoundEvent> SND_LAND_ROTOR = sound("land_rotor");
    public static final Supplier<SoundEvent> SND_LAND_RUNWAY = sound("land_runway");
    public static final Supplier<SoundEvent> SND_RATO = sound("launch_rato");
    public static final Supplier<SoundEvent> SND_ENGINE_FAIL = sound("engine_failure");
    public static final Supplier<SoundEvent> SND_RUNWAY = sound("launch_runway");
    public static final Supplier<SoundEvent> SND_CHUTE = sound("land_parachute");
    public static final Supplier<SoundEvent> SND_SHOT_SINGLE = sound("hornet_single");
    public static final Supplier<SoundEvent> SND_SHOT_TAIL = sound("hornet_tail");
    public static final Supplier<SoundEvent> SND_SHOT = sound("hornet_shot1");
    public static final Supplier<SoundEvent> SND_FPV = sound("fpv_engine");
    public static final Supplier<SoundEvent> SND_PISTON = sound("rc_piston_engine");
    public static final Supplier<SoundEvent> SND_JET = sound("rc_jet_engine");
    public static final Supplier<SoundEvent> SND_BOOM = sound("explosion_near");
    public static final Supplier<SoundEvent> SND_LINK = sound("remote_link");
    public static final Supplier<SoundEvent> SND_SHAHED = sound("shahed_engine");
    public static final Supplier<SoundEvent> SND_FPV_CAM = sound("fpv_cam");
    public static final Supplier<SoundEvent> SND_PISTON_CAM = sound("rc_piston_cam");
    public static final Supplier<SoundEvent> SND_JET_CAM = sound("rc_jet_cam");
    public static final Supplier<SoundEvent> SND_SHAHED_CAM = sound("shahed_cam");
    public static final Supplier<SoundEvent> SND_BOOM_FAR = sound("explosion_distant");
    public static final Supplier<SoundEvent> SND_DEBRIS = sound("debris_fall");
    public static final Supplier<SoundEvent> SND_CATAPULT = sound("launch_catapult");
    public static final Supplier<SoundEvent> SND_ROTOR = sound("launch_rotor");
    public static final Supplier<SoundEvent> SND_ERROR = sound("remote_error");
    public static final Supplier<SoundEvent> SND_BEEP = sound("remote_beep");
    public static final Supplier<SoundEvent> SND_SIREN = sound("airraid_loop");
    public static final Supplier<SoundEvent> SND_MAP_MARK = sound("map_mark");
    public static final Supplier<SoundEvent> SND_TOUCHDOWN = sound("touchdown_soft");

    private static Supplier<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ID, name)));
    }

    /** Order of the drones in the creative tab; anything not listed follows in enum order. */
    private static final String[] TAB_ORDER = {
            "fpv_7", "fpv_10", "fpv_scout", "strizh", "queen_hornet", "vampire", "baba_yaga", "cargo_drone",
            "shahed_101", "shahed_107", "shahed_131", "shahed_136", "shahed_238", "geran_3", "garpiya_a1", "gerbera",
            "shahed_129", "s_70", "orion", "bayraktar_tb2", "tb_01", "bober",
            "kub_bla", "molniya", "orlan_10", "orlan_30", "tu_141", "fp_5", "palianytsia", "geran_5",
            "geran_2", "lancet_1", "lancet_3", "leleka_100", "uj_22", "ram_ii"};

    private static List<Item> ordered() {
        java.util.Set<DroneType> types = new java.util.LinkedHashSet<>();
        for (String id : TAB_ORDER) {
            for (DroneType t : DroneType.values()) if (t.id.equals(id)) types.add(t);
        }
        types.addAll(java.util.Arrays.asList(DroneType.values()));
        return types.stream().map(t -> DRONES.get(t).get()).toList();
    }

    private static void section(CreativeModeTab.Output out, String title, List<Item> items) {
        for (int i = 0; i < 9; i++) out.accept(filler(title, i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        items.forEach(out::accept);
        for (int i = items.size() % 9; i > 0 && i < 9; i++) {
            out.accept(filler(title + ".pad", i), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        }
    }

    private static ItemStack filler(String title, int i) {
        ItemStack s = new ItemStack(SECTION.get());
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("title", title);
        tag.putInt("i", i);
        Data.set(s, tag);
        return s;
    }

    public AirWar(IEventBus bus) {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.airwar"))
                .icon(() -> new ItemStack(DRONES.get(DroneType.SHAHED_136).get()))
                .displayItems((params, out) -> {
                    section(out, "airwar.section.drones", ordered());
                    List<Item> gear = new java.util.ArrayList<>(List.of(
                            REMOTE.get(), DESIGNATOR.get(), LAUNCHER_ITEM.get(), HEAVY_ITEM.get(),
                            BENCH_ITEM.get(), FUEL.get(),
                            CHUIKA.get(), SIGNAL_JAMMER_ITEM.get(), RADAR_ITEM.get(), DRONE_NET_WALL_ITEM.get(), DRONE_NET_ITEM.get(), MANUAL.get()));
                    PARTS.forEach(part -> gear.add(part.get())); // crafting parts sit with the equipment
                    section(out, "airwar.section.gear", gear);
                }).build());
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        for (String part : new String[]{"motor", "carbon_frame", "wing", "flight_controller", "drone_camera",
                "battery", "piston_engine", "jet_engine", "warhead"}) {
            PARTS.add(ITEMS.register(part, () -> new Item(new Item.Properties())));
        }
        MENUS.register(bus);
        ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(OPERATOR.get(), OperatorEntity.attributes().build()));
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        bus.addListener(Net::register);
    }
}
