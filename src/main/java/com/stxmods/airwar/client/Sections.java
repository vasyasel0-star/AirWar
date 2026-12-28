package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Draws the user's original horizontal full-width section headers in the Creative tab:
 * dark slate header bars spanning all 9 slots with colored accent edges (blue for Equipment,
 * amber/coral for Drones), clean padding squares, hidden tooltips, and blocked clicks.
 */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Sections {
    private static final int BODY = 0xFF262A30;
    private static final int ACC_GEAR = 0xFF4FB3D9;
    private static final int ACC_FPV = 0xFF38E58C;
    private static final int ACC_STRIKE = 0xFFE28A5B;
    private static final int ACC_RECON = 0xFF5AA9FF;
    private static final int PAD_BG = 0xFF8B8B8B;
    private static final int LABEL_FG = 0xFFEAF2F8;

    private static int accentFor(String title) {
        if (title.endsWith("gear")) return ACC_GEAR;
        if (title.endsWith("fpv")) return ACC_FPV;
        if (title.endsWith("strike")) return ACC_STRIKE;
        if (title.endsWith("recon")) return ACC_RECON;
        return ACC_GEAR;
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post e) {
        if (!(e.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        GuiGraphics g = e.getGuiGraphics();
        int left = screen.getGuiLeft();
        int top = screen.getGuiTop();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (Slot slot : screen.getMenu().slots) {
            if (!slot.getItem().is(AirWar.SECTION.get()) || slot.getItem().getTag() == null) continue;
            CompoundTag tag = slot.getItem().getTag();
            String title = tag.getString("title");
            int idx = tag.getInt("i");
            int sx = left + slot.x;
            int sy = top + slot.y;
            if (title.endsWith(".pad")) {
                g.fill(sx, sy, sx + 16, sy + 16, PAD_BG);
                continue;
            }
            int x0 = sx - 1;
            int x1 = sx + 17;
            int acc = accentFor(title);
            g.fill(x0, sy - 1, x1, sy + 17, BODY);
            g.fill(x0, sy - 1, x1, sy, acc);
            g.fill(x0, sy + 16, x1, sy + 17, acc);
            if (idx == 0) g.fill(x0, sy - 1, x0 + 1, sy + 17, acc);
            if (idx == 8) g.fill(x1 - 1, sy - 1, x1, sy + 17, acc);
        }
        Font font = Minecraft.getInstance().font;
        for (Slot slot : screen.getMenu().slots) {
            CompoundTag tag = slot.getItem().getTag();
            if (!slot.getItem().is(AirWar.SECTION.get()) || tag == null || tag.getInt("i") != 0 || tag.getString("title").endsWith(".pad")) continue;
            Component label = Component.translatable(tag.getString("title"));
            int centerX = left + slot.x - 1 + 81;
            g.drawString(font, label, centerX - font.width(label) / 2, top + slot.y + 4, LABEL_FG, true);
        }
        g.pose().popPose();
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre e) {
        if (e.getScreen() instanceof CreativeModeInventoryScreen screen) {
            Slot slot = screen.getSlotUnderMouse();
            if (slot != null && slot.getItem().is(AirWar.SECTION.get())) e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        if (e.getItemStack().is(AirWar.SECTION.get())) e.getToolTip().clear();
    }
}
