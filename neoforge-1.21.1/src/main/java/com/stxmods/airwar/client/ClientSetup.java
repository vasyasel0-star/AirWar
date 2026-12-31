package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.client.model.DebrisModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    public static final ModelLayerLocation DEBRIS = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AirWar.ID, "debris"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(DEBRIS, DebrisModel::createLayer);
        e.registerLayerDefinition(RadarAntennaRenderer.LAYER, RadarAntennaRenderer::createLayer);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        Settings.load();
        net.neoforged.fml.ModLoadingContext.get().getActiveContainer().registerExtensionPoint(
                net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                (net.neoforged.neoforge.client.gui.IConfigScreenFactory) (container, parent) -> new SettingsScreen(parent));
        Net.pilotHandler = Pilot::onPacket;
        Net.boomHandler = Effects::boom;
        Net.pickerHandler = m -> Minecraft.getInstance().setScreen(new PickScreen(m));
        com.stxmods.airwar.item.ChuikaItem.clientOpener = () -> Minecraft.getInstance().setScreen(new ChuikaScreen());
        Net.openHandler = m -> Minecraft.getInstance().setScreen(m.designator() ? new DesignatorScreen(m) : new TabletScreen(m));
        Net.statusHandler = m -> {
            if (Minecraft.getInstance().screen instanceof TabletScreen tablet) {
                tablet.droneX = m.x();
                tablet.droneZ = m.z();
            }
        };
        Net.launchHandler = Effects::launch;
        Net.tracerHandler = Tracers::add;
        Net.radarHandler = RadarScreen::show;
        com.stxmods.airwar.item.ManualItem.clientOpener = () -> Minecraft.getInstance().setScreen(new ManualScreen());
        DroneEntity.localPhysics = Pilot::physics;
    }

    @SubscribeEvent
    public static void decorations(net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent e) {
        e.register(com.stxmods.airwar.AirWar.SECTION.get(), Sections::decorate);
    }

    @SubscribeEvent
    public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) {
        e.register(com.stxmods.airwar.AirWar.BENCH_MENU.get(), BenchScreen::new);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(AirWar.DRONE.get(), DroneRenderer::new);
        e.registerEntityRenderer(AirWar.OPERATOR.get(), OperatorRenderer::new);
        e.registerEntityRenderer(AirWar.GRENADE.get(), GrenadeRenderer::new);
        e.registerBlockEntityRenderer(AirWar.RADAR_BE.get(), RadarAntennaRenderer::new);
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(Pilot.EXIT);
        e.register(Pilot.MODE);
        e.register(Pilot.BOOM);
        e.register(Pilot.DROP);
        e.register(Pilot.NVG);
        e.register(Pilot.FREELOOK);
        e.register(Pilot.THERMAL);
        e.register(Pilot.LAND);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) {
            Object pr = e.getSkin(skin);
            if (pr instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> lr) addThermal(lr);
        }
        for (net.minecraft.world.entity.EntityType<?> type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
            try {
                Object r = e.getRenderer((net.minecraft.world.entity.EntityType) type);
                if (r instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> lr) addThermal(lr);
            } catch (ClassCastException ignored) {
                // not a living entity
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addThermal(net.minecraft.client.renderer.entity.LivingEntityRenderer renderer) {
        renderer.addLayer(new ThermalLayer(renderer));
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) rm -> {
            Mesh.clear();
            Thermal.reset();
        });
    }
}
