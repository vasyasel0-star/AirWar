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

/** The detector's readout while it is held: signal strength, distance and where to look. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class ChuikaHud {
    private static final String[] ARROWS = {"\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"};

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || Pilot.isPiloting() || Watch.active()) return;
        if (!mc.player.getMainHandItem().is(AirWar.CHUIKA.get()) && !mc.player.getOffhandItem().is(AirWar.CHUIKA.get())) return;

        int count = 0;
        double nearest = Double.MAX_VALUE;
        float bearing = 0;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof DroneEntity d) || !(d.isPiloted() || !d.onGround())) continue;
            double dx = d.getX() - mc.player.getX(), dz = d.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > ChuikaItem.RANGE) continue;
            count++;
            if (dist < nearest) {
                nearest = dist;
                bearing = (float) Math.toDegrees(Mth.atan2(-dx, dz)) - mc.player.getYRot();
            }
        }

        GuiGraphics g = e.getGuiGraphics();
        int x = g.guiWidth() - 92, y = g.guiHeight() - 66;
        g.fill(x, y, x + 84, y + 42, 0xC0101418);
        g.drawString(mc.font, "CHUIKA", x + 5, y + 4, Theme.tint(0xFF9AA7AE));
        int bars = count == 0 ? 0 : 1 + (int) ((ChuikaItem.RANGE - nearest) / ChuikaItem.RANGE * 4);
        for (int i = 0; i < 5; i++) {
            g.fill(x + 56 + i * 5, y + 11 - i * 2, x + 59 + i * 5, y + 12, i < bars ? 0xFFFF4433 : 0xFF33404A);
        }
        if (count == 0) {
            g.drawString(mc.font, "---", x + 5, y + 18, Theme.tint(0xFF42FF8A));
            return;
        }
        String arrow = ARROWS[Math.floorMod(Math.round(bearing / 45f), 8)];
        g.drawString(mc.font, arrow + " " + (int) nearest + " m", x + 5, y + 18, 0xFFFF4433);
        g.drawString(mc.font, "x" + count, x + 5, y + 30, Theme.tint(0xFF9AA7AE));
    }
}
