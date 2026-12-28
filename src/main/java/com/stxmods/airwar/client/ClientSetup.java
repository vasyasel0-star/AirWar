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
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        Settings.load();
        Net.pilotHandler = Pilot::onPacket;
        Net.boomHandler = Effects::boom;
        Net.openHandler = m -> Minecraft.getInstance().setScreen(m.designator() ? new DesignatorScreen(m) : new TabletScreen(m));
        Net.statusHandler = m -> {
            if (Minecraft.getInstance().screen instanceof TabletScreen tablet) {
                tablet.hasDrone = m.active();
                tablet.droneX = m.x();
                tablet.droneZ = m.z();
            }
        };
        Net.launchHandler = Effects::launch;
        com.stxmods.airwar.item.ManualItem.clientOpener = () -> Minecraft.getInstance().setScreen(new ManualScreen());
        DroneEntity.localPhysics = Pilot::physics;
        DroneEntity.soundStarter = d -> {
            Minecraft.getInstance().getSoundManager().queueTickingSound(new EngineSound(d, false));
            Minecraft.getInstance().getSoundManager().queueTickingSound(new EngineSound(d, true));
        };
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(AirWar.DRONE.get(), DroneRenderer::new);
        e.registerEntityRenderer(AirWar.OPERATOR.get(), OperatorRenderer::new);
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(Pilot.EXIT);
        e.register(Pilot.MODE);
        e.register(Pilot.BOOM);
        e.register(Pilot.CAMERA);
        e.register(Pilot.ASSIST);
        e.register(Pilot.NVG);
        e.register(Pilot.FREELOOK);
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) rm -> Mesh.clear());
    }
}
