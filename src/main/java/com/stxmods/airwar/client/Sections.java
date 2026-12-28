package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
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

/** Draws the section titles of the creative tab over the filler rows. */
@Mod.EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Sections {
    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post e) {
        if (!(e.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        GuiGraphics g = e.getGuiGraphics();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (Slot slot : screen.getMenu().slots) {
            if (!slot.getItem().is(AirWar.SECTION.get()) || slot.getItem().getTag() == null) continue;
            CompoundTag tag = slot.getItem().getTag();
            String title = tag.getString("title");
            int x = screen.getGuiLeft() + slot.x - 1, y = screen.getGuiTop() + slot.y - 1;
            g.fill(x, y, x + 18, y + 18, 0xFF262B2F);
            if (!title.endsWith(".pad")) {
                g.fill(x, y, x + 18, y + 1, 0xFFE2A93B);
                g.fill(x, y + 17, x + 18, y + 18, 0xFFE2A93B);
            }
        }
        for (Slot slot : screen.getMenu().slots) {
            CompoundTag tag = slot.getItem().getTag();
            if (!slot.getItem().is(AirWar.SECTION.get()) || tag == null || tag.getInt("i") != 0 || tag.getString("title").endsWith(".pad")) continue;
            g.drawCenteredString(Minecraft.getInstance().font, Component.translatable(tag.getString("title")),
                    screen.getGuiLeft() + slot.x + 80, screen.getGuiTop() + slot.y + 4, 0xFFFFFF);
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
