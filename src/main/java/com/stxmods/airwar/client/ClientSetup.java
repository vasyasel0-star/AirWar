package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.client.model.DebrisModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    public static final ModelLayerLocation DEBRIS = new ModelLayerLocation(new ResourceLocation(AirWar.ID, "debris"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(DEBRIS, DebrisModel::createLayer);
        e.registerLayerDefinition(RadarAntennaRenderer.LAYER, RadarAntennaRenderer::createLayer);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        Settings.load();
        net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(
                net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new SettingsScreen(parent)));
        Net.pilotHandler = Pilot::onPacket;
        Net.boomHandler = Effects::boom;
        Net.pickerHandler = m -> Minecraft.getInstance().setScreen(new PickScreen(m));
        com.stxmods.airwar.item.ChuikaItem.clientOpener = () -> Minecraft.getInstance().setScreen(new ChuikaScreen());
        com.stxmods.airwar.block.BenchBlock.clientOpener = pos -> Minecraft.getInstance().setScreen(new BenchScreen(pos));
        Net.openHandler = m -> Minecraft.getInstance().setScreen(m.designator() ? new DesignatorScreen(m) : new TabletScreen(m));
        Net.statusHandler = m -> {
            if (Minecraft.getInstance().screen instanceof TabletScreen tablet) {
                tablet.droneX = m.x();
                tablet.droneZ = m.z();
            }
        };
        Net.launchHandler = Effects::launch;
        Net.tracerHandler = Tracers::add;
        com.stxmods.airwar.item.ManualItem.clientOpener = () -> Minecraft.getInstance().setScreen(new ManualScreen());
        DroneEntity.localPhysics = Pilot::physics;
        java.util.Map<DroneEntity, EngineSound[]> engines = new java.util.WeakHashMap<>();
        DroneEntity.soundStarter = d -> {
            var sounds = Minecraft.getInstance().getSoundManager();
            EngineSound[] loops = engines.computeIfAbsent(d, k -> new EngineSound[2]);
            if (d.tickCount % 10 != 0 || !EngineSound.running(d)) return;
            // restart whenever the game dropped the loop (channel limit, resource reload, volume change)
            if (loops[0] == null || loops[0].isStopped() || !sounds.isActive(loops[0])) {
                sounds.play(loops[0] = new EngineSound(d, false));
            }
            if (d.localView && (loops[1] == null || loops[1].isStopped() || !sounds.isActive(loops[1]))) {
                sounds.play(loops[1] = new EngineSound(d, true));
            }
        };
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(AirWar.DRONE.get(), DroneRenderer::new);
        e.registerEntityRenderer(AirWar.OPERATOR.get(), OperatorRenderer::new);
        e.registerEntityRenderer(AirWar.GRENADE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerBlockEntityRenderer(AirWar.RADAR_BE.get(), RadarAntennaRenderer::new);
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(Pilot.EXIT);
        e.register(Pilot.MODE);
        e.register(Pilot.BOOM);
        e.register(Pilot.CAMERA);
        e.register(Pilot.DROP);
        e.register(Pilot.NVG);
        e.register(Pilot.FREELOOK);
        e.register(Pilot.THERMAL);
        e.register(Pilot.LAND);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            net.minecraft.client.renderer.entity.player.PlayerRenderer pr = e.getSkin(skin);
            if (pr != null) addThermal(pr);
        }
        for (net.minecraft.world.entity.EntityType<?> type : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValues()) {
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
