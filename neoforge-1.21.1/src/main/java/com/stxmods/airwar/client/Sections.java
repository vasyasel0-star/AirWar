package com.stxmods.airwar.client;

import net.minecraft.world.item.ItemStack;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * Draws the user's original horizontal full-width section headers in the Creative tab:
 * dark slate header bars spanning all 9 slots with colored accent edges (blue for equipment,
 * amber for drones), clean padding squares, hidden tooltips, and blocked clicks.
 */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Sections {
    private static final int BODY = 0xFF262A30;
    private static final int ACC_GEAR = 0xFF4FB3D9;
    private static final int ACC_DRONES = 0xFFE2A93B;
    private static final int PAD_BG = 0xFF8B8B8B;
    private static final int LABEL_FG = 0xFFEAF2F8;

    private static int accentFor(String title) {
        return title.endsWith("drones") ? ACC_DRONES : ACC_GEAR;
    }

    /**
     * Drawn as a decoration of each section cell, not over the finished screen: it then moves with the
     * cell, also when a smooth-scrolling mod slides the rows by a few pixels.
     */
    static boolean decorate(GuiGraphics g, Font font, ItemStack stack, int sx, int sy) {
        if (!(Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen)) return false;
        CompoundTag tag = com.stxmods.airwar.Data.get(stack);
        if (tag == null) return false;
        String title = tag.getString("title");
        int idx = tag.getInt("i");
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (title.endsWith(".pad")) {
            g.fill(sx, sy, sx + 16, sy + 16, PAD_BG);
        } else {
            int x0 = sx - 1, x1 = sx + 17;
            int acc = accentFor(title);
            g.fill(x0, sy - 1, x1, sy + 17, BODY);
            g.fill(x0, sy - 1, x1, sy, acc);
            g.fill(x0, sy + 16, x1, sy + 17, acc);
            if (idx == 0) {
                g.fill(x0, sy - 1, x0 + 1, sy + 17, acc);
                // higher than the cells drawn after this one, so they do not paint over the name
                Component label = Component.translatable(title);
                g.pose().translate(0, 0, 50);
                g.drawString(font, label, x0 + 81 - font.width(label) / 2, sy + 4, LABEL_FG, true);
            }
            if (idx == 8) g.fill(x1 - 1, sy - 1, x1, sy + 17, acc);
        }
        g.pose().popPose();
        return true;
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
