package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.client.handler.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hooks the explosion, debris, launch and camera shake effects into the game. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Effects {
    static void boom(Net.Boom m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        if (m.power() > 0) {
            BlastFx.explosion(at, m.power(), false, false, mc.level.random);
            CameraShake.add(at, m.power());
            if (mc.player.position().distanceTo(at) > 64) {
                // played at the listener: a far blast must not be cut off by the normal sound range
                mc.player.playSound(AirWar.SND_BOOM_FAR.get(), 0.8f, 1f);
            }
        }
        DebrisField.spawn(m);
    }

    static void launch(Net.Launch m) {
        BlastFx.launch(m.id(), new Vec3(m.x(), m.y(), m.z()), m.yaw(), 3f);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
        BlastFx.tick();
        DebrisField.tick();
        CameraShake.tick();
    }

    @SubscribeEvent
    public static void world(RenderLevelStageEvent e) {
        BlastFx.render(e);
        DebrisField.render(e);
    }

    @SubscribeEvent
    public static void gui(RenderGuiEvent.Pre e) {
        BlastGlow.render(e.getGuiGraphics(), e.getPartialTick());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void shake(ViewportEvent.ComputeCameraAngles e) {
        CameraShake.onCameraAngles(e);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        BlastFx.clear();
        DebrisField.clear();
        CameraShake.clear();
    }
}
