package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.IdentityHashMap;
import java.util.Map;

/** Keeps an engine loop on every running drone the client knows about. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class EngineLoops {
    // by identity: a drone that was reloaded keeps its number but is a new object with no sound yet
    private static final Map<DroneEntity, EngineSound[]> LOOPS = new IdentityHashMap<>();
    private static int ticks;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ++ticks % 5 != 0) return;
        Minecraft mc = Minecraft.getInstance();
        LOOPS.keySet().removeIf(d -> d.isRemoved() || d.level() != mc.level);
        if (mc.level == null || mc.isPaused()) return;
        var sounds = mc.getSoundManager();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof DroneEntity d) || !EngineSound.running(d)) continue;
            EngineSound[] loops = LOOPS.computeIfAbsent(d, k -> new EngineSound[2]);
            // restart whenever the game dropped the loop (channel limit, resource reload, volume change)
            if (loops[0] == null || loops[0].isStopped() || !sounds.isActive(loops[0])) {
                sounds.play(loops[0] = new EngineSound(d, false));
            }
            if (d.localView && (loops[1] == null || loops[1].isStopped() || !sounds.isActive(loops[1]))) {
                sounds.play(loops[1] = new EngineSound(d, true));
            }
        }
    }
}
