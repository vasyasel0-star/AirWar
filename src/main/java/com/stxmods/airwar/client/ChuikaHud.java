package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.item.ChuikaItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The detector's screen, shown while it is held. Up on the screen is where the player looks. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class ChuikaHud {
    private static final int R = 40;

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || Pilot.isPiloting() || Watch.active()) return;
        if (!mc.player.getMainHandItem().is(AirWar.CHUIKA.get()) && !mc.player.getOffhandItem().is(AirWar.CHUIKA.get())) return;

        GuiGraphics g = e.getGuiGraphics();
        int cx = g.guiWidth() - R - 16, cy = g.guiHeight() - R - 34;
        g.fill(cx - R - 6, cy - R - 16, cx + R + 6, cy + R + 18, 0xF0181C1F);
        g.fill(cx - R - 2, cy - R - 2, cx + R + 3, cy + R + 3, 0xFF04140A);
        for (int ring = R / 2; ring <= R; ring += R / 2) {
            for (int a = 0; a < 360; a += 6) dot(g, cx, cy, a, ring, 1, 0xFF1C6B3A);
        }
        float sweep = (System.currentTimeMillis() % 2400L) / 2400f * 360f;
        for (int i = 0; i < R; i++) {
            dot(g, cx, cy, sweep, i, 1, 0xFF42FF8A);
            dot(g, cx, cy, sweep - 6, i, 1, 0x8842FF8A);
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);

        int count = 0;
        double nearest = Double.MAX_VALUE;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof DroneEntity d) || !(d.isPiloted() || !d.onGround())) continue;
            double dx = d.getX() - mc.player.getX(), dz = d.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > ChuikaItem.RANGE) continue;
            count++;
            nearest = Math.min(nearest, dist);
            float bearing = (float) Math.toDegrees(Mth.atan2(-dx, dz)) - mc.player.getYRot();
            dot(g, cx, cy, bearing, (int) (dist / ChuikaItem.RANGE * (R - 2)), 3, 0xFFFF4433);
        }
        g.drawCenteredString(mc.font, "CHUIKA", cx, cy - R - 13, 0xFF9AA7AE);
        String text = count == 0 ? "---" : count + " | " + (int) nearest + " m";
        g.drawCenteredString(mc.font, text, cx, cy + R + 7, count == 0 ? 0xFF42FF8A : 0xFFFF4433);
    }

    /** Angle in degrees, 0 = up, clockwise. */
    private static void dot(GuiGraphics g, int cx, int cy, float angle, int radius, int size, int color) {
        int x = cx + Math.round(Mth.sin(angle * Mth.DEG_TO_RAD) * radius) - size / 2;
        int y = cy - Math.round(Mth.cos(angle * Mth.DEG_TO_RAD) * radius) - size / 2;
        g.fill(x, y, x + size, y + size, color);
    }
}
